package com.xxl.auth.bean.base;

import org.apache.commons.lang3.StringUtils;

/**
 * 用户主键
 */
public interface UserKey extends GroupInterface {

    /**
     * id
     */
    String getId();

    @Override
    default boolean verify() {
        if (StringUtils.isAnyBlank(getId())) {
            return false;
        }

        return true;
    }
}
