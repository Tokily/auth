package com.xxl.auth.service.type.template;

import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.service.template.AuthTypeOwnInterface;

/**
 * 有type的策略基类
 */
public interface TypeStrategyInterface {

    /**
     * 类型策略
     *
     * @param ownInterface 拥有类型的service
     * @param type         类型值
     * @param <T>          参数类型
     * @return 空值通过，非空未通过原因
     */
    <T extends TypeParam> String filtration(AuthTypeOwnInterface ownInterface, T type);

}
