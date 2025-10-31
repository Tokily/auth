package com.xxl.auth.bean.base;

import java.util.Set;

/**
 * 菜单类型
 */
public interface MenuType extends MenuKey {

    /**
     * 角色id
     */
    Set<Integer> getType();
}
