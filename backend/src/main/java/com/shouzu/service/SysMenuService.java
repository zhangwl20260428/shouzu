package com.shouzu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shouzu.entity.SysMenu;

import java.util.List;

public interface SysMenuService extends IService<SysMenu> {

    List<SysMenu> getMenuTree();

    List<SysMenu> getMenuListByUserId(Long userId);

    List<SysMenu> buildMenuTree(List<SysMenu> menuList);

    List<String> getPermsByUserId(Long userId);

    boolean hasChildren(Long menuId);

    boolean checkMenuNameUnique(String menuName, Long parentId, Long excludeId);
}
