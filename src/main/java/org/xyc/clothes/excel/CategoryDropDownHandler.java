package org.xyc.clothes.excel;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;

/**
 * 给分类列加上中文下拉。
 *
 * @author xuyachang
 * @date 2026-12-11
 */
public class CategoryDropDownHandler implements SheetWriteHandler {

    private static final int FIRST_DATA_ROW = 1;

    private static final int LAST_DATA_ROW = 500;

    private final int columnIndex;

    public CategoryDropDownHandler(int columnIndex) {
        this.columnIndex = columnIndex;
    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createExplicitListConstraint(ItemCategory.labels());
        CellRangeAddressList range = new CellRangeAddressList(FIRST_DATA_ROW, LAST_DATA_ROW, columnIndex, columnIndex);
        DataValidation validation = helper.createValidation(constraint, range);
        validation.setShowErrorBox(true);
        validation.createErrorBox("分类", "请选择 外套、内搭、裤子、鞋子");
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
        }
        sheet.addValidationData(validation);
    }
}
