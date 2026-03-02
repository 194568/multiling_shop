package com.lml.multilingualshop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartGoodsDTO {
    private Long goodId;
    private String goodsName;
    private BigDecimal price;
    private String headerPic;
    private Integer num;
    private String specInfo;
    private Long userId;

    private String goodsNameEn; // 商品名称(英文)
    private String specInfoEn;  // 规格组合(英文)
}
