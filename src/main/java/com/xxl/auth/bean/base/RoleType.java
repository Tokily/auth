package com.xxl.auth.bean.base;

import java.util.Set;

/**
 * 角色类型
 */
public interface RoleType extends RoleKey {

    /**
     * 角色id
     */
    Set<Integer> getType();
}
