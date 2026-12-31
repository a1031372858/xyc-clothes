package org.xyc.clothes.excel;

import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.Row;

/**
 * 衣服导出时把数据行加高，方便查看图片。
 *
 * @author xuyachang
 * @date 2026-12-31
 */
public class ItemExportImageHandler implements RowWriteHandler {

    @Override
    public void afterRowDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Row row,
                                Integer relativeRowIndex, Boolean isHead) {
        if (Boolean.TRUE.equals(isHead) || row == null) {
            return;
        }
        row.setHeightInPoints(78);
    }
}
