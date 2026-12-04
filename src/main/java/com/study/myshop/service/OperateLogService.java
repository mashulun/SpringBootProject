package com.study.myshop.service;

import com.study.myshop.po.AdminPO;
import com.study.myshop.po.OperateLogPO;
import com.study.myshop.repository.OperateLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 敏感操作日志。日志写入失败不影响主业务流程。
 *
 * @author msl
 * @version 1.0
 */
@Service
public class OperateLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperateLogService.class);

    @Resource
    private OperateLogMapper operateLogMapper;

    /**
     * 记录一条操作日志
     *
     * @param module 模块名称
     * @param action 动作
     * @param detail 详情
     */
    public void record(String module, String action, String detail) {
        try {
            String operator = resolveOperator();
            OperateLogPO log = new OperateLogPO(null, operator, module, action, detail, new Date());
            operateLogMapper.insertLog(log);
        } catch (Exception e) {
            // 日志表未创建或写入失败时，只记录警告，不阻断业务
            logger.warn("写入操作日志失败: module={}, action={}, detail={}", module, action, detail, e);
        }
    }

    /**
     * 从 SecurityContext 中取当前登录账号
     */
    private String resolveOperator() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "anonymous";
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof AdminPO) {
            return ((AdminPO) principal).getAdminName();
        }
        return authentication.getName();
    }
}
