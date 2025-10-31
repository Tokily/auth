package com.xxl.auth.service.type;

import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeBase;
import com.xxl.auth.service.template.AuthTypeOwnInterface;
import com.xxl.auth.service.type.template.TypeStrategyInterface;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 唯一类型（仅能有一个）
 */
@Component
public class UniqueType implements TypeStrategyInterface {

    /**
     * 不存在时允许
     *
     * @param ownInterface 拥有类型的service
     * @param type         类型值
     * @param <T>          参数类型
     * @return 限制原因
     */
    @Override
    public <T extends TypeParam> String filtration(AuthTypeOwnInterface ownInterface, T type) {
        List<AuthTypeBase> forType = ownInterface.getForType(type);
        if (forType == null || forType.size() == 0) {
            return null;
        }

        return "The current type already exists";
    }
}
