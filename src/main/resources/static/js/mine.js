var category = document.getElementById("category");
var itemCount = document.getElementById("item-count");
var totalValue = document.getElementById("total-value");
var summary = document.getElementById("summary");
var mineError = document.getElementById("mine-error");

function priceSentence(price) {
    if (price == null || price === "") {
        return "价格还没有填写";
    }
    return "价格 " + formatPrice(price) + " 元";
}

function summaryHtml(data) {
    var html;
    if (data && data.firstWornDate && data.wearDays) {
        html = "<p>你从 " + escapeHtml(data.firstWornDate) + " 开始记录穿搭，<br>已经记录了 "
            + escapeHtml(data.wearDays) + " 天，真棒！</p>";
    } else {
        html = "<p>你还没有开始记录穿搭。</p>";
    }
    var list = data && data.favorites ? data.favorites : [];
    for (var i = 0; i < list.length; i++) {
        var item = list[i];
        html += "<p>你最喜欢穿的" + escapeHtml(categoryLabel(item.category)) + "是"
            + escapeHtml(item.name || "") + "，<br>穿了 " + escapeHtml(item.wearCount)
            + " 次，" + escapeHtml(priceSentence(item.price)) + "。</p>";
    }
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
