package com.xxl.auth.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xxl.auth.aop.annotation.DeleteSession;
import com.xxl.auth.bean.auth.AuthOtherThreadData;
import com.xxl.auth.bean.auth.UserPayLoad;
import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.*;
import com.xxl.auth.bean.detail.UserDetail;
import com.xxl.auth.bean.param.auth.AuthOtherDataParam;
import com.xxl.auth.bean.param.auth.TreeFilterParam;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.param.user.UserBuildIdParam;
import com.xxl.auth.bean.param.user.UserQueryParam;
import com.xxl.auth.mapper.template.UserMapperTemp;
import com.xxl.auth.service.template.AuthRoleMenuService;
import com.xxl.auth.service.template.AuthUserRoleService;
import com.xxl.auth.service.template.AuthUserService;
import com.xxl.auth.util.DateUtil;
import com.xxl.auth.util.TreeUtils;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 默认用户service
 */
@AllArgsConstructor
public class AuthDefaultUserService implements AuthUserService {

    /**
     * 用户相关mapper
     */
    protected final UserMapperTemp userMapper;

    /**
     * 用户角色相关
     */
    protected final AuthUserRoleService userRoleService;

    /**
     * 用户菜单相关
     */
    protected final AuthRoleMenuService roleMenuService;

    @Override
    public <T extends User, P extends UserAccount> T getUserByAccount(P param) {
        //基本校验
        if (param == null || !param.verify()) {
            return null;
        }

        //通过账号信息获取用户
        return userMapper.selectUserByAccount(param);
    }

    @Override
    public <T extends User, P extends UserKey> T getUserById(P key) {
        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //获取用户信息
        return userMapper.selectByPrimaryKey(key);
    }

    @Override
    public <T extends Menu, P extends UserKey> List<T> getMenuById(P key) {
        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //获取当前用户拥有的角色
        Map<String, Role> roleMap = userRoleService.getRoleMapByUser(key);
        if (roleMap == null || roleMap.size() == 0) {
            return null;
        }

        //过滤无效角色
        TreeFilterParam param = new TreeFilterParam(true, null);
        Stream<Role> filter = TreeUtils.filter(roleMap.values(), param);
        if (filter == null) {
            return null;
        }

        //通过用户拥有角色获取菜单
        String[] roles = filter.map(Role::getId).toArray(String[]::new);
        Map<String, T> menuMap = roleMenuService.getMenuByUserRole(key, roles);
        if (menuMap == null || menuMap.size() == 0) {
            return null;
        }

        //过滤无效、不现实菜单
        Stream<T> filter1 = TreeUtils.filter(menuMap.values(), param);
        if (filter1 == null) {
            return null;
        }

        //排序菜单，sort升序，null最后
        filter1 = filter1.sorted(Comparator.comparing(Menu::getSort, Comparator.nullsLast(Integer::compareTo)));

        return filter1.collect(Collectors.toList());
    }

    @Override
    public UserSession buildSession(User param, String host, Date date) {

        //基本校验
        if (param == null) {
            return null;
        }

        //构建用户session
        UserSession session = new UserSession();
        session.setId(param.getId());
        session.setAccount(param.getAccount());
        session.setLoginTime(date);
        session.setLoginHost(host);

        return session;
    }

    @Override
    public boolean verifyPassword(String textPwd, String cipherPwd) {

        //基本校验
        if (StringUtils.isAnyBlank(textPwd, cipherPwd)) {
            return false;
        }

        //返回是否正确
        return cipherPwd.equals(encryptionPassword(textPwd));
    }

    @Override
    public String encryptionPassword(String textPwd) {
        return DigestUtils.md5DigestAsHex(textPwd.getBytes());
    }

    @Override
    @Transactional
    public <T extends User> void addUser(T user, Set<String> roleIds) {
        //添加用户
        int result = userMapper.insert(user);
        if (result <= 0) {
            throw new RuntimeException("Adding a User Fails. Procedure!");
        }

        //校验是否添加角色
        if (roleIds == null || roleIds.size() == 0) {
            return;
        }

        //添加用户角色
        result = userRoleService.add(user, roleIds);
        if (result <= 0) {
            throw new RuntimeException("Description Failed to add a user role!");
        }
    }

