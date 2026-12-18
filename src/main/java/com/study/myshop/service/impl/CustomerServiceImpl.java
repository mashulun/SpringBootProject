package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.CustomerPO;
import com.study.myshop.repository.CustomerMapper;
import com.study.myshop.service.ICustomerService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.AddCustomerVo;
import com.study.myshop.vo.PageResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户信息服务实现。
 *
 * <p>分页逻辑复用 PageUtil，与员工/角色保持一致；写操作加事务，
 * 并用 slf4j 记录新增/修改/删除结果，日志由 Log4j2 输出。</p>
 *
 * @author msl
 * @version 1.0
 */
@Service
public class CustomerServiceImpl implements ICustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Resource
    private CustomerMapper customerMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    /**
     * 按关键字分页查询客户。
     *
     * @param keyWords 客户姓名或电话关键字
     * @param page     当前页码，越界时自动修正
     * @return 统一分页结果
     */
    @Override
    public PageResult<CustomerPO> getCustomerPageData(String keyWords, Integer page) {
        int count = customerMapper.selectCustomerCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);

        List<CustomerPO> customerList = customerMapper.selectCustomerListByPage(keyWords, offset, pageSize);
        return new PageResult<>(customerList, current, allPage, pageSize, keyWords);
    }

    @Override
    public CustomerPO getCustomer(Integer customerId) {
        return customerMapper.selectCustomerById(customerId);
    }

    /**
     * 新增客户。表单未传状态时默认设为 1（正常）。
     *
     * @param customerVo 客户表单数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCustomerInfo(AddCustomerVo customerVo) {
        if (customerVo.getCustomerStatus() == null) {
            customerVo.setCustomerStatus(1);
        }
        customerMapper.insertCustomer(customerVo);
        logger.info("新增客户成功: id={}, name={}", customerVo.getCustomerId(), customerVo.getCustomerName());
    }

    /**
     * 修改客户信息，包含客户形象图片地址。
     *
     * @param customerVo 客户表单数据，customerId 必填
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putCustomerByCustomerVo(AddCustomerVo customerVo) {
        if (customerVo.getCustomerStatus() == null) {
            customerVo.setCustomerStatus(1);
        }
        Boolean updated = customerMapper.updateCustomerByVo(customerVo);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，客户不存在或已被删除");
        }
        logger.info("修改客户成功: id={}", customerVo.getCustomerId());
    }

    /**
     * 软删除客户：只更新 customer_status=0，物理数据仍保留。
     *
     * @param customerId 客户编号
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeCustomerById(Integer customerId) {
        Boolean removed = customerMapper.deleteCustomerById(customerId);
        if (removed != null && removed) {
            logger.info("软删除客户成功: id={}", customerId);
        } else {
            logger.warn("软删除客户失败: id={}", customerId);
        }
        return removed;
    }
}
