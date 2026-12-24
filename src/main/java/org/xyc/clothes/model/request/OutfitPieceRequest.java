package org.xyc.clothes.model.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 一套穿搭中的一件衣服。有 itemId 时表示选择已有衣服。
 *
 * @author xuyachang
 * @date 2026-12-17
 */
@Data
public class OutfitPieceRequest {

    /**
     * 已有衣服 ID
     */
    private Long itemId;

    /**
     * 新衣服分类：COAT、INNER、PANTS、SHOES
     */
    private String category;

    /**
     * 新衣服名称
     */
    private String name;

    /**
     * 新衣服编码
     */
    private String itemCode;

    /**
     * 新衣服价格
     */
    private BigDecimal price;

    /**
     * 新衣服购买时间，格式 yyyy-MM-dd，也可带时分秒
     */
    private String purchasedAt;
}
