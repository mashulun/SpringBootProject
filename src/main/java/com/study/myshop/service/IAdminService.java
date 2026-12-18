package com.study.myshop.service;

import com.study.myshop.po.AdminPO;
import com.study.myshop.vo.AddAdminVo;
import com.study.myshop.vo.AdminVo;
import com.study.myshop.vo.PageResult;

import java.util.List;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 10:26
 */
public interface IAdminService {


    /***
     * 获取员工的数据数量- 支持keyWords
     * @param keyWords 检索关键字
     * @return 数量
     */
    Integer getAdminCount(String keyWords);

    /**
     * 获取员工列表 -支持keyWords
     * @param keyWords 检索关键字
     * @param page 页数
     * @param rows 行数
     * @return 员工列表
     */
    List<AdminPO> getAdminList(String keyWords,Integer page,Integer rows);


    /***
     * 删除用户
     * @param id  用户id
     * @return boolean
     */
    Boolean removeAdminByAdminId(Integer id);


    /**
     * 添加用户信息(增加权限)
     * @param adminVo  adminVo
     */
    void addAdminInfo(AddAdminVo adminVo);


    /****
     * 获取用户信息
     * @param adminId 用户id
     * @return AdminVo
     */
    AdminVo getAdmin(Integer adminId);

    /***
     * 校验原密码
     * @param adminId 用户id
     * @param rawPassword 明文密码
     * @return 是否匹配
     */
    boolean checkAdminPassword(Integer adminId, String rawPassword);


    /***
     * 修改用户信息和角色信息
     * @param adminVo adminVo
     */
    void putAdminByAdminVo(AddAdminVo adminVo);


    /***
     * 获取分页数据
     * @param keyWords 检索关键字
     * @param page 当前页码
     * @return 分页结果
     */
    PageResult<AdminPO> getAdminPageData(String keyWords, Integer page);

}
