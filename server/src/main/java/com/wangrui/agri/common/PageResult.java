package com.wangrui.agri.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 分页响应结构，与前端 mock 服务的 list/total/page/pageSize 约定一致
 */
@Data
public class PageResult<T> {

    private List<T> list;
    private long total;
    private int page;
    private int pageSize;

    /** 兼容走查清单约定的 records 字段，与 list 保持一致 */
    @JsonProperty("records")
    public List<T> getRecords() {
        return list;
    }

    public static <T> PageResult<T> of(List<T> list, long total, int page, int pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setList(list == null ? Collections.emptyList() : list);
        result.setTotal(total);
        result.setPage(page);
        result.setPageSize(pageSize);
        return result;
    }

    public static <T> PageResult<T> empty(int page, int pageSize) {
        return of(Collections.emptyList(), 0, page, pageSize);
    }
}
