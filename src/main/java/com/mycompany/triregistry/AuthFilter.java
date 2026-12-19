package com.mycompany.triregistry;



import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.mycompany.triregistry.security.Operator;

/** ログインしていない場合、業務選択・サブメニューへのアクセスをログイン画面へ戻す。 */
@WebFilter({"/menu", "/submenu", "/screen", "/kojin-search"})
public class AuthFilter implements Filter 
{
    /** セッションに格納するログイン中の操作者(Operator)。 */
    public static final String SESSION_OPERATOR = "operator";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException 
    {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(SESSION_OPERATOR) instanceof Operator;
        if (loggedIn) 
        {
            // ログアウト後に「戻る」で業務画面が表示されないよう、キャッシュさせない
            response.setHeader("Cache-Control", "no-store");
            chain.doFilter(req, res);
        } 
        else 
        {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
