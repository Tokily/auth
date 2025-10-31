package com.xxl.auth.bean.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 认证授权数据
 *
 * @param <T> session类型
 * @param <O> 额外数据类型
 */
@Data
@AllArgsConstructor
public class AuthThreadData<T extends UserSession, O extends AuthOtherThreadData> {

    /**
     * session
     */
    private T session;

    /**
     * 请求地址
     */
    private O otherData;

}
