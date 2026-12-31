var profileForm = document.getElementById("profile-form");
var profileResult = document.getElementById("profile-result");

enhanceDateField(profileForm.elements.namedItem("birthday"), {
    allowClear: true,
    placeholder: "选择生日"
});

function fillProfile(user) {
    profileForm.elements.namedItem("phone").value = user && user.phone ? user.phone : "";
    profileForm.elements.namedItem("nickname").value = user && user.nickname ? user.nickname : "";
    var gender = profileForm.elements.namedItem("gender");
    gender.value = user && user.gender ? user.gender : "";
    refreshSelect(gender);
    var birthday = profileForm.elements.namedItem("birthday");
    birthday.value = user && user.birthday ? user.birthday : "";
    refreshDateField(birthday);
}

function saveProfile() {
    var nickname = String(profileForm.elements.namedItem("nickname").value || "").trim();
    if (!nickname) {
        showResult(profileResult, "昵称不能为空", null, true);
        return;
    }
    if (nickname.length > 6) {
        showResult(profileResult, "昵称不能超过6个字", null, true);
        return;
    }
    var birthday = String(profileForm.elements.namedItem("birthday").value || "").trim();
    return requestJson("/api/auth/profile", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            nickname: nickname,
            gender: String(profileForm.elements.namedItem("gender").value || "").trim() || null,
            birthday: birthday || null
        })
    }).then(function (user) {
        fillProfile(user);
        renderUserBar(user);
        showResult(profileResult, "个人信息已保存", null, false);
    }).catch(function (error) {
        showResult(profileResult, error.message, null, true);
    });
}

profileForm.addEventListener("submit", function (event) {
    event.preventDefault();
    saveProfile();
});

requireLogin().then(fillProfile);
