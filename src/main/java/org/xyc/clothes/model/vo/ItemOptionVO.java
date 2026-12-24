package org.xyc.clothes.model.vo;

import lombok.Data;

/**
 * 穿搭下拉列表中的一件衣服。
 *
 * @author xuyachang
 * @date 2026-12-17
 */
@Data
public class ItemOptionVO {

    /**
     * 主键
     */
    private Long id;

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
}
