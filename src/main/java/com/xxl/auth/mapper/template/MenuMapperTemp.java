package com.xxl.auth.mapper.template;


import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.MenuKey;
import com.xxl.auth.bean.param.menu.MenuQueryParam;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeBase;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface MenuMapperTemp {

    <T extends Menu> int insert(T record);

    <T extends Menu, P extends MenuKey> T selectByPrimaryKey(P key);

    <T extends Menu> int updateByPrimaryKey(T record);

    @MapKey("id")
    <T extends Menu, P extends GroupInterface> Map<String, T> selectAllForMap(P param);

    <P extends GroupInterface> int deleteMore(@Param("group") P group, @Param("ids") String... id);

    <T extends Menu, P extends MenuQueryParam> List<T> selectList(P param);

    <T extends Menu> List<T> selectAllList();

    <T extends TypeParam, E extends AuthTypeBase> List<E> selectByType(T type);

    <T extends Menu, P extends GroupInterface> int insertMore(@Param("group") P group, @Param("values") Collection<T> values);
}