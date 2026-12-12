package com.yichen.rag.common.api;

import java.util.List;

/**
 * 分页结果。
 *
 * <p>list 为当前页数据，total 为满足条件的总数。页码从 1 开始。
 */
public record PageResult<T>(List<T> list, int page, int size, long total) {

    public static <T> PageResult<T> of(List<T> list, int page, int size, long total) {
        return new PageResult<>(list == null ? List.of() : list, page, size, total);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), page, size, 0);
    }
}
