package com.study.myshop.repository;

import com.study.myshop.po.CustomerPO;
import com.study.myshop.vo.AddCustomerVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 客户信息持久层
 *
 * @author msl
 * @version 1.0
 */
@Repository
public interface CustomerMapper {

    /**
     * 统计客户数量，支持关键字
     */
    Integer selectCustomerCount(@Param("keyWords") String keyWords);

    /**
     * 分页查询客户列表
     */
    List<CustomerPO> selectCustomerListByPage(@Param("keyWords") String keyWords,
                                              @Param("offset") Integer offset,
                                              @Param("rows") Integer rows);

    /**
     * 按编号查询客户
     */
    CustomerPO selectCustomerById(@Param("customerId") Integer customerId);

    /**
     * 新增客户，回填自增编号
     */
    void insertCustomer(@Param("customerVo") AddCustomerVo customerVo);

    /**
     * 修改客户信息
     */
    Boolean updateCustomerByVo(@Param("customerVo") AddCustomerVo customerVo);

    /**
     * 软删除客户：customer_status = 0
     */
    Boolean deleteCustomerById(@Param("customerId") Integer customerId);
}
