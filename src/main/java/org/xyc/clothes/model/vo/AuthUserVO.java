package org.xyc.clothes.model.vo;

import lombok.Data;

/**
 * 当前登录用户信息，不含密码
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Data
public class AuthUserVO {

    /**
     * 用户 ID
     */
    private Long id;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 性别
     */
    private String gender;

    /**
     * 生日，yyyy-MM-dd
     */
    private String birthday;
}
