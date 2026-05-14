package com.example.aichat.mapper;

import com.example.aichat.domain.OrderItemDetail;
import com.example.aichat.domain.OrderSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {

    List<OrderSummary> findOrdersByUserId(@Param("userId") Long userId);

    OrderSummary findOrderByOrderNoAndUserId(@Param("orderNo") String orderNo, @Param("userId") Long userId);

    List<OrderItemDetail> findOrderItemsByOrderIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);
}
