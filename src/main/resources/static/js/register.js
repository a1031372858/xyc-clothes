var form = document.getElementById("register-form");
var errorBox = document.getElementById("auth-error");

redirectIfLoggedIn();

form.addEventListener("submit", function (event) {
    event.preventDefault();
    errorBox.hidden = true;
    var data = new FormData(form);
    var password = String(data.get("password") || "");
    var confirmPassword = String(data.get("confirmPassword") || "");
    if (password !== confirmPassword) {
        errorBox.textContent = "两次密码不一致";
        errorBox.hidden = false;
        return;
    }
    requestJson("/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            phone: String(data.get("phone") || "").trim(),
            password: password,
            confirmPassword: confirmPassword
        })
    }).then(function () {
        location.href = "/wardrobe.html";
    }).catch(function (error) {
        errorBox.textContent = error.message;
        errorBox.hidden = false;
    });
});
