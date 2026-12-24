package org.xyc.clothes.model.result;

import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 列表分页结果。每页固定 20 条。
 *
 * @author xuyachang
 * @date 2026-12-17
 */
@Data
public class PageResult<T> {

    public static final int PAGE_SIZE = 20;

    private long total;

    private int page;

    private int pageSize;

    private List<T> records;

    public static <T> PageResult<T> of(List<T> all, Integer page) {
        int current = page == null || page < 1 ? 1 : page;
        List<T> source = all == null ? Collections.<T>emptyList() : all;
        long from = (long) (current - 1) * PAGE_SIZE;
        List<T> pageRecords;
        if (from >= source.size()) {
            pageRecords = Collections.emptyList();
        } else {
            int to = (int) Math.min(from + PAGE_SIZE, source.size());
            pageRecords = new ArrayList<T>(source.subList((int) from, to));
        }
        PageResult<T> result = new PageResult<T>();
        result.setTotal(source.size());
        result.setPage(current);
        result.setPageSize(PAGE_SIZE);
        result.setRecords(pageRecords);
        return result;
    }
}
