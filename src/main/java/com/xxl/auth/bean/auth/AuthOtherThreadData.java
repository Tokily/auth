package com.xxl.auth.bean.auth;

import lombok.Data;

/**
 * 认证授权额外线程变量数据
 */
@Data
public class AuthOtherThreadData {

    /**
     * 请求地址
     */
    private String url;

    /**
     * 域名
     */
    private String hostname;

}
