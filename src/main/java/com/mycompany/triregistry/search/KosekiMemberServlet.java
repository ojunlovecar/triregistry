/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.triregistry.search;

import com.mycompany.triregistry.AppInitializer;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;


/**
 *
 * @author okjun
 */
@WebServlet("/koseki-member-list")
public class KosekiMemberServlet extends HttpServlet 
{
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
        String kosekiNo = request.getParameter("kosekiNo");

        if (kosekiNo == null || kosekiNo.trim().isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "戸籍番号が指定されていません。"
            );
            return;
        }

        KosekiMemberRepository repository= (KosekiMemberRepository) getServletContext().getAttribute(AppInitializer.KOSEKI_MEMBER_REPOSITORY );

        List<KosekiMember> members= repository.findByKosekiNo(kosekiNo);

        request.setAttribute("kosekiNo", kosekiNo);
        request.setAttribute("members", members);

        request.getRequestDispatcher("/WEB-INF/jsp/koseki-member-list.jsp").forward(request, response);
    }
}
