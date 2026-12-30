package org.xyc.clothes.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.xyc.clothes.model.vo.MineVO;
import org.xyc.clothes.service.MineService;

/**
 * @author xuyachang
 * @date 2026-12-25
 */
@RestController
@RequestMapping("/api/mine")
@RequiredArgsConstructor
public class MineController {

    private final MineService mineService;

    /**
     * 查询当前登录用户的衣服数量、总价值、穿搭天数、开始记录日期，以及每个分类最常穿的一件衣服。category 传 COAT、INNER、PANTS、SHOES 时只筛选数量和总价值，不传则统计全部类型
     */
    @GetMapping
    public MineVO summary(@RequestParam(value = "category", required = false) String category) {
        return mineService.summary(category);
    }
}
