package com.xxl.auth.bean.param.user;

import com.xxl.auth.bean.base.User;
import com.xxl.auth.bean.base.UserAccount;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

/**
 * 添加用户参数
 */
@Data
public class UserAddParam {

    /**
     * 账号
     */
    @NotBlank
    private String account;

    /**
     * 密码
     */
    @NotBlank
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
     * @param createId    创建人
     * @param currentDate 当前时间
     * @return 用户对象
     */
    public User toBean(String createId, Date currentDate) {
        User user = new User();
        user.setAccount(this.account);
        user.setPassword(this.getPassword());
        user.setEnable(this.enable);
        user.setDisplay(this.display);
        user.setRemark(this.getRemark());
        user.setCreateId(createId);
        user.setCreateTime(currentDate.getTime());

        return user;
    }
}
