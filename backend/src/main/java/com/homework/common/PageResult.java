package com.homework.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果封装类
 * <p>
 * 用于统一封装分页查询的返回结果，包含分页元数据和数据列表。
 * 配合 PageHelper 分页插件使用，将分页信息和查询结果一起返回给前端。
 * 前端可以根据 total 计算总页数，根据 pageNum 和 pageSize 展示分页导航。
 * </p>
 *
 * @param <T> 列表中元素的泛型类型
 * @author homework
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** 总记录数：满足查询条件的数据总条数 */
    private long total;

    /** 数据列表：当前页的数据集合 */
    private List<T> list;

    /** 当前页码：从 1 开始 */
    private int pageNum;

    /** 每页显示条数 */
    private int pageSize;
}
