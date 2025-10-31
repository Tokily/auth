package com.xxl.auth.bean.param.menu;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.config.RequestType;
import com.xxl.auth.bean.param.common.PageParam;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;

/**
 * 菜单查询参数
 */
@Data
public class MenuQueryParam extends PageParam implements GroupInterface {

    /**
     * 菜单id
     */
    private Set<String> id;

    /**
     * 父级菜单id
     */
    private Set<String> parentId;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 菜单类型
     */
    private Set<Integer> menuType;

    /**
     * 请求类型
     */
    private Set<RequestType> requestType;

    /**
     * 对应url
     */
    private String url;

    /**
     * 排序开始
     */
    private Integer sortBegin;

    /**
     * 排序结束
     */
    private Integer sortEnd;

    /**
     * 是否可用
     */
    private Boolean enable;

    /**
     * 是否显示
     */
    private Boolean display;

    /**
     * 创建时间开始
     */
    private Long createTimeBegin;

    /**
     * 创建时间结束
     */
    private Long createTimeEnd;

    /**
     * 过滤方法
     *
     * @param menu 菜单
     * @param <T>  菜单类型
     * @return 是否通过
     */
    public <T extends Menu> boolean filter(T menu) {

        //基本校验
        if (menu == null) {
            return false;
        }

        //返回参数
        boolean result = true;

        //过滤id
        boolean filter = this.getId() != null && this.getId().size() > 0;
        result = filter ? this.getId().contains(menu.getId()) : true;
        if (result == false) {
            return false;
        }

        //过滤父级id
        filter = this.getParentId() != null && this.getParentId().size() > 0;
        result = filter ? this.getParentId().contains(menu.getParentId()) : true;
        if (result == false) {
            return false;
        }

        //过滤名称
        filter = StringUtils.isNotBlank(this.getName());
        result = filter ? StringUtils.isNotBlank(menu.getName()) && menu.getName().contains(this.getName()) : true;
        if (result == false) {
            return false;
        }

        //过滤类型
        filter = this.getMenuType() != null && this.getMenuType().size() > 0;
        result = filter ? this.getMenuType().contains(menu.getMenuType()) : true;
        if (result == false) {
            return false;
        }

        //过滤请求类型
        filter = this.getRequestType() != null && this.getRequestType().size() > 0;
        result = filter ? this.getRequestType().contains(menu.getRequestType()) : true;
        if (result == false) {
            return false;
        }

        //过滤url
        filter = StringUtils.isNotBlank(this.getUrl());
        result = filter ? StringUtils.isNotBlank(menu.getUrl()) && menu.getUrl().contains(this.getUrl()) : true;
        if (result == false) {
            return false;
        }

        //过滤排序开始
        filter = this.getSortBegin() != null;
        result = filter ? menu.getSort() != null && menu.getSort() >= this.getSortBegin() : true;
        if (result == false) {
            return false;
        }

        //过滤排序结束
        filter = this.getSortEnd() != null;
        result = filter ? menu.getSort() != null && menu.getSort() <= this.getSortEnd() : true;
        if (result == false) {
            return false;
        }

        //过滤是否可用
        filter = this.getEnable() != null;
        result = filter ? menu.getEnable() != null && this.getEnable().equals(menu.getEnable()) : true;
        if (result == false) {
            return false;
        }

        //过滤是否显示
        filter = this.getDisplay() != null;
        result = filter ? menu.getDisplay() != null && this.getDisplay().equals(menu.getDisplay()) : true;
        if (result == false) {
            return false;
        }

        //过滤开始时间
        filter = this.getCreateTimeBegin() != null;
        result = filter ? menu.getCreateTime() != null && menu.getCreateTime() >= this.getCreateTimeBegin() : true;
        if (result == false) {
            return false;
        }

        //过滤结束时间
        filter = this.getCreateTimeEnd() != null;
        result = filter ? menu.getCreateTime() != null && menu.getCreateTime() <= this.getCreateTimeEnd() : true;
        if (result == false) {
            return false;
        }

        return true;
    }
}
