package com.lml.multilingualshop.service.common.impl;

import com.lml.multilingualshop.mapper.AdminRoleMapper;
import com.lml.multilingualshop.pojo.entiy.AdminRole;
import com.lml.multilingualshop.service.common.AdminRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class AdminRoleServiceImpl implements AdminRoleService {
    @Autowired
    private AdminRoleMapper adminRoleMapper;


    @Override
    public void addBatchAdminRole(List<AdminRole> adminRoles) {
        adminRoleMapper.batchInsertAdminRoles(adminRoles);
    }

    @Override
    public void updateAdminRoleByAid(List<AdminRole> adminRoles) {
        adminRoleMapper.deleteAdminRoleByAid(adminRoles.get(0).getAid());
        adminRoleMapper.batchInsertAdminRoles(adminRoles);
    }

    @Override
    public void deleteAdminRoleByAid(Long aid) {
        adminRoleMapper.deleteAdminRoleByAid(aid);
    }

    @Override
    public void deleteAdminRoleByRid(Long rid) {
        adminRoleMapper.deleteAdminRoleByRid(rid);
    }
}
