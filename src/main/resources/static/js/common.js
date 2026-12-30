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
