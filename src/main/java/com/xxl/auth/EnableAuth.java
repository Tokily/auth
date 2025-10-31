package com.xxl.auth;

import com.xxl.auth.config.AuthConfigImportSelect;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 认证授权
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(AuthConfigImportSelect.class)
public @interface EnableAuth {
}
