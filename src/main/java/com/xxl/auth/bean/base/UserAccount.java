package com.xxl.auth.bean.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * 用户account
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount implements GroupInterface {

    /**
     * 用户账号
     */
    private String account;

    @Override
    public boolean verify() {
        if (StringUtils.isBlank(account)) {
            return false;
        }

        return true;
    }

}
