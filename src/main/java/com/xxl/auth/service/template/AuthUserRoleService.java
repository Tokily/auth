package com.xxl.auth.service.template;

import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.param.type.TypeParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户角色相关
 */
public interface AuthUserRoleService {

    /**
     * 添加用户角色
     *
     * @param key 用户id
     * @param ids 角色id
     * @return 影响行数
     */
    <P extends UserKey> int add(P key, Set<String> ids);

    /**
     * 删除用户角色
     *
     * @param key 用户id
     * @return 影响行数
     */
    <P extends UserKey> int delete(P key);

    /**
     * 更新用户角色
     *
     * @param key     用户id
     * @param roleIds 角色ids
     * @return 影响行数
     */
    <P extends UserKey> int update(P key, Set<String> roleIds);

    /**
     * 获取用户角色list
     *
     * @param key 参数
     * @param <T>   角色类型
     * @return 角色list
     */
    <T extends Role, P extends UserKey> List<T> getRoleListByUser(P key);

    /**
     * 获取用户角色map
     *
     * @param key 参数
     * @param <T> 角色类型
     * @return 角色map
     */
    <T extends Role, P extends UserKey> Map<String, T> getRoleMapByUser(P key);

    /**
     * 更具角色类型获取用户id
     *
     * @param param 角色类型
     * @param <T>   参数类型
     * @return 符合要求用户id
     */
    <T extends TypeParam> Set<String> getUserByRoleType(T param);

}
