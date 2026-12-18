package com.study.myshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用分页结果，替代原来散落各处的 Map&lt;String,Object&gt;
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 3859201738461029384L;

    /**
     * 当前页数据
     */
    private List<T> list = new ArrayList<>();

    /**
     * 当前页码
     */
    private int page = 1;

    /**
     * 总页数
     */
    private int allPage = 1;

    /**
     * 每页条数
     */
    private int pageSize = 20;

    /**
     * 检索关键字
     */
    private String keyWords;
}
