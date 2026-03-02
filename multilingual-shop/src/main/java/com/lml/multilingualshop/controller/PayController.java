package com.lml.multilingualshop.controller;

import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.lml.multilingualshop.mapper.OrdersMapper;
import com.lml.multilingualshop.mapper.PaymentMapper;
import com.lml.multilingualshop.pojo.entiy.Orders;
import com.lml.multilingualshop.pojo.entiy.Payment;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/pay")
public class PayController {

    @Autowired
    private AlipayClient alipayClient;
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private PaymentMapper paymentMapper;

    @Value("${alipay.return-url}")
    private String returnUrl;
    @Value("${alipay.notify-url}")
    private String notifyUrl;
    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;
    @Value("${alipay.sign-type}")
    private String signType;
    @Value("${alipay.charset}")
    private String charset;

    /**
     * 1. 🌟 发起支付接口 (前端调用)
     * 注意：这个接口返回的是一段 HTML 字符串（支付宝的收银台表单），前端直接把它渲染到页面上即可！
     */
    @GetMapping(value = "/create", produces = "text/html;charset=UTF-8")
    public String pay(@RequestParam("orderId") String orderId) throws Exception {
        // 1. 去数据库查订单，获取真实金额 (防篡改)
        Orders order = ordersMapper.selectById(orderId);
        if (order == null || !"1".equals(order.getStatus())) {
            return "订单不存在或已失效";
        }

        // 2. 构造支付宝电脑网站支付请求
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(returnUrl); // 付完款跳回哪里
        request.setNotifyUrl(notifyUrl); // 支付宝异步回调哪里

        // 3. 封装订单参数 (JSON格式)
        String outTradeNo = order.getId();
        String totalAmount = order.getPayment().toString();
        String subject = "多语言商城订单-" + outTradeNo;

        request.setBizContent("{\"out_trade_no\":\"" + outTradeNo + "\","
                + "\"total_amount\":\"" + totalAmount + "\","
                + "\"subject\":\"" + subject + "\","
                + "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");

        // 4. 发起请求，拿到支付宝的表单 HTML
        return alipayClient.pageExecute(request).getBody();
    }

    /**
     * 2. 🌟 异步通知接口 (支付宝服务器调用)
     * 极其重要：验证签名 -> 存入 t_payment -> 更新 t_orders 状态
     */
    @PostMapping("/notify")
    public String payNotify(HttpServletRequest request) throws Exception {
        // 1. 获取支付宝传过来的所有参数，准备验签
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = String.join(",", values);
            params.put(name, valueStr);
        }

        // 2. 调用 SDK 验证签名 (防黑客伪造支付成功！)
        boolean signVerified = AlipaySignature.rsaCheckV1(params, alipayPublicKey, charset, signType);

        if (signVerified) {
            // 验签成功！获取交易状态
            String tradeStatus = params.get("trade_status");
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {

                String orderId = params.get("out_trade_no");       // 我们商城的订单号
                String transactionId = params.get("trade_no");     // 支付宝的交易流水号
                String totalAmount = params.get("total_amount");   // 实际付款金额

                // 3. 🌟 核心业务：插入 t_payment 支付流水表
                Payment payment = new Payment();
                payment.setOrderId(orderId);
                payment.setTransactionId(transactionId);
                payment.setTradeType("ALIPAY");
                payment.setTradeState(tradeStatus);
                payment.setPayerTotal(new BigDecimal(totalAmount));
                payment.setContent(params.toString()); // 把所有回调参数存下来备查
                payment.setCreateTime(new Date());
                paymentMapper.insert(payment);

                // 4. 🌟 核心业务：更新 t_orders 状态为 2 (已付款)
                ordersMapper.updateStatus(orderId, "2");
            }
            // 告诉支付宝：我收到了，别再发了！
            return "success";
        } else {
            // 验签失败
            return "failure";
        }
    }
}
