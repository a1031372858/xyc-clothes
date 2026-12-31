package org.xyc.clothes.model.po;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 衣物单品（外套/内搭/裤子/鞋子）；软删除
 *
 * @author xuyachang
 * @date 2026-12-10
 */
@Data
@TableName("items")
public class ItemPO {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属用户 → users.id
     */
    private Long userId;

    /**
     * 分类；大写字符串：COAT/INNER/PANTS/SHOES；后续新分类同此风格
     */
    private String category;

    /**
     * 物品名称（用户自定义）
     */
    private String name;

    /**
     * 衣服编码；可空，最长 16 个字符
     */
    private String itemCode;

    /**
     * 购买价格（元）；未知可空
     */
    private BigDecimal price;

    /**
     * 购买时间
     */
    private LocalDateTime purchasedAt;

    /**
     * 可选备注
     */
    private String note;

    /**
     * 衣服图片相对路径；可空
     */
    private String imagePath;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 软删除时间；NULL=未删除
     */
    @TableLogic(value = "null", delval = "now()")
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime deletedAt;
}
