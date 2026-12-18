package com.mycompany.triregistry;



import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.mycompany.triregistry.model.Menu;
import com.mycompany.triregistry.model.MenuItem;
import com.mycompany.triregistry.security.LoginResult;
import com.mycompany.triregistry.security.LoginService;
import com.mycompany.triregistry.security.Operator;
import com.mycompany.triregistry.security.PasswordPolicy;
import com.mycompany.triregistry.util.EraDate;

/** 業務選択・サブメニュー両サーブレットで共通の処理。 */
final class MenuSupport {

    private MenuSupport() {
    }

    /** メニュー画面を表示する。errorMessage は画面24行目の「エラーメッセージ行」に表示される。 */
    static void render(HttpServletRequest req, HttpServletResponse resp, Menu menu, String errorMessage) throws ServletException, IOException
    {
        req.setAttribute("menu", menu);
        req.setAttribute("isMain", "main".equals(menu.getId()));
        req.setAttribute("systemDate", EraDate.today());
        req.setAttribute("errorMessage", errorMessage);
        req.setAttribute("passwordMaxLength", PasswordPolicy.MAX_LENGTH);
        req.getRequestDispatcher("/WEB-INF/jsp/menu.jsp").forward(req, resp);
    }

    /** 未実装画面(遷移先がまだ無い項目)を表示する。 */
    static void renderNotImplemented(HttpServletRequest req, HttpServletResponse resp, Menu menu, MenuItem item) throws ServletException, IOException 
    {
        req.setAttribute("menu", menu);
        req.setAttribute("item", item);
        req.setAttribute("systemDate", EraDate.today());
        req.getRequestDispatcher("/WEB-INF/jsp/notimpl.jsp").forward(req, resp);
    }

    /** 選択番号を解釈する。桁数超過・非数字・空の場合は -1。 */
    static int parseNumber(String raw, int maxDigits) 
    {
        if (raw == null) {
            return -1;
        }
        String s = raw.trim();
        if (s.isEmpty() || s.length() > maxDigits) {
            return -1;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return -1;
            }
        }
        return Integer.parseInt(s);
    }

    /**
     * 再認証(ファイル更新処理など、操作者のパスワード入力が必要な画面)。
     * ログイン中の操作者本人のパスワードか確認する。問題があればエラーメッセージ、なければ null。
     * (機能・帳票要件 6.1.1「戸籍データベース更新は、操作者のパスワード入力を行うなど、処理資格者であることを確認すること」)
     */
    static String checkPassword(HttpServletRequest req, String password) 
    {
        if (password == null || password.isEmpty()) 
        {
            return "パスワードを入力してください";
        }
        if (!PasswordPolicy.isValidFormat(password)) {
            return "パスワードは半角英数字" + PasswordPolicy.MAX_LENGTH + "桁以内で入力してください";
        }
        HttpSession session = req.getSession(false);
        Object operator = session == null ? null : session.getAttribute(AuthFilter.SESSION_OPERATOR);
        LoginService service = (LoginService) req.getServletContext().getAttribute(AppInitializer.LOGIN_SERVICE);
        if (!(operator instanceof Operator) || service == null) {
            return "パスワードが正しくありません";
        }
        // ログインと同じ経路で照合するため、失敗回数・ロック・認証ログにも反映される
        LoginResult result = service.authenticate(((Operator) operator).getId(), password, req.getRemoteAddr());
        switch (result.getStatus()) 
        {
            case SUCCESS:
                return null;
            case LOCKED:
                return "アカウントがロックされています。管理者に連絡してください";
            default:
                return "パスワードが正しくありません";
        }
    }
}
