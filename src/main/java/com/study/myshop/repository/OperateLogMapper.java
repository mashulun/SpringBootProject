package com.study.myshop.repository;

import com.study.myshop.po.OperateLogPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 操作日志持久层
 *
 * @author msl
 * @version 1.0
 */
@Repository
public interface OperateLogMapper {

    /**
     * 写入一条操作日志
     */
    void insertLog(@Param("log") OperateLogPO log);
}
