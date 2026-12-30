package org.xyc.clothes.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.xyc.clothes.model.request.OutfitRequest;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.vo.OutfitYesterdayVO;
import org.xyc.clothes.service.OutfitService;

/**
 * @author xuyachang
 * @date 2026-12-17
 */
@RestController
@RequestMapping("/api/outfit")
@RequiredArgsConstructor
public class OutfitController {

    private final OutfitService outfitService;

    /**
     * 查询当前登录用户昨天的穿搭，供记录穿搭页复制回填。没有记录时 items 为空列表
     */
    @GetMapping("/yesterday")
    public OutfitYesterdayVO yesterday() {
        return outfitService.yesterday();
    }

    /**
     * 记录当前登录用户一天的一套穿搭。一次可提交多件衣服，每件可选已有衣服或填写新衣服。wornAt 格式为 yyyy-MM-dd
     */
    @PostMapping
    public ImportResult save(@RequestBody OutfitRequest request) {
        return outfitService.save(request);
    }
}
