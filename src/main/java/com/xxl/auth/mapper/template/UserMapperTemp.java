package com.xxl.auth.mapper.template;


import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.User;
import com.xxl.auth.bean.base.UserAccount;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.param.user.UserQueryParam;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface UserMapperTemp {
    <P extends UserKey> int deleteByPrimaryKey(P key);

    <T extends User> int insert(T record);

    <T extends User, P extends UserKey> T selectByPrimaryKey(P key);

    <T extends User> int updateByPrimaryKeySelective(T record);

    <P extends UserKey> int updateUserStatus(@Param("key") P userKey, @Param("status") boolean status, @Param("updateId") String updateId, @Param("time") long time);

    <T extends User> int updateByPrimaryKey(T record);

    <T extends User, P extends UserQueryParam> List<T> selectList(P param);

    <T extends User, P extends UserAccount> T selectUserByAccount(P param);

    <E extends User, P extends GroupInterface> List<E> selectByIds(@Param("group") P param, @Param("userIds") Collection<String> userIds);

    @MapKey("id")
    <T extends User, P extends GroupInterface> Map<String, T> selectMore(@Param("group") P group, @Param("ids") Collection<String> ids);
}