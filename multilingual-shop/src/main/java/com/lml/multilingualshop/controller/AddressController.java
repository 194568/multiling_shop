package com.lml.multilingualshop.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.pojo.entiy.Address;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {
    @Autowired
    private AddressService addressService;

    // 1. 获取当前登录用户的地址列表
    @GetMapping("/list")
    public Result getMyAddressList() {
        // 从 Sa-Token 获取当前用户 ID
        String loginIdStr = StpUtil.getLoginIdAsString();
        Long userId = Long.parseLong(loginIdStr.replace("CUser_", ""));

        // 查 t_address WHERE userId = ?
        List<Address> list = addressService.getAddressListByUserId(userId);
        return Result.success(list);
    }

    // 2. 新增收货地址
    @PostMapping("/add")
    public Result addAddress(@RequestBody Address address) {
        // 从 Sa-Token 获取当前用户 ID，并强制塞进 address 对象里，防止越权伪造！
        String loginIdStr = StpUtil.getLoginIdAsString();
        Long userId = Long.parseLong(loginIdStr.replace("CUser_", ""));
        address.setUserId(userId);

        // 插入 t_address
        addressService.addAddress(address);
        return Result.success();
    }
}
