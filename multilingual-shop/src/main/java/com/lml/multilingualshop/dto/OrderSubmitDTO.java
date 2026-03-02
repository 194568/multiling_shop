package com.lml.multilingualshop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderSubmitDTO {

    private List<Long> cartItemIds;    // 购物车商品ID

    private String receiver;           // 收货人姓名
    private String receiverMobile;     // 收货人手机
    private String receiverAreaName;   // 收货详细地址

    private String paymentType;        // 支付方式 (1:微信 2:支付宝)
    private String buyerMessage;       // 买家留言

}
