package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.dto.RoleDTO;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/role")
public class RoleController {
    @Autowired
    private RoleService roleService;
    /**
     * 查询所有角色权限
     */
    @GetMapping("/findRPAll")
    public Result findRPAll(){
        return roleService.findRPAll();
    }
    /**
     * 查询所有角色
     */
    @GetMapping("/findRoles")
    public Result findRoles(){
        return roleService.findRoles();
    }
    /**
     * 修改角色信息
     */
    @PostMapping("/updateRole")
    public Result updateRole(@RequestBody RoleDTO roleDTO){
        roleService.updateRole(roleDTO);
        return Result.success(null);
    }
    /**
     * 删除角色
     */
    @DeleteMapping("/deleteRole")
    public Result deleteRole(@RequestParam Long rid){
        roleService.deleteRole(rid);
        return Result.success(null);
    }
    /**
     * 添加角色
     */
    @PostMapping("/addRole")
    public Result addRole(@RequestBody RoleDTO roleDTO){
        roleService.addRole(roleDTO);
        return Result.success(null);
    }
}
