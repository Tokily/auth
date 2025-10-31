package com.xxl.auth.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.MenuKey;
import com.xxl.auth.bean.base.MenuType;
import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.bean.param.menu.MenuQueryParam;
import com.xxl.auth.bean.param.menu.MenuTypeParam;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeBase;
import com.xxl.auth.mapper.template.MenuMapperTemp;
import com.xxl.auth.service.template.AuthMenuService;
import com.xxl.auth.util.TreeUtils;
import lombok.AllArgsConstructor;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 默认用户service
 */
@AllArgsConstructor
public class AuthDefaultMenuService implements AuthMenuService {

    /**
     * 菜单相关
     */
    protected final MenuMapperTemp mapper;

    /**
     * redis相关
     */
    protected final RedissonClient redissonClient;

    /**
     * 通用配置相关
     */
    protected final AuthGeneralConfig config;

    @Override
    @PostConstruct
    public void reload() {
        //整理参数
        Menu group = new Menu();

        //清除缓存
        RMap<String, Menu> map = redissonClient.getMap(getKey(group));
        map.clear();

        //数据库获取数据并加入缓存
        Map<String, Menu> menuMap = mapper.selectAllForMap(group);
        if (menuMap != null && menuMap.size() > 0) {
            map.putAll(menuMap);
        }
    }

    @Override
    public String getKey(GroupInterface group) {
        String key = config.getMenuKey();

        if (group != null) {
            key = key + "_" + group.getGroupKey();
        }

        return key;
    }

    public <T extends Menu, P extends GroupInterface> Map<String, T> getMenuMap(P group) {
        if (group == null) {
            return null;
        }

        //缓存获取菜单map，存在则返回
        RMap<String, T> map = redissonClient.getMap(getKey(group));
        if (map != null && map.size() > 0) {
            return map.readAllMap();
        }

        //缓存里没有目标数据，重置数据
        Map<String, T> menuMap = mapper.selectAllForMap(group);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        if (map != null) map.putAll(menuMap);
        return menuMap;
    }

    @Override
    public <T extends Menu, P extends GroupInterface> Map<String, T> getMenuMap(Set<String> ids, P group) {

        //基本校验
        if (ids == null || ids.size() == 0) {
            return null;
        }

        //缓存获取目标数据
        Map<String, T> menuMap = getMenuMap(group);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        //获取数据
        Map<String, T> map = new HashMap<>();
        for (String id : ids) {
            T menu = menuMap.get(id);
            if (menu != null) map.put(id, menu);
        }

        //返回
        return map;
    }

    @Override
    public <T extends Menu, P extends MenuKey> T getMenuByKey(P key) {

        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //缓存获取菜单
        T menu;
        RMap<String, T> map = redissonClient.getMap(getKey(key));
        if (map != null && (menu = map.get(key.getId())) != null) {
            return menu;
        }

        //数据库获取菜单，存在加入缓存
        menu = mapper.selectByPrimaryKey(key);
        if (menu != null && map != null) {
            map.put(key.getId(), menu);
        }

        //返回菜单
        return menu;
    }

    @Override
    public int addMenu(Menu bean) {

        //基本校验
        if (bean == null) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //持久化到数据库
        int result = mapper.insert(bean);
        if (result <= 0) {
            throw new RuntimeException("Failed to add menu!");
        }

        //保存到缓存
        RMap<String, Menu> map = redissonClient.getMap(getKey(bean));
        map.put(bean.getId(), bean);

        //返回状态
        return result;
    }

    @Override
    public <P extends MenuKey> int deleteMenu(P key, String... id) {

        //基本校验
        if (id == null || id.length == 0) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //数据库删除
        int result = mapper.deleteMore(key, id);
        if (result <= 0) {
            throw new RuntimeException("Menu deletion failed!");
        }

        //缓存删除
        redissonClient.getMap(getKey(key)).fastRemove(id);
        return result;
    }

    public <P extends MenuKey> Set<String> getAllChildren(P key) {

        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //获取所有菜单，不存在则立即返回
        Map<String, ? extends Menu> menuMap = getMenuMap(key);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        //获取目标菜单，不存在则返回
        Menu menu = menuMap.get(key.getId());
        if (menu == null) {
            return null;
        }

        //查找目标菜单所有子孙菜单id
        return TreeUtils.findChildIds(menuMap.values(), key.getId());
    }

