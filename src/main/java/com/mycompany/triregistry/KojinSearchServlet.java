/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.triregistry;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.*;
import java.util.List;
import com.mycompany.triregistry.search.KojinSearchCondition;
import com.mycompany.triregistry.search.KojinSearchRepository;
import com.mycompany.triregistry.search.KojinSearchResult;
import com.mycompany.triregistry.search.HonsekiRepository;
import com.mycompany.triregistry.search.Todofuken;

/**
 * @author okjun
 */
@WebServlet("/kojin-search")
public class KojinSearchServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
    {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet KojinSearchServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet KojinSearchServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
    {
            request.setAttribute("systemDate", LocalDate.now().toString());
            
                // 検索結果画面の表示要求
                if ("result".equals(request.getParameter("view"))) 
                {
                    HttpSession session = request.getSession();
                    request.setAttribute("searchResults",session.getAttribute("lastKojinSearchResults"));
                    request.setAttribute("errorMessage",session.getAttribute("lastKojinSearchError"));

                    request.getRequestDispatcher("/WEB-INF/jsp/kojin-search-result.jsp").forward(request, response);

                    return;
                }
            
            loadTodofukenList(request);
            
            // 前回の本籍地選択を復元
            request.setAttribute("lastTodofukenCode",request.getSession().getAttribute("lastTodofukenCode"));
            request.setAttribute("lastShichosonCode",request.getSession().getAttribute("lastShichosonCode"));
            request.setAttribute("lastKuCode",request.getSession().getAttribute("lastKuCode"));
            
            // 前回の検索条件を復元
            Object lastCondition = request.getSession().getAttribute("lastKojinSearchCondition");

            if (lastCondition != null) 
            {
                request.setAttribute("searchCondition", lastCondition);
            }
            
            request.getRequestDispatcher("/WEB-INF/jsp/kojin-search.jsp").forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
    {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("systemDate",LocalDate.now().toString());
        loadTodofukenList(request);
        
        try
        {
            // 検索条件を取得
            KojinSearchCondition condition = new KojinSearchCondition(
                    request.getParameter("furiganaLast"),
                    request.getParameter("furiganaFirst"),
                    request.getParameter("kanjiLast"),
                    request.getParameter("kanjiFirst"),
                    request.getParameter("honseki"),
                    request.getParameter("birthDate"),
                    request.getParameter("hittoshaLast"),
                    request.getParameter("hittoshaFirst")
            );
            
            // 検索条件がすべて空欄の場合
            if (condition.getFurigana().isEmpty()
                    && condition.getKanjiName().isEmpty()
                    && condition.getHonseki().isEmpty()
                    && condition.getBirthDate().isEmpty()
                    && condition.getHittoshaName().isEmpty()) {

                request.setAttribute("errorMessage","検索条件を1つ以上入力してください。");
                request.getRequestDispatcher("/WEB-INF/jsp/kojin-search.jsp").forward(request, response);
                return;
            }

            // 検索条件をセッションに保存
            request.getSession().setAttribute("lastKojinSearchCondition",condition);
            
            // 本籍地の選択コードも保存
            request.getSession().setAttribute("lastTodofukenCode",request.getParameter("todofukenCode"));
            request.getSession().setAttribute("lastShichosonCode",request.getParameter("shichosonCode"));
            request.getSession().setAttribute("lastKuCode",request.getParameter("kuCode"));

            // Repositoryを取得
            KojinSearchRepository repository= (KojinSearchRepository) getServletContext().getAttribute(AppInitializer.KOJIN_SEARCH_REPOSITORY);

            if (repository == null) 
            {
                throw new IllegalStateException("検索Repositoryが登録されていません");
            }

            // 個人検索を実行
            List<KojinSearchResult> results = repository.search(condition);

            if (results.isEmpty()) 
            {
                request.setAttribute("errorMessage", "該当者がありません。再度、検索キーを入力して下さい。");
            } 
            // 最大出力件数は99件なので、100件以上なら該当者が多すぎであることのメッセージを出力
            else if (results.size() >= 100) 
            {
                request.setAttribute("errorMessage","該当者が多過ぎます。再度、検索キーを入力して下さい。");
            } 
            // 検索結果が99件以内の場合、通常出力
            else 
            {
                request.setAttribute("searchResults", results);
            }
        }
        catch(IllegalStateException ex)
        {
            getServletContext().log("個人検索エラー", ex);
            request.setAttribute("errorMessage","検索処理でエラーが発生しました。管理者に連絡してください。");
        }
        
        HttpSession session = request.getSession();

        // 検索結果をセッションに保存
        Object searchResults = request.getAttribute("searchResults");
        Object errorMessage = request.getAttribute("errorMessage");

        if (searchResults != null) 
        {
            session.setAttribute("lastKojinSearchResults", searchResults);
        } 
        else 
        {
            session.removeAttribute("lastKojinSearchResults");
        }

        if (errorMessage != null) 
        {
            session.setAttribute("lastKojinSearchError", errorMessage);
        } 
        else 
        {
            session.removeAttribute("lastKojinSearchError");
        }

        // POST後はGETにリダイレクト
        response.sendRedirect(request.getContextPath() + "/kojin-search?view=result");
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() 
    {
        return "Short description";
    }// </editor-fold>
    
    /**
    * 本籍地選択用の都道府県一覧を取得する。
    */
    private void loadTodofukenList(HttpServletRequest request) {

        HonsekiRepository repository= (HonsekiRepository) getServletContext().getAttribute(AppInitializer.HONSEKI_REPOSITORY);

        if (repository == null) 
        {
            throw new IllegalStateException("本籍地Repositoryが登録されていません。");
        }

        List<Todofuken> todofukenList = repository.findAllTodofuken();

        request.setAttribute("todofukenList", todofukenList);
    }

}
