package com.xxl.auth.bean.param.role;

import com.xxl.auth.bean.base.Role;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Set;


/**
 * 角色新增、修改参数
 */
@Data
public class RoleParam {

    /**
     * 父级id
     */
    private String parentId = "";

    /**
     * 角色名称
     */
    @NotBlank
    private String name;

    /**
     * 角色是否可用
     */
    private Boolean enable = true;

    /**
     * 角色是否显示
     */
    private Boolean display = true;

    /**
     * 角色类型
     */
    private Integer roleType = 0;

    /**
     * 备注
     */
    private String remark;

    /**
     * 排序
     */
    private Integer sort = 0;

    /**
     * 菜单id
     */
    private Set<String> menuIds;

    /**
     * 参数转对象
     *
     * @param createId   操作人
     * @param createTime 当前时间
     * @return 目标对象
     */
    public Role toBean(String createId, Long createTime) {
        Role role = new Role();
        role.setParentId(this.getParentId());
        role.setName(this.getName());
        role.setEnable(this.getEnable());
        role.setDisplay(this.getDisplay());
        role.setRoleType(this.getRoleType());
        role.setRemark(this.getRemark());
        role.setSort(this.getSort());
        role.setCreateId(createId);
        role.setCreateTime(createTime);
        return role;
    }

}
