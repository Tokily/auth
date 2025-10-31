package com.xxl.auth.bean.base;

import lombok.Data;

import java.io.Serializable;


/**
 * RBAC基础用户类
 */
@Data
public class User implements UserKey, Serializable {

    /**
     * id
     */
    private String id;

    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String password;

    /**
     * 是否可用
     */
    private Boolean enable;

    /**
     * 是否显示
     */
    private Boolean display;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String createId;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 更新人
     */
    private String updateId;

    /**
     * 更新时间
     */
    private Long updateTime;
}
