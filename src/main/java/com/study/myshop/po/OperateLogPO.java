package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志表 operate_log 对应实体
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperateLogPO implements Serializable {

    private static final long serialVersionUID = -9038471650293847561L;

    private Integer logId;

    /**
     * 操作人账号
     */
    private String operator;

    /**
     * 模块：员工管理/角色管理
     */
    private String module;

    /**
     * 动作：新增/修改/删除
     */
    private String action;

    /**
     * 操作详情
     */
    private String detail;

    /**
     * 操作时间
     */
    private Date operateTime;
}
