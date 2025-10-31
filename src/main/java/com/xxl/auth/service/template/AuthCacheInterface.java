package com.xxl.auth.service.template;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.param.menu.MenuBuildIdParam;

import java.util.UUID;

/**
 * 认证授权缓存相关接口
 */
public interface AuthCacheInterface {

    /**
     * 重载缓存数据
     */
    void reload();

    /**
     * 数据key
     *
     * @param group 组
     * @return 数据key
     */
    String getKey(GroupInterface group);

    /**
     * 生成规则
     *
     * @param param id生成参数
     * @param <T>   参数类型
     * @return id
     */
    default <T extends MenuBuildIdParam> String createId(T param) {
        String result = UUID.randomUUID().toString();
        return result.replaceAll("-", "");
    }

}
