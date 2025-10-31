package com.xxl.auth.bean.param.user;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.param.common.PageParam;
import lombok.Data;

import java.util.Set;

/**
 * 查询用户列表参数
 */
@Data
public class UserQueryParam extends PageParam implements GroupInterface {

    /**
     * 用户id
     */
    private Set<String> id;

    /**
     * 用户账号
     */
    private Set<String> account;

    /**
     * 用户状态
     */
    private Boolean enable;

    /**
     * 创建时间开始
     */
    private Long createTimeBegin;

    /**
     * 创建时间结束
     */
    private Long createTimeEnd;
}
