package org.xyc.clothes.model.request;

import lombok.Data;

/**
 * 注册请求。手机号、密码和确认密码必填。
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Data
public class RegisterRequest {

    /**
     * 登录手机号
     */
    private String phone;

    /**
     * 登录密码
     */
    private String password;

    /**
     * 确认密码，必须与密码一致
     */
    private String confirmPassword;
}
