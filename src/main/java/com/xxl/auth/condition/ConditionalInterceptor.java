package com.xxl.auth.condition;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.lang.annotation.*;

/**
 * 是否使用默认controller
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ConditionalOnProperty(value = "auth.general.use-default-interceptor", havingValue = "true")
public @interface ConditionalInterceptor {
}
