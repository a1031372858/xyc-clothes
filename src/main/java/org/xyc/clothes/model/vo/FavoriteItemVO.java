package org.xyc.clothes.model.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 某一分类里最常穿的一件衣服。
 *
 * @author xuyachang
 * @date 2026-12-25
 */
@Data
public class FavoriteItemVO {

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
     * 穿衣次数
     */
    private Long wearCount;
}
