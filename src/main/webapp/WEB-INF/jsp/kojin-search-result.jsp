<%-- 
    Document   : kojin-search-result
    Created on : 2026/12/22, 16:02:55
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
        <title>個人検索結果</title>
        <link rel="stylesheet" href="${ctx}/css/menu.css">

        <style>
            .result-area {
                margin: 24px 0;
            }

            .result-table {
                width: 100%;
                table-layout: fixed;
                border-collapse: collapse;
            }

            .result-table th,
            .result-table td {
                padding: 8px;
                border: 1px solid var(--border);
                text-align: left;
                overflow-wrap: anywhere;
            }

            .result-table th {
                background: var(--bg);
                text-align: center;
            }
            
            .result-table .name-cell {
                white-space: nowrap;
            }

            .result-table tbody tr:hover {
                background: #eef4fa;
            }

            .operator-actions {
                display: grid;
                grid-template-columns: 1fr auto;
                align-items: center;
                width: 100%;
                margin: 6px 0;
            }

            .operator-line {
                text-align: left;
            }

            .navigation {
                display: flex;
                justify-content: flex-end;
                gap: 16px;
                margin: 0;
            }

            .message {
                margin: 20px 0;
                color: #c00;
            }
            
            .screen {
                max-width: 1400px;
            }
            
            .result-table .name-cell {
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
            }
        </style>
    </head>

    <body>
        <main class="screen">

            <header class="screen-header">
                <span class="screen-id">KOJIN-SEARCH-RESULT</span>
                <h1>個人検索結果</h1>
                <span class="system-date">
                    <c:out value="${systemDate}" />
                </span>
            </header>

           <div class="operator-actions">
                <div class="operator-line">
                    操作者:
                    <c:out value="${sessionScope.operator.name}" />
                    (<c:out value="${sessionScope.operator.id}" />)
                </div>
                <nav class="navigation">
                    <a class="btn" href="${ctx}/kojin-search">戻る（個人検索へ）</a>
                    <a class="btn" href="${ctx}/menu">業務選択へ</a>
                </nav>
            </div>

            <c:choose>
                <c:when test="${not empty searchResults}">
                    <h2>検索結果一覧</h2>
                    <div class="result-area">
                        <table class="result-table">
                            <thead>
                                <tr>
                                    <th>個人番号</th>
                                    <th>戸籍番号</th>
                                    <th>振り仮名</th>
                                    <th>漢字氏名</th>
                                    <th>生年月日</th>
                                    <th>性別区分</th>
                                    <th>本籍地</th>
                                    <th>筆頭者</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:forEach var="result" items="${searchResults}">
                                    <tr>
                                        <td><c:out value="${result.kojinNo}" /></td>
                                        <td>
                                            <a href="${ctx}/koseki-member-list?kosekiNo=${result.kosekiNo}">
                                                <c:out value="${result.kosekiNo}" />
                                            </a>
                                        </td>
                                        <td><c:out value="${result.furigana}" /></td>
                                        <td class="name-cell"><c:out value="${result.kanjiNameDisplay}" /></td>
                                        <td><c:out value="${result.birthDate}" /></td>
                                        <td><c:out value="${result.sexKbn}" /></td>
                                        <td><c:out value="${result.honseki}" /></td>
                                        <td><c:out value="${result.hittoshaName}" /></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                </c:when>

                <c:otherwise>
                    <div class="message">
                        <c:out value="${errorMessage}" />
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </body>
</html>
