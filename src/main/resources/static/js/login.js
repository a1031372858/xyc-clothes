var form = document.getElementById("login-form");
var errorBox = document.getElementById("auth-error");

redirectIfLoggedIn();

form.addEventListener("submit", function (event) {
    event.preventDefault();
    errorBox.hidden = true;
    var data = new FormData(form);
    requestJson("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            phone: String(data.get("phone") || "").trim(),
            password: String(data.get("password") || "")
        })
    }).then(function () {
        location.href = "/wardrobe.html";
    }).catch(function (error) {
        errorBox.textContent = error.message;
        errorBox.hidden = false;
    });
});
