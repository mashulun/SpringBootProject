package com.study.myshop.service;

import com.study.myshop.po.OrderDetailPO;
import com.study.myshop.po.OrderPO;
import com.study.myshop.vo.PageResult;

import java.util.List;

/** 订单服务接口。 */
public interface IOrderService {

    PageResult<OrderPO> getOrderPageData(String keyWords, Integer page);

    OrderPO getOrder(Integer id);

    List<OrderDetailPO> getOrderDetails(Integer orderId);

    Boolean changeOrderStatus(Integer id, Integer status);
}
