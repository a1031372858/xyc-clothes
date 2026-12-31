package org.xyc.clothes.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
public final class ExcelHelper {

    private static final DateTimeFormatter DOWNLOAD_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private ExcelHelper() {
    }

    public static boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String checkFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "请上传 Excel 文件";
        }
        String name = file.getOriginalFilename();
        if (name == null) {
            return "只支持 .xls 或 .xlsx 文件";
        }
        String lower = name.toLowerCase();
        if (!(lower.endsWith(".xlsx") || lower.endsWith(".xls"))) {
            return "只支持 .xls 或 .xlsx 文件";
        }
        return null;
    }

    public static <T> List<T> read(MultipartFile file, Class<T> head) throws IOException {
        return EasyExcel.read(file.getInputStream())
                .head(head)
                .sheet()
                .doReadSync();
    }

    public static void write(HttpServletResponse response, String fileName, Class<?> head, List<?> data) throws IOException {
        write(response, fileName, head, data, null, null);
    }

    public static void write(HttpServletResponse response, String fileName, Class<?> head, List<?> data,
                             Collection<String> excludeFields, SheetWriteHandler handler) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String downloadName = fileName + LocalDateTime.now().format(DOWNLOAD_TIME);
        String encoded = URLEncoder.encode(downloadName + ".xlsx", "UTF-8").replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encoded);
        write(response, fileName, head, data, excludeFields, handler, null);
    }

    public static void write(HttpServletResponse response, String fileName, Class<?> head, List<?> data,
                             Collection<String> excludeFields, SheetWriteHandler handler,
                             RowWriteHandler rowHandler) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String downloadName = fileName + LocalDateTime.now().format(DOWNLOAD_TIME);
        String encoded = URLEncoder.encode(downloadName + ".xlsx", "UTF-8").replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encoded);
        ExcelWriterBuilder builder = EasyExcel.write(response.getOutputStream(), head);
        if (excludeFields != null && !excludeFields.isEmpty()) {
            builder.excludeColumnFieldNames(excludeFields);
        }
        if (handler != null) {
            builder.registerWriteHandler(handler);
        }
        if (rowHandler != null) {
            builder.registerWriteHandler(rowHandler);
        }
        builder.sheet(fileName).doWrite(data);
    }

    public static String readError(Exception exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof ExcelDataConvertException) {
                ExcelDataConvertException convertException = (ExcelDataConvertException) current;
                String detail = convertException.getCause() == null ? null : convertException.getCause().getMessage();
                if (detail != null && !detail.trim().isEmpty()) {
                    return "第" + (convertException.getRowIndex() + 1) + "行：" + detail;
                }
                return "第" + (convertException.getRowIndex() + 1) + "行：格式不正确，时间请使用 yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss，数字列请填数字";
            }
            current = current.getCause();
        }
        return "读取 Excel 失败";
    }
}
