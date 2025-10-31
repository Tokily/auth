package com.xxl.auth.condition;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.lang.annotation.*;

/**
 * 是否使用默认controller
 */
// TODO: 2022/11/30 考虑每个controller单独配置
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ConditionalOnProperty(value = "auth.general.use-default-controller", havingValue = "true")
public @interface ConditionalController {
}
