package com.xxl.auth.bean.param.menu;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.MenuKey;
import lombok.Data;

/**
 * 菜单参数
 */
@Data
public class MenuKeyParam implements MenuKey {

    /**
     * id
     */
    private String id;

    /**
     * 工厂方法
     *
     * @param id id
     * @return key
     */
    public static MenuKeyParam build(String id) {
        MenuKeyParam param = new MenuKeyParam();
        param.setId(id);

        return param;
    }

    /**
     * 工厂方法
     *
     * @param id id
     * @return key
     */
    public static MenuKeyParam build(GroupInterface group, String id) {
        MenuKeyParam param = new MenuKeyParam();
        param.setId(id);

        return param;
    }

}
