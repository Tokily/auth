package com.xxl.auth.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.RoleKey;
import com.xxl.auth.bean.base.RoleType;
import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.bean.param.role.RoleQueryParam;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeBase;
import com.xxl.auth.mapper.template.RoleMapperTemp;
import com.xxl.auth.service.template.AuthRoleService;
import com.xxl.auth.util.TreeUtils;
import lombok.AllArgsConstructor;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 默认角色相关
 */
@AllArgsConstructor
public class AuthDefaultRoleService implements AuthRoleService {

    /**
     * 角色相关mapper
     */
    protected final RoleMapperTemp roleMapper;

    /**
     * redis相关
     */
    protected final RedissonClient redissonClient;

    /**
     * 通用配置
     */
    protected final AuthGeneralConfig config;

    @Override
    @PostConstruct
    public void reload() {
        Role group = new Role();

        //获取role角色map
        RMap<String, Role> map = redissonClient.getMap(getKey(group));
        map.clear();

        //数据库角色map为空，返回
        Map<String, Role> roleMap = roleMapper.selectAllForMap(group);
        if (roleMap == null || roleMap.size() == 0) {
            return;
        }

        //加入缓存
        map.putAll(roleMap);
    }

    @Override
    public String getKey(GroupInterface group) {
        if (group == null) {
            return config.getRoleKey();
        }

        return config.getRoleKey() + "_" + group.getGroupKey();
    }

    /**
     * 获取所有角色（map）
     *
     * @return 所有角色map
     */
    public <T extends Role, P extends GroupInterface> Map<String, T> getRoleMap(P group) {
        if (group == null) {
            return null;
        }

        //缓存获取所有角色，不为空则拷贝后返回
        RMap<String, T> map = redissonClient.getMap(getKey(group));
        if (map != null && map.size() > 0) {
            return map.readAllMap();
        }

        //数据库获取所有角色，为空立即返回
        Map<String, T> roleMap = roleMapper.selectAllForMap(group);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        //存储到缓存，并返回
        if (map != null) map.putAll(roleMap);
        return roleMap;
    }

    @Override
    public <T extends Role, P extends GroupInterface> Map<String, T> getRoleMap(P group, Set<String> ids) {
        //基本校验
        if (group == null || ids == null || ids.size() == 0) {
            return null;
        }

        //缓存获取所有角色，不为空则拷贝后返回
        Map<String, T> roleMap1 = getRoleMap(group);
        if (roleMap1 == null || roleMap1.size() == 0) {
            return null;
        }

        //遍历数据
        Map<String, T> roleMap = new HashMap<>();
        for (String id : ids) {
            T role = roleMap1.get(id);
            if (role != null) roleMap.put(id, role);
        }

        //返回数据
        return roleMap;
    }

    @Override
    public <T extends Role, P extends GroupInterface> List<T> getRoleTree(P group, Set<String> ids) {

        //获取角色信息
        Map<String, T> roleMap = getRoleMap(group, ids);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        //整理树型结构
        List<T> list = new ArrayList<>(roleMap.values());
        list.sort(Comparator.comparing(Role::getSort, Comparator.nullsLast(Integer::compareTo)));
        TreeUtils.build(list);

        //返回
        return list;
    }

    @Override
    public <T extends Role, P extends RoleKey> T getRoleById(P key) {

        //声明返回
        T role;

        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //缓存获取角色
        RMap<String, T> map = redissonClient.getMap(getKey(key));
        if (map != null && (role = map.get(key.getId())) != null) {
            return role;
        }

        //数据库获取角色
        role = roleMapper.selectByPrimaryKey(key);
        if (role != null && map != null) {
            map.put(key.getId(), role);
        }

        //角色
        return role;
    }

    @Override
    public <T extends Role> int addRole(T role) {

        //基本校验
        if (role == null || !role.verify()) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //保存角色信息到数据库
        int insert = roleMapper.insert(role);
        if (insert <= 0) {
            throw new RuntimeException("Failed to add a Role!");
        }

        //保存到缓存
        redissonClient.getMap(getKey(role)).put(role.getId(), role);
        return insert;
    }

    @Override
    public <T extends Role, P extends GroupInterface> int addRole(P group, Map<String, T> roles) {
        //基本校验
        if (group == null || !group.verify() || roles == null || roles.size() == 0) {
            return -1;
        }

        //保存到数据库
        int result = roleMapper.insertMore(group, roles.values());
        if (result <= 0) {
            return result;
        }

        //保存到缓存
        RMap<String, T> map1 = redissonClient.getMap(getKey(group));
        map1.putAll(roles);

        //返回执行状态
        return result;
    }

