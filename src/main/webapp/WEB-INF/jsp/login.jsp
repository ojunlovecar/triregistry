<%-- 
    Document   : login
    Created on : 2026/12/13, 17:02:38
    Author     : okjun
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<%-- テスト用アカウントの案内は、web.xml の koseki.login.showTestAccounts が true のときだけ表示する(既定は非表示) --%>
<c:set var="showTestAccounts" value="${initParam['koseki.login.showTestAccounts'] eq 'true'}" />
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ログイン</title>
    <link rel="stylesheet" href="${ctx}/css/menu.css">
    <c:if test="${showTestAccounts}">
    <style>
        .test-accounts { margin: 24px 0 8px; padding: 12px 16px; border: 1px dashed var(--border); border-radius: 6px; }
        .test-accounts h2 { margin: 0 0 4px; font-size: 1rem; color: var(--accent); }
        .test-accounts .warn { margin: 0 0 10px; color: var(--error); font-size: .85rem; }
        .test-accounts .scroll { overflow-x: auto; }
        .test-accounts table { width: 100%; border-collapse: collapse; font-size: .9rem; }
        .test-accounts th, .test-accounts td { padding: 6px 8px; border-bottom: 1px solid var(--border); text-align: left; white-space: nowrap; }
        .test-accounts th { color: var(--muted); font-weight: 600; }
        .test-accounts td.mono { font-family: Consolas, "Courier New", monospace; }
        .test-accounts td.note { white-space: normal; min-width: 14em; }
        .test-accounts button.fill { padding: 2px 12px; font-size: .85rem; }
    </style>
    </c:if>
</head>
<body>
    <main class="screen">

        <header class="screen-header">
            <span class="screen-id">LOGIN000</span>
            <h1>ログイン</h1>
            <span class="system-date"><c:out value="${systemDate}" /></span>
        </header>

        <form method="post" action="${ctx}/login" class="login-form" id="loginForm">
            <label>
                操作者ID
                <input type="text" name="operatorId" id="operatorId" value="<c:out value='${operatorId}' />"
                       maxlength="${operatorIdMaxLength}" autocomplete="username"
                       autocapitalize="off" spellcheck="false" autofocus required>
            </label>
            <label>
                パスワード
                <input type="password" name="password" id="password" maxlength="${passwordMaxLength}"
                       autocomplete="current-password" required>
            </label>
            <button type="submit">ログイン</button>
        </form>

        <div class="message-line" role="alert">
            <c:if test="${not empty errorMessage}">
                <span class="error"><c:out value="${errorMessage}" /></span>
            </c:if>
        </div>

        <c:if test="${showTestAccounts}">
            <%-- ===== 開発用: テスト用アカウント(db/koseki_login_testdata.sql と同じ内容) ===== --%>
            <section class="test-accounts" aria-label="テスト用アカウント">
                <h2>テスト用アカウント</h2>
                <p class="warn">開発用の表示です。本番では web.xml の koseki.login.showTestAccounts を false にするか、削除してください。</p>
                <div class="scroll">
                <table>
                    <thead>
                        <tr>
                            <th>職員番号</th>
                            <th>パスワード</th>
                            <th>資格</th>
                            <th>確認できること</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td class="mono">9000000001</td><td class="mono">12345678</td>
                            <td>全資格が適</td><td class="note">通常のログイン</td>
                            <td><button type="button" class="fill" data-id="9000000001" data-pw="12345678">入力</button></td>
                        </tr>
                        <tr>
                            <td class="mono">9000000002</td><td class="mono">23456789</td>
                            <td>異動・証明・決裁</td><td class="note">資格の一部が表示される</td>
                            <td><button type="button" class="fill" data-id="9000000002" data-pw="23456789">入力</button></td>
                        </tr>
                        <tr>
                            <td class="mono">9000000003</td><td class="mono">34567890</td>
                            <td>証明業務のみ</td><td class="note">ロック確認用(間違ったパスワードで5回続けて失敗させる)</td>
                            <td><button type="button" class="fill" data-id="9000000003" data-pw="34567890">入力</button></td>
                        </tr>
                        <tr>
                            <td class="mono">9000000004</td><td class="mono">45678901</td>
                            <td>資格なし</td><td class="note">ログインでき、「資格なし」と表示される</td>
                            <td><button type="button" class="fill" data-id="9000000004" data-pw="45678901">入力</button></td>
                        </tr>
                        <tr>
                            <td class="mono">9000000005</td><td class="mono">(未設定)</td>
                            <td>全資格が適</td><td class="note">パスワード未設定のためログインできない</td>
                            <td><button type="button" class="fill" data-id="9000000005" data-pw="">IDのみ</button></td>
                        </tr>
                    </tbody>
                </table>
                </div>
            </section>
            <script>
                // 「入力」ボタンで、操作者IDとパスワードの欄に値を入れる(ログインボタンは自分で押す)
                (function () {
                    var idField = document.getElementById('operatorId');
                    var pwField = document.getElementById('password');
                    var buttons = document.querySelectorAll('.test-accounts button.fill');
                    for (var i = 0; i < buttons.length; i++) {
                        buttons[i].addEventListener('click', function () {
                            idField.value = this.getAttribute('data-id');
                            pwField.value = this.getAttribute('data-pw');
                            (pwField.value === '' ? pwField : document.querySelector('.login-form button[type=submit]')).focus();
                        });
                    }
                })();
            </script>
        </c:if>
    </main>
</body>
</html>
