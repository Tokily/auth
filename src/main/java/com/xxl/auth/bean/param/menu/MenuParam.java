package com.xxl.auth.bean.param.menu;

import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.config.RequestType;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 菜单新增、修改参数
 */
@Data
public class MenuParam {

    /**
     * 父级菜单id
     */
    private String parentId="";

    /**
     * 菜单名称
     */
    @NotBlank
    private String name;

    /**
     * 菜单类型
     */
    private Integer menuType = 0;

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
    private Integer sort = 0;

    /**
     * 是否可用
     */
    private Boolean enable = true;

    /**
     * 是否显示
     */
    private Boolean display = true;

    /**
     * 备注
     */
    private String remark;

    /**
     * 拓展参数
     */
    private String extend;

    /**
     * 参数转对象
     *
     * @param createId    操作人
     * @param currentTime 当前时间戳
     * @return 对象
     */
    public Menu toBean(String createId, Long currentTime) {

        Menu menu = new Menu();
        menu.setParentId(this.parentId);
        menu.setName(this.name);
        menu.setMenuType(this.menuType);
        menu.setRequestType(this.requestType);
        menu.setUrl(this.url);
        menu.setSort(this.sort);
        menu.setEnable(this.enable);
        menu.setDisplay(this.display);
        menu.setRemark(this.getRemark());
        menu.setCreateId(createId);
        menu.setCreateTime(currentTime);
        menu.setExtend(this.extend);

        return menu;
    }


}
