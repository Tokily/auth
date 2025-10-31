package com.xxl.auth.bean.param.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 构建额外线程变量参数
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthOtherDataParam {

    /**
     * 当前url
     */
    private String url;

    /**
     * 域名
     */
    private String hostname;

}
