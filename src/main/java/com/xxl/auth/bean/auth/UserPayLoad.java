package com.xxl.auth.bean.auth;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.UserKey;
import lombok.Data;

import java.util.Date;

/**
 * 用户负载
 */
@Data
public class UserPayLoad implements UserKey {

    /**
     * 用户id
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

}
