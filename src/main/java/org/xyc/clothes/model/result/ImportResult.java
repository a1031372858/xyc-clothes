package org.xyc.clothes.model.result;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xuyachang
 * @date 2026-12-10
 */
@Data
public class ImportResult {

    private int successCount;

    private List<String> errors = new ArrayList<String>();
}
