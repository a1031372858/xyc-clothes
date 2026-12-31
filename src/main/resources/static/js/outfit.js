var options = [];
var pieces = document.getElementById("pieces");
var wornAt = document.getElementById("worn-at");
var saveButton = document.getElementById("save");

var categories = [
    { value: "COAT", label: "外套" },
    { value: "INNER", label: "内搭" },
    { value: "PANTS", label: "裤子" },
    { value: "SHOES", label: "鞋子" }
];

function todayText() {
    var now = new Date();
    var month = String(now.getMonth() + 1);
    var day = String(now.getDate());
    if (month.length < 2) {
        month = "0" + month;
    }
    if (day.length < 2) {
        day = "0" + day;
    }
    return now.getFullYear() + "-" + month + "-" + day;
}

function categoryOptions() {
    var html = "";
    for (var i = 0; i < categories.length; i++) {
        html += "<option value=\"" + categories[i].value + "\">" + categories[i].label + "</option>";
    }
    return html;
}

function itemChoices(category) {
    var html = "<option value=\"\">请选择</option>";
    var count = 0;
    for (var i = 0; i < options.length; i++) {
        var item = options[i];
        if (item.category !== category) {
            continue;
        }
        count++;
        var label = item.name || "";
        if (item.itemCode) {
            label += "（" + item.itemCode + "）";
        }
        html += "<option value=\"" + escapeHtml(item.id) + "\">" + escapeHtml(label) + "</option>";
    }
    if (count === 0) {
        html = "<option value=\"\">这个分类还没有衣服</option>";
    }
    return html;
}

function fillItemSelect(piece) {
    var category = piece.querySelector(".category").value;
    var select = piece.querySelector(".item");
    var current = select.value;
    select.innerHTML = itemChoices(category);
    if (current && select.querySelector("option[value=\"" + current + "\"]")) {
        select.value = current;
    }
}

function syncMode(piece) {
    var isNew = piece.querySelector(".mode").value === "new";
    piece.className = isNew ? "piece is-new" : "piece";
    var existingFields = piece.querySelectorAll(".existing-field");
    var newFields = piece.querySelectorAll(".new-field");
    for (var i = 0; i < existingFields.length; i++) {
        existingFields[i].hidden = isNew;
    }
    for (var j = 0; j < newFields.length; j++) {
        newFields[j].hidden = !isNew;
    }
}

function refreshPieces() {
    var rows = pieces.querySelectorAll(".piece");
    for (var i = 0; i < rows.length; i++) {
        rows[i].querySelector(".remove-piece").hidden = rows.length === 1;
    }
}

function createPiece(category) {
    var piece = document.createElement("div");
    piece.className = "piece";
    piece.innerHTML = ""
        + "<label><span class=\"label-text\">分类<span class=\"req\">*</span></span><select class=\"category\">" + categoryOptions() + "</select></label>"
        + "<label><span class=\"label-text\">来源<span class=\"req\">*</span></span><select class=\"mode\"><option value=\"existing\">已有衣服</option><option value=\"new\">新衣服</option></select></label>"
        + "<label class=\"existing-field\"><span class=\"label-text\">衣服<span class=\"req\">*</span></span><select class=\"item\"></select></label>"
        + "<label class=\"new-field\" hidden><span class=\"label-text\">名称<span class=\"req\">*</span></span><input class=\"name\" type=\"text\" maxlength=\"128\"></label>"
        + "<label class=\"new-field\" hidden><span class=\"label-text\">价格<span class=\"opt\">选填</span></span><input class=\"price\" type=\"number\" min=\"0\" step=\"0.01\"></label>"
        + "<label class=\"new-field\" hidden><span class=\"label-text\">购买时间<span class=\"opt\">选填</span></span><input class=\"purchased\" type=\"date\"></label>"
        + "<button class=\"button secondary remove-piece\" type=\"button\">删除</button>";
    enhanceDateField(piece.querySelector(".purchased"), {
        allowClear: true,
        placeholder: "选择购买时间"
    });
    if (category) {
        piece.querySelector(".category").value = category;
    }
    fillItemSelect(piece);
    piece.querySelector(".category").addEventListener("change", function () {
        fillItemSelect(piece);
    });
    piece.querySelector(".mode").addEventListener("change", function () {
        syncMode(piece);
    });
    piece.querySelector(".remove-piece").addEventListener("click", function () {
        if (pieces.querySelectorAll(".piece").length === 1) {
            return;
        }
        piece.remove();
        refreshPieces();
    });
    enhanceSelects(piece);
    return piece;
}

