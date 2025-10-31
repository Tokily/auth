package com.xxl.auth.bean.base;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 菜单主键
 */
public interface MenuKey extends GroupInterface {

    /**
     * 菜单id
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
