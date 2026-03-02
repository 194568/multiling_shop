package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {
    private Long id;
    private String orderId;
    private String transactionId;
    private String tradeType;
    private String tradeState;
    private BigDecimal payerTotal;
    private String content;
    private Date createTime;
}
