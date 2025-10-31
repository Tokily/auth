package com.xxl.auth.service.template;

import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.MenuKey;
import com.xxl.auth.bean.param.menu.MenuQueryParam;
import com.xxl.auth.util.TreeUtils;

import java.util.*;

/**
 * 菜单相关
 */
public interface AuthMenuService extends AuthTypeOwnInterface, AuthCacheInterface {

    /**
     * 获取菜单map
     *
     * @param group 组参数
     * @param <T>   目标菜单类型
     * @return 菜单map
     */
    <T extends Menu, P extends GroupInterface> Map<String, T> getMenuMap(P group);

    /**
     * 获取目标菜单map
     *
     * @param ids   菜单id
     * @param group 额外参数
     * @param <P>   参数类型
     * @param <T>   菜单类型
     * @return 菜单map
     */
    <T extends Menu, P extends GroupInterface> Map<String, T> getMenuMap(Set<String> ids, P group);

    /**
     * 通过id获取菜单
     *
     * @param key 额外参数
     * @param <P> 参数类型
     * @param <T> 菜单类型
     * @return 菜单
     */
    <T extends Menu, P extends MenuKey> T getMenuByKey(P key);

    /**
     * 添加菜单
     *
     * @param bean 菜单对象
     * @param <T>  菜单类型
     * @return 添加状态
     */
    <T extends Menu> int addMenu(T bean);

    /**
     * 删除菜单
     *
     * @param key 额外参数
     * @param <P> 参数类型
     * @param id  菜单id
     * @return 删除状态
     */
    <P extends MenuKey> int deleteMenu(P key, String... id);

    /**
     * 获取目标节点所有子孙节点id
     *
     * @param key 额外参数
     * @param <P> 参数类型
     * @return 所有子孙节点id
     */
    <P extends MenuKey> Set<String> getAllChildren(P key);

    /**
     * 更新菜单
     *
     * @param bean 菜单对象
     * @return 操作状态
     */
    <T extends Menu> int updateMenu(T bean);

    /**
     * 获取菜单详情（含子孙）
     *
     * @param key 额外参数
     * @param <P>   参数类型
     * @return 菜单簇
     */
    <T extends Menu, P extends MenuKey> T getMenuDetails(P key);

    /**
     * 获取菜单列表
     *
     * @param param 菜单查询参数
     * @param <T>   菜单类型
     * @return 查询结果
     */
    <T extends Menu, P extends MenuQueryParam> PageInfo<T> getMenuList(P param);

    /**
     * 获取菜单树
     *
     * @param group 额外参数
     * @param <P> 参数类型
     * @param <T> 菜单类型
     * @return 菜单树
     */
    <T extends Menu, P extends GroupInterface> List<T> getTreeAll(P group);

    /**
     * 获取所有有效菜单
     *
     * @param group 参数
     * @param <P>   菜单组类型
     * @param <T>   菜单类型
     * @return 菜单列表
     */
    <T extends Menu, P extends GroupInterface> List<T> getAllEnable(P group);

    /**
     * 菜单树
     *
     * @param param 查询参数
     * @param <T>   菜单类型
     * @return 菜单树
     */
    <T extends Menu, P extends MenuQueryParam> List<T> getMenuTree(P param);

    /**
     * 过滤数据并排序（暂不考虑孤儿）
     *
     * @param data    源数据
     * @param enable  是否可用
     * @param display 是否显示
     * @param <T>     源数据类型
     * @return 过滤并排序数据
     */
    default <T extends Menu> List<T> filterAndSort(Collection<T> data, Boolean enable, Boolean display) {

        //基本校验
        if (data == null || data.size() == 0) {
            return null;
        }

        //构建参数
        Menu menu = new Menu();
        menu.setEnable(enable);
        menu.setDisplay(display);

        //判断是否执行过滤
        boolean filter = enable == null && display == null;
        List<T> list = filter ? new ArrayList<>(data) : TreeUtils.filterList(data, menu);

        //过滤后数据是否为空
        if (list == null || list.size() == 0) {
            return null;
        }

        //排序，并返回
        list.sort(Comparator.comparing(Menu::getSort, Comparator.nullsLast(Integer::compareTo)));
        return list;
    }

    /**
     * 批量添加菜单
     *
     * @param group 菜单组
     * @param map   需要添加的菜单
     * @param <T>   菜单类型
     * @param <P>   组类型
     * @return 操作状态
     */
    <T extends Menu, P extends GroupInterface> int addMore(P group, Map<String, T> map);

    /**
     * 批量添加菜单
     *
     * @param group 菜单组
     * @param list  需要添加的菜单
     * @param <T>   菜单类型
     * @param <P>   组类型
     * @return 操作状态
     */
    default  <T extends Menu, P extends GroupInterface> int addMore(P group, List<T> list) {

        //基本校验
        if (group == null || !group.verify() || list == null || list.size() == 0) {
            return -1;
        }

        //整理数据
        Map<String, T> map = new HashMap<>();
        for (T menu : list) {
            menu.resolveGroup(group);
            menu.setId(this.createId(null));
            map.put(menu.getId(), menu);
        }

        //返回执行状态
        return addMore(group, map);
    }


}
