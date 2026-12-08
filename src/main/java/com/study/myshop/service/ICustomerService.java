package com.study.myshop.service;

import com.study.myshop.po.CustomerPO;
import com.study.myshop.vo.AddCustomerVo;
import com.study.myshop.vo.PageResult;

/**
 * 客户信息服务接口。
 *
 * <p>只声明业务能力，具体实现见 CustomerServiceImpl。
 * 所有写操作由实现类加事务，接口本身不承载 Spring 的事务语义。</p>
 *
 * @author msl
 * @version 1.0
 */
public interface ICustomerService {

    /**
     * 按关键字分页查询客户。
     *
     * @param keyWords 客户姓名或电话关键字，可为空
     * @param page     当前页码
     * @return 统一分页结果
     */
    PageResult<CustomerPO> getCustomerPageData(String keyWords, Integer page);

    /**
     * 按编号查询客户。
     *
     * @param customerId 客户编号
     * @return 客户实体，不存在时返回 null
     */
    CustomerPO getCustomer(Integer customerId);

    /**
     * 新增客户。
     *
     * @param customerVo 客户表单数据
     */
    void addCustomerInfo(AddCustomerVo customerVo);

    /**
     * 修改客户信息（含客户形象地址）。
     *
     * @param customerVo 客户表单数据
     */
    void putCustomerByCustomerVo(AddCustomerVo customerVo);

    /**
     * 软删除客户。
     *
     * @param customerId 客户编号
     * @return 是否删除成功
     */
    Boolean removeCustomerById(Integer customerId);
}
