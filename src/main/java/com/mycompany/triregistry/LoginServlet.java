package com.mycompany.triregistry;



import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.mycompany.triregistry.security.LoginResult;
import com.mycompany.triregistry.security.LoginService;
import com.mycompany.triregistry.security.Operator;
import com.mycompany.triregistry.security.OperatorIdPolicy;
import com.mycompany.triregistry.security.PasswordPolicy;
import com.mycompany.triregistry.util.EraDate;

/**
 * ログイン画面。操作者IDとパスワードで認証し、成功したら業務選択(戸籍業務メニュー)へ進む。
 * 標準仕様書 第5-10-(1) 留意点(1)により、パスワード入力は業務選択より前に行ってよい。
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)throws ServletException, IOException 
    {
        if (isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }
        render(req, resp, "", null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String id = trim(req.getParameter("operatorId"));
        String password = req.getParameter("password");

        if (id.isEmpty()) 
        {
            render(req, resp, id, "操作者IDを入力してください");
            return;
        }
        if (!OperatorIdPolicy.isValid(id)) 
        {
            render(req, resp, id, "操作者IDは半角英数字" + OperatorIdPolicy.MAX_LENGTH + "桁以内で入力してください");
            return;
        }
        if (password == null || password.isEmpty()) 
        {
            render(req, resp, id, "パスワードを入力してください");
            return;
        }
        if (!PasswordPolicy.isValidFormat(password)) 
        {
            render(req, resp, id, "パスワードは半角英数字" + PasswordPolicy.MAX_LENGTH + "桁以内で入力してください");
            return;
        }

        LoginService service = (LoginService) req.getServletContext().getAttribute(AppInitializer.LOGIN_SERVICE);
        LoginResult result = service.authenticate(id, password, req.getRemoteAddr());

        switch (result.getStatus()) 
        {
            case SUCCESS:
                // セッション固定化攻撃対策として、認証成功時にセッションIDを変更する
                HttpSession session = req.getSession(true);
                req.changeSessionId();
                session.setAttribute(AuthFilter.SESSION_OPERATOR, result.getOperator());
                resp.sendRedirect(req.getContextPath() + "/menu");
                return;
            case LOCKED:
                render(req, resp, id, "アカウントがロックされています。しばらくしてからやり直すか、管理者に連絡してください");
                return;
            default:
                // IDとパスワードのどちらが誤りかは区別しない
                render(req, resp, id, "操作者IDまたはパスワードが正しくありません");
        }
    }

    private static boolean isLoggedIn(HttpServletRequest req) 
    {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute(AuthFilter.SESSION_OPERATOR) instanceof Operator;
    }

    private static String trim(String s) 
    {
        return s == null ? "" : s.trim();
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, String operatorId, String error)throws ServletException, IOException 
    {
        resp.setHeader("Cache-Control", "no-store");
        req.setAttribute("systemDate", EraDate.today());
        req.setAttribute("operatorId", operatorId);
        req.setAttribute("errorMessage", error);
        req.setAttribute("operatorIdMaxLength", OperatorIdPolicy.MAX_LENGTH);
        req.setAttribute("passwordMaxLength", PasswordPolicy.MAX_LENGTH);
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
    }
}
