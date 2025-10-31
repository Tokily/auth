package com.xxl.auth.bean.param.user;

import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.param.role.RoleKeyParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户主键参数
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserKeyParam implements UserKey {

    /**
     * 用户id
     */
    private String id;

    public static UserKeyParam build(String id) {
        return new UserKeyParam(id);
    }

    public RoleKeyParam toRoleKey(String id) {
        return RoleKeyParam.build(id);
    }
}
