package com.xxl.auth.util;

import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.config.RequestType;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * 请求地址相关工具
 */
public class UrlUtil {

    /**
     * 获取全路径
     *
     * @param url  请求地址（不含域）
     * @param type 请求类型
     * @return 全路径
     */
    public static String buildFullUrl(String url, RequestType type) {

        //基本校验
        if (StringUtils.isBlank(url) || type == null) {
            return null;
        }

        //拼接路径
        return buildFullUrl(url, type.name());
    }

    /**
     * 获取全路径
     *
     * @param menu 菜单
     * @return 全路径
     */
    public static String buildFullUrl(Menu menu) {

        //基本校验
        if (menu == null) {
            return null;
        }

        //整理路径
        return buildFullUrl(menu.getUrl(), menu.getRequestType());
    }

    /**
     * 获取全路径
     *
     * @param url    请求地址（不含域）
     * @param method 请求类型
     * @return 全路径
     */
    public static String buildFullUrl(String url, String method) {
        if (StringUtils.isAnyBlank(url, method)) {
            return null;
        }

        return method + ":" + url;
    }

    /**
     * 获取全路径
     *
     * @param request 请求
     * @return 全路径
     */
    public static String buildFullUrl(HttpServletRequest request) {

        //基本校验
        if (request == null) {
            return null;
        }

        //获取请求方式、请求地址
        String method = request.getMethod();
        String url = request.getServletPath();

        //基本校验
        if (StringUtils.isAnyBlank(url, method)) {
            return null;
        }

        return method + ":" + url;
    }

    /**
     * 整理url
     *
     * @param url 不规范url
     * @return 规范url
     */
    public static String buildUrl(String url) {

        //基本校验
        if (StringUtils.isNotBlank(url)) {
            return null;
        }

        //清除空白
        url = url.replaceAll(" ", "");

        //将“\”转化为“/”
        url = url.replaceAll("\\\\", "/");

        //清除多余“/”
        url = url.replaceAll("/*/", "/");

        //首部加上“/”
        url = url.startsWith("/") ? url : "/" + url;

        //尾部去除“/”
        url = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;

        return url;
    }


}
