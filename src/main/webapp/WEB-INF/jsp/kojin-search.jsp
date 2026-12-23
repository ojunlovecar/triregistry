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
    
    <script>
    document.addEventListener("DOMContentLoaded", function () {

        // 前回選択した本籍地コード
        const lastTodofukenCode = document.body.dataset.todofukenCode;
        const lastShichosonCode = document.body.dataset.shichosonCode;
        const lastKuCode = document.body.dataset.kuCode;
        
        const todofukenSelect = document.getElementById("todofukenCode");
        const shichosonSelect = document.getElementById("shichosonCode");
        const kuSelect = document.getElementById("kuCode");

        // 都道府県変更
        todofukenSelect.addEventListener("change", async function () {

            shichosonSelect.innerHTML =
                '<option value="">市区町村を選択</option>';
            shichosonSelect.disabled = true;

            resetKu();

            if (!this.value) {
                return;
            }

            try {
                const response = await fetch(
                    '${pageContext.request.contextPath}/honseki-shichoson'
                    + '?todofukenCode='
                    + encodeURIComponent(this.value)
                );

                if (!response.ok) {
                    throw new Error("市区町村の取得に失敗しました。");
                }

                const list = await response.json();

                list.forEach(function (item) {
                    const option = document.createElement("option");
                    option.value = item.shichosonCode;
                    option.textContent =
                        (item.gunName ? item.gunName : "")
                        + item.shichosonName;

                    shichosonSelect.appendChild(option);
                });

                shichosonSelect.disabled = false;

            } catch (error) {
                console.error(error);
                alert("市区町村の取得に失敗しました。");
            }
        });

        // 市区町村変更
        shichosonSelect.addEventListener("change", async function () {

            resetKu();

            if (!this.value) {
                return;
            }

            try {
                const response = await fetch(
                    '${pageContext.request.contextPath}/honseki-ku'
                    + '?shichosonCode='
                    + encodeURIComponent(this.value)
                );

                if (!response.ok) {
                    throw new Error("行政区の取得に失敗しました。");
                }

                const list = await response.json();

                // 行政区が存在する場合だけ選択欄を表示
                if (list.length === 0) {
                    return;
                }

                list.forEach(function (item) {
                    const option = document.createElement("option");
                    option.value = item.kuCode;
                    option.textContent = item.kuName;

                    kuSelect.appendChild(option);
                });

                kuSelect.disabled = false;
                kuSelect.style.display = "";

            } catch (error) {
                console.error(error);
                alert("行政区の取得に失敗しました。");
            }
        });

        // 行政区選択欄を初期化
        function resetKu() {
            kuSelect.innerHTML =
                '<option value="">行政区を選択</option>';
            kuSelect.disabled = true;
            kuSelect.style.display = "none";
        }
        
        // 検索送信時に本籍地文字列を組み立てる
        const searchForm = document.querySelector("form");

        searchForm.addEventListener("submit", function () {

            let honseki = "";

            // 都道府県が選択されている場合
            if (todofukenSelect.value) {

                const todofukenName =
                    todofukenSelect.options[
                        todofukenSelect.selectedIndex
                    ].text;

                honseki = todofukenName;

                // 市町村が選択されている場合
                if (shichosonSelect.value) {

                    const shichosonName =
                        shichosonSelect.options[
                            shichosonSelect.selectedIndex
                        ].text;

                    honseki += shichosonName;

                    // 行政区が選択されている場合
                    if (kuSelect.value) {

                        const kuName =
                            kuSelect.options[
                                kuSelect.selectedIndex
                            ].text;

                        honseki += kuName;
                    }
                }
            }

            document.getElementById("honseki").value = honseki;

        });
    
    // 前回の本籍地選択を復元
    async function restoreHonseki() 
    {
            if (!lastTodofukenCode) {
                return;
            }

            // 都道府県を復元
            todofukenSelect.value = lastTodofukenCode;

            // 市区町村一覧を取得
            const shichosonResponse = await fetch(
                '${pageContext.request.contextPath}/honseki-shichoson'
                + '?todofukenCode='
                + encodeURIComponent(lastTodofukenCode)
            );

            if (!shichosonResponse.ok) {
                throw new Error("市区町村の取得に失敗しました。");
            }

            const shichosonList = await shichosonResponse.json();

            shichosonList.forEach(function (item) {
                const option = document.createElement("option");
                option.value = item.shichosonCode;
                option.textContent =
                    (item.gunName ? item.gunName : "")
                    + item.shichosonName;

                shichosonSelect.appendChild(option);
            });

            shichosonSelect.disabled = false;

            // 市区町村を復元
            shichosonSelect.value = lastShichosonCode;

            if (!lastShichosonCode) {
                return;
            }

            // 行政区一覧を取得
            const kuResponse = await fetch(
                '${pageContext.request.contextPath}/honseki-ku'
                + '?shichosonCode='
                + encodeURIComponent(lastShichosonCode)
            );

            if (!kuResponse.ok) {
                throw new Error("行政区の取得に失敗しました。");
            }

            const kuList = await kuResponse.json();

            if (kuList.length > 0) {

                kuList.forEach(function (item) {
                    const option = document.createElement("option");
                    option.value = item.kuCode;
                    option.textContent = item.kuName;

                    kuSelect.appendChild(option);
                });

                kuSelect.disabled = false;
                kuSelect.style.display = "";

                // 行政区を復元
                kuSelect.value = lastKuCode;
            }
        }

        // 復元処理を実行
        restoreHonseki().catch(function (error) 
        {
            console.error(error);
        });
    });
    </script>

    <body
        data-todofuken-code="<c:out value='${lastTodofukenCode}'/>"
        data-shichoson-code="<c:out value='${lastShichosonCode}'/>"
        data-ku-code="<c:out value='${lastKuCode}'/>">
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
                                姓<input type="text"
                                         name="furiganaLast"
                                         class="name-input"
                                         maxlength="100"
                                         value="<c:out value='${searchCondition.furiganaLast}'/>">

                                名<input type="text"
                                         name="furiganaFirst"
                                         class="name-input"
                                         maxlength="100"
                                         value="<c:out value='${searchCondition.furiganaFirst}'/>">
                            </td>
                        </tr>

                        <tr>
                            <th>漢字氏名</th>
                            <td>
                                姓<input type="text"
                                    name="kanjiLast"
                                    class="name-input"
                                    maxlength="100"
                                    value="<c:out value='${searchCondition.kanjiLast}'/>">
                                名<input type="text"
                                         name="kanjiFirst"
                                         class="name-input"
                                         maxlength="100"
                                         value="<c:out value='${searchCondition.kanjiFirst}'/>">
                            </td>
                        </tr>

                        <tr>
                            <th>本籍地</th>
                                <td>
                                    <select name="todofukenCode" id="todofukenCode">
                                        <option value="">都道府県を選択</option>
                                        <c:forEach var="todofuken" items="${todofukenList}">
                                            <option value="${todofuken.todofukenCode}">
                                                <c:out value="${todofuken.todofukenName}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                    
                                    <select name="shichosonCode" id="shichosonCode" disabled>
                                        <option value="">市区町村を選択</option>
                                    </select>
                                    
                                    <select name="kuCode" id="kuCode" disabled style="display:none;">
                                        <option value="">行政区を選択</option>
                                    </select>
                                    <input type="hidden" name="honseki" id="honseki">
                                </td>
                        </tr>

                        <tr>
                            <th>生年月日</th>
                            <td>
                                <input type="date" name="birthDate" value="<c:out value='${searchCondition.birthDate}'/>">
                            </td>
                        </tr>

                        <tr>
                            <th>筆頭者氏名</th>
                            <td>
                                姓<input type="text"
                                        name="hittoshaLast"
                                        class="name-input"
                                        maxlength="100"
                                        value="<c:out value='${searchCondition.hittoshaLast}'/>">
                                名<input type="text"
                                        name="hittoshaFirst"
                                        class="name-input"
                                        maxlength="100"
                                        value="<c:out value='${searchCondition.hittoshaFirst}'/>">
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
