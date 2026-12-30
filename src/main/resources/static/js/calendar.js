var CALENDAR_YEAR_MIN = 1950;
var CALENDAR_YEAR_MAX = 2100;
var CALENDAR_YEAR_PAGE = 12;

var calendarState = {
    input: null,
    trigger: null,
    allowClear: false,
    viewYear: 0,
    viewMonth: 0,
    panel: "day",
    yearPageStart: 1950
};

function padDatePart(value) {
    return value < 10 ? "0" + value : String(value);
}

function todayDateText() {
    var now = new Date();
    return now.getFullYear() + "-" + padDatePart(now.getMonth() + 1) + "-" + padDatePart(now.getDate());
}

function parseDateText(value) {
    if (!value || !/^\d{4}-\d{2}-\d{2}$/.test(value)) {
        return null;
    }
    var parts = value.split("-");
    var date = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    if (date.getFullYear() !== Number(parts[0]) || date.getMonth() !== Number(parts[1]) - 1 || date.getDate() !== Number(parts[2])) {
        return null;
    }
    return date;
}

function formatDateLabel(value) {
    var date = parseDateText(value);
    if (!date) {
        return "";
    }
    return date.getFullYear() + "年" + (date.getMonth() + 1) + "月" + date.getDate() + "日";
}

function clampYear(year) {
    if (year < CALENDAR_YEAR_MIN) {
        return CALENDAR_YEAR_MIN;
    }
    if (year > CALENDAR_YEAR_MAX) {
        return CALENDAR_YEAR_MAX;
    }
    return year;
}

function yearPageStartFor(year) {
    var offset = clampYear(year) - CALENDAR_YEAR_MIN;
    return CALENDAR_YEAR_MIN + Math.floor(offset / CALENDAR_YEAR_PAGE) * CALENDAR_YEAR_PAGE;
}

function dateInRange(year, month) {
    if (year < CALENDAR_YEAR_MIN || year > CALENDAR_YEAR_MAX) {
        return false;
    }
    if (year === CALENDAR_YEAR_MIN && month < 0) {
        return false;
    }
    if (year === CALENDAR_YEAR_MAX && month > 11) {
        return false;
    }
    return true;
}

function calendarRoot() {
    var root = document.getElementById("app-calendar");
    if (root) {
        return root;
    }
    root = document.createElement("div");
    root.id = "app-calendar";
    root.className = "calendar-root";
    root.hidden = true;
    root.innerHTML = ""
        + "<div class=\"calendar-mask\" data-calendar-close=\"1\"></div>"
        + "<div class=\"calendar-panel\" role=\"dialog\" aria-modal=\"true\" aria-label=\"选择日期\">"
        + "<div class=\"calendar-handle\"></div>"
        + "<div class=\"calendar-head\">"
        + "<button class=\"calendar-nav\" type=\"button\" data-calendar-nav=\"-1\" aria-label=\"上个月\">‹</button>"
        + "<div class=\"calendar-title\">"
        + "<button class=\"calendar-title-btn\" type=\"button\" data-calendar-pick=\"year\"></button>"
        + "<button class=\"calendar-title-btn\" type=\"button\" data-calendar-pick=\"month\"></button>"
        + "</div>"
        + "<button class=\"calendar-nav\" type=\"button\" data-calendar-nav=\"1\" aria-label=\"下个月\">›</button>"
        + "</div>"
        + "<div class=\"calendar-week\"><span>一</span><span>二</span><span>三</span><span>四</span><span>五</span><span>六</span><span>日</span></div>"
        + "<div class=\"calendar-grid\"></div>"
        + "<div class=\"calendar-picks\" hidden></div>"
        + "<div class=\"calendar-actions\">"
        + "<button class=\"button secondary\" type=\"button\" data-calendar-today=\"1\">今天</button>"
        + "<button class=\"button secondary calendar-clear\" type=\"button\" data-calendar-clear=\"1\">清空</button>"
        + "<button class=\"button\" type=\"button\" data-calendar-close=\"1\">完成</button>"
        + "</div>"
        + "</div>";
    document.body.appendChild(root);
    root.addEventListener("click", onCalendarClick);
    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape" && !root.hidden) {
            closeCalendar();
        }
    });
    window.addEventListener("resize", function () {
        if (!root.hidden) {
            placeCalendar();
        }
    });
    return root;
}

