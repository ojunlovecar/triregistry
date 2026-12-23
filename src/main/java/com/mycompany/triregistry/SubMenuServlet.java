package com.mycompany.triregistry;



import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.mycompany.triregistry.model.Menu;
import com.mycompany.triregistry.model.MenuItem;
import com.mycompany.triregistry.model.MenuRepository;

/** 検索処理メニュー、届出メニュー、証明書選択メニューなど、業務選択の次の階層のメニュー画面。 */
@WebServlet("/submenu")
public class SubMenuServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException 
    {
        Menu menu = MenuRepository.find(req.getParameter("id"));

        if (menu == null) {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }

        String selectNo = req.getParameter("selectNo");

        // リンクから選択番号が渡された場合
        if (selectNo != null) {
            int no = MenuSupport.parseNumber(
                    selectNo, menu.getSelectDigits());

            MenuItem item = no < 0 ? null : menu.findItem(no);

            if (item == null) {
                MenuSupport.render(
                        req, resp, menu, "選択番号が正しくありません");
                return;
            }

            // サブメニューへの遷移
            if (item.isSubMenu()) {
                resp.sendRedirect(
                        req.getContextPath() + "/submenu?id="
                        + item.getTargetMenuId());
                return;
            }

            // 個人検索への遷移
            if ("search".equals(menu.getId()) && item.getNumber() == 1) {
                resp.sendRedirect(req.getContextPath() + "/kojin-search");
                return;
            }

            // それ以外は未実装画面
            MenuSupport.renderNotImplemented(req, resp, menu, item);
            return;
        }

        MenuSupport.render(req, resp, menu, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Menu menu = MenuRepository.find(req.getParameter("id"));
        if (menu == null) 
        {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }

        int no = MenuSupport.parseNumber(req.getParameter("selectNo"), menu.getSelectDigits());
        MenuItem item = no < 0 ? null : menu.findItem(no);
        if (item == null) {
            MenuSupport.render(req, resp, menu, "選択番号が正しくありません");
            return;
        }

        if (menu.isPasswordRequired()) 
        {
            String error = MenuSupport.checkPassword(req, req.getParameter("password"));
            if (error != null) {
                MenuSupport.render(req, resp, menu, error);
                return;
            }
        }

        // サブメニューの場合は、従来どおり遷移する
        if (item.isSubMenu()) {
            resp.sendRedirect(req.getContextPath() + "/submenu?id=" + item.getTargetMenuId());
            return;
        }

        // 個人検索の場合
        if ("search".equals(menu.getId()) && item.getNumber() == 1) {
            resp.sendRedirect(req.getContextPath() + "/kojin-search");
            return;
        }

        // それ以外は未実装画面を表示
        MenuSupport.renderNotImplemented(req, resp, menu, item);
    }
}
