package com.mycompany.triregistry;



import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.mycompany.triregistry.model.Menu;
import com.mycompany.triregistry.model.MenuItem;
import com.mycompany.triregistry.model.MenuRepository;

/**
 * 0. 業務選択(戸籍業務メニュー)。
 * 業務選択番号を受け取り、12処理のいずれかへ遷移する。
 * 操作者の認証はログイン画面で済んでいる(AuthFilter が未ログインを /login へ戻す)ため、ここではパスワードを求めない。
 */
@WebServlet("/menu")
public class MainMenuServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException
    {
        String selectNo = req.getParameter("selectNo");

         // リンクから業務選択番号が渡された場合
         if (selectNo != null) 
         {
             Menu main = MenuRepository.find(MenuRepository.MAIN);

             int no = MenuSupport.parseNumber(
                     selectNo, main.getSelectDigits());

             MenuItem item = no < 0 ? null : main.findItem(no);

             if (item == null) {
                 MenuSupport.render(
                         req, resp, main, "業務選択番号が正しくありません");
                 return;
             }

             if (item.isSubMenu()) {
                 resp.sendRedirect(
                         req.getContextPath() + "/submenu?id="
                         + item.getTargetMenuId());
             } else {
                 MenuSupport.renderNotImplemented(
                         req, resp, main, item);
             }
             return;
         }

         // 個人検索の状態を初期化
         HttpSession session = req.getSession(false);

         if (session != null) {
             session.removeAttribute("lastKojinSearchCondition");
             session.removeAttribute("lastTodofukenCode");
             session.removeAttribute("lastShichosonCode");
             session.removeAttribute("lastKuCode");
             session.removeAttribute("lastKojinSearchResults");
             session.removeAttribute("lastKojinSearchError");
         }

         MenuSupport.render(req, resp, MenuRepository.find(MenuRepository.MAIN), null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException 
    {
        Menu main = MenuRepository.find(MenuRepository.MAIN);

        int no = MenuSupport.parseNumber(req.getParameter("selectNo"), main.getSelectDigits());
        MenuItem item = no < 0 ? null : main.findItem(no);
        if (item == null) 
        {
            MenuSupport.render(req, resp, main, "業務選択番号が正しくありません");
            return;
        }

        if (item.isSubMenu()) {
            resp.sendRedirect(req.getContextPath() + "/submenu?id=" + item.getTargetMenuId());
        } 
        else
        {
            MenuSupport.renderNotImplemented(req, resp, main, item);
        }
    }
}