function refreshDateField(input) {
    if (!input) {
        return;
    }
    var field = input.parentNode;
    if (!field || !field.classList.contains("date-field")) {
        return;
    }
    var trigger = field.querySelector(".date-trigger");
    var text = field.querySelector(".date-trigger-text");
    if (!trigger || !text) {
        return;
    }
    var label = formatDateLabel(input.value);
    var placeholder = input.getAttribute("data-placeholder") || "选择日期";
    text.textContent = label || placeholder;
    trigger.classList.toggle("is-empty", !label);
}

function enhanceDateField(input, options) {
    if (!input || input.getAttribute("data-calendar") === "1") {
        refreshDateField(input);
        return;
    }
    options = options || {};
    var field = document.createElement("div");
    field.className = "date-field";
    input.parentNode.insertBefore(field, input);
    field.appendChild(input);
    input.setAttribute("data-calendar", "1");
    input.setAttribute("data-placeholder", options.placeholder || "选择日期");
    input.setAttribute("data-allow-clear", options.allowClear ? "1" : "0");
    input.setAttribute("data-default-value", input.value || "");
    input.type = "hidden";
    var trigger = document.createElement("button");
    trigger.type = "button";
    trigger.className = "date-trigger";
    trigger.innerHTML = "<span class=\"date-trigger-text\"></span><span class=\"date-trigger-icon\" aria-hidden=\"true\"></span>";
    field.appendChild(trigger);
    trigger.addEventListener("click", function () {
        openCalendar(input, trigger);
    });
    var form = input.form;
    if (form && form.getAttribute("data-calendar-reset") !== "1") {
        form.setAttribute("data-calendar-reset", "1");
        form.addEventListener("reset", function () {
            setTimeout(function () {
                var inputs = form.querySelectorAll("input[data-calendar='1']");
                for (var i = 0; i < inputs.length; i++) {
                    inputs[i].value = inputs[i].getAttribute("data-default-value") || "";
                    refreshDateField(inputs[i]);
                }
            }, 0);
        });
    }
    refreshDateField(input);
}

function openCalendar(input, trigger) {
    var root = calendarRoot();
    var selected = parseDateText(input.value) || new Date();
    calendarState.input = input;
    calendarState.trigger = trigger;
    calendarState.allowClear = input.getAttribute("data-allow-clear") === "1";
    calendarState.viewYear = clampYear(selected.getFullYear());
    calendarState.viewMonth = selected.getMonth();
    calendarState.panel = "day";
    calendarState.yearPageStart = yearPageStartFor(calendarState.viewYear);
    root.hidden = false;
    document.body.classList.add("calendar-open");
    renderCalendar();
    placeCalendar();
}

function closeCalendar() {
    var root = document.getElementById("app-calendar");
    if (!root) {
        return;
    }
    root.hidden = true;
    document.body.classList.remove("calendar-open");
    if (calendarState.trigger) {
        calendarState.trigger.focus();
    }
    calendarState.input = null;
    calendarState.trigger = null;
}

function placeCalendar() {
    var root = document.getElementById("app-calendar");
    var panel = root && root.querySelector(".calendar-panel");
    if (!panel || !calendarState.trigger) {
        return;
    }
    if (window.innerWidth <= 720) {
        panel.style.left = "";
        panel.style.top = "";
        panel.style.width = "";
        return;
    }
    var rect = calendarState.trigger.getBoundingClientRect();
    var width = Math.max(rect.width, 360);
    var left = rect.left;
    if (left + width > window.innerWidth - 16) {
        left = window.innerWidth - width - 16;
    }
    if (left < 16) {
        left = 16;
    }
    var top = rect.bottom + 8;
    panel.style.width = width + "px";
    panel.style.left = left + "px";
    panel.style.top = top + "px";
    var panelRect = panel.getBoundingClientRect();
    if (panelRect.bottom > window.innerHeight - 12) {
        panel.style.top = Math.max(12, rect.top - panelRect.height - 8) + "px";
    }
}

