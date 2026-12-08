package com.study.myshop.exception;

/**
 * 业务异常：用于可预期的业务规则拒绝，例如内置角色禁止删除、角色仍被员工使用等。
 * 这类异常不需要打印完整堆栈，由全局异常处理中心转成友好提示。
 *
 * @author msl
 * @version 1.0
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 6192837465019283746L;

    /**
     * 业务错误码，便于日志检索
     */
    private final String code;

    public BusinessException(String message) {
        this("BUSINESS_ERROR", message);
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