    @Override
    @Transactional
    @DeleteSession(idKey = "#key.id", groupKey = "#key.groupKey")
    public <P extends UserKey> int deleteUser(P key) {
        //删除用户
        int result = userMapper.deleteByPrimaryKey(key);
        if (result <= 0) {
            throw new RuntimeException("Failed to delete a user. Procedure！");
        }

        //删除用户角色
        userRoleService.delete(key);
        return result;
    }

    @Override
    @Transactional
    @DeleteSession(idKey = "#user.id", groupKey = "#user.groupKey")
    public <T extends User> int updateUser(T user, Set<String> roleIds) {
        //更新用户
        int result = userMapper.updateByPrimaryKey(user);
        if (result <= 0) {
            throw new RuntimeException("User update failed!");
        }

        //更新用户角色
        userRoleService.update(user, roleIds);
        return result;
    }

    @Override
    @DeleteSession(idKey = "#key.id", groupKey = "#key.groupKey")
    public <P extends UserKey> int updateUserStatus(P key, Boolean enable, String operator) {
        //基本校验
        if (key == null || !key.verify()) {
            return 0;
        }

        //更新
        return userMapper.updateUserStatus(key, enable, operator, DateUtil.getCurrentTime());
    }

    @Override
    @DeleteSession(idKey = "#user.id", groupKey = "#user.groupKey")
    public <T extends User> int updateUser(T user) {

        //基本校验
        if (user == null) {
            return 0;
        }

        //更新
        return userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public UserDetail getUserDetail(UserKey key) {

        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //获取用户
        User user = getUserById(key);
        if (user == null) {
            return null;
        }

        //拷贝数据
        UserDetail userDetail = new UserDetail();
        user.setPassword(null);
        userDetail.setInfo(user);

        //获取用户角色
        Map<String, Role> map = userRoleService.getRoleMapByUser(key);
        if (map == null || map.size() == 0) {
            return userDetail;
        }

        //获取用户菜单
        Map<String, Menu> menuByRole = roleMenuService.getMenuByUserRole(user, map.keySet().toArray(new String[0]));
        if (menuByRole != null && menuByRole.size() > 0) {
            userDetail.setMenu(new ArrayList(menuByRole.values()));
            //TreeUtils.build(userDetail.getMenu());
        }

        //设置用户角色
        userDetail.setRole(new ArrayList(map.values()));
        //TreeUtils.build(userDetail.getRole());
        return userDetail;
    }

    @Override
    public <T extends User, P extends UserQueryParam> PageInfo<T> getUserList(P param) {
        PageHelper.startPage(param.getPageNumber(), param.getPageLength());
        List<T> userList = userMapper.selectList(param);
        return PageInfo.of(userList);
    }

    @Override
    public String createUserId(UserBuildIdParam param) {
        String result = UUID.randomUUID().toString();
        return result.replaceAll("-", "");
    }

    @Override
    public UserPayLoad buildPayLoad(User param, Date date) {
        if (param == null) {
            return null;
        }

        UserPayLoad payLoad = new UserPayLoad();
        payLoad.setId(param.getId());
        payLoad.setAccount(param.getAccount());
        payLoad.setLoginTime(date);

        return payLoad;
    }

    @Override
    public AuthOtherThreadData buildAuthOtherThreadData(AuthOtherDataParam param) {
        AuthOtherThreadData otherThreadData = new AuthOtherThreadData();
        otherThreadData.setUrl(param.getUrl());
        otherThreadData.setHostname(param.getHostname());

        return otherThreadData;
    }

    @Override
    public <T extends TypeParam, E extends User> List<E> getUserByRoleType(T param) {
        //基本校验
        if (param == null || param.getType() == null) {
            return null;
        }

        //通过角色类型获取用户id
        Set<String> userIds = userRoleService.getUserByRoleType(param);
        if (userIds == null || userIds.size() == 0) {
            return null;
        }

        //通过用户id获取用户列表
        List<E> userList = userMapper.selectByIds(param, userIds);
        return userList;
    }

    @Override
    public Class<? extends UserPayLoad> getPayLoadClass() {
        return UserPayLoad.class;
    }

    @Override
    public <T extends User, P extends GroupInterface> Map<String, T> getMore(P group, Collection<String> ids) {
        return userMapper.selectMore(group, ids);
    }
}
