package com.xxl.auth.bean.base;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色菜单关联表
 */
@Data
public class RoleMenu implements RoleKey {

    /**
     * 角色id
     */
    private String roleId;

    /**
     * 菜单id
     */
    private String menuId;

    @Override
    public String getId() {
        return roleId;
    }
}
