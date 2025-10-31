package com.xxl.auth.service;

import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.base.UserRole;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.mapper.template.UserRoleMapperTemp;
import com.xxl.auth.service.template.AuthRoleService;
import com.xxl.auth.service.template.AuthUserRoleService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 默认用户角色
 */
@AllArgsConstructor
public class AuthDefaultUserRoleService implements AuthUserRoleService {

    /**
     * 用户角色相关mapper
     */
    protected final UserRoleMapperTemp userRoleMapper;

    /**
     * 角色相关
     */
    protected final AuthRoleService roleService;

    @Override
    public <P extends UserKey> int add(P key, Set<String> ids) {
        //基本校验
        if (key == null || !key.verify() || ids == null || ids.size() == 0) {
            return 0;
        }

        //保存用户角色关联
        return userRoleMapper.insert(key, ids);
    }

    @Override
    public <P extends UserKey> int delete(P key) {

        //基本校验
        if (key == null || !key.verify()) {
            return 0;
        }

        //删除用户角色关联
        return userRoleMapper.deleteByPrimaryKey(key);
    }

    @Override
    @Transactional
    public <P extends UserKey> int update(P key, Set<String> roleIds) {
        //基本校验
        if (key == null || !key.verify()) {
            return 0;
        }

        //重置用户角色关联
        int result = userRoleMapper.deleteByPrimaryKey(key);
        if (roleIds != null && roleIds.size() > 0) {
            result = userRoleMapper.insert(key, roleIds);
        }

        //校验结果
        if (ObjectUtils.isNotEmpty(roleIds) && result <= 0) {
            throw new RuntimeException("Failed to update the user role!");
        }

        return result;
    }

    @Override
    public <T extends Role, P extends UserKey> List<T> getRoleListByUser(P key) {
        //获取角色map
        Map<String, T> roleMap = getRoleMapByUser(key);

        //获取角色，并转化为list
        if (roleMap != null && roleMap.size() > 0) {
            return roleMap.values().stream().collect(Collectors.toList());
        }

        return null;
    }

    @Override
    public <T extends Role, P extends UserKey> Map<String, T> getRoleMapByUser(P param) {
        //基本校验
        if (param == null || !param.verify()) {
            return null;
        }

        //获取用户拥有角色
        List<UserRole> userRoles = userRoleMapper.selectByPrimaryKey(param);
        if (userRoles == null || userRoles.size() == 0) {
            return null;
        }

        //整理参数，并获取
        Set<String> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
        Map<String, T> roleMap = roleService.getRoleMap(param, roleIds);

        return roleMap;
    }

    public <T extends TypeParam> Set<String> getUserByRoleType(T param) {
        //基本校验
        if (param == null || param.getType() == null || !param.verify()) {
            return null;
        }

        //更具类型获取角色
        Map<String, Role> roleMap = roleService.getRoleByType(param);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        //数据库获取
        Set<String> userIds = userRoleMapper.selectUserByRole(param, roleMap.keySet());
        return userIds;
    }

}
