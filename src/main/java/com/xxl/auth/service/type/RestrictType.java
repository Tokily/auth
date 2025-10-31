package com.xxl.auth.service.type;

import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.service.template.AuthTypeOwnInterface;
import com.xxl.auth.service.type.template.TypeStrategyInterface;
import org.springframework.stereotype.Component;

/**
 * 普通类型
 */
@Component
public class RestrictType implements TypeStrategyInterface {

    /**
     * 全限制
     *
     * @param ownInterface 拥有类型的service
     * @param type         类型值
     * @param <T>          参数类型
     * @return 限制原因
     */
    @Override
    public <T extends TypeParam> String filtration(AuthTypeOwnInterface ownInterface, T type) {
        return "restrict type";
    }
}
