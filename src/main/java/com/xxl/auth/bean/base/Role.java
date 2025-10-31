package com.xxl.auth.bean.base;

import com.xxl.auth.bean.type.AuthTypeBase;
import com.xxl.auth.util.TreeFilter;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
/**
 * RBAC基础角色类
 */
public class Role<T extends Role> implements TreeFilter<T>, AuthTypeBase, RoleKey {

    /**
     * id
     */
    private String id;

    /**
     * 父级id
     */
    private String parentId;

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
    private Integer roleType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建人
     */
    private String createId;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 更新人
     */
    private String updateId;

    /**
     * 更新时间
     */
    private Long updateTime;

    /**
     * 子节点
     */
    private List<T> children;

    @Override
    public Integer getType() {
        return roleType;
    }
}
