package com.aidrama.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结构.
 *
 * @param <T> 记录类型
 */
@Data
public class PageResponse<T> implements Serializable {

    private List<T> records;
    private long total;
    private long page;
    private long size;

    public static <T> PageResponse<T> of(List<T> records, long total, long page, long size) {
        PageResponse<T> resp = new PageResponse<>();
        resp.setRecords(records);
        resp.setTotal(total);
        resp.setPage(page);
        resp.setSize(size);
        return resp;
    }
}
