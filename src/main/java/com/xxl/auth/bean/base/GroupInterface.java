package com.xxl.auth.bean.base;

import com.xxl.auth.bean.common.VerifyInterface;

import java.io.Serializable;

/**
 * 分类参数
 */
public interface GroupInterface extends VerifyInterface, Serializable {

    /**
     * 获取组key
     *
     * @return 组key
     */
    default String getGroupKey() {
        return "#";
    }

    /**
     * 分解group
     *
     * @param group 分组
     */
    default void resolveGroup(GroupInterface group) {

    }
}
