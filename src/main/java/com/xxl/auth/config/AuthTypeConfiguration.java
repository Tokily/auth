package com.xxl.auth.config;

import com.xxl.auth.service.AuthTypeService;
import com.xxl.auth.service.type.template.TypeStrategyInterface;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.List;

/**
 * 开启扫描类型策略
 */
@ComponentScan("com.xxl.auth.service.type")
public class AuthTypeConfiguration implements AuthConfig {

    @Bean
    public AuthTypeService authTypeService(List<TypeStrategyInterface> typeStrategy) {
        return new AuthTypeService(typeStrategy);
    }

}
