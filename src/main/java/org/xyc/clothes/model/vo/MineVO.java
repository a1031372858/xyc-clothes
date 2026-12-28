package org.xyc.clothes.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 我的页面统计。
 *
 * @author xuyachang
 * @date 2026-12-25
 */
@Data
public class MineVO {

    /**
     * 衣服数量
     */
    private Integer itemCount;

    /**
     * 有价格的衣服总价值
     */
    private BigDecimal totalValue;

    /**
     * 有穿衣记录的天数
     */
    private Integer wearDays;

    /**
     * 最早穿着日期，格式 yyyy-MM-dd；没有记录时为空
     */
    private String firstWornDate;

    /**
     * 每个分类最常穿的一件衣服
     */
    private List<FavoriteItemVO> favorites;
}
