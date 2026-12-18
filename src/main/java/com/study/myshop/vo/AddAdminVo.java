package com.study.myshop.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 16:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddAdminVo implements Serializable {

    private static final long serialVersionUID = 5245509024535223908L;

    /**
     *用户编号
     */
    private Integer adminId;

    /**
     * 账户名称
     */
    @NotBlank(message = "用户名不能为空")
    private String adminName;


    /**
     * 账户密码
     */
    private String adminPass;

    /**
     * 修改本人密码时填写的原密码
     */
    private String oldPass;

    /**
     * 是否显式修改角色；null/false 表示保持原角色不变
     */
    private Boolean rolesChanged;

    /**
     * 用户昵称
     */
    @NotBlank(message = "昵称不能为空")
    private String adminNickname;


    /***
     * 角色多选
     */
    private Integer[] roles;

    /**
     * 兼容旧调用方的 5 参构造：不含原密码与角色变更标记
     */
    public AddAdminVo(Integer adminId, String adminName, String adminPass,
                      String adminNickname, Integer[] roles) {
        this(adminId, adminName, adminPass, null, null, adminNickname, roles);
    }

}
