package com.xxl.auth.mapper.template;


import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.RoleKey;
import com.xxl.auth.bean.param.role.RoleQueryParam;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeBase;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface RoleMapperTemp {
    <P extends GroupInterface> int deleteByPrimaryKey(@Param("group") P group, @Param("ids") String... id);

    <T extends Role> int insert(T record);

    <T extends Role, P extends RoleKey> T selectByPrimaryKey(P key);

    <T extends Role> int updateByPrimaryKey(T record);

    @MapKey("id")
    <T extends Role, P extends GroupInterface> Map<String, T> selectAllForMap(P group);

    <T extends Role, P extends RoleQueryParam> List<T> selectList(P param);

    <T extends TypeParam, E extends AuthTypeBase> List<E> selectByType(T type);

    /**
     * 获取所有角色
     *
     * @return
     */
    <T extends Role> List<T> selectAllList();

    <T extends Role, P extends GroupInterface> int insertMore(@Param("group") P group, @Param("values") Collection<T> values);
}