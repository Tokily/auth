package com.xxl.auth.mapper.template;


import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.RoleKey;
import com.xxl.auth.bean.base.RoleMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

public interface RoleMenuMapperTemp {

    <P extends GroupInterface> int deleteByPrimaryKey(@Param("group") P group, @Param("ids") String... roleId);

    <T extends RoleMenu, P extends GroupInterface> List<T> selectByPrimaryKey(@Param("group") P group, @Param("ids") String... ids);

    <P extends RoleKey> int addRoleMenu(@Param("key") P key, @Param("menuIds") Set<String> menuIds);

    <T extends RoleMenu, P extends GroupInterface> List<T> selectByGroup(P group);

    <T extends RoleMenu, P extends GroupInterface> int addMore(@Param("group") P group, @Param("values") List<T> data);

}