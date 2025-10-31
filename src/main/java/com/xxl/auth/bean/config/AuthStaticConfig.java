package com.xxl.auth.bean.config;

/**
 * 认证授权静态配置
 */
public class AuthStaticConfig {

    /**
     * 统一url前缀
     */
    public static final String URL_PREFIX = "/d";

    /**
     * 用户登录url
     */
    public static final String LOGIN_URL = "/d/user/login";

    /**
     * 获取图形验证码地址
     */
    public static String GET_PHOTO_CODE = "/d/user/get/photo/code";

}
