package com.xxl.auth.bean.param.menu;

import com.xxl.auth.bean.base.Menu;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 菜单新增、修改参数
 */
@Data
public class MenuUpdateParam extends MenuParam {

    /**
     * 菜单id
     */
    @NotBlank
    private String id;

    @Override
    public Menu toBean(String createId, Long currentTime) {
        Menu menu = super.toBean(createId, currentTime);
        menu.setId(this.getId());
        return menu;
    }
}
