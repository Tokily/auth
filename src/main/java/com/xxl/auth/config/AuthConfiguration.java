package com.xxl.auth.config;

import com.github.pagehelper.PageInterceptor;
import com.xxl.auth.aop.execute.AuthAopExecute;
import com.xxl.auth.bean.config.AuthDataSourceConfig;
import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.bean.config.AuthRedisConfig;
import com.xxl.auth.condition.ConditionalInterceptor;
import com.xxl.auth.condition.ConditionalMapper;
import com.xxl.auth.condition.ConditionalPage;
import com.xxl.auth.condition.ConditionalRedis;
import com.xxl.auth.interceptor.AuthDefaultInterceptor;
import com.xxl.auth.interceptor.AuthDefaultInterceptorConfig;
import com.xxl.auth.interceptor.template.AuthInterceptor;
import com.xxl.auth.interceptor.template.AuthInterceptorConfig;
import com.xxl.auth.mapper.template.*;
import com.xxl.auth.service.*;
import com.xxl.auth.service.template.*;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;

/**
 * 认证授权配置相关入口
 */
@Slf4j
public class AuthConfiguration implements AuthConfig {

    /**
     * 若用户未指定配置，则注入当前配置
     *
     * @return 认证授权相关配置
     */
    @Bean
    @ConditionalOnMissingBean(AuthGeneralConfig.class)
    @ConfigurationProperties("auth.general")
    public AuthGeneralConfig createAuthGeneralConfig() {
        AuthGeneralConfig authGeneralConfig = new AuthGeneralConfig();

        log.info("认证授权，初始默认通用配置authGeneralConfig");
        return authGeneralConfig;
    }

    /**
     * 用户未指定authRedis配置时注入
     *
     * @return authRedis配置
     */
    @Bean
    @ConditionalOnMissingBean(AuthRedisConfig.class)
    @ConfigurationProperties("auth.redis")
    public AuthRedisConfig createAuthRedisConfig() {
        AuthRedisConfig config = new AuthRedisConfig();

        log.info("认证授权，初始默认redis配置AuthRedisConfig");
        return config;
    }

    /**
     * 用户未自定义认证存储时注入
     *
     * @return 认证存储配置
     */
    @Bean
    @ConditionalOnMissingBean(AuthDataSourceConfig.class)
    @ConfigurationProperties("auth.store")
    public AuthDataSourceConfig createAuthStoreConfig() {
        AuthDataSourceConfig authDataSourceConfig = new AuthDataSourceConfig();

        log.info("认证授权，初始默认数据源配置authDataSourceConfig");
        return authDataSourceConfig;
    }

    /**
     * 用户使用默认认证存储但未注入redis时注入redis
     *
     * @param redisConfig authRedis配置
     * @return
     */
    @Bean
    @ConditionalRedis
    @ConditionalOnMissingBean({AuthStoreService.class, RedissonClient.class})
    public RedissonClient createRedissonClient(AuthRedisConfig redisConfig) {

        // TODO: 2022/11/24 暂定redis单节点
        Config config = new Config();
        SingleServerConfig singleServerConfig = config.useSingleServer();
        SingleServerConfig serverConfig = redisConfig.getSingleServerConfig();

        //Redis地址
        String address = "redis://" + redisConfig.getHost() + ":" + redisConfig.getPort();
        serverConfig.setAddress(address);

        //拷贝属性
        BeanUtils.copyProperties(serverConfig, singleServerConfig);

        log.info("认证授权，初始默认RedissonClient");
        return Redisson.create(config);
    }

    /**
     * 用户需要默认mapper但未指定dataSource时注入
     *
     * @param config 认证存储配置
     * @return dataSource
     */
    @Bean
    @ConditionalMapper
    @ConditionalOnMissingBean({DataSource.class, DataSourceAutoConfiguration.class})
    public DataSource createDataSource(AuthDataSourceConfig config) {
        HikariDataSource dataSource = new HikariDataSource(config);

        log.info("认证授权，初始默认数据源HikariDataSource");
        return dataSource;
    }

    /**
     * 用户未指定分页插件时，自动注入pageHelper
     *
     * @return pageHelper
     */
    @Bean
    @ConditionalPage
    public PageInterceptor pageInterceptor() {
        PageInterceptor pageInterceptor = new PageInterceptor();
        //使用默认配置
        /*Properties properties=new Properties();
        properties.setProperty("配置项", "配置值");
        pageInterceptor.setProperties(properties);*/
        return pageInterceptor;
    }

