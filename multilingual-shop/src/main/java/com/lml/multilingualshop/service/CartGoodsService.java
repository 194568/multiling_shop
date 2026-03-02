package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.CartGoodsDTO;
import com.lml.multilingualshop.pojo.entiy.CartGoods;

import java.util.List;

public interface CartGoodsService {
    void addCartGoods(CartGoodsDTO cartGoodsDTO);

    List<CartGoods> getCartList(Long userId);

    void updateNum(Long id, Integer num, Long userId);

    void deleteCartItem(Long id, Long userId);

}
