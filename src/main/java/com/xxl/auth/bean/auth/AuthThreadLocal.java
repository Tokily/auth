package com.xxl.auth.bean.auth;

/**
 * 用户线程变量
 */
public class AuthThreadLocal {

    /**
     * 初始化线程变量
     */
    private static final ThreadLocal<AuthThreadData> LOCAL = new ThreadLocal<>();

    /**
     * 不允许外部构造
     */
    private AuthThreadLocal() {
    }

    /**
     * 设置数据
     *
     * @param authThreadData 用户线程数据
     */
    public static void set(AuthThreadData authThreadData) {
        LOCAL.set(authThreadData);
    }

    /**
     * 获取用户认证授权线程变量
     *
     * @param <T> 用户session类型
     * @param <O> 扩展数据类型
     * @return 认证授权线程变量
     */
    public static <T extends UserSession, O extends AuthOtherThreadData> AuthThreadData<T, O> get() {

        //获取用用户数据
        AuthThreadData<T, O> authThreadData = LOCAL.get();
        return authThreadData;
    }

    /**
     * 获取用户session
     *
     * @param <T> 用户session类型
     * @return 用户session
     */
    public static <T extends UserSession> T getSession() {

        //获取用用户数据
        AuthThreadData<T, AuthOtherThreadData> authThreadData = LOCAL.get();
        if (authThreadData == null) {
            return null;
        }

        //用户session
        return authThreadData.getSession();
    }

    /**
     * 获取用户账号
     *
     * @return 用户账号
     */
    public static String getAccount() {

        //获取用户session
        UserSession userSession = getSession();

        if (userSession == null || userSession.getAccount() == null) {
            throw new RuntimeException("Please log in again!");
        }

        //获取用户账号
        return userSession.getAccount();
    }

    /**
     * 获取用户id
     *
     * @return 用户id
     */
    public static String getId() {

        //获取用户session
        UserSession userSession = getSession();

        if (userSession == null || userSession.getId() == null) {
            throw new RuntimeException("Please log in again!");
        }

        //获取用户id
        return userSession.getId();
    }

    /**
     * 获取当前url
     *
     * @return 当前url
     */
    public static String getUrl() {

        //获取数据据
        AuthThreadData<UserSession, AuthOtherThreadData> authThreadData = LOCAL.get();
        if (authThreadData == null) {
            return null;
        }

        //获取其他数据
        AuthOtherThreadData otherData = authThreadData.getOtherData();
        if (otherData == null) {
            return null;
        }

        //获取url
        return otherData.getUrl();
    }

    /**
     * 清除线程变量
     */
    public static void remove() {
        LOCAL.remove();
    }

}
