package org.xyc.clothes.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 衣服列表项，包含穿衣次数。
 *
 * @author xuyachang
 * @date 2026-12-15
 */
@Data
public class ItemListVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 所属用户
     */
    private Long userId;

    /**
     * 分类；COAT/INNER/PANTS/SHOES
     */
    private String category;

    /**
     * 物品名称
     */
    private String name;

    /**
     * 衣服编码
     */
    private String itemCode;

    /**
     * 购买价格（元）
     */
    private BigDecimal price;

    /**
     * 购买时间
     */
    private LocalDateTime purchasedAt;

    /**
     * 备注
     */
    private String note;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 穿衣次数
     */
    private Long wearCount;
}
