function escapeHtml(value) {
    return String(value == null ? "" : value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

function categoryLabel(code) {
    var labels = {
        COAT: "外套",
        INNER: "内搭",
        PANTS: "裤子",
        SHOES: "鞋子"
    };
    if (!code) {
        return "";
    }
    return labels[code] || code;
}

function formatDateTime(value) {
    if (!value) {
        return "";
    }
    var text = String(value).replace("T", " ");
    var dot = text.indexOf(".");
    return dot === -1 ? text : text.slice(0, dot);
}

function formatDate(value) {
    var text = formatDateTime(value);
    return text.length >= 10 ? text.slice(0, 10) : text;
}

function formatPrice(value) {
    if (value == null || value === "") {
        return "";
    }
    return Number(value).toFixed(2);
}

function showResult(element, message, errors, isError) {
    var hasErrors = errors && errors.length > 0;
    if (!message && !hasErrors) {
        element.hidden = true;
        element.innerHTML = "";
        return;
    }
    var html = escapeHtml(message || "");
    if (hasErrors) {
        html += "<ul>";
        for (var i = 0; i < errors.length; i++) {
            html += "<li>" + escapeHtml(errors[i]) + "</li>";
        }
        html += "</ul>";
    }
    element.className = (isError || hasErrors) ? "result error" : "result ok";
    element.innerHTML = html;
    element.hidden = false;
}

function requestJson(url, options) {
    return fetch(url, options).then(function (response) {
        return response.text().then(function (text) {
            var body = null;
            if (text) {
                try {
                    body = JSON.parse(text);
                } catch (ignored) {
                    body = null;
                }
            }
            if (!response.ok) {
                var detail = body && body.message ? body.message : "请求失败（" + response.status + "）";
                throw new Error(detail);
            }
            return body;
        });
    });
}

function applyPager(pager, result, unit) {
    var total = result && result.total != null ? Number(result.total) : 0;
    var current = result && result.page ? Number(result.page) : 1;
    var pageSize = result && result.pageSize ? Number(result.pageSize) : 20;
    var pages = total === 0 ? 1 : Math.ceil(total / pageSize);
    pager.summary.textContent = "共 " + total + " " + unit;
    pager.label.textContent = "第 " + current + " / " + pages + " 页";
    pager.prev.disabled = current <= 1;
    pager.next.disabled = current >= pages;
    pager.box.hidden = total === 0;
    return {
        records: result && result.records ? result.records : [],
        page: current,
        pageSize: pageSize,
        pages: pages
    };
}

function importExcel(url, file) {
    var body = new FormData();
    body.append("file", file);
    return requestJson(url, { method: "POST", body: body });
}
