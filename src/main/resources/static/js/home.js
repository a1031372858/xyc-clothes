function renderHomeActions(loggedIn) {
    var top = document.getElementById("home-top-actions");
    var hero = document.getElementById("home-hero-actions");
    if (loggedIn) {
        top.innerHTML = "<a class=\"button\" href=\"/wardrobe.html\">进入衣橱</a>";
        hero.innerHTML = "<a class=\"button\" href=\"/wardrobe.html\">进入衣橱</a>";
        return;
    }
    top.innerHTML = "<a class=\"button secondary\" href=\"/login.html\">登录</a>"
        + "<a class=\"button\" href=\"/register.html\">注册</a>";
    hero.innerHTML = "<a class=\"button\" href=\"/login.html\">去登录</a>"
        + "<a class=\"button secondary\" href=\"/register.html\">去注册</a>";
}

requestJson("/api/auth/me").then(function () {
    renderHomeActions(true);
}).catch(function () {
    renderHomeActions(false);
});
