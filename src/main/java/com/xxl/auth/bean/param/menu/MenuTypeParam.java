package com.xxl.auth.bean.param.menu;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.MenuType;
import lombok.Data;

import java.util.Set;

/**
 * 菜单参数
 */
@Data
public class MenuTypeParam extends MenuKeyParam implements MenuType {

    /**
     * 菜单类型
     */
    private Set<Integer> type;

    /**
     * 工厂方法
     *
     * @param id   id
     * @param type 类型
     * @return 类型参数
     */
    public static MenuTypeParam build(String id, Set<Integer> type) {
        MenuTypeParam param = new MenuTypeParam();
        param.setId(id);
        param.setType(type);
        return param;
    }

    /**
     * 工厂方法
     *
     * @param id   id
     * @param type 类型
     * @return 类型参数
     */
    public static MenuTypeParam build(GroupInterface group, String id, Set<Integer> type) {
        MenuTypeParam param = new MenuTypeParam();
        param.setId(id);
        param.setType(type);
        return param;
    }

}
