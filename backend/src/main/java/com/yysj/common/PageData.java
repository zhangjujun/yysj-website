package com.yysj.common;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页数据封装
 * @param <T> 数据类型
 */
@Data
public class PageData<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;

    /** 当前页码 */
    private long pageNum;

    /** 每页大小 */
    private long pageSize;

    /** 数据列表 */
    private List<T> list;

    public static <T> PageData<T> of(List<T> list, long total, long pageNum, long pageSize) {
        PageData<T> pageData = new PageData<>();
        pageData.setTotal(total);
        pageData.setPageNum(pageNum);
        pageData.setPageSize(pageSize);
        pageData.setList(list);
        return pageData;
    }
}
