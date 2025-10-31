package com.xxl.auth.bean.param.user;

import com.xxl.auth.bean.base.User;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.Set;

/**
 * 跟新用户相关参数
 */
@Data
public class UserUpdateParam {

    /**
     * 账号
     */
    @NotBlank
    private String id;

    /**
     * 密码
     */
    private String password;

    /**
     * 是否可用
     */
    private Boolean enable = true;

    /**
     * 是否显示
     */
    private Boolean display = true;

    /**
     * 备注
     */
    private String remark;

    /**
     * 用户角色
     */
    private Set<String> roles;

    /**
     * 参数转对象
     *
     * @param userOld     更新前用户
     * @param updateId    更新人
     * @param currentDate 当前时间
     * @return 用户对象
     */
    public User toBean(User userOld, String updateId, Date currentDate) {
        User user = new User();
        user.setId(this.id);
        user.setEnable(this.enable);
        user.setDisplay(this.display);
        user.setRemark(this.getRemark());
        user.setUpdateId(updateId);
        user.setUpdateTime(currentDate.getTime());

        user.setCreateId(userOld.getCreateId());
        user.setCreateTime(userOld.getCreateTime());

        return user;
    }
}
