package com.xxl.auth.service;

import com.xxl.auth.bean.base.*;
import com.xxl.auth.bean.detail.RoleDetail;
import com.xxl.auth.mapper.template.RoleMenuMapperTemp;
import com.xxl.auth.service.template.AuthMenuService;
import com.xxl.auth.service.template.AuthRoleMenuService;
import com.xxl.auth.service.template.AuthRoleService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 默认用户service
 */
@AllArgsConstructor
public class AuthDefaultRoleMenuService implements AuthRoleMenuService {

    /**
     * 角色菜单相关
     */
    protected final RoleMenuMapperTemp roleMenuMapper;

    /**
     * 菜单相关
     */
    protected final AuthMenuService menuService;

    /**
     * 角色相关
     */
    protected final AuthRoleService roleService;

    @Override
    public <T extends Menu, P extends GroupInterface> Map<String, T> getMenuByUserRole(P group, String... ids) {
        //基本校验
        if (group == null || !group.verify() || ids == null || ids.length == 0) {
            return null;
        }

        //获取角色菜单关联信息
        List<RoleMenu> list = roleMenuMapper.selectByPrimaryKey(group, ids);
        if (list == null || list.size() == 0) {
            return null;
        }

        //整理参数，获取目标角色菜单
        Set<String> menuIds = list.stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
        Map<String, T> menuMap = menuService.getMenuMap(menuIds, group);

        //返回目标角色菜单map
        return menuMap;
    }

    @Override
    @Transactional
    public <T extends Role> int addRoleMenu(T role, Set<String> menuIds) {

        //基本校验
        if (role == null || !role.verify()) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //添加角色菜单关联
        int result = 0;
        if (menuIds != null || menuIds.size() > 0) {
            result = roleMenuMapper.addRoleMenu(role, menuIds);
        }

        //校验是否添加成功
        if (ObjectUtils.isNotEmpty(menuIds) && result <= 0) {
            throw new RuntimeException("Failed to add character menu!");
        }

        //添加角色信息
        result = roleService.addRole(role);
        if (result <= 0) {
            throw new RuntimeException("Failed to add a Role!");
        }

        //返回状态
        return result;
    }

    @Override
    @Transactional
    public <P extends GroupInterface> int deleteRoleMenu(P group, String... id) {

        //基本校验
        if (group == null || !group.verify() || id == null || id.length == 0) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //删除角色菜单关联
        roleMenuMapper.deleteByPrimaryKey(group, id);

        //删除角色
        int result = roleService.deleteRole(group, id);
        if (result <= 0) {
            throw new RuntimeException("Failed to Delete a Role!");
        }

        return result;
    }

    @Override
    @Transactional
    public <T extends Role> int updateRoleMenu(T role, Set<String> menuIds) {

        //基本校验
        if (role == null || !role.verify()) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //删除旧角色菜关联
        roleMenuMapper.deleteByPrimaryKey(role, role.getId());

        //添加新角色菜单关联
        int result = 0;
        if (menuIds != null && menuIds.size() > 0) {
            result = roleMenuMapper.addRoleMenu(role, menuIds);
        }

        //校验是否添加成功
        if (ObjectUtils.isNotEmpty(menuIds) && result <= 0) {
            throw new RuntimeException("Failed to update the role menu!");
        }

        //更新角色信息
        result = roleService.updateRole(role);
        if (result <= 0) {
            throw new RuntimeException("Failed to update a role!");
        }

        return result;
    }

    @Override
    public <P extends RoleKey> RoleDetail getRoleAndMenu(P param) {

        //获取角色信息
        Role role = roleService.getRoleDetail(param);
        if (role == null) {
            return null;
        }

        //拷贝数据
        RoleDetail roleDetail = new RoleDetail();
        roleDetail.setInfo(role);

        //获取角色菜单关联
        List<RoleMenu> roleMenus = roleMenuMapper.selectByPrimaryKey(param, param.getId());
        if (roleMenus == null || roleMenus.size() == 0) {
            return roleDetail;
        }

        //整理参数获取角色菜单
        Set<String> set = roleMenus.stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
        Map<String, Menu> menuMap = menuService.getMenuMap(set, param);
        if (menuMap == null || menuMap.size() == 0) {
            return roleDetail;
        }

        //返回角色菜单
        roleDetail.setMenuList(new ArrayList(menuMap.values()));
        return roleDetail;
    }

    @Override
    public <T extends RoleMenu, P extends GroupInterface> List<T> getByGroup(P group) {
        return roleMenuMapper.selectByGroup(group);
    }

    @Override
    public <T extends RoleMenu, P extends GroupInterface> int addMore(P group, List<T> data) {
        //基本校验
        if (group == null || data == null || data.size() == 0) {
            return 0;
        }

        return roleMenuMapper.addMore(group, data);
    }
}
