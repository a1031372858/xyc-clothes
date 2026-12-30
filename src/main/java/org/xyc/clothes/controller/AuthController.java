package org.xyc.clothes.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.xyc.clothes.model.request.ChangePasswordRequest;
import org.xyc.clothes.model.request.LoginRequest;
import org.xyc.clothes.model.request.ProfileRequest;
import org.xyc.clothes.model.request.RegisterRequest;
import org.xyc.clothes.model.vo.AuthUserVO;
import org.xyc.clothes.service.AuthService;

import javax.servlet.http.HttpServletRequest;

/**
 * 注册、登录和当前用户
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 注册新用户。手机号、密码和确认密码必填，两次密码必须一致。昵称自动生成。注册成功后自动登录
     */
    @PostMapping("/register")
    public AuthUserVO register(@RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        return authService.register(request, httpRequest);
    }

    /**
     * 使用手机号和密码登录
     */
    @PostMapping("/login")
    public AuthUserVO login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return authService.login(request, httpRequest);
    }

    /**
     * 查询当前登录用户
     */
    @GetMapping("/me")
    public AuthUserVO me() {
        return authService.current();
    }

    /**
     * 保存当前登录用户的昵称、性别和生日。昵称必填且不能超过6个字，性别和生日可空
     */
    @PutMapping("/profile")
    public AuthUserVO updateProfile(@RequestBody ProfileRequest request, HttpServletRequest httpRequest) {
        return authService.updateProfile(request, httpRequest);
    }

    /**
     * 修改当前登录用户密码。需提供当前密码，新密码 6 到 64 位，两次新密码必须一致
     */
    @PostMapping("/password")
    public AuthUserVO changePassword(@RequestBody ChangePasswordRequest request, HttpServletRequest httpRequest) {
        return authService.changePassword(request, httpRequest);
    }
}
