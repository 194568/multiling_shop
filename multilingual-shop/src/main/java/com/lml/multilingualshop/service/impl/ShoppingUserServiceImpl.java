package com.lml.multilingualshop.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.dto.LoginDTO;
import com.lml.multilingualshop.mapper.ShoppingUserMapper;
import com.lml.multilingualshop.pojo.entiy.ShoppingUser;
import com.lml.multilingualshop.service.ShoppingUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ShoppingUserServiceImpl implements ShoppingUserService {
    @Autowired
    private ShoppingUserMapper shoppingUserMapper;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        ShoppingUser user = shoppingUserMapper.selectByUsername(loginDTO.getUsername());

        // 2. 校验账号密码 (这里先用明文比对，后期如果用到 MD5 可以加上加密比对)
        if (user == null || !user.getPassword().equals(loginDTO.getPassword())) {
            throw new RuntimeException("账号或密码错误");
        }

        // 3. 校验账号状态
        if ("N".equals(user.getStatus())) {
            throw new RuntimeException("该账号已被冻结，请联系客服");
        }

        // 4. 🌟 核心：加上 CUser_ 前缀进行登录，彻底隔离管理员！
        StpUtil.login("CUser_" + user.getId());

        // 5. 组装返回给前端的数据
        Map<String, Object> map = new HashMap<>();
        map.put("token", StpUtil.getTokenValue());
        map.put("userId", user.getId());
        map.put("nickName", user.getNickName());
        map.put("headPic", user.getHeadPic());

        return map;
    }

    @Override
    public ShoppingUser getUserInfoById(Long id) {
        // 查询时可以把密码置空再返回，保护隐私
        ShoppingUser user = shoppingUserMapper.selectById(id);
        if(user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
