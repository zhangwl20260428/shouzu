package com.shouzu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shouzu.common.PageResult;
import com.shouzu.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    PageResult<SysRole> queryPage(Integer pageNum, Integer pageSize, String roleName, String roleCode, Integer status);

    List<SysRole> getRoleListByUserId(Long userId);

    boolean assignMenuToRole(Long roleId, List<Long> menuIds);

    List<Long> getMenuIdsByRoleId(Long roleId);

    boolean checkRoleCodeUnique(String roleCode, Long excludeId);
}
