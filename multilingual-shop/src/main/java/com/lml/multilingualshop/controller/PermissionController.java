package com.lml.multilingualshop.controller;

import com.lml.multilingualshop.dto.PermissionDTO;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/permission")
public class PermissionController {
    @Autowired
    private PermissionService permissionService;
    /**
     * 查询所有权限
     */
    @RequestMapping("/findPerAll")
    public Result findPerAll(){
        return permissionService.findPerAll();
    }

    @PostMapping("/addPermission")
    public Result addPermission(@RequestBody PermissionDTO permissionDTO){
        permissionService.addPermission(permissionDTO);
        return Result.success(null);
    }

    @DeleteMapping("/deletePermission")
    public Result deletePermission(@RequestParam Long pid){
        permissionService.deletePermission(pid);
        return Result.success(null);
    }

    @PostMapping("/updatePermission")
    public Result updatePermission(@RequestBody PermissionDTO permissionDTO){
        permissionService.updatePermission(permissionDTO);
        return Result.success(null);
    }
}
