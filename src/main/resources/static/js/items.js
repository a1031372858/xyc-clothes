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
var sortField = "wearCount";
var sortOrder = "desc";
var moreFilterButton = document.getElementById("more-filter-button");
var moreFilterPanel = document.getElementById("more-filter-panel");
var quickImportButton = document.getElementById("quick-import-button");
var quickImportPanel = document.getElementById("quick-import-panel");
var addItemButton = document.getElementById("add-item-button");
var itemDialog = document.getElementById("item-dialog");
var itemDialogMask = document.getElementById("item-dialog-mask");
var itemForm = document.getElementById("item-form");
var itemFormResult = document.getElementById("item-form-result");
var itemDialogCancel = document.getElementById("item-dialog-cancel");
var itemDialogReady = false;
var tableWrap = document.getElementById("table-wrap");
var gallery = document.getElementById("gallery");
var gallerySort = document.getElementById("gallery-sort");
var viewModeBox = document.getElementById("view-mode");
var imagePreview = document.getElementById("item-image-preview");
var imagePreviewImg = document.getElementById("item-image-preview-img");
var imageName = document.getElementById("item-image-name");
var imagePreviewUrl = "";
var viewMode = localStorage.getItem("wardrobeViewMode") === "gallery" ? "gallery" : "list";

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

function rangeFilled() {
    var names = ["minPrice", "maxPrice", "minWearCount", "maxWearCount"];
    for (var i = 0; i < names.length; i++) {
        var field = filters.elements.namedItem(names[i]);
        if (field && String(field.value).trim()) {
            return true;
        }
    }
    return false;
}

function refreshMoreFilterButton() {
    if (!moreFilterButton) {
        return;
    }
    moreFilterButton.className = rangeFilled() ? "button secondary is-active" : "button secondary";
}

function closeMoreFilter() {
    if (!moreFilterButton || !moreFilterPanel) {
        return;
    }
    moreFilterPanel.hidden = true;
    moreFilterButton.setAttribute("aria-expanded", "false");
}

function openMoreFilter() {
    if (!moreFilterButton || !moreFilterPanel) {
        return;
    }
    closeQuickImport();
    moreFilterPanel.hidden = false;
    moreFilterButton.setAttribute("aria-expanded", "true");
}

function closeQuickImport() {
    if (!quickImportButton || !quickImportPanel) {
        return;
    }
    quickImportPanel.hidden = true;
    quickImportButton.setAttribute("aria-expanded", "false");
}

function openQuickImport() {
    if (!quickImportButton || !quickImportPanel) {
        return;
    }
    closeMoreFilter();
    quickImportPanel.hidden = false;
    quickImportButton.setAttribute("aria-expanded", "true");
}

function prepareItemDialog() {
    if (!itemForm || itemDialogReady) {
        return;
    }
    enhanceSelects(itemForm);
    enhanceDateField(itemForm.elements.namedItem("purchasedAt"), {
        allowClear: true,
        placeholder: "选择购买时间"
    });
    itemDialogReady = true;
}

function closeItemDialog() {
    if (!itemDialog) {
        return;
    }
    itemDialog.hidden = true;
    document.body.classList.remove("item-dialog-open");
}

function openItemDialog() {
    if (!itemDialog || !itemForm) {
        return;
    }
    closeMoreFilter();
    closeQuickImport();
    prepareItemDialog();
    itemForm.reset();
    refreshSelect(itemForm.elements.namedItem("category"));
    refreshDateField(itemForm.elements.namedItem("purchasedAt"));
    clearImagePreview();
    showResult(itemFormResult, "");
    itemDialog.hidden = false;
    document.body.classList.add("item-dialog-open");
    itemForm.elements.namedItem("name").focus();
}

function itemPayload() {
    var priceText = String(itemForm.elements.namedItem("price").value || "").trim();
    var purchasedAt = String(itemForm.elements.namedItem("purchasedAt").value || "").trim();
    var imageInput = itemForm.elements.namedItem("image");
    return {
        category: itemForm.elements.namedItem("category").value,
        name: String(itemForm.elements.namedItem("name").value || "").trim(),
        price: priceText,
        purchasedAt: purchasedAt,
        image: imageInput && imageInput.files ? imageInput.files[0] : null
    };
}

