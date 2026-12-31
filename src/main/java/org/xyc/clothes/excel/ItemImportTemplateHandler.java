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
 * 衣服导入模板：分类中文下拉，各列选中时显示填写提示。
 *
 * @author xuyachang
 * @date 2026-12-31
 */
public class ItemImportTemplateHandler implements SheetWriteHandler {

    private static final int FIRST_DATA_ROW = 1;

    private static final int LAST_DATA_ROW = 500;

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Sheet sheet = writeSheetHolder.getSheet();
        addCategoryValidation(sheet);
        addPrompt(sheet, 1, "名称", "必填");
        addPrompt(sheet, 2, "价格", "可空，最多两位小数");
        addPrompt(sheet, 3, "购买时间", "可空，填 yyyy-MM-dd，也可以带时分秒");
    }

    private void addCategoryValidation(Sheet sheet) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createExplicitListConstraint(ItemCategory.labels());
        CellRangeAddressList range = new CellRangeAddressList(FIRST_DATA_ROW, LAST_DATA_ROW, 0, 0);
        DataValidation validation = helper.createValidation(constraint, range);
        validation.setShowErrorBox(true);
        validation.createErrorBox("分类", "请选择 外套、内搭、裤子、鞋子");
        validation.setShowPromptBox(true);
        validation.createPromptBox("分类", "必填，请选择外套、内搭、裤子、鞋子");
        if (validation instanceof XSSFDataValidation) {
            validation.setSuppressDropDownArrow(true);
        }
        sheet.addValidationData(validation);
    }

    private void addPrompt(Sheet sheet, int columnIndex, String title, String prompt) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createCustomConstraint("TRUE");
        CellRangeAddressList range = new CellRangeAddressList(FIRST_DATA_ROW, LAST_DATA_ROW, columnIndex, columnIndex);
        DataValidation validation = helper.createValidation(constraint, range);
        validation.setShowErrorBox(false);
        validation.setShowPromptBox(true);
        validation.createPromptBox(title, prompt);
        sheet.addValidationData(validation);
    }
}
