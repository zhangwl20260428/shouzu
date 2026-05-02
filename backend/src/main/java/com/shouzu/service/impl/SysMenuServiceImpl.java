package com.shouzu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shouzu.entity.SysMenu;
import com.shouzu.entity.SysRole;
import com.shouzu.entity.SysRoleMenu;
import com.shouzu.mapper.SysMenuMapper;
import com.shouzu.mapper.SysRoleMenuMapper;
import com.shouzu.service.SysMenuService;
import com.shouzu.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> menuList = this.list(
            new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSortOrder)
                .orderByAsc(SysMenu::getId)
        );
        return buildMenuTree(menuList);
    }

    @Override
    public List<SysMenu> getMenuListByUserId(Long userId) {
        List<SysRole> roleList = sysRoleService.getRoleListByUserId(userId);
        if (CollectionUtils.isEmpty(roleList)) {
            return null;
        }
        List<Long> roleIds = roleList.stream().map(SysRole::getId).collect(Collectors.toList());
        
        List<Long> menuIds = sysRoleMenuMapper.selectList(
            new LambdaQueryWrapper<SysRoleMenu>().in(SysRoleMenu::getRoleId, roleIds)
        ).stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());
        
        if (CollectionUtils.isEmpty(menuIds)) {
            return null;
        }
        
        List<SysMenu> menuList = this.listByIds(menuIds).stream()
            .sorted(Comparator.comparing(SysMenu::getSortOrder, Comparator.nullsFirst(Comparator.naturalOrder())))
            .collect(Collectors.toList());
        
        return buildMenuTree(menuList);
    }

    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> menuList) {
        if (CollectionUtils.isEmpty(menuList)) {
            return new ArrayList<>();
        }
        
        List<SysMenu> result = new ArrayList<>();
        for (SysMenu menu : menuList) {
            if (menu.getParentId() == 0) {
                result.add(menu);
                setChildren(menu, menuList);
            }
        }
        return result;
    }

    private void setChildren(SysMenu parent, List<SysMenu> menuList) {
        List<SysMenu> children = menuList.stream()
            .filter(menu -> menu.getParentId().equals(parent.getId()))
            .collect(Collectors.toList());
        if (!children.isEmpty()) {
            parent.setChildren(children);
            for (SysMenu child : children) {
                setChildren(child, menuList);
            }
        }
    }

    @Override
    public List<String> getPermsByUserId(Long userId) {
        List<SysMenu> menuList = getMenuListByUserId(userId);
        if (CollectionUtils.isEmpty(menuList)) {
            return new ArrayList<>();
        }
        return menuList.stream()
            .filter(menu -> StringUtils.hasText(menu.getPerms()))
            .map(SysMenu::getPerms)
            .collect(Collectors.toList());
    }

    @Override
    public boolean hasChildren(Long menuId) {
        return this.count(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, menuId)) > 0;
    }

    @Override
    public boolean checkMenuNameUnique(String menuName, Long parentId, Long excludeId) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getMenuName, menuName)
               .eq(SysMenu::getParentId, parentId);
        if (excludeId != null) {
            wrapper.ne(SysMenu::getId, excludeId);
        }
        return this.count(wrapper) == 0;
    }
}
