var filters = document.getElementById("filters");
var daysBox = document.getElementById("days");
var empty = document.getElementById("empty");
var summary = document.getElementById("summary");
var pager = {
    box: document.getElementById("pager"),
    prev: document.getElementById("prev-page"),
    next: document.getElementById("next-page"),
    label: document.getElementById("page-label"),
    summary: summary
};
var page = 1;

function selectedDate() {
    var input = filters.elements.namedItem("wornDate");
    return input && input.value ? String(input.value).trim() : "";
}

enhanceDateField(filters.elements.namedItem("wornDate"), {
    allowClear: true,
    placeholder: "选择穿着日期"
});

function filterQuery() {
    var params = new URLSearchParams();
    var wornDate = selectedDate();
    if (wornDate) {
        params.append("wornDate", wornDate);
    }
    var text = params.toString();
    return text ? "?" + text : "";
}

function dayTotalValue(items) {
    var cents = 0;
    var hasPrice = false;
    for (var i = 0; i < items.length; i++) {
        var price = items[i].price;
        if (price == null || price === "") {
            continue;
        }
        hasPrice = true;
        cents += Math.round(Number(price) * 100);
    }
    if (!hasPrice) {
        return null;
    }
    return cents / 100;
}

function dayHeadMeta(items) {
    var text = items.length + " 件";
    var total = dayTotalValue(items);
    if (total != null) {
        text += " · 总价值 " + formatPrice(total);
    }
    return text;
}

function renderLogs(result) {
    var view = applyPager(pager, result, "天");
    page = view.page;
    var days = view.records;
    if (days.length === 0) {
        daysBox.innerHTML = "";
        empty.hidden = false;
        if (result && Number(result.total) > 0) {
            empty.textContent = "这一页没有数据";
        } else if (selectedDate()) {
            empty.textContent = "这一天没有穿衣记录";
        } else {
            empty.textContent = "还没有穿衣记录";
        }
        return;
    }
    empty.hidden = true;
    var html = "";
    for (var i = 0; i < days.length; i++) {
        var day = days[i];
        var items = day.items || [];
        html += "<section class=\"panel wear-day\">"
            + "<div class=\"wear-day-head\"><strong>" + escapeHtml(day.wornDate) + "</strong><span>"
            + escapeHtml(dayHeadMeta(items)) + "</span></div>"
            + "<div class=\"wear-cards\">";
        for (var j = 0; j < items.length; j++) {
            var item = items[j];
            html += "<article class=\"wear-card\"><strong>" + escapeHtml(item.itemName) + "</strong>"
                + "<div class=\"wear-card-meta\">"
                + "<span class=\"wear-card-type\"><em>类型</em>" + escapeHtml(categoryLabel(item.category)) + "</span>"
                + "<span class=\"wear-card-price\"><em>价格</em>" + escapeHtml(formatPrice(item.price)) + "</span>"
                + "</div></article>";
        }
        html += "</div></section>";
    }
    daysBox.innerHTML = html;
}

function loadLogs() {
    summary.textContent = "正在加载…";
    var filtersQs = filterQuery();
    var listQs = filtersQs ? filtersQs + "&page=" + page : "?page=" + page;
    return requestJson("/api/wear-log/list" + listQs).then(renderLogs).catch(function (error) {
        daysBox.innerHTML = "";
        empty.hidden = false;
        empty.textContent = error.message;
        summary.textContent = "";
        pager.box.hidden = true;
    });
}

filters.addEventListener("submit", function (event) {
    event.preventDefault();
    page = 1;
    loadLogs();
});

document.getElementById("clear-filters").addEventListener("click", function () {
    var wornDate = filters.elements.namedItem("wornDate");
    filters.reset();
    wornDate.value = "";
    refreshDateField(wornDate);
    page = 1;
    loadLogs();
});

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

requireLogin().then(loadLogs);
