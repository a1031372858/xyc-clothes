var passwordForm = document.getElementById("password-form");
var passwordResult = document.getElementById("password-result");

function savePassword() {
    var oldPassword = String(passwordForm.elements.namedItem("oldPassword").value || "");
    var newPassword = String(passwordForm.elements.namedItem("newPassword").value || "");
    var confirmPassword = String(passwordForm.elements.namedItem("confirmPassword").value || "");
    if (!oldPassword) {
        showResult(passwordResult, "请输入当前密码", null, true);
        return;
    }
    if (!newPassword) {
        showResult(passwordResult, "密码不能为空", null, true);
        return;
    }
    if (newPassword.length < 6) {
        showResult(passwordResult, "密码不能少于6位", null, true);
        return;
    }
    if (newPassword.length > 64) {
        showResult(passwordResult, "密码不能超过64位", null, true);
        return;
    }
    if (!confirmPassword) {
        showResult(passwordResult, "请再次输入密码", null, true);
        return;
    }
    if (newPassword !== confirmPassword) {
        showResult(passwordResult, "两次密码不一致", null, true);
        return;
    }
    return requestJson("/api/auth/password", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            oldPassword: oldPassword,
            newPassword: newPassword,
            confirmPassword: confirmPassword
        })
    }).then(function () {
        passwordForm.reset();
        showResult(passwordResult, "密码已修改", null, false);
    }).catch(function (error) {
        showResult(passwordResult, error.message, null, true);
    });
}

passwordForm.addEventListener("submit", function (event) {
    event.preventDefault();
    savePassword();
});

requireLogin();
