package com.xxl.auth.service.template;

import com.xxl.auth.bean.base.*;
import com.xxl.auth.bean.detail.RoleDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户角色菜单相关
 */
public interface AuthRoleMenuService {

    /**
     * 更具角色获取菜单
     *
     * @param param 参数
     * @param ids   角色id
     * @param <T>   菜单类型
     * @param <P>   参数类型
     * @return 菜单map
     */
    <T extends Menu, P extends GroupInterface> Map<String, T> getMenuByUserRole(P param, String... ids);

    /**
     * 添加角色和角色菜单关系
     *
     * @param role    角色对象
     * @param menuIds 菜单id
     * @param <T>     角色类型
     * @return 操作状态
     */
    <T extends Role> int addRoleMenu(T role, Set<String> menuIds);

    /**
     * 删除角色菜单
     *
     * @param param 参数
     * @param <P>   参数类型
     * @param id    角色id
     * @return 操作状态
     */
    <P extends GroupInterface> int deleteRoleMenu(P param, String... id);

    /**
     * 更新角色和角色菜单关系
     *
     * @param role    角色对象
     * @param menuIds 菜单id
     * @param <T>     角色类型
     * @return 操作状态
     */
    <T extends Role> int updateRoleMenu(T role, Set<String> menuIds);

    /**
     * 获取角色菜单
     *
     * @param param 参数
     * @param <P>   参数类型
     * @return 角色详情
     */
    <P extends RoleKey> RoleDetail getRoleAndMenu(P param);

    /**
     * 更具组获取角色菜单关联
     *
     * @param group 组
     * @param <T>   角色菜单关联类型
     * @param <P>   组类型
     * @return 角色菜单关联
     */
    <T extends RoleMenu, P extends GroupInterface> List<T> getByGroup(P group);

    /**
     * 批量添加角色菜单关联
     *
     * @param group 组
     * @param <T>   角色菜单关联类型
     * @param <P>   组类型
     * @param data  目标数据
     * @return 操作状态
     */
    <T extends RoleMenu, P extends GroupInterface> int addMore(@Param("group") P group, @Param("data") List<T> data);

}
