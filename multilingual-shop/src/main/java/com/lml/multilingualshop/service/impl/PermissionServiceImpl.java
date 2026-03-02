package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.dto.PermissionDTO;
import com.lml.multilingualshop.mapper.PermissionMapper;
import com.lml.multilingualshop.mapper.RolePermissionMapper;
import com.lml.multilingualshop.pojo.entiy.Permission;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.PermissionService;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionServiceImpl implements PermissionService {
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public Result findPerAll() {
        List<Permission> permissions = permissionMapper.selectAll();
        return Result.success(permissions);
    }

    @Override
    public void addPermission(PermissionDTO permissionDTO) {
        permissionMapper.addPermission(permissionDTO);
    }

    @Override
    public void deletePermission(Long pid) {
        rolePermissionMapper.deleteRolePermissionByPid(pid);
        permissionMapper.deletePermissionByPid(pid);
    }

    @Override
    public void updatePermission(PermissionDTO permissionDTO) {
        permissionMapper.updatePermission(permissionDTO);
    }
}