    /**
     * 用户使用默认mapper，尚未注入SqlSessionFactory
     *
     * @param dataSource      数据源
     * @param pageInterceptor 分页插件
     * @return SqlSessionFactory
     * @throws Exception 可能出现异常
     */
    @Bean
    @ConditionalMapper
    @ConditionalOnMissingBean(SqlSessionFactory.class)
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource, PageInterceptor pageInterceptor) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();

        //设置数据源、分页插件
        factoryBean.setDataSource(dataSource);
        factoryBean.setPlugins(pageInterceptor);

        log.info("认证授权，初始默认SqlSessionFactory");
        return factoryBean.getObject();
    }

    /**
     * 用户需要使用默认mapper时
     *
     * @return mapperScannerConfigurer
     */
    @Bean
    @ConditionalMapper
    public MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer mapperScannerConfigurer = new MapperScannerConfigurer();
        mapperScannerConfigurer.setBasePackage("com.xxl.auth.mapper.imp");

        log.info("认证授权，扫描并注入默认mapper");
        return mapperScannerConfigurer;
    }

    /**
     * 用户未指定存储策略，使用默认策略
     *
     * @param redissonClient redis相关
     * @param config         认证授权相关配置
     * @return 默认存储策略
     */
    @Bean
    @ConditionalOnMissingBean(AuthStoreService.class)
    public AuthStoreService createAuthStoreService(RedissonClient redissonClient, AuthGeneralConfig config) {
        AuthDefaultStoreService authDefaultStoreService = new AuthDefaultStoreService(redissonClient, config);

        log.info("认证授权，初始默认认证授权相关存储");
        return authDefaultStoreService;
    }

    /**
     * 用户未指定角色相关service，注入默认角色相关service
     *
     * @param roleMapper     角色相关mapper
     * @param redissonClient redis相关
     * @param generalConfig  通用配置
     * @return 默认角色相关service
     */
    @Bean
    @ConditionalOnMissingBean(AuthRoleService.class)
    public AuthRoleService createAuthRoleService(RoleMapperTemp roleMapper, RedissonClient redissonClient, AuthGeneralConfig generalConfig) {
        return new AuthDefaultRoleService(roleMapper, redissonClient, generalConfig);
    }

    /**
     * 用户未指定用户角色相关service，注入默认用户角色相关service
     *
     * @param userRoleMapper 用户角色相关mapper
     * @param roleService    角色相关service
     * @return 用户角色相关service
     */
    @Bean
    @ConditionalOnMissingBean(AuthUserRoleService.class)
    public AuthUserRoleService createAuthUserRoleService(UserRoleMapperTemp userRoleMapper, AuthRoleService roleService) {
        return new AuthDefaultUserRoleService(userRoleMapper, roleService);
    }

    /**
     * 用户未指定菜单相关service，注入默认菜单相关service
     *
     * @param mapper         菜单相关mapper
     * @param redissonClient redis
     * @param generalConfig  通用配置
     * @return 菜单相关service
     */
    @Bean
    @ConditionalOnMissingBean(AuthMenuService.class)
    public AuthMenuService createAuthMenuService(MenuMapperTemp mapper, RedissonClient redissonClient, AuthGeneralConfig generalConfig) {
        return new AuthDefaultMenuService(mapper, redissonClient, generalConfig);
    }

    /**
     * 用户未指定角色菜单相关service，注入默认角色菜单相关service
     *
     * @param roleMenuMapper 角色菜单相关mapper
     * @param menuService    菜单相关service
     * @param roleService    角色相关service
     * @return 角色菜单相关service
     */
    @Bean
    @ConditionalOnMissingBean(AuthRoleMenuService.class)
    public AuthRoleMenuService createAuthRoleMenuService(RoleMenuMapperTemp roleMenuMapper, AuthMenuService menuService, AuthRoleService roleService) {
        return new AuthDefaultRoleMenuService(roleMenuMapper, menuService, roleService);
    }

    /**
     * 用户指定用户操作，使用默认策略
     *
     * @param userMapper      用户相关mapper
     * @param userRoleService 用户角色相关
     * @param roleMenuService 菜单角色相关
     * @return 默认存用户操作
     */
    @Bean
    @ConditionalOnMissingBean(AuthUserService.class)
    public AuthUserService createAuthUserService(UserMapperTemp userMapper, AuthUserRoleService userRoleService, AuthRoleMenuService roleMenuService) {
        log.info("认证授权，初始默认用户service");
        return new AuthDefaultUserService(userMapper, userRoleService, roleMenuService);
    }

    /**
     * 注入认证授权相关service
     *
     * @param authUserService 用户相关service，调用方实现并注入
     * @param storeService    存储策略
     * @return 认证授权相关service
     */
    @Bean
    public AuthService createAuthService(AuthUserService authUserService, AuthStoreService storeService, AuthGeneralConfig config, AuthMenuService menuService) {
        log.info("认证授权，初始认证授权service");
        return new AuthService(authUserService, storeService, config, menuService);
    }

    /**
     * 用户未指定拦截器，注入默认拦截器
     *
     * @return 拦截器
     */
    @Bean
    @ConditionalOnMissingBean(AuthInterceptor.class)
    @ConditionalInterceptor
    public AuthDefaultInterceptor createInterceptor(AuthGeneralConfig config, AuthService authService, AuthUserService userService) {
        return new AuthDefaultInterceptor(config, authService, userService);
    }

    /**
     * 用户未指定拦截器配置，注入默认拦截器配置
     *
     * @return 拦截器配置
     */
    @Bean
    @ConditionalOnMissingBean(AuthInterceptorConfig.class)
    public AuthInterceptorConfig createInterceptorConfig(AuthInterceptor interceptor, AuthGeneralConfig config) {
        return new AuthDefaultInterceptorConfig(interceptor, config);
    }

    /**
     * 注入认证授权aop
     *
     * @param storeService 认证授权存储相关
     * @return 认证授权aop
     */
    @Bean
    public AuthAopExecute createAuthAopExecute(AuthStoreService storeService) {
        return new AuthAopExecute(storeService);
    }


}
