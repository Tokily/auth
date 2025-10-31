package com.xxl.auth.bean.param.role;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.RoleType;
import lombok.Data;

import java.util.Set;

/**
 * 角色主键参数
 */
@Data
public class RoleTypeParam extends RoleKeyParam implements RoleType {

    /**
     * 角色id
     */
    private Set<Integer> type;

    /**
     * 工厂方法
     *
     * @param id   角色id
     * @param type 角色类型
     * @return 角色类型对象
     */
    public static RoleTypeParam build(String id, Set<Integer> type) {
        RoleTypeParam param = new RoleTypeParam();
        param.setId(id);
        param.setType(type);
        return param;
    }

    /**
     * 工厂方法
     *
     * @param id   角色id
     * @param type 角色类型
     * @return 角色类型对象
     */
    public static RoleTypeParam build(GroupInterface group, String id, Set<Integer> type) {
        RoleTypeParam param = new RoleTypeParam();
        param.setId(id);
        param.setType(type);
        return param;
    }
}
