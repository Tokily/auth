package com.xxl.auth.bean.base;

import org.apache.commons.lang3.StringUtils;

/**
 * 角色主键
 */
public interface RoleKey extends GroupInterface {

    /**
     * id
     */
    String getId();

    @Override
    default boolean verify() {
        if (StringUtils.isBlank(getId())) {
            return false;
        }

        return true;
    }
}
