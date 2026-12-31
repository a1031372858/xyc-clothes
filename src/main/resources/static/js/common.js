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
            if (response.status === 401 && String(url).indexOf("/api/auth/") !== 0) {
                location.href = "/login.html";
                throw new Error("请先登录");
            }
            if (!response.ok) {
                var detail = body && body.message ? body.message : "请求失败（" + response.status + "）";
                throw new Error(detail);
            }
            return body;
        });
    });
}

function closeUserMenu() {
    var menu = document.getElementById("user-menu");
    var button = document.getElementById("user-menu-button");
    var list = document.getElementById("user-menu-list");
    if (!menu || !button || !list) {
        return;
    }
    list.hidden = true;
    button.setAttribute("aria-expanded", "false");
    menu.classList.remove("is-open");
}

function openUserMenu() {
    var menu = document.getElementById("user-menu");
    var button = document.getElementById("user-menu-button");
    var list = document.getElementById("user-menu-list");
    if (!menu || !button || !list) {
        return;
    }
    list.hidden = false;
    button.setAttribute("aria-expanded", "true");
    menu.classList.add("is-open");
}

function bindUserMenu() {
    var menu = document.getElementById("user-menu");
    var button = document.getElementById("user-menu-button");
    var list = document.getElementById("user-menu-list");
    if (!menu || !button || !list) {
        return;
    }
    menu.addEventListener("mouseenter", function () {
        menu.setAttribute("data-hover-open", "1");
        openUserMenu();
    });
    menu.addEventListener("mouseleave", function () {
        menu.removeAttribute("data-hover-open");
        closeUserMenu();
    });
    button.addEventListener("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (list.hidden) {
            openUserMenu();
        } else if (!menu.hasAttribute("data-hover-open")) {
            closeUserMenu();
        }
    });
    document.addEventListener("click", function (event) {
        if (!menu.contains(event.target)) {
            closeUserMenu();
        }
    });
    document.getElementById("logout-button").addEventListener("click", function () {
        requestJson("/api/auth/logout", { method: "POST" }).then(function () {
            location.href = "/";
        }).catch(function () {
            location.href = "/";
        });
    });
}

function renderUserBar(user) {
    var bar = document.getElementById("user-bar");
    if (!bar) {
        return;
    }
    var name = user && user.nickname ? user.nickname : "已登录";
    bar.innerHTML = "<div class=\"user-menu\" id=\"user-menu\">"
        + "<button class=\"user-name\" id=\"user-menu-button\" type=\"button\" aria-haspopup=\"true\" aria-expanded=\"false\">"
        + escapeHtml(name) + "</button>"
        + "<div class=\"user-menu-list\" id=\"user-menu-list\" hidden>"
        + "<a href=\"/profile.html\">个人信息</a>"
        + "<a href=\"/password.html\">修改密码</a>"
        + "<button type=\"button\" id=\"logout-button\">退出</button>"
        + "</div></div>";
    bindUserMenu();
}

function requireLogin() {
    return requestJson("/api/auth/me").then(function (user) {
        renderUserBar(user);
        return user;
    }).catch(function (error) {
        if (location.pathname.indexOf("login.html") === -1) {
            location.href = "/login.html";
        }
        throw error;
    });
}

