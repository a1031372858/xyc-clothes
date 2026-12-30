package org.xyc.clothes.model.request;

import lombok.Data;

/**
 * 保存当前登录用户的昵称、性别和生日。
 *
 * @author xuyachang
 * @date 2026-12-30
 */
@Data
public class ProfileRequest {

    /**
     * 昵称，必填
     */
    private String nickname;

    /**
     * 性别，可选 MALE/FEMALE/OTHER；空表示不填
     */
    private String gender;

    /**
     * 生日，yyyy-MM-dd；空表示不填
     */
    private String birthday;
}
