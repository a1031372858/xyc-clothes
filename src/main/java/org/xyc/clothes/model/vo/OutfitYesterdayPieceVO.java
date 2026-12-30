package org.xyc.clothes.model.vo;

import lombok.Data;

/**
 * 昨日穿搭中的一件衣服，供记录穿搭页回填。
 *
 * @author xuyachang
 * @date 2026-12-30
 */
@Data
public class OutfitYesterdayPieceVO {

    /**
     * 衣服主键；衣服已删除时仍返回原 ID
     */
    private Long itemId;

    /**
     * 衣服当前分类，COAT/INNER/PANTS/SHOES；衣服已不存在时可能为空
     */
    private String category;

    /**
     * 穿着当时记下的衣服名称
     */
    private String itemName;

    /**
     * 衣服是否已删除或不属于当前用户
     */
    private Boolean deleted;
}