    @Override
    public <T extends Menu> int updateMenu(T bean) {

        //基本校验
        if (bean == null) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //更新数据库
        int result = mapper.updateByPrimaryKey(bean);
        if (result <= 0) {
            throw new RuntimeException("Menu update failed!");
        }

        //更新缓存
        redissonClient.getMap(getKey(bean)).put(bean.getId(), bean);
        return result;
    }

    @Override
    public <T extends Menu, P extends MenuKey> T getMenuDetails(P key) {

        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //获取菜单并校验是否存在
        T menu;
        Map<String, T> menuMap = getMenuMap(key);
        if (menuMap == null || (menu = menuMap.get(key.getId())) == null) {
            return null;
        }

        //查找目标菜单所有子孙菜单
        List<T> children = TreeUtils.findChildren(menuMap.values(), null, key.getId());
        menu.setChildren(children);

        //查找目标菜单所有子孙菜单并构建树
        //List<Menu> list = new ArrayList(menuMap.values());
        //list = TreeUtils.build(list, key.getId());
        //menu.setChildren(list);

        //菜单及其子孙
        return menu;
    }

    @Override
    public <T extends Menu, P extends MenuQueryParam> PageInfo<T> getMenuList(P param) {
        PageHelper.startPage(param.getPageNumber(), param.getPageLength());
        List<T> list = mapper.selectList(param);

        return PageInfo.of(list);
    }

    @Override
    public <T extends Menu, P extends GroupInterface> List<T> getTreeAll(P key) {
        if (key == null) {
            return null;
        }

        Map<String, T> menuMap = getMenuMap(key);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        Stream<T> stream = menuMap.values().stream();
        if (key instanceof MenuType) {
            MenuType typeParam = (MenuType) key;
            if (typeParam.getType() != null) {
                stream = stream.filter(it -> typeParam.getType().contains(it.getMenuType()));
            }
        }

        stream = stream.sorted(Comparator.comparing(Menu::getSort, Comparator.nullsLast(Integer::compareTo)));
        List<T> build = stream.collect(Collectors.toList());

        build = TreeUtils.build(build, "");
        return build;
    }

    @Override
    public <T extends Menu, P extends GroupInterface> List<T> getAllEnable(P group) {
        //获取所有菜单
        Map<String, T> menuMap = getMenuMap(group);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        //过滤并排序
        return filterAndSort(menuMap.values(), true, null);
    }

    @Override
    public <T extends Menu, P extends MenuQueryParam> List<T> getMenuTree(P param) {
        List<T> list = mapper.selectList(param);

        if (list == null || list.size() == 0) {
            return null;
        }

        list.sort(Comparator.comparing(Menu::getSort, Comparator.nullsLast(Integer::compareTo)));
        return TreeUtils.build(list, "");
    }

    /**
     * 菜单列表（缓存）
     *
     * @param param 参数
     * @param <T>   菜单类型
     * @return 菜单列表
     */
    private <T extends Menu, P extends MenuQueryParam> List<T> getMenuListCache(P param) {

        //获取所有菜单
        Map<String, T> menuMap = getMenuMap(param);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        //获取流并排序
        Stream<T> stream = menuMap.values().stream();
        //stream = stream.sorted(Comparator.comparing(Menu::getCreateTime, Comparator.nullsLast(Long::compareTo)));

        //校验参数是个符合规范
        if (param == null) {
            return stream.collect(Collectors.toList());
        }

        //过滤数据
        stream = stream.filter(param::filter);

        //返回菜单
        return stream.collect(Collectors.toList());
    }

    @Override
    public <T extends TypeParam, E extends AuthTypeBase> List<E> getForType(T type) {
        if (type == null || type.getType() == null) {
            return null;
        }

        if (!type.verify()) {
            return null;
        }

        return mapper.selectByType(type);
    }

    public <T extends Menu, P extends GroupInterface> int addMore(P group, Map<String, T> map) {
        //基本校验
        if (group == null || !group.verify() || map == null || map.size() == 0) {
            return -1;
        }

        //保存到数据库
        int result = mapper.insertMore(group,map.values());
        if (result <= 0) {
            return result;
        }

        //保存到缓存
        RMap<String, T> map1 = redissonClient.getMap(getKey(group));
        map1.putAll(map);

        //返回执行状态
        return result;
    }
}