    @Override
    public <P extends GroupInterface> int deleteRole(P group, String... id) {
        //基础校验
        if (group == null || !group.verify() || id == null || id.length == 0) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //数据库删除角色
        int result = roleMapper.deleteByPrimaryKey(group, id);
        if (result <= 0) {
            return result;
        }

        //缓存删除角色
        redissonClient.getMap(getKey(group)).fastRemove(id);
        return result;
    }

    @Override
    public <T extends Role> int updateRole(T role) {
        //基本校验
        if (role == null) {
            throw new RuntimeException("Data cannot be empty!");
        }

        //数据库更新角色
        int result = roleMapper.updateByPrimaryKey(role);
        if (result <= 0) {
            throw new RuntimeException("Failed to update a role!");
        }

        //缓存更新角色
        redissonClient.getMap(getKey(role)).put(role.getId(), role);
        return result;
    }

    @Override
    public <T extends Role, P extends RoleKey> T getRoleDetail(P key) {
        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //缓存获取数据
        T role;
        Map<String, T> roleMap = getRoleMap(key);
        if (roleMap == null || (role = roleMap.get(key.getId())) == null) {
            return null;
        }

        //查找目标角色所有子孙
        List<T> roles = TreeUtils.findChildren(roleMap.values(), null, role.getId());
        role.setChildren(roles);
        return role;
    }

    @Override
    public <T extends Role, P extends RoleQueryParam> PageInfo<T> getList(P param) {
        PageHelper.startPage(param.getPageNumber(), param.getPageLength());
        List<T> list = roleMapper.selectList(param);
        return PageInfo.of(list);
    }

    @Override
    public <T extends Role, P extends GroupInterface> List<T> getTreeAll(P group) {
        Map<String, T> roleMap = getRoleMap(group);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        Stream<T> stream = roleMap.values().stream();
        if (group instanceof RoleType) {
            RoleType param1 = (RoleType) group;
            if (param1.getType() != null) {
                stream = stream.filter(it -> param1.getType().contains(it.getRoleType()));
            }
        }

        stream = stream.sorted(Comparator.comparing(Role::getSort, Comparator.nullsLast(Integer::compareTo)));
        List<T> collect = stream.collect(Collectors.toList());

        TreeUtils.build(collect);
        return collect;
    }

    @Override
    public <P extends RoleKey> Set<String> getAllChildren(P group) {
        //获取所有菜单，不存在则立即返回
        Map<String, Role> roleMap = getRoleMap(group);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        //获取目标菜单，不存在则返回
        Role role = roleMap.get(group.getId());
        if (role == null) {
            return null;
        }

        //查找目标菜单所有子孙菜单id
        return TreeUtils.findChildIds(roleMap.values(), group.getId());
    }

    @Override
    public <T extends Role, P extends RoleQueryParam> List<T> getTree(P param) {
        List<T> list = roleMapper.selectList(param);

        if (list == null || list.size() == 0) {
            return null;
        }

        list.sort(Comparator.comparing(Role::getSort, Comparator.nullsLast(Integer::compareTo)));
        return TreeUtils.build(list, "");
    }

    /**
     * 角色列表（缓存）
     *
     * @param param 参数
     * @param <T>   菜单类型
     * @return 角色树
     */
    private <T extends Role, P extends RoleQueryParam> List<T> getRoleListCache(P param) {
        //获取所有菜单
        Map<String, T> roleMap = getRoleMap(param);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        Stream<T> stream = roleMap.values().stream();
        //stream = stream.sorted(Comparator.comparing(Role::getCreateTime, Comparator.nullsLast(Long::compareTo)));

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
        if (type == null || type.getType() == null || !type.verify()) {
            return null;
        }

        return roleMapper.selectByType(type);
    }

    public <T extends TypeParam, E extends Role> Map<String, E> getRoleByType(T type) {
        //基本校验
        if (type == null || type.getType() == null || !type.verify()) {
            return null;
        }

        //获取所有角色
        Map<String, E> roleMap = getRoleMap(type);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        //过滤目标类型
        Map<String, E> resultMap = new HashMap<>();
        for (E item : roleMap.values()) {
            if (item == null || !type.getType().equals(item.getRoleType())) continue;
            resultMap.put(item.getId(), item);
        }

        //返回
        return resultMap;
    }
}
