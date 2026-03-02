package com.lml.multilingualshop.controller;
import com.lml.multilingualshop.dto.AdminDTO;
import com.lml.multilingualshop.pojo.entiy.Admin;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;

    /**
     * 根据ID查询用户角色权限
     */
    @GetMapping("/findRPById")
    public Result findRP(Long aid){
        Admin admin = adminService.findById(aid);
        return Result.success(admin);
    }

    /**
     * 查询管理员
     */
    @GetMapping("/findAdminAll")
    public Result findAdminAll(){
        List<Admin> adminList = adminService.findAdminAll();
        return Result.success(adminList);
    }

    /**
     * 查询所有用户角色权限
     */
    @GetMapping("/findRPAll")
    public Result findRPAll(){
        List<Admin> adminRPLists = adminService.findRPAll();
        return Result.success(adminRPLists);
    }
    /**
     * 添加管理员
     */
    @PostMapping("/addAdmin")
    public Result addAdmin(@RequestBody AdminDTO adminDTO){
         adminService.addAdmin(adminDTO);
         return Result.success(null);
    }
    /**
     * 修改管理员
     */
    @PutMapping("/updateAdminRoleByAid")
    public Result updateAdmin(@RequestBody AdminDTO adminDTO){
         adminService.updateAdmin(adminDTO);
        return Result.success(null);
    }
    /**
    * 删除管理员
    */
    @DeleteMapping("/deleteAdmin")
    public Result deleteAdmin(@RequestParam Long aid){
        adminService.deleteAdmin(aid);
        return Result.success(null);
    }
}
