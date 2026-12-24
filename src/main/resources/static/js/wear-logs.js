var rows = document.getElementById("rows");
var empty = document.getElementById("empty");
var summary = document.getElementById("summary");
var importResult = document.getElementById("import-result");
var importFile = document.getElementById("import-file");
var pager = {
    box: document.getElementById("pager"),
    prev: document.getElementById("prev-page"),
    next: document.getElementById("next-page"),
    label: document.getElementById("page-label"),
    summary: summary
};
var page = 1;

function renderLogs(result) {
    var view = applyPager(pager, result, "条");
    page = view.page;
    var logs = view.records;
    if (logs.length === 0) {
        rows.innerHTML = "";
        empty.hidden = false;
        empty.textContent = result && Number(result.total) > 0 ? "这一页没有数据" : "还没有穿衣记录";
        return;
    }
    empty.hidden = true;
    var html = "";
    for (var i = 0; i < logs.length; i++) {
        var log = logs[i];
        html += "<tr>"
            + "<td>" + ((view.page - 1) * view.pageSize + i + 1) + "</td>"
            + "<td>" + escapeHtml(log.itemName) + "</td>"
            + "<td>" + escapeHtml(log.itemCode) + "</td>"
            + "<td>" + escapeHtml(formatDate(log.wornAt)) + "</td>"
            + "</tr>";
    }
    rows.innerHTML = html;
}

function loadLogs() {
    summary.textContent = "正在加载…";
    return requestJson("/api/wear-log/list?page=" + page).then(renderLogs).catch(function (error) {
        rows.innerHTML = "";
        empty.hidden = false;
        empty.textContent = error.message;
        summary.textContent = "";
        pager.box.hidden = true;
    });
}

pager.prev.addEventListener("click", function () {
    if (page > 1) {
        page -= 1;
        loadLogs();
    }
});

pager.next.addEventListener("click", function () {
    page += 1;
    loadLogs();
});

importFile.addEventListener("change", function () {
    var file = importFile.files[0];
    importFile.value = "";
    if (!file) {
        return;
    }
    importExcel("/api/wear-log/import", file).then(function (result) {
        var errors = result && result.errors ? result.errors : [];
        if (errors.length > 0) {
            showResult(importResult, "没有导入数据", errors);
            return;
        }
        showResult(importResult, "成功导入 " + (result ? result.successCount : 0) + " 条");
        page = 1;
        return loadLogs();
    }).catch(function (error) {
        showResult(importResult, error.message, null, true);
    });
});

loadLogs();