function renderCalendar() {
    var root = calendarRoot();
    var yearButton = root.querySelector("[data-calendar-pick='year']");
    var monthButton = root.querySelector("[data-calendar-pick='month']");
    var prevButton = root.querySelector("[data-calendar-nav='-1']");
    var nextButton = root.querySelector("[data-calendar-nav='1']");
    var week = root.querySelector(".calendar-week");
    var grid = root.querySelector(".calendar-grid");
    var picks = root.querySelector(".calendar-picks");
    var clearButton = root.querySelector(".calendar-clear");
    clearButton.hidden = !calendarState.allowClear;
    yearButton.textContent = calendarState.viewYear + "年";
    monthButton.textContent = (calendarState.viewMonth + 1) + "月";
    yearButton.classList.toggle("is-active", calendarState.panel === "year");
    monthButton.classList.toggle("is-active", calendarState.panel === "month");
    if (calendarState.panel === "year") {
        var pageEnd = Math.min(calendarState.yearPageStart + CALENDAR_YEAR_PAGE - 1, CALENDAR_YEAR_MAX);
        yearButton.textContent = calendarState.yearPageStart + "-" + pageEnd;
        monthButton.textContent = (calendarState.viewMonth + 1) + "月";
        prevButton.setAttribute("aria-label", "上一段年份");
        nextButton.setAttribute("aria-label", "下一段年份");
        prevButton.disabled = calendarState.yearPageStart <= CALENDAR_YEAR_MIN;
        nextButton.disabled = calendarState.yearPageStart + CALENDAR_YEAR_PAGE > CALENDAR_YEAR_MAX;
        week.hidden = true;
        grid.hidden = true;
        picks.hidden = false;
        picks.innerHTML = renderYearPicks();
        return;
    }
    if (calendarState.panel === "month") {
        monthButton.textContent = (calendarState.viewMonth + 1) + "月";
        prevButton.setAttribute("aria-label", "上一年");
        nextButton.setAttribute("aria-label", "下一年");
        prevButton.disabled = calendarState.viewYear <= CALENDAR_YEAR_MIN;
        nextButton.disabled = calendarState.viewYear >= CALENDAR_YEAR_MAX;
        week.hidden = true;
        grid.hidden = true;
        picks.hidden = false;
        picks.innerHTML = renderMonthPicks();
        return;
    }
    prevButton.setAttribute("aria-label", "上个月");
    nextButton.setAttribute("aria-label", "下个月");
    prevButton.disabled = calendarState.viewYear === CALENDAR_YEAR_MIN && calendarState.viewMonth === 0;
    nextButton.disabled = calendarState.viewYear === CALENDAR_YEAR_MAX && calendarState.viewMonth === 11;
    week.hidden = false;
    grid.hidden = false;
    picks.hidden = true;
    grid.innerHTML = renderDayGrid();
}

function renderDayGrid() {
    var first = new Date(calendarState.viewYear, calendarState.viewMonth, 1);
    var startOffset = (first.getDay() + 6) % 7;
    var daysInMonth = new Date(calendarState.viewYear, calendarState.viewMonth + 1, 0).getDate();
    var prevDays = new Date(calendarState.viewYear, calendarState.viewMonth, 0).getDate();
    var selected = calendarState.input ? calendarState.input.value : "";
    var today = todayDateText();
    var html = "";
    var total = 42;
    for (var i = 0; i < total; i++) {
        var dayNumber;
        var year = calendarState.viewYear;
        var month = calendarState.viewMonth;
        var outside = false;
        if (i < startOffset) {
            dayNumber = prevDays - startOffset + i + 1;
            month -= 1;
            outside = true;
        } else if (i >= startOffset + daysInMonth) {
            dayNumber = i - startOffset - daysInMonth + 1;
            month += 1;
            outside = true;
        } else {
            dayNumber = i - startOffset + 1;
        }
        if (month < 0) {
            month = 11;
            year -= 1;
        } else if (month > 11) {
            month = 0;
            year += 1;
        }
        var className = "calendar-day";
        if (outside) {
            className += " is-outside";
        }
        if (!dateInRange(year, month)) {
            html += "<button class=\"" + className + " is-disabled\" type=\"button\" disabled>" + dayNumber + "</button>";
            continue;
        }
        var value = year + "-" + padDatePart(month + 1) + "-" + padDatePart(dayNumber);
        if (value === today) {
            className += " is-today";
        }
        if (value === selected) {
            className += " is-selected";
        }
        html += "<button class=\"" + className + "\" type=\"button\" data-calendar-day=\"" + value + "\">" + dayNumber + "</button>";
    }
    return html;
}

