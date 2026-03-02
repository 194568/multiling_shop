package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.dto.CartGoodsDTO;
import com.lml.multilingualshop.mapper.CartGoodsMapper;
import com.lml.multilingualshop.pojo.entiy.CartGoods;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.service.CartGoodsService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartGoodsServiceImpl implements CartGoodsService {

    @Autowired
    private CartGoodsMapper cartGoodsMapper;

    @Override
    public void addCartGoods(CartGoodsDTO cartGoodsDTO) {
        CartGoods cartGoods = new CartGoods();
        cartGoods.setUserId(cartGoods.getUserId());
        cartGoods.setGoodId(cartGoods.getGoodId());
        cartGoods.setSpecInfo(cartGoods.getGoodsName());

        CartGoods existCartItem = cartGoodsMapper.selectExistItem(cartGoods);

        if (existCartItem != null) {
            // 2. 购物车里已经有了，执行 UPDATE 累加数量
            int newNum = existCartItem.getNum() + cartGoodsDTO.getNum();
            cartGoodsMapper.updateCartItemNum(existCartItem.getId(), newNum , cartGoodsDTO.getUserId());
        } else {
            // 3. 购物车里没有，执行 INSERT 插入新记录
            CartGoods newCartItem = new CartGoods();
            BeanUtils.copyProperties(cartGoodsDTO, newCartItem);

            cartGoodsMapper.insertCartItem(newCartItem);
        }
    }

    @Override
    public List<CartGoods> getCartList(Long userId) {
        // 只查属于该用户，且还没生成订单的商品
        return cartGoodsMapper.selectCartListByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNum(Long id, Integer num, Long userId) {
        if (num == null || num < 1) {
            throw new BusException(Code.CART_NUM_ERROR);
        }
         cartGoodsMapper.updateCartItemNum(id, num, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCartItem(Long id, Long userId) {
        // 带上 userId 做防越权删除
        cartGoodsMapper.deleteCartItem(id, userId);
    }

}
