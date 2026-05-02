package com.shouzu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shouzu.common.PageResult;
import com.shouzu.common.Result;
import com.shouzu.entity.SysRole;
import com.shouzu.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        PageResult<SysRole> result = sysRoleService.queryPage(pageNum, pageSize, roleName, roleCode, status);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<SysRole>> getAll() {
        List<SysRole> list = sysRoleService.list(
            new LambdaQueryWrapper<SysRole>().eq(SysRole::getStatus, 1)
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success(role);
    }

    @GetMapping("/menu-ids/{roleId}")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = sysRoleService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody SysRole role) {
        if (!sysRoleService.checkRoleCodeUnique(role.getRoleCode(), null)) {
            return Result.error("角色编码已存在");
        }
        boolean success = sysRoleService.save(role);
        return success ? Result.success(success) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody SysRole role) {
        if (!sysRoleService.checkRoleCodeUnique(role.getRoleCode(), role.getId())) {
            return Result.error("角色编码已存在");
        }
        boolean success = sysRoleService.updateById(role);
        return success ? Result.success(success) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (id == 1) {
            return Result.error("不能删除超级管理员角色");
        }
        boolean success = sysRoleService.removeById(id);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids.contains(1L)) {
            return Result.error("不能删除超级管理员角色");
        }
        boolean success = sysRoleService.removeByIds(ids);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @PostMapping("/assign-menu")
    public Result<Boolean> assignMenu(@RequestBody Map<String, Object> params) {
        try {
            Long roleId = Long.valueOf(params.get("roleId").toString());
            @SuppressWarnings("unchecked")
            List<Long> menuIds = (List<Long>) params.get("menuIds");
            boolean success = sysRoleService.assignMenuToRole(roleId, menuIds);
            return success ? Result.success(success) : Result.error("分配菜单失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
