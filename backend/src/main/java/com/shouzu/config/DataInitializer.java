package com.shouzu.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shouzu.entity.SysRole;
import com.shouzu.entity.SysRoleMenu;
import com.shouzu.entity.SysUser;
import com.shouzu.entity.SysUserRole;
import com.shouzu.mapper.SysRoleMapper;
import com.shouzu.mapper.SysRoleMenuMapper;
import com.shouzu.mapper.SysUserMapper;
import com.shouzu.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public void run(String... args) throws Exception {
        initRoles();
        initAdminUser();
    }

    private void initAdminUser() {
        SysUser admin = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin")
        );
        
        if (admin == null) {
            SysRole adminRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "admin")
            );
            
            if (adminRole == null) {
                adminRole = new SysRole();
                adminRole.setRoleName("超级管理员");
                adminRole.setRoleCode("admin");
                adminRole.setDescription("系统超级管理员，拥有所有权限");
                adminRole.setStatus(1);
                sysRoleMapper.insert(adminRole);
            }
            
            admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(BCrypt.hashpw("123456"));
            admin.setRealName("管理员");
            admin.setPhone("13800138000");
            admin.setStatus(1);
            sysUserMapper.insert(admin);
            
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(admin.getId());
            userRole.setRoleId(adminRole.getId());
            sysUserRoleMapper.insert(userRole);
            
            System.out.println("========================================");
            System.out.println("管理员账户初始化成功！");
            System.out.println("用户名: admin");
            System.out.println("密码: 123456");
            System.out.println("========================================");
        }
    }

    private void initRoles() {
        Long adminRoleCount = sysRoleMapper.selectCount(
            new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "admin")
        );
        
        if (adminRoleCount == 0) {
            SysRole adminRole = new SysRole();
            adminRole.setRoleName("超级管理员");
            adminRole.setRoleCode("admin");
            adminRole.setDescription("系统超级管理员，拥有所有权限");
            adminRole.setStatus(1);
            sysRoleMapper.insert(adminRole);
        }

        Long userRoleCount = sysRoleMapper.selectCount(
            new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "user")
        );
        
        if (userRoleCount == 0) {
            SysRole userRole = new SysRole();
            userRole.setRoleName("普通用户");
            userRole.setRoleCode("user");
            userRole.setDescription("普通用户，拥有基本操作权限");
            userRole.setStatus(1);
            sysRoleMapper.insert(userRole);
        }
    }
}
