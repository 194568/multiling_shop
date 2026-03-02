package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.CartGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CartGoodsMapper {
     CartGoods selectExistItem(CartGoods cartGoods);

     void updateCartItemNum(Long id , Integer num, Long userId);

     void insertCartItem(CartGoods cartGoods);

     List<CartGoods> selectCartListByUserId(Long userId);

     void deleteCartItem(Long id, Long userId);

     List<CartGoods> selectCartItemsByIds(List<Long> ids,Long userId);

     void updateOrderIdByCartIds(List<Long> ids, String orderId,Long userId);

     List<CartGoods> selectByOrderId(String orderId);
}
