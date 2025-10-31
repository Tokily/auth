package com.xxl.auth.service.template;

import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.auth.AuthOtherThreadData;
import com.xxl.auth.bean.auth.UserPayLoad;
import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.*;
import com.xxl.auth.bean.detail.UserDetail;
import com.xxl.auth.bean.param.auth.AuthOtherDataParam;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.param.user.UserBuildIdParam;
import com.xxl.auth.bean.param.user.UserQueryParam;

import java.util.*;

/**
 * 用户相关（下游应用需实现）
 */
public interface AuthUserService {

    /**
     * 通过用户账号获取用户
     *
     * @param account 参数
     * @return 用户信息
     */
    <T extends User, P extends UserAccount> T getUserByAccount(P account);

    /**
     * 更具用户id获取用户信息
     *
     * @param key 用户id
     * @return 用户信息
     */
    <T extends User, P extends UserKey> T getUserById(P key);

    /**
     * 获取用户所有菜单权限（排序，过滤无效）
     *
     * @param key 用户
     * @param <P> 用户类型
     * @return 用户可访问菜单
     */
    <T extends Menu, P extends UserKey> List<T> getMenuById(P key);

    /**
     * 构建用户session
     *
     * @param param 构建session参数
     * @param host  登录域
     * @param date  登录时间
     * @param <T>   返回session类型
     * @param <P>   参数类型
     * @return 用户session
     */
    <T extends UserSession, P extends User> T buildSession(P param, String host, Date date);

    /**
     * 构建用户负载
     *
     * @param param 构建负载参数
     * @param date  登录时间
     * @param <T>   返回负载类型
     * @param <P>   参数类型
     * @return 用户负载
     */
    <T extends UserPayLoad, P extends User> T buildPayLoad(P param, Date date);

    /**
     * 校验密码是否正确
     *
     * @param textPwd   明文密码
     * @param cipherPwd 密文密码
     * @return 校验结果
     */
    boolean verifyPassword(String textPwd, String cipherPwd);

    /**
     * 加密用户密码
     *
     * @param textPwd 用户明文密码
     * @return 密文密码
     */
    String encryptionPassword(String textPwd);

    /**
     * 添加用户
     *
     * @param user    用户
     * @param roleIds 用户角色
     * @param <T>     用户类型
     */
    <T extends User> void addUser(T user, Set<String> roleIds);

    /**
     * 删除用户
     *
     * @param key 用户id
     * @return 操作状态
     */
    <P extends UserKey> int deleteUser(P key);

    /**
     * 更新用户
     *
     * @param user    用户对象
     * @param roleIds 角色id
     * @return 操作状态
     */
    <T extends User> int updateUser(T user, Set<String> roleIds);

    /**
     * 更新用户状态
     *
     * @param key      用户id
     * @param enable   用户状态
     * @param operator 操作人
     */
    <P extends UserKey> int updateUserStatus(P key, Boolean enable, String operator);

    /**
     * 更新用户个人信息
     *
     * @param user 用户
     */
    <T extends User> int updateUser(T user);

    /**
     * 获取用户详情
     *
     * @param key 用户账号
     * @return 用户详情
     */
    <T extends UserDetail, P extends UserKey> T getUserDetail(P key);

    /**
     * 查询用户列表
     *
     * @param param 查询参数
     * @param <T>   用户类型
     * @param <P>   参数类型
     * @return 用户列表
     */
    <T extends User, P extends UserQueryParam> PageInfo<T> getUserList(P param);

    /**
     * 用户id生成规则
     *
     * @param param 用户id生成参数
     * @param <T>   参数类型
     * @return id
     */
    <T extends UserBuildIdParam> String createUserId(T param);

    /**
     * 构建额外线程变量
     *
     * @param param 参数
     * @param <T>   额外线程变量
     * @param <P>   参数类型
     * @return 额外线程变量
     */
    <T extends AuthOtherThreadData, P extends AuthOtherDataParam> T buildAuthOtherThreadData(P param);

    /**
     * 获取具有某类角色的用户
     *
     * @param param 角色类型
     * @param <T>   角色类型参数类型
     * @param <E>   用户类型
     * @return 符合要求用户
     */
    <T extends TypeParam, E extends User> List<E> getUserByRoleType(T param);

    /**
     * 获取负载类型
     *
     * @return 负载类型
     */
    Class<? extends UserPayLoad> getPayLoadClass();

    /**
     * 获取多用户信息
     *
     * @param group 用户组
     * @param ids   用户id集合
     * @param <T>   用户类型
     * @param <P>   分组类型
     * @return 用户信息
     */
    <T extends User, P extends GroupInterface> Map<String, T> getMore(P group, Collection<String> ids);

}
