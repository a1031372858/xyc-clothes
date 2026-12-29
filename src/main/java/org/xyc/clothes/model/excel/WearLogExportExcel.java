package org.xyc.clothes.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import org.xyc.clothes.excel.LocalDateTimeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 穿衣记录导出列。
 *
 * @author xuyachang
 * @date 2026-12-14
 */
@Data
@ColumnWidth(20)
public class WearLogExportExcel {

    @ExcelProperty("序号")
    private Integer seq;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("衣物名称")
    private String itemName;

    @ExcelProperty("价格")
    private BigDecimal price;

    @ExcelProperty("穿着时间")
    private String wornAt;

    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime createdAt;
}
