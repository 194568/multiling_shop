package com.lml.multilingualshop.vo;

import com.lml.multilingualshop.pojo.entiy.CartGoods;
import com.lml.multilingualshop.pojo.entiy.Orders;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdersVO extends Orders {
    private List<CartGoods> goodsList;
}
