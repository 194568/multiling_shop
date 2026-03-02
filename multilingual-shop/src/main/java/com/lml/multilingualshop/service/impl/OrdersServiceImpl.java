package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.dto.OrderSubmitDTO;
import com.lml.multilingualshop.mapper.CartGoodsMapper;
import com.lml.multilingualshop.mapper.OrdersMapper;
import com.lml.multilingualshop.pojo.entiy.CartGoods;
import com.lml.multilingualshop.pojo.entiy.Orders;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.service.OrdersService;
import com.lml.multilingualshop.vo.OrdersVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class OrdersServiceImpl implements OrdersService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private CartGoodsMapper cartGoodsMapper;
    @Override
    public String submitOrder(OrderSubmitDTO orderSubmitDTO, Long userId) {
        // 1. 查出用户勾选的这些购物车记录（必须带上 userId 防止越权查别人的）
        List<CartGoods> cartList = cartGoodsMapper.selectCartItemsByIds(orderSubmitDTO.getCartItemIds(), userId);
        if (cartList == null || cartList.isEmpty()) {
            throw new RuntimeException("所选商品不存在或已失效");
        }

        // 2. 后端强制重新计算总价！绝对不信任前端传的价格！
        BigDecimal totalPayment = BigDecimal.ZERO;
        for (CartGoods item : cartList) {
            // 单价 * 数量
            BigDecimal itemTotal = item.getPrice().multiply(new BigDecimal(item.getNum()));
            totalPayment = totalPayment.add(itemTotal);
        }

        // 3. 生成全局唯一的订单号 (这里简单用 UUID，真实大厂通常用雪花算法)
        // UUID 默认带横杠，我们去掉横杠，截取前 20 位防止超长
        String orderId = "ORD" + UUID.randomUUID().toString().replace("-", "").substring(0, 15).toUpperCase();

        // 4. 组装订单主表数据 t_orders
        Orders order = new Orders();
        order.setId(orderId);
        order.setPayment(totalPayment);
        order.setPaymentType(orderSubmitDTO.getPaymentType() != null ? orderSubmitDTO.getPaymentType() : "1"); // 默认微信支付
        order.setPostFee("0.00"); // 暂定包邮
        order.setStatus("1"); // 状态：1、未付款
        order.setCreateTime(new Date());
        order.setUserId(userId);
        order.setBuyerMessage(orderSubmitDTO.getBuyerMessage());

        // 收货人信息
        order.setReceiver(orderSubmitDTO.getReceiver());
        order.setReceiverMobile(orderSubmitDTO.getReceiverMobile());
        order.setReceiverAreaName(orderSubmitDTO.getReceiverAreaName());

        // 5. 将主订单存入数据库
        ordersMapper.insertOrder(order);

        // 6. 🌟 灵魂操作：将刚才查出来的购物车记录，关联上这个 orderId！
        // 这样它们在购物车列表里就会彻底消失，正式变成了这笔订单的“明细(子表)”！
        cartGoodsMapper.updateOrderIdByCartIds(orderSubmitDTO.getCartItemIds(), orderId, userId);

        return orderId;
    }

    @Override
    public List<OrdersVO> getUserOrderList(Long userId) {
        // 1. 查出该用户的所有主订单 (按创建时间倒序)
        List<Orders> ordersList = ordersMapper.selectByUserId(userId);

        List<OrdersVO> voList = new ArrayList<>();

        // 2. 循环主订单，去查对应的商品明细
        for (Orders order : ordersList) {
            OrdersVO vo = new OrdersVO();

            BeanUtils.copyProperties(order, vo);

            List<CartGoods> goodsList = cartGoodsMapper.selectByOrderId(order.getId());
            vo.setGoodsList(goodsList);

            voList.add(vo);
        }
        return voList;
    }

    @Override
    public OrdersVO getOrderDetailById(String orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusException(Code.ORDER_NOT_EXIST);
        }
        List<CartGoods> goodsList = cartGoodsMapper.selectByOrderId(orderId);
        OrdersVO vo = new OrdersVO();
        BeanUtils.copyProperties(order, vo);
        vo.setGoodsList(goodsList);
        return vo;
    }

}