function clearImagePreview() {
    if (imagePreviewUrl) {
        URL.revokeObjectURL(imagePreviewUrl);
        imagePreviewUrl = "";
    }
    if (imagePreview) {
        imagePreview.hidden = true;
    }
    if (imagePreviewImg) {
        imagePreviewImg.removeAttribute("src");
    }
    if (imageName) {
        imageName.textContent = "未选择图片";
        imageName.className = "item-image-name";
    }
}

function showImagePreview(file) {
    clearImagePreview();
    if (!file || !imagePreview || !imagePreviewImg) {
        return;
    }
    imagePreviewUrl = URL.createObjectURL(file);
    imagePreviewImg.src = imagePreviewUrl;
    imagePreview.hidden = false;
    if (imageName) {
        imageName.textContent = file.name;
        imageName.className = "item-image-name is-chosen";
    }
}

function applyViewMode() {
    var galleryMode = viewMode === "gallery";
    if (tableWrap) {
        tableWrap.hidden = galleryMode;
    }
    if (gallery) {
        gallery.hidden = !galleryMode;
    }
    if (gallerySort) {
        gallerySort.hidden = !galleryMode;
    }
    if (viewModeBox) {
        var buttons = viewModeBox.querySelectorAll(".view-mode-btn");
        for (var i = 0; i < buttons.length; i++) {
            var button = buttons[i];
            var active = button.getAttribute("data-view") === viewMode;
            button.className = active ? "view-mode-btn is-active" : "view-mode-btn";
            button.setAttribute("aria-pressed", active ? "true" : "false");
        }
    }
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
    applyViewMode();
    if (items.length === 0) {
        rows.innerHTML = "";
        if (gallery) {
            gallery.innerHTML = "";
        }
        empty.hidden = false;
        empty.textContent = result && Number(result.total) > 0 ? "这一页没有数据" : "没有符合条件的衣服";
        return;
    }
    empty.hidden = true;
    if (viewMode === "gallery") {
        renderGallery(items);
        return;
    }
    var html = "";
    for (var i = 0; i < items.length; i++) {
        var item = items[i];
        html += "<tr>"
            + "<td>" + ((view.page - 1) * view.pageSize + i + 1) + "</td>"
            + "<td>" + escapeHtml(categoryLabel(item.category)) + "</td>"
            + "<td>" + escapeHtml(item.name) + "</td>"
            + "<td>" + escapeHtml(formatPrice(item.price)) + "</td>"
            + "<td>" + escapeHtml(item.wearCount) + "</td>"
            + "<td>" + escapeHtml(formatCostPerWear(item.price, item.wearCount)) + "</td>"
            + "<td>" + escapeHtml(formatDate(item.purchasedAt)) + "</td>"
            + "</tr>";
    }
    rows.innerHTML = html;
}

function renderGallery(items) {
    var html = "";
    for (var i = 0; i < items.length; i++) {
        var item = items[i];
        var photo = item.hasImage
            ? "<img class=\"gallery-photo\" src=\"/api/item/image?id=" + encodeURIComponent(item.id) + "\" alt=\"" + escapeHtml(item.name) + "\">"
            : "<div class=\"gallery-placeholder\">暂无图片</div>";
        html += "<article class=\"gallery-card\">"
            + photo
            + "<div class=\"gallery-body\">"
            + "<strong>" + escapeHtml(item.name) + "</strong>"
            + "<div class=\"gallery-meta\">"
            + "<span>" + escapeHtml(categoryLabel(item.category)) + "</span>"
            + "<span>" + escapeHtml(formatPrice(item.price) || "未填价格") + "</span>"
            + "<span>穿过 " + escapeHtml(item.wearCount) + " 次</span>"
            + "</div></div></article>";
    }
    gallery.innerHTML = html;
    rows.innerHTML = "";
}

function loadItems() {
    refreshSortHeaders();
    refreshMoreFilterButton();
    var filtersQs = filterQuery();
    exportLink.href = "/api/item/export" + filtersQs;
    var listQs = filtersQs ? filtersQs + "&page=" + page : "?page=" + page;
    summary.textContent = "正在加载…";
    return requestJson("/api/item/list" + listQs).then(renderItems).catch(function (error) {
        rows.innerHTML = "";
        if (gallery) {
            gallery.innerHTML = "";
        }
        empty.hidden = false;
        empty.textContent = error.message;
        summary.textContent = "";
        pager.box.hidden = true;
    });
}