function buildPayload() {
    var rows = pieces.querySelectorAll(".piece");
    var items = [];
    for (var i = 0; i < rows.length; i++) {
        var piece = rows[i];
        if (piece.querySelector(".mode").value === "new") {
            var priceText = piece.querySelector(".price").value.trim();
            var purchased = piece.querySelector(".purchased").value;
            items.push({
                category: piece.querySelector(".category").value,
                name: piece.querySelector(".name").value.trim(),
                price: priceText === "" ? null : Number(priceText),
                purchasedAt: purchased || null
            });
        } else {
            var itemId = piece.querySelector(".item").value;
            items.push({ itemId: itemId ? Number(itemId) : null });
        }
    }
    return { wornAt: wornAt.value, items: items };
}

function popup(message, errors) {
    var text = message || "";
    if (errors && errors.length > 0) {
        text += "\n" + errors.join("\n");
    }
    window.alert(text);
}

function loadOptions() {
    return requestJson("/api/item/options").then(function (list) {
        options = list || [];
        for (var i = 0; i < categories.length; i++) {
            pieces.appendChild(createPiece(categories[i].value));
        }
        refreshPieces();
    }).catch(function (error) {
        popup(error.message);
    });
}

function resetForm() {
    wornAt.value = todayText();
    refreshDateField(wornAt);
    pieces.innerHTML = "";
    return loadOptions();
}

function fillYesterday(result) {
    var items = result && result.items ? result.items : [];
    if (items.length === 0) {
        popup("昨天没有穿衣记录");
        return;
    }
    var usable = [];
    var skipped = [];
    for (var i = 0; i < items.length; i++) {
        var item = items[i];
        if (!item || item.deleted || !item.itemId) {
            skipped.push(item && item.itemName ? item.itemName : "未命名衣服");
        } else {
            usable.push(item);
        }
    }
    if (usable.length === 0) {
        popup("昨天的衣服都已删除，无法复制");
        return;
    }
    pieces.innerHTML = "";
    for (var j = 0; j < usable.length; j++) {
        var piece = createPiece(usable[j].category);
        piece.querySelector(".mode").value = "existing";
        syncMode(piece);
        fillItemSelect(piece);
        piece.querySelector(".item").value = String(usable[j].itemId);
        pieces.appendChild(piece);
    }
    refreshPieces();
    if (skipped.length > 0) {
        popup("已填入昨日穿搭，已跳过删除的衣服：" + skipped.join("、"));
    }
}

document.getElementById("add-piece").addEventListener("click", function () {
    pieces.appendChild(createPiece());
    refreshPieces();
});

document.getElementById("copy-yesterday").addEventListener("click", function () {
    var button = document.getElementById("copy-yesterday");
    if (button.disabled) {
        return;
    }
    button.disabled = true;
    requestJson("/api/outfit/yesterday").then(fillYesterday).catch(function (error) {
        popup(error.message);
    }).then(function () {
        button.disabled = false;
    });
});

document.getElementById("outfit-form").addEventListener("submit", function (event) {
    event.preventDefault();
    if (saveButton.disabled) {
        return;
    }
    if (!wornAt.value) {
        popup("穿着时间不能为空");
        return;
    }
    saveButton.disabled = true;
    var lockedUntil = Date.now() + 3000;
    requestJson("/api/outfit", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(buildPayload())
    }).then(function (result) {
        var errors = result && result.errors ? result.errors : [];
        if (errors.length > 0) {
            popup("没有保存", errors);
            return;
        }
        popup("成功记录 " + (result ? result.successCount : 0) + " 件衣服");
        return resetForm();
    }).catch(function (error) {
        popup(error.message);
    }).then(function () {
        var wait = lockedUntil - Date.now();
        setTimeout(function () {
            saveButton.disabled = false;
        }, wait > 0 ? wait : 0);
    });
});

wornAt.value = todayText();
enhanceDateField(wornAt, {
    placeholder: "选择穿着时间"
});
requireLogin().then(loadOptions);
