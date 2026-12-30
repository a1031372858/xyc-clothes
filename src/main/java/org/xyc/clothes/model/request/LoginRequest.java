package org.xyc.clothes.model.request;

import lombok.Data;

/**
 * 手机号登录请求
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Data
public class LoginRequest {

    /**
     * 登录手机号
     */
    private String phone;

    /**
     * 登录密码
     */
    private String password;
}
