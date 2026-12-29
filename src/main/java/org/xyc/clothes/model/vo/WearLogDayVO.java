package org.xyc.clothes.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 某一天的穿衣记录，衣服按当天穿着顺序排列。
 *
 * @author xuyachang
 * @date 2026-12-29
 */
@Data
public class WearLogDayVO {

    /**
     * 穿着日期，yyyy-MM-dd
     */
    private String wornDate;

    /**
     * 当天穿过的衣服
     */
    private List<WearLogListVO> items;
}
