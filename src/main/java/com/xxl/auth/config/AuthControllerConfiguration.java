package com.xxl.auth.config;

import com.xxl.auth.condition.ConditionalController;
import org.springframework.context.annotation.ComponentScan;

/**
 * 开启扫描controller
 */
@ComponentScan("com.xxl.auth.controller")
@ConditionalController
public class AuthControllerConfiguration implements AuthConfig {
}
