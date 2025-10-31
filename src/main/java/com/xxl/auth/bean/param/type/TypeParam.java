package com.xxl.auth.bean.param.type;

import com.xxl.auth.bean.base.GroupInterface;
import lombok.Data;

/**
 * 类型参数
 */
@Data
public class TypeParam implements GroupInterface {

    /**
     * 类型值
     */
    private Integer type;

    public static TypeParam build(Integer type) {
        TypeParam typeParam = new TypeParam();
        typeParam.setType(type);

        return typeParam;
    }

    public static TypeParam build(GroupInterface group,Integer type) {
        TypeParam typeParam = new TypeParam();
        typeParam.setType(type);

        return typeParam;
    }

    public TypeParam changeType(Integer type) {
        this.type = type;
        return this;
    }

}
