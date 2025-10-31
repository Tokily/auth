package com.xxl.auth.bean.param.role;

import com.xxl.auth.bean.base.Role;
import lombok.Data;

import javax.validation.constraints.NotBlank;


/**
 * 角色新增、修改参数
 */
@Data
public class RoleUpdateParam extends RoleParam {

    /**
     * id
     */
    @NotBlank
    private String id;

    /**
     * 参数转对象
     *
     * @param createId   操作人
     * @param createTime 当前时间
     * @return 目标对象
     */
    public Role toBean(String createId, Long createTime) {
        Role role = super.toBean(createId, createTime);
        role.setId(this.getId());
        return role;
    }

}
