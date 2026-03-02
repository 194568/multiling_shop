package com.lml.multilingualshop.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.dto.OrderSubmitDTO;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.OrdersService;
import com.lml.multilingualshop.vo.OrdersVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@SaCheckLogin
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    /**
     * 提交订单
     */
    @PostMapping("/submit")
    public Result submitOrder(@RequestBody OrderSubmitDTO dto) {

        String loginIdStr = StpUtil.getLoginIdAsString();
        Long userId = Long.parseLong(loginIdStr.replace("CUser_", ""));

        // 2. 调用 Service 层生成订单，返回生成的订单号
        String orderId = ordersService.submitOrder(dto, userId);

        // 把生成的订单号返回给前端，方便前端跳转到支付页
        return Result.success(orderId);
    }

    /**
     * 获取订单列表
     */
    @GetMapping("/listOrder")
    public Result getOrderList() {
        // 获取当前用户 ID
        String loginIdStr = StpUtil.getLoginIdAsString();
        Long userId = Long.parseLong(loginIdStr.replace("CUser_", ""));

        List<OrdersVO> list = ordersService.getUserOrderList(userId);
        return Result.success(list);
    }
    /**
     * 获取订单详情
     */
    @GetMapping("/orderDetail")
    public Result getOrderDetail(@RequestParam("orderId") String orderId) {
        OrdersVO orderDetail = ordersService.getOrderDetailById(orderId);
        return Result.success(orderDetail);
    }
}
