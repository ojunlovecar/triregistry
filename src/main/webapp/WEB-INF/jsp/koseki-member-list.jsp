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
        <style>
            * {
                box-sizing: border-box;
            }

            body {
                margin: 0;
                padding: 30px;
                font-family: "Yu Gothic UI", "Meiryo", sans-serif;
                background-color: #f3f6fa;
                color: #333;
            }

            .container {
                max-width: 1100px;
                margin: 0 auto;
            }

            h1 {
                margin: 0;
                padding-bottom: 0;
                border-bottom: none;
                color: #234568;
                font-size: 28px;
            }

            h2 {
                margin-top: 30px;
                margin-bottom: 15px;
                padding-left: 12px;
                border-left: 5px solid #315b85;
                color: #315b85;
                font-size: 20px;
            }

            .koseki-number {
                margin-bottom: 25px;
                color: #555;
                font-size: 15px;
            }

            .card {
                margin-bottom: 25px;
                padding: 22px;
                border: 1px solid #e0e6ed;
                border-radius: 8px;
                background-color: #fff;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
            }

            table {
                width: 100%;
                border-collapse: collapse;
                background-color: #fff;
            }

            .info-table th,
            .info-table td {
                padding: 12px 16px;
                border: 1px solid #dce3eb;
                text-align: left;
            }

            .info-table th {
                width: 160px;
                background-color: #edf2f7;
                color: #34495e;
                font-weight: 600;
            }

            .info-table td {
                background-color: #fff;
            }

            .member-table th,
            .member-table td {
                padding: 13px 15px;
                border: 1px solid #dce3eb;
                text-align: center;
            }

            .member-table thead th {
                background-color: #315b85;
                color: #fff;
                font-weight: 600;
            }

            .member-table tbody tr:nth-child(even) {
                background-color: #f5f8fb;
            }

            .member-table tbody tr:hover {
                background-color: #eaf2fa;
            }

            .member-table td:nth-child(2) {
                text-align: left;
            }

            .empty-message {
                padding: 20px;
                border: 1px solid #e0e6ed;
                border-radius: 6px;
                background-color: #fff;
                color: #777;
                text-align: center;
            }

            @media (max-width: 600px) {
                body {
                    padding: 15px;
                }

                h1 {
                    font-size: 23px;
                }

                .card {
                    padding: 12px;
                }

                .info-table,
                .member-table {
                    width: 100%;
                    table-layout: fixed;
                }

                .info-table th,
                .info-table td,
                .member-table th,
                .member-table td {
                    padding: 6px;
                    overflow-wrap: anywhere;
                    font-size: 12px;
                }
            }
            
            .name-cell {
                white-space: nowrap;
            }
            
            .member-table .name-cell {
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
            }
            
            .page-header {
                display: flex;
                justify-content: space-between;
                align-items: center;
                gap: 16px;
                margin-bottom: 10px;
                padding-bottom: 15px;
                border-bottom: 3px solid #315b85;
            }

            .page-header h1 {
                margin: 0;
            }

            .top-actions {
                display: flex;
                justify-content: flex-end;
                gap: 10px;
                flex-shrink: 0;
            }

            .top-actions a {
                display: inline-block;
                padding: 9px 18px;
                border-radius: 5px;
                background-color: #315b85;
                color: #fff;
                text-decoration: none;
                font-size: 14px;
            }

            .top-actions a:hover {
                background-color: #234568;
            }
        </style>
    </head>
    <body>
        <div class="page-header">
            <h1>戸籍構成員一覧</h1>
            <div class="top-actions">
                <a href="${pageContext.request.contextPath}/kojin-search?view=result">戻る</a>
                <a href="${pageContext.request.contextPath}/menu">業務メニューへ</a>
            </div>
        </div>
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
                    <th>父母との続柄</th>
                    <th>養父母との続柄</th>
                    <th>筆頭者</th>
                    <th>配偶者</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="member" items="${members}" varStatus="status">
                    <tr>
                        <td align="center"><c:out value="${status.count}" /></td>
                        <td class="name-cell"><c:out value="${member.kanjiNameDisplay}" /></td>
                        <td><c:out value="${member.birthDateDisplay}" /></td>
                        <td><c:out value="${member.josekiDateDisplay}" /></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty member.fuboZokugaraDisplay}">
                                    <c:out value="${member.fuboZokugaraDisplay}" />
                                </c:when>
                                <c:otherwise>
                                    —
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${member.yoFuboZokugaraCode}" /></td>
                        <td align="center"><c:if test="${member.hittoshaKbn eq '1'}">○</c:if> </td>
                        <td align="center"><c:if test="${member.haigushaKbn eq '1'}">○</c:if></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <c:if test="${empty members}">
            <p>戸籍構成員が存在しません。</p>
        </c:if>
    </body>
</html>
