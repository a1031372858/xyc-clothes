package org.xyc.clothes.model.request;

import lombok.Data;

/**
 * 修改当前登录用户密码。
 *
 * @author xuyachang
 * @date 2026-12-30
 */
@Data
public class ChangePasswordRequest {

    /**
     * 当前密码
     */
    private String oldPassword;

    /**
     * 新密码
     */
    private String newPassword;

    /**
     * 确认新密码，必须与新密码一致
     */
    private String confirmPassword;
}
