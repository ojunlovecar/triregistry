<%-- 
    Document   : koseki-member-list
    Created on : 2026/12/20, 1:11:15
    Author     : okjun
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ja">
    <head>
        <meta charset="UTF-8">
        <title>戸籍構成員一覧</title>
    </head>
    <body>
        <h1>戸籍構成員一覧</h1>
        <p>
            戸籍番号：<c:out value="${kosekiNo}" />
        </p>
        
        <h2>戸籍情報</h2>
        <table border="1">
            <tr>
                <th>編製日</th>
                <td><c:out value="${kosekiInfo.henseiDate}" /></td>
            </tr>
            <tr>
                <th>消除日</th>
                <td><c:out value="${kosekiInfo.shojoDate}" /></td>
            </tr>
            <tr>
                <th>記録数</th>
                <td><c:out value="${kosekiInfo.kirokuCount}" /></td>
            </tr>
            <tr>
                <th>在籍数</th>
                <td><c:out value="${kosekiInfo.zaisekiCount}" /></td>
            </tr>
            <tr>
                <th>本籍</th>
                <td><c:out value="${kosekiInfo.honseki}" /></td>
            </tr>
            <tr>
                <th>筆頭者</th>
                <td><c:out value="${kosekiInfo.hittoshaName}" /></td>
            </tr>
        </table>

        <table border="1">
            <thead>
                <tr>
                    <th>No</th>
                    <th>氏名</th>
                    <th>生年月日</th>
                    <th>除籍日</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="member" items="${members}" varStatus="status">
                    <tr>
                        <td><c:out value="${status.count}" /></td>
                        <td><c:out value="${member.kanjiName}" /></td>
                        <td><c:out value="${member.birthDate}" /></td>
                        <td><c:out value="${member.josekiDate}" /></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <c:if test="${empty members}">
            <p>戸籍構成員が存在しません。</p>
        </c:if>
    </body>
</html>
