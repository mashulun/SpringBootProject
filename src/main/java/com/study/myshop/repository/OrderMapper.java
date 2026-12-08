package com.study.myshop.repository;

import com.study.myshop.po.OrderDetailPO;
import com.study.myshop.po.OrderPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 订单持久层。 */
@Repository
public interface OrderMapper {

    Integer selectOrderCount(@Param("keyWords") String keyWords);

    List<OrderPO> selectOrderListByPage(@Param("keyWords") String keyWords,
                                        @Param("offset") Integer offset,
                                        @Param("rows") Integer rows);

    OrderPO selectOrderById(@Param("id") Integer id);

    List<OrderDetailPO> selectOrderDetails(@Param("orderId") Integer orderId);

    Boolean updateOrderStatus(@Param("id") Integer id, @Param("status") Integer status);
}
