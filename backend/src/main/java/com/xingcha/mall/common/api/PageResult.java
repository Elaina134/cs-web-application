package com.xingcha.mall.common.api;

import java.util.List;

/**
 * 分页结果。
 *
 * @param <T> 列表元素类型
 */
public record PageResult<T>(List<T> list, long total, int page, int size) {
}
