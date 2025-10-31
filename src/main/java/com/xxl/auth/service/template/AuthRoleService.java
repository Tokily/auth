package com.xxl.auth.service.template;

import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.RoleKey;
import com.xxl.auth.bean.param.role.RoleQueryParam;
import com.xxl.auth.bean.param.type.TypeParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色相关
 */
public interface AuthRoleService extends AuthTypeOwnInterface, AuthCacheInterface {

    /**
     * 获取角色map
     *
     * @param group 组
     * @param <T>   角色类型
     * @param <P>   组类型
     * @return 角色map
     */
    <T extends Role, P extends GroupInterface> Map<String, T> getRoleMap(P group);

    /**
     * 获取指定角色map
     *
     * @param param 参数
     * @param <P>   参数类型
     * @param ids   角色id
     * @return 目标角色map
     */
    <T extends Role, P extends GroupInterface> Map<String, T> getRoleMap(P param, Set<String> ids);

    /**
     * 获取指定角色并构建树
     *
     * @param group 参数
     * @param <P>   参数类型
     * @param ids   角色id
     * @param <T>   角色类型
     * @return 角色树
     */
    <T extends Role, P extends GroupInterface> List<T> getRoleTree(P group, Set<String> ids);

    /**
     * 更具id获取角色
     *
     * @param key 参数
     * @param <P> 参数类型
     * @param <T> 角色类型
     * @return 角色
     */
    <T extends Role, P extends RoleKey> T getRoleById(P key);

    /**
     * 添加角色
     *
     * @param role 角色对象
     * @param <T>  角色类型
     * @return 添加状态
     */
    <T extends Role> int addRole(T role);

    /**
     * 添加角色（批量）
     *
     * @param group 角色组
     * @param roles 角色集合
     * @param <T>   角色类型
     * @param <P>   组类型
     * @return 操作状态
     */
    <T extends Role, P extends GroupInterface> int addRole(P group, Map<String, T> roles);

    /**
     * 删除角色
     *
     * @param group 参数
     * @param <P>   参数类型
     * @param id    角色id
     * @return 操作状态
     */
    <P extends GroupInterface> int deleteRole(P group, String... id);

    /**
     * 更新角色
     *
     * @param role 角色对象
     * @param <T>  角色类型
     * @return 操作状态
     */
    <T extends Role> int updateRole(T role);

    /**
     * 获取角色详情
     *
     * @param param 参数
     * @param <P>   参数类型
     * @return 角色详情
     */
    <T extends Role, P extends RoleKey> T getRoleDetail(P param);

    /**
     * 角色列表
     *
     * @param param 查询参数
     * @param <T>   角色类型
     * @return 查询结果
     */
    <T extends Role, P extends RoleQueryParam> PageInfo<T> getList(P param);

    /**
     * 获取所有角色树
     *
     * @param param 参数
     * @param <P>   参数类型
     * @param <T>   角色类型
     * @return 角色树
     */
    <T extends Role, P extends GroupInterface> List<T> getTreeAll(P param);

    /**
     * 获取目标节点所有子孙节点id
     *
     * @param param 参数
     * @param <P>   参数类型
     * @return 所有子孙节点id
     */
    <P extends RoleKey> Set<String> getAllChildren(P param);

    /**
     * 获取角色树
     *
     * @param param 查询参数
     * @param <T>   角色类型
     * @return 角色树
     */
    <T extends Role, P extends RoleQueryParam> List<T> getTree(P param);

    /**
     * 更具类型获取角色
     *
     * @param type 角色类型
     * @param <T>  角色类型参数类型
     * @param <E>  返回角色类型
     * @return 指定类型角色
     */
    <T extends TypeParam, E extends Role> Map<String, E> getRoleByType(T type);
}
