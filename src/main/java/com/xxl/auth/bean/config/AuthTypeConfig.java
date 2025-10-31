package com.xxl.auth.bean.config;

import com.xxl.auth.service.type.template.TypeStrategyInterface;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 类型配置类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthTypeConfig {

    /**
     * 类型名称
     */
    private String name;

    /**
     * 当前类型添加策略
     */
    private HashMap<OperationType, Class<? extends TypeStrategyInterface>> strategy = new HashMap<>();

}
