package com.lml.multilingualshop.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.lml.multilingualshop.dto.AdminDTO;

import com.lml.multilingualshop.pojo.entiy.AdminRole;
import com.lml.multilingualshop.service.common.AdminRoleService;
import com.lml.multilingualshop.service.RoleService;
import com.lml.multilingualshop.vo.AdminInfoVO;
import com.lml.multilingualshop.dto.LoginDTO;
import com.lml.multilingualshop.mapper.AdminMapper;
import com.lml.multilingualshop.pojo.entiy.Admin;
import com.lml.multilingualshop.pojo.exception.BusException;
import com.lml.multilingualshop.pojo.res.Code;
import com.lml.multilingualshop.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AdminServiceImpl implements AdminService {
    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private RoleService roleService;

    @Autowired
    private AdminRoleService adminRoleService;

    @Override
    public Map<String, String> Login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        //判断账号和密码是否为空
        if (username==null||username.trim().isEmpty()){
            throw new BusException(Code.USERNAME_NULL);
        }
        if (password==null||password.trim().isEmpty()){
            throw new BusException(Code.PASSWORD_NULL);
        }

        Admin adminInfo= adminMapper.selectByUsername(username);
        //判断用户是否存在
        if(adminInfo==null){
            throw new BusException(Code.UN_USER);
        }
        //判断密码是否正确
        if(!adminInfo.getPassword().equals(password)){
            throw new BusException(Code.LOGIN_FAIL);
        }else {
            //登录成功，生成token
            StpUtil.login(adminInfo.getAid());
            SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("token", tokenInfo.getTokenValue());
            return resultMap;
        }
    }

    @Override
    public AdminInfoVO getAdminInfo(AdminInfoVO adminInfoVO) {
        Object adminId = StpUtil.getLoginId();
        Admin admin = adminMapper.findById(Long.parseLong(adminId.toString()));
        adminInfoVO.setId(admin.getAid().toString());
        adminInfoVO.setName(admin.getUsername());
        adminInfoVO.setNickName(admin.getUsername());

        return adminInfoVO;
    }

    @Override
    public Admin findById(Long aid) {
        return adminMapper.findById(aid);
    }

    @Override
    public List<Admin> findAdminAll() {
        return adminMapper.selectAll();
    }

    @Override
    public List<Admin> findRPAll() {
        return adminMapper.findAdminRPAll();
    }

    @Override
    public void addAdmin(AdminDTO adminDTO) {
        if (adminDTO==null){
            throw new BusException(Code.ADMIN_NULL);
        }

        List<Admin> adminList = adminMapper.selectAll();
        for (Admin existingAdmin : adminList) {
            if (Objects.equals(existingAdmin.getUsername(), adminDTO.getUsername().trim())){
                throw new BusException(Code.USER_EXIST);
            }
        }
        if (adminDTO.getPassword()==null || adminDTO.getPassword().trim().isEmpty()){
            throw new BusException(Code.PASSWORD_NULL);
        }
        adminMapper.addAdminWithRole(adminDTO);
        List<AdminRole> adminRoles = adminDTO.getRoleIds().stream()
                .map(rid->{
                    AdminRole adminRole = new AdminRole();
                    adminRole.setAid(adminDTO.getAid());
                    adminRole.setRid(rid);
                    return adminRole;
                })
                .toList();

        adminRoleService.addBatchAdminRole(adminRoles);


    }

    @Override
    public void updateAdmin(AdminDTO adminDTO) {
        Admin adminInfo = adminMapper.findById(adminDTO.getAid());
        if (adminInfo==null){
            throw new BusException(Code.ADMIN_NULL);
        }
        adminInfo.setUsername(adminDTO.getUsername());
        adminMapper.updateAdmin(adminInfo);

        List<AdminRole> adminRoles = adminDTO.getRoleIds().stream()
                .map(rid->{
                    AdminRole adminRole = new AdminRole();
                    adminRole.setAid(adminDTO.getAid());
                    adminRole.setRid(rid);
                    return adminRole;
                })
                .toList();
        adminRoleService.updateAdminRoleByAid(adminRoles);

    }

    @Override
    public void deleteAdmin(Long aid) {
        adminRoleService.deleteAdminRoleByAid(aid);
        adminMapper.deleteAdminByAid(aid);
    }

}
