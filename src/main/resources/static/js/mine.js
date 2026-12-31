var category = document.getElementById("category");
var itemCount = document.getElementById("item-count");
var totalValue = document.getElementById("total-value");
var summary = document.getElementById("summary");
var mineError = document.getElementById("mine-error");

function priceText(price) {
    if (price == null || price === "") {
        return "价格还没有填写";
    }
    return formatPrice(price) + " 元";
}

function summaryHtml(data) {
    var html = "";
    if (data && data.firstWornDate && data.wearDays) {
        html += "<article class=\"panel mine-story\">"
            + "<span>穿搭记录</span>"
            + "<strong>" + escapeHtml(data.wearDays) + " 天</strong>"
            + "<p>你从 " + escapeHtml(data.firstWornDate) + " 开始记录穿搭，真棒！</p>"
            + "</article>";
    } else {
        html += "<article class=\"panel mine-story\">"
            + "<span>穿搭记录</span>"
            + "<strong>还没开始</strong>"
            + "<p>你还没有开始记录穿搭。</p>"
            + "</article>";
    }
    var list = data && data.favorites ? data.favorites : [];
    html += "<div class=\"mine-favorites\">";
    if (list.length === 0) {
        html += "<p class=\"mine-empty\">还没有常穿记录。</p>";
    }
    for (var i = 0; i < list.length; i++) {
        var item = list[i];
        html += "<article class=\"panel mine-fav\">"
            + "<span>" + escapeHtml(categoryLabel(item.category)) + "</span>"
            + "<strong>" + escapeHtml(item.name || "") + "</strong>"
            + "<p>穿了 " + escapeHtml(item.wearCount) + " 次</p>"
            + "<p>" + escapeHtml(priceText(item.price)) + "</p>"
            + "</article>";
    }
    html += "</div>";
    return html;
}

function loadMine() {
    var query = category.value ? "?category=" + encodeURIComponent(category.value) : "";
    mineError.hidden = true;
    summary.textContent = "正在加载…";
    return requestJson("/api/mine" + query).then(function (data) {
        itemCount.textContent = data && data.itemCount != null ? String(data.itemCount) : "0";
        totalValue.textContent = formatPrice(data && data.totalValue != null ? data.totalValue : 0);
        summary.innerHTML = summaryHtml(data);
    }).catch(function (error) {
        summary.textContent = "";
        mineError.textContent = error.message;
        mineError.hidden = false;
    });
}

category.addEventListener("change", loadMine);
requireLogin().then(loadMine);
