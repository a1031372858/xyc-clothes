var filters = document.getElementById("filters");
var rows = document.getElementById("rows");
var empty = document.getElementById("empty");
var summary = document.getElementById("summary");
var exportLink = document.getElementById("export-link");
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
var sortField = "";
var sortOrder = "";

function filterQuery() {
    var data = new FormData(filters);
    var params = new URLSearchParams();
    data.forEach(function (value, key) {
        var text = String(value).trim();
        if (text) {
            params.append(key, text);
        }
    });
    if (sortField) {
        params.append("sort", sortField);
        params.append("order", sortOrder);
    }
    var text = params.toString();
    return text ? "?" + text : "";
}

function refreshSortHeaders() {
    var buttons = document.querySelectorAll(".sort-button");
    for (var i = 0; i < buttons.length; i++) {
        var button = buttons[i];
        var active = button.getAttribute("data-sort") === sortField;
        button.className = active ? "sort-button is-active" : "sort-button";
        button.querySelector(".sort-mark").textContent = active ? (sortOrder === "desc" ? "▼" : "▲") : "";
        button.parentNode.setAttribute("aria-sort", active ? (sortOrder === "desc" ? "descending" : "ascending") : "none");
    }
}

function formatCostPerWear(price, wearCount) {
    if (price == null || price === "" || !wearCount) {
        return "";
    }
    var count = Number(wearCount);
    if (!count) {
        return "";
    }
    var cents = Math.round(Number(price) * 100);
    var tenths = Math.round(cents / (10 * count));
    return (tenths / 10).toFixed(1);
}

function renderItems(result) {
    var view = applyPager(pager, result, "件");
    page = view.page;
    var items = view.records;
    if (items.length === 0) {
        rows.innerHTML = "";
        empty.hidden = false;
        empty.textContent = result && Number(result.total) > 0 ? "这一页没有数据" : "没有符合条件的衣服";
        return;
    }
    empty.hidden = true;
    var html = "";
    for (var i = 0; i < items.length; i++) {
        var item = items[i];
        html += "<tr>"
            + "<td>" + ((view.page - 1) * view.pageSize + i + 1) + "</td>"
            + "<td>" + escapeHtml(categoryLabel(item.category)) + "</td>"
            + "<td>" + escapeHtml(item.name) + "</td>"
            + "<td>" + escapeHtml(item.itemCode) + "</td>"
            + "<td>" + escapeHtml(formatPrice(item.price)) + "</td>"
            + "<td>" + escapeHtml(formatDateTime(item.purchasedAt)) + "</td>"
            + "<td class=\"note\">" + escapeHtml(item.note) + "</td>"
            + "<td>" + escapeHtml(item.wearCount) + "</td>"
            + "<td>" + escapeHtml(formatCostPerWear(item.price, item.wearCount)) + "</td>"
            + "</tr>";
    }
    rows.innerHTML = html;
}

function loadItems() {
    refreshSortHeaders();
    var filtersQs = filterQuery();
    exportLink.href = "/api/item/export" + filtersQs;
    var listQs = filtersQs ? filtersQs + "&page=" + page : "?page=" + page;
    summary.textContent = "正在加载…";
    return requestJson("/api/item/list" + listQs).then(renderItems).catch(function (error) {
        rows.innerHTML = "";
        empty.hidden = false;
        empty.textContent = error.message;
        summary.textContent = "";
        pager.box.hidden = true;
    });
}

filters.addEventListener("submit", function (event) {
    event.preventDefault();
    page = 1;
    loadItems();
});

document.getElementById("clear-filters").addEventListener("click", function () {
    filters.reset();
    sortField = "";
    sortOrder = "";
    page = 1;
    loadItems();
});

var sortButtons = document.querySelectorAll(".sort-button");
for (var s = 0; s < sortButtons.length; s++) {
    sortButtons[s].addEventListener("click", function () {
        var field = this.getAttribute("data-sort");
        if (sortField === field) {
            sortOrder = sortOrder === "asc" ? "desc" : "asc";
        } else {
            sortField = field;
            sortOrder = "asc";
        }
        page = 1;
        loadItems();
    });
}

pager.prev.addEventListener("click", function () {
    if (page > 1) {
        page -= 1;
        loadItems();
    }
});

pager.next.addEventListener("click", function () {
    page += 1;
    loadItems();
});

importFile.addEventListener("change", function () {
    var file = importFile.files[0];
    importFile.value = "";
    if (!file) {
        return;
    }
    importExcel("/api/item/import", file).then(function (result) {
        var errors = result && result.errors ? result.errors : [];
        if (errors.length > 0) {
            showResult(importResult, "没有导入数据", errors);
            return;
        }
        showResult(importResult, "成功导入 " + (result ? result.successCount : 0) + " 条");
        page = 1;
        return loadItems();
    }).catch(function (error) {
        showResult(importResult, error.message, null, true);
    });
});

loadItems();
