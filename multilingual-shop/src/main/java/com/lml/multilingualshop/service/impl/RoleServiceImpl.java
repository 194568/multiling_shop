package com.lml.multilingualshop.service.impl;

import com.lml.multilingualshop.dto.RoleDTO;
import com.lml.multilingualshop.mapper.RoleMapper;
import com.lml.multilingualshop.pojo.entiy.AdminRole;
import com.lml.multilingualshop.pojo.entiy.Role;
import com.lml.multilingualshop.pojo.entiy.RolePermission;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.pojo.res.Result;
import com.lml.multilingualshop.service.common.AdminRoleService;
import com.lml.multilingualshop.service.RoleService;
import com.lml.multilingualshop.service.common.RolePermissionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {
    @Autowired
    RoleMapper roleMapper;

    @Autowired
    RolePermissionService rolePermissionService;
    @Autowired
    private AdminRoleService adminRoleService;

    @Override
    public Result findRPAll() {
        List<Role> roles = roleMapper.selectRPAll();
        return Result.success(roles);
    }

    @Override
    public Result findRoles() {
        List<Role> roles = roleMapper.selectRoles();
        return Result.success(roles);
    }

    @Override
    public void updateRole(RoleDTO roleDTO) {
        Role existingRole = roleMapper.selectByRoleName(roleDTO.getRoleName());
        if(existingRole != null && !roleDTO.getRid().equals(existingRole.getRid())){
            throw new BusException(Code.ROLE_EXIST);
        }
        Role role = new Role();
        BeanUtils.copyProperties(roleDTO,role);
        roleMapper.updateRoleByRid(role);

        if (roleDTO.getPermissionIds() != null ){
            List<RolePermission> rolePermissions = roleDTO.getPermissionIds().stream()
                            .map(pid->{
                                RolePermission rolePermission = new RolePermission();
                                rolePermission.setRid(roleDTO.getRid());
                                rolePermission.setPid(pid);
                                return rolePermission;
                            })
                            .toList();
            rolePermissionService.updateRolePermissionByRid(rolePermissions);
        }
    }

    @Override
    public void deleteRole(Long rid) {
        adminRoleService.deleteAdminRoleByRid(rid);
        roleMapper.deleteRoleByRid(rid);
        rolePermissionService.deleteRolePermissionByRid(rid);
    }

    @Override
    public void addRole(RoleDTO roleDTO) {
        Role existingRole = roleMapper.selectByRoleName(roleDTO.getRoleName());
        if(existingRole != null && roleDTO.getRoleName().equals(existingRole.getRoleName())){
            throw new BusException(Code.ROLE_EXIST);
        }
        Role role = new Role();
        BeanUtils.copyProperties(roleDTO,role);
        roleMapper.insertRole(role);
        if (roleDTO.getPermissionIds() != null ){
            List<RolePermission> rolePermissions = roleDTO.getPermissionIds().stream()
                    .map(pid->{
                        RolePermission rolePermission = new RolePermission();
                        rolePermission.setRid(role.getRid());
                        rolePermission.setPid(pid);
                        return rolePermission;
                    }).toList();
            rolePermissionService.addInBatchRolePermission(rolePermissions);
        }
    }


}
