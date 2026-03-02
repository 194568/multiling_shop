package com.lml.multilingualshop.pojo.entiy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartGoods {
    private Long id;
    private Long userId;
    private Long goodId;
    private String goodsName;
    private String specInfo;
    private BigDecimal price;
    private String headerPic;
    private Integer num;

    private String goodsNameEn; // 商品名称(英文)
    private String specInfoEn;  // 规格组合(英文)
}
