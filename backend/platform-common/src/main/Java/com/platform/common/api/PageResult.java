package com.platform.common.api;

import lombok.Getter;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 统一分页返回对象
 */
@Getter
public class PageResult<T> implements Serializable {

    /**
     * 数据列表
     */
    private final List<T> records;

    /**
     * 当前页
     */
    private final long page;

    /**
     * 每页数量
     */
    private final long size;

    /**
     * 总记录数
     */
    private final long total;

    /**
     * 总页数
     */
    private final long pages;

    public PageResult(List<T> records,
                      long page,
                      long size,
                      long total) {

        this.records = records == null ? Collections.emptyList() : records;
        this.page = page;
        this.size = size;
        this.total = total;
        this.pages = size == 0 ? 0 : (long) Math.ceil((double) total / size);
    }

}