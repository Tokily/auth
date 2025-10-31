package com.xxl.auth.bean.result;

import com.xxl.auth.bean.auth.UserSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录返回
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResult<T extends UserSession> {

    /**
     * 状态
     */
    private int status;

    /**
     * 描述
     */
    private String message;

    /**
     * 用户session
     */
    private T session;

}
