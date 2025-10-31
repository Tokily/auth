package com.xxl.auth.bean.detail;

import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.Role;
import lombok.Data;

import java.util.List;

/**
 * 角色详情
 */
@Data
public class RoleDetail<T extends Menu, R extends Role> {

    /**
     * 角色
     */
    private R info;

    /**
     * 菜单
     */
    List<T> menuList;

}
