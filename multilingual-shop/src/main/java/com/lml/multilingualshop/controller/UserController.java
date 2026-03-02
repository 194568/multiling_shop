package com.lml.multilingualshop.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.dto.LoginDTO;
import com.lml.multilingualshop.mapper.ShoppingUserMapper;
import com.lml.multilingualshop.pojo.entiy.ShoppingUser;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.ShoppingUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private ShoppingUserService shoppingUserService;

    @Autowired
    private ShoppingUserMapper userMapper;
    @Autowired
    private ShoppingUserMapper shoppingUserMapper;


    /**
     * 商城 C 端用户登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO loginDTO) {
        // 调用 Service 层处理业务，返回包含 Token 和用户信息的 Map
        Map<String, Object> resultMap = shoppingUserService.login(loginDTO);
        return Result.success(resultMap);
    }

    /**
     * 获取当前登录的商城用户信息
     */
    @GetMapping("/info")
    public Result getUserInfo() {
        // 验证是否登录
        StpUtil.checkLogin();
        // 获取带前缀的 LoginId，例如 "CUser_15"
        String loginIdStr = StpUtil.getLoginIdAsString();

        // 防御性拦截：如果拿拿着 Admin 的 Token 来调商城的接口，直接踢出去
        if (!loginIdStr.startsWith("CUser_")) {
            throw new BusException(Code.ILLEGAL_LONGIN);
        }

        // 截取真实的 userId
        Long realUserId = Long.parseLong(loginIdStr.replace("CUser_", ""));

        return Result.success(shoppingUserService.getUserInfoById(realUserId));
    }

    @PostMapping("/register")
    public Result register(@RequestBody ShoppingUser shoppingUser) {

        if (shoppingUser.getUsername() == null || shoppingUser.getPassword() == null) {
            throw new BusException(Code.PASSWORD_NULL);
        }

        ShoppingUser existUser = shoppingUserMapper.selectByUsername(shoppingUser.getUsername());
        if (existUser != null) {
            throw new BusException(Code.USER_EXIST);
        };

        shoppingUser.setStatus("Y"); // 正常状态
        shoppingUser.setHeadPic("https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"); // 给个默认头像

        userMapper.insertUser(shoppingUser);
        return Result.success();
    }
}
