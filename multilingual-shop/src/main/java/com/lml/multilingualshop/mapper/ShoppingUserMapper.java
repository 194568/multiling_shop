package com.lml.multilingualshop.mapper;

import com.lml.multilingualshop.pojo.entiy.ShoppingUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ShoppingUserMapper {
    @Select("select * from t_shopping_user where username=#{username}")
    ShoppingUser selectByUsername(String username);

    @Select("select * from t_shopping_user where id=#{id}")
    ShoppingUser selectById(Long id);

    void updateUserInfo(ShoppingUser shoppingUser);

    void insertUser(ShoppingUser shoppingUser);
}
