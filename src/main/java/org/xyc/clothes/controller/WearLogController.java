package org.xyc.clothes.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.xyc.clothes.model.po.WearLogPO;
import org.xyc.clothes.model.result.ImportResult;
import org.xyc.clothes.model.result.PageResult;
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
     * 分页查询用户 1 的穿衣记录，每页 20 条。page 从 1 开始
     */
    @GetMapping("/list")
    public PageResult<WearLogPO> listWearLogs(@RequestParam(value = "page", required = false) Integer page) {
        return wearLogService.listWearLogs(page);
    }

    /**
     * 通过 Excel 导入穿衣记录；没有同名衣服时先新增衣服。穿着时间可不填，不填则记为导入时的当前时间
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importWearLogs(@RequestParam("file") MultipartFile file) {
        return wearLogService.importWearLogs(file);
    }

    /**
     * 导出用户 1 的全部穿衣记录，顺序与列表一致。第一列为从 1 开始的序号，不包含衣服 ID，穿着时间只写年月日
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
