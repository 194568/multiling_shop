package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.OrderSubmitDTO;
import com.lml.multilingualshop.vo.OrdersVO;

import java.util.List;

public interface OrdersService {
    String submitOrder(OrderSubmitDTO orderSubmitDTO, Long userId);

    List<OrdersVO> getUserOrderList(Long userId);

    OrdersVO getOrderDetailById(String orderId);
}
