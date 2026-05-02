package com.shouzu.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shouzu.common.PageResult;
import com.shouzu.common.Result;
import com.shouzu.entity.SysUser;
import com.shouzu.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer status) {
        PageResult<SysUser> result = sysUserService.queryPage(pageNum, pageSize, username, realName, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody SysUser user) {
        if (sysUserService.getByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword("123456");
        }
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        boolean success = sysUserService.save(user);
        return success ? Result.success(success) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody SysUser user) {
        SysUser existUser = sysUserService.getByUsername(user.getUsername());
        if (existUser != null && !existUser.getId().equals(user.getId())) {
            return Result.error("用户名已存在");
        }
        user.setPassword(null);
        boolean success = sysUserService.updateById(user);
        return success ? Result.success(success) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (id == 1) {
            return Result.error("不能删除超级管理员");
        }
        boolean success = sysUserService.removeById(id);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        if (ids.contains(1L)) {
            return Result.error("不能删除超级管理员");
        }
        boolean success = sysUserService.removeByIds(ids);
        return success ? Result.success(success) : Result.error("删除失败");
    }

    @PostMapping("/reset-password/{id}")
    public Result<Boolean> resetPassword(@PathVariable Long id) {
        boolean success = sysUserService.resetPassword(id);
        return success ? Result.success(success) : Result.error("重置密码失败");
    }

    @PutMapping("/update-password")
    public Result<Boolean> updatePassword(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.valueOf(params.get("userId").toString());
            String oldPassword = params.get("oldPassword").toString();
            String newPassword = params.get("newPassword").toString();
            boolean success = sysUserService.updatePassword(userId, oldPassword, newPassword);
            return success ? Result.success(success) : Result.error("修改密码失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
