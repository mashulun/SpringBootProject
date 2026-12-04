package com.study.myshop.util;

/**
 * 分页计算工具，员工和角色共用
 *
 * @author msl
 * @version 1.0
 */
public final class PageUtil {

    private PageUtil() {
    }

    /**
     * 根据总记录数和每页条数计算总页数，0条时至少1页
     */
    public static int getAllPage(int count, int pageSize) {
        if (pageSize < 1) {
            pageSize = 1;
        }
        return count == 0 ? 1 : (count / pageSize + (count % pageSize > 0 ? 1 : 0));
    }

    /**
     * 修正页码：null、负数、0按第一页处理；超过总页数取最后一页
     */
    public static int normalizePage(Integer page, int allPage) {
        int current = (page == null || page < 1) ? 1 : page;
        if (current > allPage) {
            current = allPage;
        }
        return current;
    }

    /**
     * 计算 limit 的起始行
     */
    public static int getOffset(int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        return (page - 1) * pageSize;
    }
}
