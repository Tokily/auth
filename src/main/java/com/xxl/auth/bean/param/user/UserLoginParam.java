package com.xxl.auth.bean.param.user;

import com.xxl.auth.bean.param.auth.VerifyParam;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户登录参数
 */
@Data
public class UserLoginParam {

    /**
     * 用户账号
     */
    @NotBlank
    private String account;

    /**
     * 用户密码
     */
    @NotBlank
    private String password;

    /**
     * 验证相关参数
     */
    private VerifyParam verify = new VerifyParam();

}
