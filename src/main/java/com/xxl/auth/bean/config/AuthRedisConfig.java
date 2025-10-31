package com.xxl.auth.bean.config;

import lombok.Data;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;

/**
 * 认证授权存储相关配置
 */
@Data
// TODO: 2022/11/24 暂定redis单节点
public class AuthRedisConfig {

    /**
     * redis地址
     */
    private String host = "127.0.0.1";

    /**
     * redis端口
     */
    private Integer port = 6379;

    /**
     * 单节点配置
     */
    private SingleServerConfig singleServerConfig;

    /**
     * 重写默认构造函数（SingleServerConfig不允许继承）
     */
    public AuthRedisConfig() {
        this.singleServerConfig = new Config().useSingleServer();
    }


}
