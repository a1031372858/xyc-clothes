package org.xyc.clothes.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 穿衣记录列表项，价格和分类取对应衣服的当前值。
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Data
public class WearLogListVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 衣物名称
     */
    private String itemName;

    /**
     * 衣服当前分类，COAT/INNER/PANTS/SHOES
     */
    private String category;

    /**
     * 衣服当前价格（元）
     */
    private BigDecimal price;

    /**
     * 穿着发生时间
     */
    private LocalDateTime wornAt;
}