filters.addEventListener("submit", function (event) {
    event.preventDefault();
    closeMoreFilter();
    closeQuickImport();
    refreshMoreFilterButton();
    page = 1;
    loadItems();
});

document.getElementById("clear-filters").addEventListener("click", function () {
    filters.reset();
    sortField = "wearCount";
    sortOrder = "desc";
    closeMoreFilter();
    closeQuickImport();
    refreshMoreFilterButton();
    page = 1;
    loadItems();
});

if (moreFilterButton && moreFilterPanel) {
    moreFilterButton.addEventListener("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (moreFilterPanel.hidden) {
            openMoreFilter();
        } else {
            closeMoreFilter();
        }
    });
    moreFilterPanel.addEventListener("input", refreshMoreFilterButton);
    document.addEventListener("click", function (event) {
        if (!moreFilterButton.contains(event.target) && !moreFilterPanel.contains(event.target)) {
            closeMoreFilter();
        }
    }, true);
}

if (quickImportButton && quickImportPanel) {
    quickImportButton.addEventListener("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (quickImportPanel.hidden) {
            openQuickImport();
        } else {
            closeQuickImport();
        }
    });
    quickImportPanel.addEventListener("click", function (event) {
        if (event.target.closest && event.target.closest("a")) {
            closeQuickImport();
        }
    });
    document.addEventListener("click", function (event) {
        if (!quickImportButton.contains(event.target) && !quickImportPanel.contains(event.target)) {
            closeQuickImport();
        }
    }, true);
}

var sortButtons = document.querySelectorAll(".sort-button");
for (var s = 0; s < sortButtons.length; s++) {
    sortButtons[s].addEventListener("click", function () {
        var field = this.getAttribute("data-sort");
        if (sortField === field) {
            sortOrder = sortOrder === "desc" ? "asc" : "desc";
        } else {
            sortField = field;
            sortOrder = "desc";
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
    closeQuickImport();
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

if (addItemButton) {
    addItemButton.addEventListener("click", function () {
        openItemDialog();
    });
}

if (itemDialogCancel) {
    itemDialogCancel.addEventListener("click", function () {
        closeItemDialog();
    });
}

if (itemDialogMask) {
    itemDialogMask.addEventListener("click", function () {
        closeItemDialog();
    });
}

if (itemForm) {
    itemForm.addEventListener("submit", function (event) {
        event.preventDefault();
        var payload = itemPayload();
        if (!payload.category) {
            showResult(itemFormResult, "分类不能为空", null, true);
            return;
        }
        if (!payload.name) {
            showResult(itemFormResult, "名称不能为空", null, true);
            return;
        }
        var body = new FormData();
        body.append("category", payload.category);
        body.append("name", payload.name);
        if (payload.price) {
            body.append("price", payload.price);
        }
        if (payload.purchasedAt) {
            body.append("purchasedAt", payload.purchasedAt);
        }
        if (payload.image) {
            body.append("image", payload.image);
        }
        requestJson("/api/item", {
            method: "POST",
            body: body
        }).then(function () {
            closeItemDialog();
            showResult(importResult, "已添加衣服");
            page = 1;
            return loadItems();
        }).catch(function (error) {
            showResult(itemFormResult, error.message, null, true);
        });
    });
}

document.addEventListener("keydown", function (event) {
    if (event.key === "Escape" && itemDialog && !itemDialog.hidden) {
        closeItemDialog();
    }
});

if (itemForm && itemForm.elements.namedItem("image")) {
    itemForm.elements.namedItem("image").addEventListener("change", function () {
        var file = this.files && this.files[0];
        if (!file) {
            clearImagePreview();
            return;
        }
        showImagePreview(file);
    });
}

if (viewModeBox) {
    viewModeBox.addEventListener("click", function (event) {
        var button = event.target.closest ? event.target.closest(".view-mode-btn") : null;
        if (!button || !viewModeBox.contains(button)) {
            return;
        }
        var nextMode = button.getAttribute("data-view") === "gallery" ? "gallery" : "list";
        if (nextMode === viewMode) {
            return;
        }
        viewMode = nextMode;
        localStorage.setItem("wardrobeViewMode", viewMode);
        applyViewMode();
        loadItems();
    });
}

applyViewMode();
requireLogin().then(loadItems);
