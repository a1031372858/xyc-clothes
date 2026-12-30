package org.xyc.clothes.model.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户账号（手机号登录）
 *
 * @author xuyachang
 * @date 2026-12-10
 */
@Data
@TableName("users")
public class UserPO {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 登录手机号；全局唯一
     */
    private String phone;

    /**
     * 密码哈希（应用层写入哈希，禁止明文）
     */
    private String passwordHash;

    /**
     * 可选邮箱；有值时全局唯一
     */
    private String email;

    /**
     * 展示名，页面上作为昵称
     */
    private String displayName;

    /**
     * 性别；可选 MALE/FEMALE/OTHER
     */
    private String gender;

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
