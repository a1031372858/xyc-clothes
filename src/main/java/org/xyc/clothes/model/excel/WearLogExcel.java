package org.xyc.clothes.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.excel.LocalDateTimeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 穿衣记录导入列。按衣服名称查找；没有则先新增衣服，再写穿衣记录。
 *
 * @author xuyachang
 * @date 2026-12-14
 */
@Data
@ColumnWidth(20)
public class WearLogExcel {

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

    @ExcelProperty(value = "穿着时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime wornAt;

    public boolean emptyRow() {
        return ExcelHelper.blank(category)
                && ExcelHelper.blank(name)
                && ExcelHelper.blank(itemCode)
                && price == null
                && purchasedAt == null
                && wornAt == null;
    }
}
