package com.xxl.auth.interceptor;

import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.interceptor.template.AuthInterceptor;
import com.xxl.auth.interceptor.template.AuthInterceptorConfig;
import lombok.AllArgsConstructor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import java.util.List;

import static com.xxl.auth.bean.config.AuthStaticConfig.*;

/**
 * 拦截器
 */
@AllArgsConstructor
public class AuthDefaultInterceptorConfig implements AuthInterceptorConfig {

    /**
     * 认证拦截器
     */
    private final AuthInterceptor authInterceptor;

    /**
     * 认证通用配置
     */
    private final AuthGeneralConfig config;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        //注册认证授权拦截器
        InterceptorRegistration registration = registry.addInterceptor(authInterceptor);

        //拦截认证授权相关接口
        registration = registration.addPathPatterns(URL_PREFIX + "/**");

        //放开用户登录相关接口
        registration = registration.excludePathPatterns(LOGIN_URL, GET_PHOTO_CODE);

        //拦截用户配置接口
        List<String> interceptUrl = config.getInterceptUrl();
        if (interceptUrl != null) {
            registration = registration.addPathPatterns(interceptUrl);
        }

        //放开用户配置接口
        List<String> notInterceptUrl = config.getNotInterceptUrl();
        if (notInterceptUrl != null) {
            registration.excludePathPatterns(notInterceptUrl);
        }

    }

}
