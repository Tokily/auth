package com.xxl.auth.bean.base;

import com.xxl.auth.bean.config.RequestType;
import com.xxl.auth.bean.type.AuthTypeBase;
import com.xxl.auth.util.TreeFilter;
import lombok.Data;

import java.util.List;


/**
 * RBAC基础菜单类
 */
@Data
public class Menu<T extends Menu> implements TreeFilter<T>, AuthTypeBase, MenuKey {

    /**
     * id
     */
    private String id;

    /**
     * 父级菜单id
     */
    private String parentId;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 菜单类型
     */
    private Integer menuType;

    /**
     * 请求类型
     */
    private RequestType requestType;

    /**
     * 对应url
     */
    private String url;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 是否可用
     */
    private Boolean enable;

    /**
     * 是否显示
     */
    private Boolean display;

    /**
     * 备注
     */
    private String remark;

    /**
     * 拓展参数
     */
    private String extend;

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
        return menuType;
    }

    @Override
    public void resolveGroup(GroupInterface group) {

    }
}
