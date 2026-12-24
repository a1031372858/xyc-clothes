package org.xyc.clothes.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import org.xyc.clothes.excel.ExcelHelper;
import org.xyc.clothes.excel.LocalDateTimeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 衣服导入导出列。创建时间、更新时间只在导出时写出，导入时忽略。
 *
 * @author xuyachang
 * @date 2026-12-10
 */
@Data
@ColumnWidth(20)
public class ItemExcel {

    @ExcelProperty("衣物ID")
    private Long id;

    @ExcelProperty("手机号")
    private String phone;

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

    @ColumnWidth(40)
    @ExcelProperty("备注")
    private String note;

    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime createdAt;

    @ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
    private LocalDateTime updatedAt;

    public boolean emptyRow() {
        return id == null
                && ExcelHelper.blank(phone)
                && ExcelHelper.blank(category)
                && ExcelHelper.blank(name)
                && ExcelHelper.blank(itemCode)
                && price == null
                && purchasedAt == null
                && ExcelHelper.blank(note)
                && createdAt == null
                && updatedAt == null;
    }
}
