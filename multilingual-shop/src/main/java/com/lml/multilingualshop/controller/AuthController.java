package com.lml.multilingualshop.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.vo.AdminInfoVO;
import com.lml.multilingualshop.dto.LoginDTO;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO loginDTO){
        Map<String, String> resultMap =  adminService.Login(loginDTO);
        return Result.success(resultMap);
    }

    @PostMapping("/logout")
    public Result logout(){
        StpUtil.logout();
        return Result.success();
    }

    @GetMapping("/adminInfo")
    public Result adminInfo(AdminInfoVO adminInfoVO){
        AdminInfoVO adminInfo= adminService.getAdminInfo(adminInfoVO);
         return Result.success(adminInfo);
    }
}
