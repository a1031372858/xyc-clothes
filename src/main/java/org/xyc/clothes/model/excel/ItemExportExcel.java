package org.xyc.clothes.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import org.xyc.clothes.excel.LocalDateTimeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 衣服查询结果导出列。
 *
 * @author xuyachang
 * @date 2026-12-15
 */
@Data
@ColumnWidth(20)
public class ItemExportExcel {

    @ExcelProperty("序号")
    private Integer seq;

    @ExcelProperty("分类")
    private String category;

    @ExcelProperty("名称")
    private String name;

    @ExcelProperty("衣服编码")
    private String itemCode;

    @ExcelProperty("价格")
    private BigDecimal price;

    @ExcelProperty(value = "购买时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime purchasedAt;

    @ExcelProperty("穿衣次数")
    private Long wearCount;
}
