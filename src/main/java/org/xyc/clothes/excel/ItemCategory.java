package org.xyc.clothes.excel;

import org.xyc.clothes.common.constant.ItemCategoryConstant;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 衣服分类。表格用中文，库里存编码。
 *
 * @author xuyachang
 * @date 2026-12-11
 */
public final class ItemCategory {

    private static final Map<String, String> LABEL_TO_CODE;

    private static final Map<String, String> CODE_TO_LABEL;

    static {
        Map<String, String> labelToCode = new LinkedHashMap<String, String>();
        labelToCode.put("外套", ItemCategoryConstant.COAT);
        labelToCode.put("内搭", ItemCategoryConstant.INNER);
        labelToCode.put("裤子", ItemCategoryConstant.PANTS);
        labelToCode.put("鞋子", ItemCategoryConstant.SHOES);
        LABEL_TO_CODE = Collections.unmodifiableMap(labelToCode);
        Map<String, String> codeToLabel = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> entry : labelToCode.entrySet()) {
            codeToLabel.put(entry.getValue(), entry.getKey());
        }
        CODE_TO_LABEL = Collections.unmodifiableMap(codeToLabel);
    }

    private ItemCategory() {
    }

    public static String toCode(String label) {
        if (label == null) {
            return null;
        }
        return LABEL_TO_CODE.get(label);
    }

    public static String toLabel(String code) {
        if (code == null) {
            return null;
        }
        return CODE_TO_LABEL.get(code);
    }

    public static String[] labels() {
        return LABEL_TO_CODE.keySet().toArray(new String[0]);
    }
}
