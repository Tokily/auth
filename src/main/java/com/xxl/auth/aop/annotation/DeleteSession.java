package com.xxl.auth.aop.annotation;

import java.lang.annotation.*;

/**
 * 删除用户session
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DeleteSession {

    /**
     * 账号参数对应的key
     */
    String idKey();

    /**
     * 分组key
     */
    String groupKey();

}
