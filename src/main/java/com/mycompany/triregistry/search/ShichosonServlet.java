/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.triregistry.search;

import com.mycompany.triregistry.AppInitializer;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 *
 * @author okjun
 */
@WebServlet("/honseki-shichoson")
public class ShichosonServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet ShichosonServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet ShichosonServlet at " + request.getContextPath() + "</h1>");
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
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String todofukenCode = request.getParameter("todofukenCode");

        // 都道府県コードの形式を確認
        if (todofukenCode == null || !todofukenCode.matches("\\d{2}")) 
        {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        HonsekiRepository repository =(HonsekiRepository) getServletContext().getAttribute(AppInitializer.HONSEKI_REPOSITORY);

        if (repository == null) 
        {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        List<Shichoson> list =repository.findShichosonByTodofukenCode(todofukenCode);
        StringBuilder json = new StringBuilder("[");
        
        for (int i = 0; i < list.size(); i++) {

            Shichoson item = list.get(i);

            if (i > 0) {
                json.append(",");
            }

            json.append("{");
            json.append("\"shichosonCode\":\"")
                    .append(jsonEscape(item.getShichosonCode()))
                    .append("\",");

            json.append("\"gunName\":\"")
                    .append(jsonEscape(item.getGunName()))
                    .append("\",");

            json.append("\"shichosonName\":\"")
                    .append(jsonEscape(item.getShichosonName()))
                    .append("\",");

            json.append("\"shichosonKbn\":\"")
                    .append(jsonEscape(item.getShichosonKbn()))
                    .append("\"");

            json.append("}");
        }

        json.append("]");

        response.getWriter().write(json.toString());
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
    
        /**
     * JSON文字列用のエスケープ処理
     */
    private String jsonEscape(String value) 
    {
        if (value == null) 
        {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

}
