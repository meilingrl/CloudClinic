package com.neusoft.cloudclinic.common.api;

import java.util.List;

public class PageResult<T> {

    private List<T> items;
    private int page;
    private int size;
    private long total;

    private PageResult(List<T> items, int page, int size, long total) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.total = total;
    }

    public static <T> PageResult<T> of(List<T> items, long total, int page, int size) {
        return new PageResult<>(items == null ? List.of() : items, Math.max(page, 1), Math.max(size, 1), Math.max(total, 0));
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }
}
