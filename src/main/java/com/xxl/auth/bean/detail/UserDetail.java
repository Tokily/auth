package com.xxl.auth.bean.detail;

import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.User;
import lombok.Data;

import java.util.List;

/**
 * 用户详情
 *
 * @param <T> 用户拥有菜单类型
 */
@Data
public class UserDetail<T extends Menu, R extends Role, U extends User> {

    /**
     * 用户信息
     */
    private U info;


    /**
     * 用户菜单
     */
    private List<T> menu;

    /**
     * 用户角色
     */
    private List<R> role;

}
