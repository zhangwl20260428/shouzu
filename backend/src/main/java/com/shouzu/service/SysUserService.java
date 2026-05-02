package com.shouzu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shouzu.common.PageResult;
import com.shouzu.entity.SysUser;

import java.util.Map;

public interface SysUserService extends IService<SysUser> {

    SysUser getByUsername(String username);

    PageResult<SysUser> queryPage(Integer pageNum, Integer pageSize, String username, String realName, Integer status);

    Map<String, Object> login(String username, String password);

    boolean resetPassword(Long userId);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);
}
