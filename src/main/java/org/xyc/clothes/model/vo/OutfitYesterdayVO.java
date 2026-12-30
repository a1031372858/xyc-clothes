package org.xyc.clothes.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 当前登录用户昨天的穿搭，供记录穿搭页复制回填。
 *
 * @author xuyachang
 * @date 2026-12-30
 */
@Data
public class OutfitYesterdayVO {

    /**
     * 昨天日期，yyyy-MM-dd
     */
    private String wornDate;

    /**
     * 昨天穿过的衣服，按外套、内搭、裤子、鞋子排序
     */
    private List<OutfitYesterdayPieceVO> items;
}
