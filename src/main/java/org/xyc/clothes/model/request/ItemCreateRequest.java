package org.xyc.clothes.model.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 衣橱页新增一件衣服。分类和名称必填，价格和购买时间可空。
 *
 * @author xuyachang
 * @date 2026-12-31
 */
@Data
public class ItemCreateRequest {

    /**
     * 分类：COAT、INNER、PANTS、SHOES
     */
    private String category;

    /**
     * 衣服名称
     */
    private String name;

    /**
     * 购买价格，可空
     */
    private BigDecimal price;

    /**
     * 购买时间，yyyy-MM-dd，也可带时分秒；可空
     */
    private String purchasedAt;
}
