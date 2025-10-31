package com.xxl.auth.bean.config;

import com.xxl.auth.bean.type.AuthTypeCategory;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/**
 * 认证授权存储相关配置
 */
@Data
public class AuthGeneralConfig {

    /**
     * 是否开启图形验证码
     */
    private Boolean openCode = true;

    /**
     * 图形验证码缓存key
     */
    private String codeKey = "photo_code";

    /**
     * 图形验证码有效时长（s）
     */
    private Integer codeOverdue = 300;

    /**
     * 用户可访问url缓存key
     */
    private String userUrlKey = "user_urls";

    /**
     * 用户session缓存key
     */
    private String sessionKey = "user_session";

    /**
     * session有效时长（分）
     */
    private Integer sessionOverdue = 100;

    /**
     * token有效时长（分）
     */
    private Integer tokenOverdue = 10;

    /**
     * 是否开启session续时
     */
    private Boolean openTokenContinuance = true;

    /**
     * 是否开启多域名共享session
     */
    private Boolean openMultiHost = true;

    /**
     * 是否允许多session
     */
    private Boolean allowMoreSession = true;

    /**
     * 角色缓存key
     */
    private String roleKey = "roleKey";

    /**
     * 菜单缓存
     */
    private String menuKey = "menuKey";

    /**
     * jwt密钥
     */
    private String jwtSecret = "123456";

    /**
     * 是否使用默认mapper
     */
    private Boolean useDefaultMapper;

    /**
     * 是否使用默认redis
     */
    private Boolean useDefaultRedis;

    /**
     * 是否使用默认controller
     */
    private Boolean useDefaultController;

    /**
     * 使用默认分页插件
     */
    private Boolean useDefaultPage;

    /**
     * 需要拦截的url
     */
    private List<String> interceptUrl = new ArrayList<>();

    /**
     * 需要放开的url
     */
    private List<String> notInterceptUrl = new ArrayList<>();

    /**
     * 登录即可访问url，请求方式:url
     */
    private HashSet<String> loginAllowUrl = new HashSet<>();

    /**
     * 拥有所有权限用户
     */
    private HashSet<String> superId = new HashSet<>();

    /**
     * 角色类型配置
     */
    private HashMap<AuthTypeCategory, HashMap<Integer, AuthTypeConfig>> type = new HashMap<>();
}

