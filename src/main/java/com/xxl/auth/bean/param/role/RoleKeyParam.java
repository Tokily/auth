package com.xxl.auth.bean.param.role;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.RoleKey;
import com.xxl.auth.bean.param.menu.MenuKeyParam;
import lombok.Data;

/**
 * 角色主键参数
 */
@Data
public class RoleKeyParam implements RoleKey {

    /**
     * id
     */
    private String id;

    /**
     * 工厂方法
     *
     * @param id 角色id
     * @return 角色key
     */
    public static RoleKeyParam build(String id) {
        RoleKeyParam param = new RoleKeyParam();
        param.setId(id);
        return param;
    }

    /**
     * 工厂方法
     *
     * @param id 角色id
     * @return 角色key
     */
    public static RoleKeyParam build(GroupInterface group, String id) {
        RoleKeyParam param = new RoleKeyParam();
        param.setId(id);
        return param;
    }

    /**
     * 角色key转化为菜单key
     *
     * @param id 角色id
     * @return 菜单key
     */
    public MenuKeyParam toMenuKey(String id) {
        return MenuKeyParam.build(id);
    }
}
