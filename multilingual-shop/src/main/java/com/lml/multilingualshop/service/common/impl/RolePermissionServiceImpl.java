package com.lml.multilingualshop.service.common.impl;

import com.lml.multilingualshop.dto.RoleDTO;
import com.lml.multilingualshop.mapper.RolePermissionMapper;
import com.lml.multilingualshop.pojo.entiy.RolePermission;
import com.lml.multilingualshop.service.common.RolePermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolePermissionServiceImpl  implements RolePermissionService {

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public void addInBatchRolePermission(List<RolePermission> permissions) {
        rolePermissionMapper.insertBatchRolePermissionByRid(permissions);
    }

    @Override
    public void updateRolePermissionByRid(List<RolePermission> rolePermissions) {
        rolePermissionMapper.deleteRolePermissionByRid(rolePermissions.get(0).getRid());
        rolePermissionMapper.insertBatchRolePermissionByRid(rolePermissions);
    }


    @Override
    public void deleteRolePermissionByRid(Long rid) {
        rolePermissionMapper.deleteRolePermissionByRid(rid);
    }

    @Override
    public void deleteRolePermissionByPid(Long pid) {
        rolePermissionMapper.deleteRolePermissionByPid(pid);
    }


}
