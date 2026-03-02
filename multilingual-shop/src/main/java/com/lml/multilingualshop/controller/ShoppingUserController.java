package com.lml.multilingualshop.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.mapper.ShoppingUserMapper;
import com.lml.multilingualshop.pojo.entiy.ShoppingUser;
import com.lml.multilingualshop.pojo.res.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shoppingUser")
public class ShoppingUserController {

    @Autowired
    private ShoppingUserMapper userMapper;


    @PostMapping("/update")
    @SaCheckLogin
    public Result updateUserInfo(@RequestBody ShoppingUser shoppingUser) {
        // 从 Sa-Token 强行获取 ID，确保只能改自己的信息
        String loginIdStr = StpUtil.getLoginIdAsString();
        Long userId = Long.parseLong(loginIdStr.replace("CUser_", ""));

        shoppingUser.setId(userId);

        userMapper.updateUserInfo(shoppingUser);
        return Result.success();
    }


}