function redirectIfLoggedIn() {
    return requestJson("/api/auth/me").then(function () {
        location.href = "/wardrobe.html";
    }).catch(function () {
        return null;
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

var selectUiBound = false;
var selectValueDesc = Object.getOwnPropertyDescriptor(HTMLSelectElement.prototype, "value");
var selectIndexDesc = Object.getOwnPropertyDescriptor(HTMLSelectElement.prototype, "selectedIndex");

function selectField(select) {
    var field = select && select.parentNode;
    if (!field || !field.classList || !field.classList.contains("select-field")) {
        return null;
    }
    return field;
}

function closeSelect(select) {
    var field = selectField(select);
    if (!field) {
        return;
    }
    var trigger = field.querySelector(".select-trigger");
    var list = field.querySelector(".select-list");
    field.classList.remove("is-open");
    field.classList.remove("is-up");
    if (list) {
        list.hidden = true;
    }
    if (trigger) {
        trigger.setAttribute("aria-expanded", "false");
    }
}

function closeAllSelects(except) {
    var fields = document.querySelectorAll(".select-field.is-open");
    for (var i = 0; i < fields.length; i++) {
        var select = fields[i].querySelector("select");
        if (select && select !== except) {
            closeSelect(select);
        }
    }
}

function placeSelectList(select) {
    var field = selectField(select);
    if (!field) {
        return;
    }
    var trigger = field.querySelector(".select-trigger");
    var list = field.querySelector(".select-list");
    if (!trigger || !list) {
        return;
    }
    field.classList.remove("is-up");
    list.style.maxHeight = "";
    var rect = trigger.getBoundingClientRect();
    var spaceBelow = window.innerHeight - rect.bottom - 12;
    var spaceAbove = rect.top - 12;
    var needed = Math.min(list.scrollHeight || 220, 280);
    if (spaceBelow < needed && spaceAbove > spaceBelow) {
        field.classList.add("is-up");
        list.style.maxHeight = Math.max(120, Math.min(280, spaceAbove)) + "px";
    } else {
        list.style.maxHeight = Math.max(120, Math.min(280, spaceBelow)) + "px";
    }
}

function highlightSelectOption(select, index) {
    var field = selectField(select);
    if (!field) {
        return;
    }
    var options = field.querySelectorAll(".select-option");
    if (options.length === 0) {
        return;
    }
    if (index < 0) {
        index = 0;
    }
    if (index >= options.length) {
        index = options.length - 1;
    }
    while (index < options.length && options[index].disabled) {
        index++;
    }
    if (index >= options.length) {
        return;
    }
    for (var i = 0; i < options.length; i++) {
        options[i].classList.toggle("is-active", i === index);
    }
    field.setAttribute("data-active-index", String(index));
    if (options[index].scrollIntoView) {
        options[index].scrollIntoView({ block: "nearest" });
    }
}

function openSelect(select) {
    var field = selectField(select);
    if (!field || select.disabled) {
        return;
    }
    var trigger = field.querySelector(".select-trigger");
    var list = field.querySelector(".select-list");
    if (!trigger || !list) {
        return;
    }
    closeAllSelects(select);
    refreshSelect(select);
    list.hidden = false;
    field.classList.add("is-open");
    trigger.setAttribute("aria-expanded", "true");
    placeSelectList(select);
    var selected = field.querySelector(".select-option.is-selected");
    var options = field.querySelectorAll(".select-option");
    var index = 0;
    for (var i = 0; i < options.length; i++) {
        if (options[i] === selected) {
            index = i;
            break;
        }
    }
    highlightSelectOption(select, index);
}

function chooseSelectOption(select, value) {
    var field = selectField(select);
    var trigger = field ? field.querySelector(".select-trigger") : null;
    var changed = select.value !== value;
    select.value = value;
    closeSelect(select);
    if (trigger) {
        trigger.focus();
    }
    if (changed) {
        select.dispatchEvent(new Event("change", { bubbles: true }));
    }
}

function refreshSelect(select) {
    var field = selectField(select);
    if (!field) {
        return;
    }
    var trigger = field.querySelector(".select-trigger");
    var text = field.querySelector(".select-trigger-text");
    var list = field.querySelector(".select-list");
    if (!trigger || !text || !list) {
        return;
    }
    var selected = select.options[select.selectedIndex];
    var label = selected ? selected.textContent : "";
    text.textContent = label;
    trigger.classList.toggle("is-empty", !select.value);
    trigger.disabled = !!select.disabled;
    list.innerHTML = "";
    for (var i = 0; i < select.options.length; i++) {
        var option = select.options[i];
        var button = document.createElement("button");
        button.type = "button";
        button.className = "select-option";
        button.setAttribute("role", "option");
        button.setAttribute("data-value", option.value);
        button.textContent = option.textContent;
        if (option.disabled) {
            button.disabled = true;
        }
        if (option.selected) {
            button.classList.add("is-selected");
            button.setAttribute("aria-selected", "true");
        } else {
            button.setAttribute("aria-selected", "false");
        }
        button.addEventListener("click", function (event) {
            event.preventDefault();
            event.stopPropagation();
            if (this.disabled) {
                return;
            }
            chooseSelectOption(select, this.getAttribute("data-value"));
        });
        list.appendChild(button);
    }
    if (field.classList.contains("is-open")) {
        placeSelectList(select);
    }
}

function moveSelectHighlight(select, step) {
    var field = selectField(select);
    if (!field) {
        return;
    }
    var options = field.querySelectorAll(".select-option");
    var index = Number(field.getAttribute("data-active-index") || "0");
    var next = index;
    for (var i = 0; i < options.length; i++) {
        next += step;
        if (next < 0 || next >= options.length) {
            return;
        }
        if (!options[next].disabled) {
            highlightSelectOption(select, next);
            return;
        }
    }
}

function bindSelectUi() {
    if (selectUiBound) {
        return;
    }
    selectUiBound = true;
    document.addEventListener("click", function (event) {
        if (!event.target.closest || !event.target.closest(".select-field")) {
            closeAllSelects();
        }
    });
    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") {
            closeAllSelects();
        }
    });
    window.addEventListener("resize", function () {
        var open = document.querySelector(".select-field.is-open select");
        if (open) {
            placeSelectList(open);
        }
    });
}

