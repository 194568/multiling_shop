package com.lml.multilingualshop.service;

import com.lml.multilingualshop.dto.RoleDTO;
import com.lml.multilingualshop.pojo.entiy.Role;
import com.lml.multilingualshop.pojo.res.Result;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RoleService {
    Result findRPAll();

    Result findRoles();

    @Transactional
    void updateRole(RoleDTO roleDTO);
    @Transactional
    void deleteRole(Long rid);
    @Transactional
    void addRole(RoleDTO roleDTO);
}
