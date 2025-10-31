package com.xxl.auth.config;

import org.springframework.context.annotation.DeferredImportSelector;
import org.springframework.core.type.AnnotationMetadata;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

/**
 * spi选择器；
 * 实现DeferredImportSelector，spring最后扫描；
 * 结合条件注解实现优先使用用户自定义配置
 */
public class AuthConfigImportSelect implements DeferredImportSelector {

    @Override
    public String[] selectImports(AnnotationMetadata importingClassMetadata) {

        //获取AuthConfig相关注册spi子类
        ServiceLoader<AuthConfig> serviceLoader = ServiceLoader.load(AuthConfig.class);

        //整理类名
        List<String> list = new ArrayList<>();
        for (AuthConfig autoConfig : serviceLoader) {
            list.add(autoConfig.getClass().getName());
        }

        //转化为数组返回
        return list.toArray(new String[0]);
    }
}