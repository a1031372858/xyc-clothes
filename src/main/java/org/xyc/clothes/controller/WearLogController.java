package org.xyc.clothes.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.result.PageResult;
import org.xyc.clothes.model.vo.WearLogDayVO;
import org.xyc.clothes.service.WearLogService;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@RestController
@RequestMapping("/api/wear-log")
@RequiredArgsConstructor
public class WearLogController {

    private final WearLogService wearLogService;

    /**
     * 按天分页查询当前登录用户的穿衣记录，每页 7 天。每天带当天衣服及当前价格。wornDate 传 yyyy-MM-dd 时只返回这一天，格式不对时返回空列表。page 从 1 开始
     */
    @GetMapping("/list")
    public PageResult<WearLogDayVO> listWearLogs(@RequestParam(value = "page", required = false) Integer page,
                                                 @RequestParam(value = "wornDate", required = false) String wornDate) {
        return wearLogService.listWearLogs(page, wornDate);
    }

    /**
     * 通过 Excel 导入穿衣记录；没有同名衣服时先新增衣服。穿着时间可不填，不填则记为导入时的当前时间
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importWearLogs(@RequestParam("file") MultipartFile file) {
        return wearLogService.importWearLogs(file);
    }

    /**
     * 导出当前登录用户的全部穿衣记录，顺序与列表一致。第一列为从 1 开始的序号，不包含衣服 ID，价格为衣服当前价格，穿着时间只写年月日
     */
    @GetMapping("/export")
    public void exportWearLogs(HttpServletResponse response) throws IOException {
        wearLogService.exportWearLogs(response);
    }

    /**
     * 下载穿衣记录导入模板
     */
    @GetMapping("/import-template")
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        wearLogService.downloadImportTemplate(response);
    }
}
