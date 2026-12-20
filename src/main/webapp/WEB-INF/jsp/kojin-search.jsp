<%-- 
    Document   : kojin-search
    Created on : 2026/12/19, 13:39:06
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
        <title>個人検索</title>
        <link rel="stylesheet" href="${ctx}/css/menu.css">

        <style>
            .search-area {
                margin: 24px 0;
            }

            .search-table {
                width: 100%;
                border-collapse: collapse;
            }

            .search-table th,
            .search-table td {
                padding: 10px;
                border: 1px solid var(--border);
                text-align: left;
            }

            .search-table th {
                width: 180px;
                background: var(--bg);
            }

            .search-table input {
                max-width: 100%;
            }

            .name-input {
                width: 180px;
            }

            .address-input {
                width: 90%;
            }

            .search-buttons {
                display: flex;
                justify-content: center;
                gap: 16px;
                margin: 24px 0;
            }

            @media (max-width: 600px) {
                .search-table th {
                    width: 110px;
                }

                .search-table td {
                    min-width: 0;
                }
            }
        </style>
    </head>

    <body>
    <main class="screen">
        <header class="screen-header">
            <span class="screen-id">KOJIN-SEARCH</span>
            <h1>個人検索</h1>
            <span class="system-date">
                <c:out value="${systemDate}" />
            </span>
        </header>

        <div class="operator-line">
            操作者:
            <c:out value="${sessionScope.operator.name}" />
            (<c:out value="${sessionScope.operator.id}" />)
        </div>

        <form method="post" action="${ctx}/kojin-search" autocomplete="off">
            <div class="search-area">
                <table class="search-table">
                    <tbody>
                        <tr>
                            <th>振り仮名</th>
                            <td>
                                姓<input type="text" name="furiganaLast" class="name-input" maxlength="100">
                                名<input type="text" name="furiganaFirst" class="name-input" maxlength="100">
                            </td>
                        </tr>

                        <tr>
                            <th>漢字氏名</th>
                            <td>
                                姓<input type="text" name="kanjiLast" class="name-input" maxlength="100">
                                名<input type="text" name="kanjiFirst" class="name-input" maxlength="100">
                            </td>
                        </tr>

                        <tr>
                            <th>本籍地</th>
                            <td>
                                <input type="text" name="honseki"
                                       class="address-input" maxlength="100">
                            </td>
                        </tr>

                        <tr>
                            <th>生年月日</th>
                            <td>
                                <input type="date" name="birthDate">
                            </td>
                        </tr>

                        <tr>
                            <th>筆頭者氏名</th>
                            <td>
                                姓<input type="text" name="hittoshaLast" class="name-input" maxlength="100">
                                名<input type="text" name="hittoshaFirst" class="name-input" maxlength="100">
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div class="search-buttons">
                <button type="submit">検索</button>
                <button type="reset">クリア</button>
            </div>

        </form>
        
        <c:if test="${not empty searchResults}">
            <h2>検索結果</h2>
            <table class="search-table">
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
                            <td><c:out value="${result.kanjiName}" /></td>
                            <td><c:out value="${result.birthDate}" /></td>
                            <td><c:out value="${result.sexKbn}" /></td>
                            <td><c:out value="${result.honseki}" /></td>
                            <td><c:out value="${result.hittoshaName}" /></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:if>
        
        <nav class="pf-guide">
            <a class="btn" href="${ctx}/menu">戻る（業務選択へ）</a>
        </nav>

        <div class="message-line" role="alert">
            <c:if test="${not empty errorMessage}">
                <span class="error">
                    <c:out value="${errorMessage}" />
                </span>
            </c:if>
        </div>

    </main>
    </body>
</html>
