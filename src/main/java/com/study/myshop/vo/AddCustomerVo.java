package com.study.myshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 客户新增/修改表单VO
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddCustomerVo implements Serializable {

    private static final long serialVersionUID = -1029384756102938475L;

    private Integer customerId;

    /**
     * 客户姓名，必填
     */
    @NotBlank(message = "客户姓名不能为空")
    private String customerName;

    private String customerPhone;

    private String customerEmail;

    private String customerAddress;

    /**
     * 客户形象图片地址
     */
    private String customerAvatar;

    /**
     * 状态：1正常 0停用
     */
    private Integer customerStatus;
}
