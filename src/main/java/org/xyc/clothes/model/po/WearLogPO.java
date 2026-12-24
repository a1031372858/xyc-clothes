package org.xyc.clothes.model.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单次穿着记录；一行一次穿着
 *
 * @author xuyachang
 * @date 2026-12-10
 */
@Data
@TableName("wear_logs")
public class WearLogPO {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 穿着归属用户 → users.id（须与物品所属用户一致）
     */
    private Long userId;

    /**
     * 被穿物品 → items.id
     */
    private Long itemId;

    /**
     * 冗余衣物名称；写入时从 items.name 拷贝
     */
    private String itemName;

    /**
     * 冗余衣服编码；写入时从 items.item_code 拷贝
     */
    private String itemCode;

    /**
     * 穿着发生时间（业务时间，可由用户指定）
     */
    private LocalDateTime wornAt;

    /**
     * 记录写入时间
     */
    private LocalDateTime createdAt;
}
