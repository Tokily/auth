package com.xxl.auth.service.template;

import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.UserKey;

import java.util.Set;

/**
 * 认证授权存储相关
 */
public interface AuthStoreService {

    /**
     * 保存用户session
     *
     * @param token   用户token
     * @param session 用户session
     * @param <T>     session类型
     * @param group   用户主键
     * @param <P>     用户主键类型
     */
    <T extends UserSession, P extends GroupInterface> void saveUserSession(P group, String token, T session);

    /**
     * 保存用户可访问url
     *
     * @param key  用户id
     * @param urls 可访问url
     * @return 操作状态
     */
    <P extends UserKey> int saveUserUrls(P key, Set<String> urls);

    /**
     * 获取用户session
     *
     * @param group 用户组
     * @param <P>   组类型
     * @param token 用户token
     * @param <T>   session类型
     * @return 用户session
     */
    <T extends UserSession, P extends GroupInterface> T getUserSession(P group, String token);

    /**
     * 获取用户可访问url
     *
     * @param key 用户账号
     * @return 用户可访问url
     */
    <P extends UserKey> Set<String> getUserUrls(P key);

    /**
     * 获取用户有效session
     *
     * @param token 用户token
     * @param <T>   session类型
     * @return 用户session
     */
    <T extends UserSession, P extends GroupInterface> T getValidUserSession(P group, String token);

    /**
     * 删除session
     *
     * @param group 用户组
     * @param token 用户token
     */
    <P extends GroupInterface> void deleteSession(P group, String token);

    /**
     * 删除session
     *
     * @param group 用户组
     * @param token 用户token
     */
    void deleteSession(String group, String token);

    /**
     * 保存验证码
     *
     * @param key  凭证
     * @param code 短信验证码
     */
    void saveVerifyCode(String key, String code);

    /**
     * 获取验证码
     *
     * @param key 凭证
     * @return 验证码
     */
    String getVerifyCode(String key);

    /**
     * 删除图形验证码
     *
     * @param key 凭证
     */
    void deleteVerifyCode(String key);

}