function enhanceSelect(select) {
    if (!select) {
        return;
    }
    if (select.getAttribute("data-select") === "1") {
        refreshSelect(select);
        return;
    }
    bindSelectUi();
    var field = document.createElement("div");
    field.className = "select-field";
    select.parentNode.insertBefore(field, select);
    field.appendChild(select);
    select.setAttribute("data-select", "1");
    select.classList.add("select-native");
    select.tabIndex = -1;
    select.setAttribute("aria-hidden", "true");
    var trigger = document.createElement("button");
    trigger.type = "button";
    trigger.className = "select-trigger";
    trigger.setAttribute("aria-haspopup", "listbox");
    trigger.setAttribute("aria-expanded", "false");
    trigger.innerHTML = "<span class=\"select-trigger-text\"></span><span class=\"select-trigger-icon\" aria-hidden=\"true\"></span>";
    var list = document.createElement("div");
    list.className = "select-list";
    list.setAttribute("role", "listbox");
    list.hidden = true;
    field.appendChild(trigger);
    field.appendChild(list);
    if (selectValueDesc && selectValueDesc.get && selectValueDesc.set) {
        Object.defineProperty(select, "value", {
            configurable: true,
            get: function () {
                return selectValueDesc.get.call(this);
            },
            set: function (value) {
                selectValueDesc.set.call(this, value);
                refreshSelect(this);
            }
        });
    }
    if (selectIndexDesc && selectIndexDesc.get && selectIndexDesc.set) {
        Object.defineProperty(select, "selectedIndex", {
            configurable: true,
            get: function () {
                return selectIndexDesc.get.call(this);
            },
            set: function (value) {
                selectIndexDesc.set.call(this, value);
                refreshSelect(this);
            }
        });
    }
    if (window.MutationObserver) {
        var observer = new MutationObserver(function () {
            refreshSelect(select);
        });
        observer.observe(select, { childList: true, subtree: true, attributes: true });
    }
    trigger.addEventListener("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (field.classList.contains("is-open")) {
            closeSelect(select);
        } else {
            openSelect(select);
        }
    });
    trigger.addEventListener("keydown", function (event) {
        var key = event.key;
        var open = field.classList.contains("is-open");
        if (key === "ArrowDown" || key === "ArrowUp" || key === "Enter" || key === " ") {
            event.preventDefault();
            if (!open) {
                openSelect(select);
                if (key === "ArrowUp") {
                    moveSelectHighlight(select, -1);
                }
                return;
            }
            if (key === "Enter" || key === " ") {
                var active = field.querySelector(".select-option.is-active");
                if (active && !active.disabled) {
                    chooseSelectOption(select, active.getAttribute("data-value"));
                }
                return;
            }
            moveSelectHighlight(select, key === "ArrowDown" ? 1 : -1);
        }
    });
    select.addEventListener("focus", function () {
        trigger.focus();
    });
    select.addEventListener("change", function () {
        refreshSelect(select);
    });
    var label = select.closest ? select.closest("label") : null;
    if (label && label.getAttribute("data-select-label") !== "1") {
        label.setAttribute("data-select-label", "1");
        label.addEventListener("click", function (event) {
            if (event.target.closest && event.target.closest(".select-field")) {
                return;
            }
            event.preventDefault();
            trigger.focus();
            openSelect(select);
        });
    }
    var form = select.form;
    if (form && form.getAttribute("data-select-reset") !== "1") {
        form.setAttribute("data-select-reset", "1");
        form.addEventListener("reset", function () {
            setTimeout(function () {
                var selects = form.querySelectorAll("select[data-select='1']");
                for (var i = 0; i < selects.length; i++) {
                    closeSelect(selects[i]);
                    refreshSelect(selects[i]);
                }
            }, 0);
        });
    }
    refreshSelect(select);
}

function enhanceSelects(root) {
    var scope = root || document;
    var selects = scope.querySelectorAll("select");
    for (var i = 0; i < selects.length; i++) {
        enhanceSelect(selects[i]);
    }
}

enhanceSelects(document);
