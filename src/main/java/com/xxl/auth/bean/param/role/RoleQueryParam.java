package com.xxl.auth.bean.param.role;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.param.common.PageParam;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;


/**
 * 角色查询参数
 */
@Data
public class RoleQueryParam extends PageParam implements GroupInterface {

    /**
     * id
     */
    private Set<String> id;

    /**
     * 父级id
     */
    private Set<String> parentId;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色是否可用
     */
    private Boolean enable;

    /**
     * 角色是否显示
     */
    private Boolean display;

    /**
     * 角色类型
     */
    private Set<Integer> roleType;

    /**
     * 排序开始
     */
    private Integer sortBegin;

    /**
     * 排序结束
     */
    private Integer sortEnd;

    /**
     * 开始时间
     */
    private Long createTimeBegin;

    /**
     * 结束时间
     */
    private Long createTimeEnd;

    /**
     * 过滤方法
     *
     * @param role 角色
     * @param <T>  角色类型
     * @return 是否符合条件
     */
    public <T extends Role> boolean filter(T role) {

        //基本校验
        if (role == null) {
            return false;
        }

        //返回参数
        boolean result;

        //过滤id
        boolean filter = this.getId() != null && this.getId().size() > 0;
        result = !filter || this.getId().contains(role.getId());
        if (!result) {
            return false;
        }

        //过滤父级id
        filter = this.getParentId() != null && this.getParentId().size() > 0;
        result = !filter || this.getParentId().contains(role.getParentId());
        if (!result) {
            return false;
        }

        //过滤名称
        filter = StringUtils.isNotBlank(this.getName());
        result = !filter || StringUtils.isNotBlank(role.getName()) && role.getName().contains(this.getName());
        if (!result) {
            return false;
        }

        //过滤是否可用
        filter = this.getEnable() != null;
        result = !filter || role.getEnable() != null && this.getEnable().equals(role.getEnable());
        if (!result) {
            return false;
        }

        //过滤是否显示
        filter = this.getDisplay() != null;
        result = !filter || role.getDisplay() != null && this.getDisplay().equals(role.getDisplay());
        if (!result) {
            return false;
        }

        //过滤类型
        filter = this.getRoleType() != null && this.getRoleType().size() > 0;
        result = !filter || this.getRoleType().contains(role.getRoleType());
        if (!result) {
            return false;
        }
        //过滤开始时间
        filter = this.getCreateTimeBegin() != null;
        result = !filter || role.getCreateTime() != null && role.getCreateTime() >= this.getCreateTimeBegin();
        if (!result) {
            return false;
        }

        //过滤结束时间
        filter = this.getCreateTimeEnd() != null;
        result = !filter || role.getCreateTime() != null && role.getCreateTime() <= this.getCreateTimeEnd();
        if (!result) {
            return false;
        }

        //过滤排序结束
        filter = this.getSortEnd() != null;
        result = !filter || role.getSort() != null && role.getSort() <= this.getSortEnd();
        if (!result) {
            return false;
        }

        //过滤是否可用
        filter = this.getEnable() != null;
        result = !filter || role.getEnable() != null && this.getEnable().equals(role.getEnable());
        return result;
    }

}
