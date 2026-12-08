package com.study.myshop.exception;

/**
 * 新增员工失败异常。
 * 保留原有类名以兼容既有代码，改为运行时异常并支持携带错误信息。
 *
 * @author msl
 * @version 1.0
 */
public class AddAdminException extends RuntimeException {

    private static final long serialVersionUID = 3920184756102938475L;

    public AddAdminException() {
        super("添加员工失败");
    }

    public AddAdminException(String message) {
        super(message);
    }

    public AddAdminException(String message, Throwable cause) {
        super(message, cause);
    }
}
