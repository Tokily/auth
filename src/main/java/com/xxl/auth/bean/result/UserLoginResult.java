package com.xxl.auth.bean.result;

import com.xxl.auth.bean.base.Menu;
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
public class UserLoginResult {

    /**
     * 用户可访问菜单信息
     */
    private List<Menu> menus;

    /**
     * 用户token
     */
    private String token;

}
