package org.xyc.clothes.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.excel.LocalDateTimeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 衣服导入列。按当前登录用户新增衣服。
 *
 * @author xuyachang
 * @date 2026-12-10
 */
@Data
@ColumnWidth(20)
public class ItemExcel {

    @ExcelProperty("分类")
    private String category;

    @ExcelProperty("名称")
    private String name;

    @ExcelProperty("价格")
    private BigDecimal price;

    @ExcelProperty(value = "购买时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime purchasedAt;

    public boolean emptyRow() {
        return ExcelHelper.blank(category)
                && ExcelHelper.blank(name)
                && price == null
                && purchasedAt == null;
    }
}
