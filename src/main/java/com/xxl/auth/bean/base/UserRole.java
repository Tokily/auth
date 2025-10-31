package com.xxl.auth.bean.base;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户角色关连表
 */
@Data
public class UserRole implements UserKey {

    /**
     * 用户账号
     */
    private String id;

    /**
     * 角色id
     */
    private String roleId;

}
