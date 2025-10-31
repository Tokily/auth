package com.xxl.auth.bean.result;

import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.User;
import com.xxl.auth.bean.auth.UserSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户登录返回
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CertResult {

    /**
     * 用户信息
     */
    private User user;

    /**
     * 用户可访问菜单信息
     */
    private List<Menu> menus;

    /**
     * 用户可访问菜单树
     */
    private List<Menu> menuTree;

    /**
     * 用户session
     */
    private UserSession session;

    /**
     * 用户token
     */
    private String token;

}
