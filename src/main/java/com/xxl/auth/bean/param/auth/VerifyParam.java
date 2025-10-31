package com.xxl.auth.bean.param.auth;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 验证相关参数
 */
@Data
public class VerifyParam {
    /**
     * 验证码
     */
    private String code;

    /**
     * 设备标识
     */
    private String key;

    /**
     * 参数自检方法（子类覆盖）
     *
     * @return 校验未通过原因
     */
    public String verify() {
        //基本校验
        if (StringUtils.isAnyBlank(code, key)) {
            return "verify code is empty";
        }

        //校验通过
        return null;
    }
}
