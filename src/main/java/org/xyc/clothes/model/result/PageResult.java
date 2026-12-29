package org.xyc.clothes.model.result;

import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 列表分页结果。默认每页 20 条，也可指定每页条数。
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
        return of(all, page, PAGE_SIZE);
    }

    public static <T> PageResult<T> of(List<T> all, Integer page, int pageSize) {
        int size = pageSize < 1 ? PAGE_SIZE : pageSize;
        int current = page == null || page < 1 ? 1 : page;
        List<T> source = all == null ? Collections.<T>emptyList() : all;
        long from = (long) (current - 1) * size;
        List<T> pageRecords;
        if (from >= source.size()) {
            pageRecords = Collections.emptyList();
        } else {
            int to = (int) Math.min(from + size, source.size());
            pageRecords = new ArrayList<T>(source.subList((int) from, to));
        }
        PageResult<T> result = new PageResult<T>();
        result.setTotal(source.size());
        result.setPage(current);
        result.setPageSize(size);
        result.setRecords(pageRecords);
        return result;
    }
}
