package com.xxl.auth.mapper.template;

import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.base.UserRole;
import com.xxl.auth.bean.param.user.UserKeyParam;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface UserRoleMapperTemp {
    <P extends UserKey> int deleteByPrimaryKey(P key);

    <P extends UserKey> int insert(@Param("key") P key, @Param("roleIds") Set<String> roleIds);

    <T extends UserRole, P extends UserKey> List<T> selectByPrimaryKey(P key);

    <P extends GroupInterface> Set<String> selectUserByRole(@Param("group") P group, @Param("roleIds") Collection<String> roleIds);
}