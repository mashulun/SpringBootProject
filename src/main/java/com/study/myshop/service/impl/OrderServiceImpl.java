package com.study.myshop.service.impl;

import com.study.myshop.po.OrderDetailPO;
import com.study.myshop.po.OrderPO;
import com.study.myshop.repository.OrderMapper;
import com.study.myshop.service.IOrderService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 订单服务实现。 */
@Service
public class OrderServiceImpl implements IOrderService {

    @Resource
    private OrderMapper orderMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<OrderPO> getOrderPageData(String keyWords, Integer page) {
        int count = orderMapper.selectOrderCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<OrderPO> list = orderMapper.selectOrderListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public OrderPO getOrder(Integer id) {
        return orderMapper.selectOrderById(id);
    }

    @Override
    public List<OrderDetailPO> getOrderDetails(Integer orderId) {
        return orderMapper.selectOrderDetails(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean changeOrderStatus(Integer id, Integer status) {
        if (status == null) {
            return false;
        }
        return orderMapper.updateOrderStatus(id, status);
    }
}
