package com.novel.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private List<T> records;
    private List<T> list;
    private long total;
    private int page;
    private int size;
    private int totalPages;
    private boolean hasMore;

    public PageResult(List<T> list, long total, int page, int size) {
        this.list = list;
        this.records = list;
        this.total = total;
        this.page = page;
        this.size = size;
        this.totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        this.hasMore = (long) page * size < total;
    }

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        return new PageResult<>(list, total, page, size);
    }

    public void setList(List<T> list) {
        this.list = list;
        this.records = list;
    }

    public void setRecords(List<T> records) {
        this.records = records;
        this.list = records;
    }
}
