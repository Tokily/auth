package com.xxl.auth.service.template;

import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeBase;

import java.util.List;

/**
 * 有type的service实现
 */
public interface AuthTypeOwnInterface {

    /**
     * 更具类型获取数据
     *
     * @param type 类型值
     * @param <E>  返回类型
     * @param <T>  参数类型
     * @return 目标类型数据
     */
    <T extends TypeParam, E extends AuthTypeBase> List<E> getForType(T type);
}
