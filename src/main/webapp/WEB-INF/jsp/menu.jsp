<%-- 
    Document   : menu
    Created on : 2026/12/12, 3:34:14
    Author     : okjun
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ja">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title><c:out value="${menu.title}" /></title>
        <link rel="stylesheet" href="${ctx}/css/menu.css">
    </head>
    <body> 
        <main class="screen">
            <%-- 1行目: 画面ID / 画面名称 / システム日付 --%>
            <header class="screen-header">
                <span class="screen-id"><c:out value="${menu.screenId}" /></span>
                <h1><c:out value="${menu.title}" /></h1>
                <span class="system-date"><c:out value="${systemDate}" /></span>
            </header>

            <%-- ログイン中の操作者 --%>
            <div class="operator-line">
                操作者: <c:out value="${sessionScope.operator.name}" />
                (<c:out value="${sessionScope.operator.id}" /> / <c:out value="${sessionScope.operator.qualificationLabel}" />)
            </div>

            <form method="post" action="${ctx}/${isMain ? 'menu' : 'submenu'}" autocomplete="off">
                <c:if test="${!isMain}">
                    <input type="hidden" name="id" value="<c:out value='${menu.id}' />">
                </c:if>

                <%-- メニュー項目(番号。名称) --%>
                <ol class="menu-list ${isMain ? 'two-col' : 'multi-col'}">
                    <c:forEach var="it" items="${menu.items}">
                        <li>
                            <span class="no"><c:out value="${it.number}" />.</span>
                            <c:choose>
                                <%-- 戸籍業務メニュー：サブメニューへのリンク --%>
                                <c:when test="${isMain && it.subMenu}">
                                    <a href="${ctx}/submenu?id=${it.targetMenuId}"
                                       class="menu-link">
                                        <c:out value="${it.label}" />
                                    </a>
                                </c:when>

                                <%-- 戸籍業務メニュー：未実装業務へのリンク --%>
                                <c:when test="${isMain}">
                                    <a href="${ctx}/menu?selectNo=${it.number}"
                                       class="menu-link">
                                        <c:out value="${it.label}" />
                                    </a>
                                </c:when>

                                <%-- サブメニューの業務項目 --%>
                                <c:otherwise>
                                    <a href="${ctx}/submenu?id=${menu.id}&amp;selectNo=${it.number}"
                                       class="menu-link">
                                        <c:out value="${it.label}" />
                                    </a>
                                </c:otherwise>
                            </c:choose>
                        </li>
                    </c:forEach>
                </ol>

                <%-- 入力欄(業務選択番号 or 選択番号 / パスワード) --%>
                <div class="inputs">
                    <label>
                        <c:out value="${isMain ? '業務選択番号' : '選択番号'}" />
                        <input type="text" name="selectNo" inputmode="numeric" pattern="[0-9]*"
                               maxlength="${menu.selectDigits}" size="${menu.selectDigits + 1}"
                               class="num" autofocus required>
                    </label>
                    <c:if test="${menu.passwordRequired && !isMain}">
                        <label>
                            パスワード
                            <input type="password" name="password" maxlength="${passwordMaxLength}"
                                   size="${passwordMaxLength}" autocomplete="off" required>
                        </label>
                    </c:if>
                    <button type="submit">実行</button>
                </div>
            </form>

            <%-- 22〜23行目: PFガイダンス --%>
            <nav class="pf-guide" aria-label="操作ガイダンス">
                <c:if test="${!isMain}">
                    <a class="btn" href="${ctx}/menu">戻る(業務選択へ)</a>
                </c:if>
                <form method="post" action="${ctx}/logout" class="inline">
                    <button type="submit" class="btn">ログアウト</button>
                </form>
            </nav>

            <%-- 24行目: エラーメッセージ行 --%>
            <div class="message-line" role="alert">
                <c:if test="${not empty errorMessage}">
                    <span class="error"><c:out value="${errorMessage}" /></span>
                </c:if>
            </div>
        </main>
    </body>
</html>

