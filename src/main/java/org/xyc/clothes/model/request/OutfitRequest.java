package org.xyc.clothes.model.request;

import lombok.Data;

import java.util.List;

/**
 * 一次提交的一套穿搭。
 *
 * @author xuyachang
 * @date 2026-12-17
 */
@Data
public class OutfitRequest {

    /**
     * 穿着日期，格式 yyyy-MM-dd
     */
    private String wornAt;

    /**
     * 这一套里的衣服
     */
    private List<OutfitPieceRequest> items;
}
