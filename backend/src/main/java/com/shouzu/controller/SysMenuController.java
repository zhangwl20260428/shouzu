package com.shouzu.controller;

import com.shouzu.common.Result;
import com.shouzu.entity.SysMenu;
import com.shouzu.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @GetMapping("/tree")
    public Result<List<SysMenu>> getMenuTree() {
        List<SysMenu> menuTree = sysMenuService.getMenuTree();
        return Result.success(menuTree);
    }

    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menuList = sysMenuService.list();
        return Result.success(menuList);
    }

    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getById(id);
        return Result.success(menu);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody SysMenu menu) {
        if (!sysMenuService.checkMenuNameUnique(menu.getMenuName(), menu.getParentId(), null)) {
            return Result.error("同级菜单名称已存在");
        }
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        boolean success = sysMenuService.save(menu);
        return success ? Result.success(success) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody SysMenu menu) {
        if (!sysMenuService.checkMenuNameUnique(menu.getMenuName(), menu.getParentId(), menu.getId())) {
            return Result.error("同级菜单名称已存在");
        }
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        boolean success = sysMenuService.updateById(menu);
        return success ? Result.success(success) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (sysMenuService.hasChildren(id)) {
            return Result.error("存在子菜单，不能删除");
        }
        boolean success = sysMenuService.removeById(id);
        return success ? Result.success(success) : Result.error("删除失败");
    }
}
