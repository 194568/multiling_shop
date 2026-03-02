package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Orders {
    private String id;
    private BigDecimal payment;
    private String paymentType;
    private String postFee;
    private String status;
    private Date createTime;
    private Date paymentTime;
    private Date consignTime;
    private Date endTime;
    private Date closeTime;
    private String shippingName;
    private String shippingCode;
    private Long userId;
    private String buyerMessage;
    private String buyerNick;
    private String receiverAreaName;
    private String receiverMobile;
    private String receiverZipCode;
    private String receiver;
    private String expire;

    private String shippingNameEn;     // 物流名称(英文)
    private String buyerMessageEn;     // 买家留言(英文)
    private String receiverAreaNameEn; // 收货地址(英文)
    private String receiverEn;         // 收货人(英文)
}