function renderMonthPicks() {
    var html = "";
    for (var month = 0; month < 12; month++) {
        var className = "calendar-pick";
        if (month === calendarState.viewMonth) {
            className += " is-selected";
        }
        html += "<button class=\"" + className + "\" type=\"button\" data-calendar-month=\"" + month + "\">" + (month + 1) + "月</button>";
    }
    return html;
}

function renderYearPicks() {
    var html = "";
    var end = Math.min(calendarState.yearPageStart + CALENDAR_YEAR_PAGE - 1, CALENDAR_YEAR_MAX);
    for (var year = calendarState.yearPageStart; year <= end; year++) {
        var className = "calendar-pick";
        if (year === calendarState.viewYear) {
            className += " is-selected";
        }
        html += "<button class=\"" + className + "\" type=\"button\" data-calendar-year=\"" + year + "\">" + year + "</button>";
    }
    return html;
}

function setCalendarValue(value) {
    if (!calendarState.input) {
        return;
    }
    calendarState.input.value = value || "";
    refreshDateField(calendarState.input);
    if (typeof Event === "function") {
        calendarState.input.dispatchEvent(new Event("change", { bubbles: true }));
    }
}

function shiftCalendarView(step) {
    if (calendarState.panel === "year") {
        calendarState.yearPageStart += step * CALENDAR_YEAR_PAGE;
        if (calendarState.yearPageStart < CALENDAR_YEAR_MIN) {
            calendarState.yearPageStart = CALENDAR_YEAR_MIN;
        }
        if (calendarState.yearPageStart > CALENDAR_YEAR_MAX) {
            calendarState.yearPageStart = yearPageStartFor(CALENDAR_YEAR_MAX);
        }
        return;
    }
    if (calendarState.panel === "month") {
        calendarState.viewYear = clampYear(calendarState.viewYear + step);
        return;
    }
    calendarState.viewMonth += step;
    if (calendarState.viewMonth < 0) {
        calendarState.viewMonth = 11;
        calendarState.viewYear -= 1;
    } else if (calendarState.viewMonth > 11) {
        calendarState.viewMonth = 0;
        calendarState.viewYear += 1;
    }
    if (!dateInRange(calendarState.viewYear, calendarState.viewMonth)) {
        calendarState.viewYear = clampYear(calendarState.viewYear);
        if (calendarState.viewYear === CALENDAR_YEAR_MIN) {
            calendarState.viewMonth = 0;
        } else if (calendarState.viewYear === CALENDAR_YEAR_MAX) {
            calendarState.viewMonth = 11;
        }
    }
}

function onCalendarClick(event) {
    var target = event.target;
    if (target.getAttribute("data-calendar-close") === "1") {
        closeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-pick") === "year") {
        calendarState.panel = calendarState.panel === "year" ? "day" : "year";
        calendarState.yearPageStart = yearPageStartFor(calendarState.viewYear);
        renderCalendar();
        placeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-pick") === "month") {
        calendarState.panel = calendarState.panel === "month" ? "day" : "month";
        renderCalendar();
        placeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-nav")) {
        if (target.disabled) {
            return;
        }
        shiftCalendarView(Number(target.getAttribute("data-calendar-nav")));
        renderCalendar();
        placeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-year")) {
        calendarState.viewYear = clampYear(Number(target.getAttribute("data-calendar-year")));
        calendarState.panel = "day";
        renderCalendar();
        placeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-month") !== null && target.getAttribute("data-calendar-month") !== "") {
        calendarState.viewMonth = Number(target.getAttribute("data-calendar-month"));
        calendarState.panel = "day";
        renderCalendar();
        placeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-today") === "1") {
        var today = todayDateText();
        var date = parseDateText(today);
        calendarState.viewYear = date.getFullYear();
        calendarState.viewMonth = date.getMonth();
        calendarState.panel = "day";
        setCalendarValue(today);
        closeCalendar();
        return;
    }
    if (target.getAttribute("data-calendar-clear") === "1") {
        setCalendarValue("");
        closeCalendar();
        return;
    }
    var day = target.getAttribute("data-calendar-day");
    if (day) {
        setCalendarValue(day);
        closeCalendar();
    }
}
