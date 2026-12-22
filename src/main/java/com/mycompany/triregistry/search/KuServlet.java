/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.mycompany.triregistry.AppInitializer;

/**
 *
 * @author okjun
 */
@WebServlet(name = "KuServlet", urlPatterns = {"/KuServlet"})
public class KuServlet extends HttpServlet {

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
            out.println("<title>Servlet KuServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet KuServlet at " + request.getContextPath() + "</h1>");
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

        String shichosonCode = request.getParameter("shichosonCode");

        if (shichosonCode == null
                || !shichosonCode.matches("\\d{6}")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        HonsekiRepository repository =
                (HonsekiRepository) getServletContext()
                        .getAttribute(AppInitializer.HONSEKI_REPOSITORY);

        if (repository == null) {
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        List<SeireiKu> list =
                repository.findKuByShichosonCode(shichosonCode);

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++) {

            SeireiKu item = list.get(i);

            if (i > 0) {
                json.append(",");
            }

            json.append("{");
            json.append("\"kuCode\":\"")
                    .append(jsonEscape(item.getKuCode()))
                    .append("\",");
            json.append("\"kuName\":\"")
                    .append(jsonEscape(item.getKuName()))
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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
