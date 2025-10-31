package com.xxl.auth.bean.auth;


import com.xxl.auth.bean.base.UserAccount;
import com.xxl.auth.bean.base.UserKey;
import lombok.Data;

import java.util.Date;

/**
 * 用户相关session
 */
@Data
public class UserSession implements UserKey {

    /**
     * id
     */
    private String id;

    /**
     * 用户账号
     */
    private String account;

    /**
     * 登录时间
     */
    private Date loginTime;

    /**
     * 登录域名
     */
    private String loginHost;

    public UserAccount toAccount(String account) {
        UserAccount account1 = new UserAccount();
        account1.setAccount(account);

        return account1;
    }

    public UserKey toKey(String id) {
        UserSession user = new UserSession();
        user.setId(id);
        return user;
    }
}
