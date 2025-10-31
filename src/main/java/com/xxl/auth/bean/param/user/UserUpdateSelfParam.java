package com.xxl.auth.bean.param.user;

import com.xxl.auth.bean.base.User;
import lombok.Data;

import java.util.Date;

/**
 * 更新用户个人信息参数
 */
@Data
public class UserUpdateSelfParam {

    /**
     * 密码
     */
    private String password;

    /**
     * 参数转对象
     *
     * @param updateId    更新人
     * @param currentDate 当前时间
     * @return 用户对象
     */
    public User toBean(String updateId, Date currentDate) {
        User user = new User();
        user.setId(updateId);
        user.setUpdateId(updateId);
        user.setUpdateTime(currentDate.getTime());

        return user;
    }
}
