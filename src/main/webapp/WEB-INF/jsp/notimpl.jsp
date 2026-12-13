<%-- 
    Document   : notimpl
    Created on : 2026/12/12, 14:59:12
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
        <title>未実装</title>
        <link rel="stylesheet" href="${ctx}/css/menu.css">
    </head>
    <body>
        <main class="screen">
            <header class="screen-header">
                <span class="screen-id">NOTIMPL0</span>
                <h1>未実装の画面</h1>
                <span class="system-date"><c:out value="${systemDate}" /></span>
            </header>

            <p class="notice">
                「<c:out value="${item.number}" />. <c:out value="${item.label}" />」の画面はまだ作成されていません。
            </p>

            <nav class="pf-guide">
            <c:choose>
                <c:when test="${menu.id == 'main'}">
                    <a class="btn" href="${ctx}/menu">戻る(業務選択へ)</a>
                </c:when>
                <c:otherwise>
                    <a class="btn" href="${ctx}/submenu?id=${menu.id}">戻る(<c:out value="${menu.title}" />)</a>
                </c:otherwise>
            </c:choose>
            </nav>
            <div class="message-line"></div>
        </main>
    </body>
</html>
