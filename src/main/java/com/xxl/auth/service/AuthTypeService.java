package com.xxl.auth.service;

import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.bean.config.AuthTypeConfig;
import com.xxl.auth.bean.config.OperationType;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.type.AuthTypeCategory;
import com.xxl.auth.service.template.AuthTypeOwnInterface;
import com.xxl.auth.service.type.template.TypeStrategyInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@Slf4j
public class AuthTypeService {

    @Autowired
    private AuthGeneralConfig config;

    /**
     * 暂存所有类型策略
     */
    private final Map<String, TypeStrategyInterface> strategyMap = new HashMap<>();

    /**
     * 构造初始化类型
     *
     * @param typeStrategy 注入spring容器的类型策略
     */
    public AuthTypeService(List<TypeStrategyInterface> typeStrategy) {
        if (typeStrategy == null || typeStrategy.size() == 0) {
            return;
        }

        typeStrategy.forEach(it -> strategyMap.put(it.getClass().getName(), it));
    }

    /**
     * 校验类型是否通过策略
     *
     * @param tClass       策略类型
     * @param ownInterface 拥有类型的service
     * @param type         目标类型
     * @param <T>          策略类型类型
     * @return 是否通过
     */
    public <P extends TypeParam, T extends TypeStrategyInterface> String typeStrategy(Class<T> tClass, AuthTypeOwnInterface ownInterface, P type) {
        //基本校验
        if (ObjectUtils.anyNull(tClass, type) || type.getType() == null) {
            log.error("auth类型校验，参数不全，{}，{}", tClass, type);
            return "The target type does not exist";
        }

        //获取目标类型策略
        T typeStrategy = getTypeStrategy(tClass);
        if (typeStrategy == null) {
            log.error("auth类型校验，{}：{}：策略不存在", type, tClass);
            return "Type errors";
        }

        //执行策略
        return typeStrategy.filtration(ownInterface, type);
    }

    /**
     * 获取目标策略
     *
     * @param tClass 目标策略类型
     * @param <T>    目标策略类型
     * @return 目标策略
     */
    public <T extends TypeStrategyInterface> T getTypeStrategy(Class<T> tClass) {
        if (tClass == null) {
            return null;
        }

        return (T) strategyMap.get(tClass.getName());
    }

    /**
     * 校验类型是否通过策略
     *
     * @param category     实体类型
     * @param operation    操作类型
     * @param ownInterface 实体service
     * @param type         类型
     * @return 是否通过
     */
    public <T extends TypeParam> String typeStrategy(AuthTypeCategory category, OperationType operation, AuthTypeOwnInterface ownInterface, T type) {
        //基本校验，某些类型不需要数据支持故ownInterface可为空
        if (ObjectUtils.anyNull(category, operation, type) || type.getType() == null) {
            log.error("auth类型校验，参数不全，{}，{}，{}", category, operation, type);
            return "The target type does not exist";
        }

        //获取认证授权类型配置，为空即没有配置类型，任何类型均不允许
        if (config.getType() == null) {
            log.error("auth类型校验，暂无类型配置");
            return "The target type does not exist";
        }

        //获取当前实体类型配置，为空即任何类型均不允许
        Map<Integer, AuthTypeConfig> typeConfig = config.getType().get(category);
        if (typeConfig == null) {
            log.error("auth类型校验，{}：暂无类型配置", category);
            return "The target type does not exist";
        }

        //获取当前类型配置不存在，但当前类型存在，即当前类型允许
        AuthTypeConfig config = typeConfig.get(type.getType());
        if (config == null && typeConfig.containsKey(type.getType())) {
            log.warn("auth类型校验，{}：{}：暂无类型配置，但目标类型存在", category, type);
            return null;
        }

        //获取当前类型配置不存在，且当前类型不存在，即当前类型不允许
        if (config == null && !typeConfig.containsKey(type.getType())) {
            log.error("auth类型校验，{}：{}：暂无类型配置", category, type);
            return "The target type does not exist";
        }

        //或当前类型策略，不存在即当前类型无限制
        Map<OperationType, Class<? extends TypeStrategyInterface>> strategy = config.getStrategy();
        if (strategy == null) {
            log.warn("auth类型校验，{}：{}：暂无策略配置", category, type);
            return null;
        }

        //获取当前类型的相关操作配置，当前操作无策略即允许
        Class<? extends TypeStrategyInterface> aClass = strategy.get(operation);
        if (aClass == null) {
            log.warn("auth类型校验，{}：{}：{}：暂无策略配置", category, type, operation);
            return null;
        }

        //未找到当前策略，即不允许
        TypeStrategyInterface anInterface = getTypeStrategy(aClass);
        if (anInterface == null) {
            log.error("auth类型校验，{}：{}：{}：{}：目标策略不存在", category, type, operation, aClass);
            return "The target type does not exist";
        }

        return anInterface.filtration(ownInterface, type);
    }

    /**
     * 获取允许类型
     *
     * @param category     实体类型
     * @param operation    操作类型
     * @param ownInterface 实体service
     * @return 允许类型集合
     */
    public <T extends TypeParam> Set<Integer> getAllowType(AuthTypeCategory category, OperationType operation, AuthTypeOwnInterface ownInterface, T typeOther) {
        //基本校验
        if (ObjectUtils.anyNull(category, operation, typeOther)) {
            return null;
        }

        //配置不存在，立即返回
        if (config.getType() == null) {
            return null;
        }

        //目标实体配置不存在，立即返回
        HashMap<Integer, AuthTypeConfig> map = config.getType().get(category);
        if (map == null || map.size() == 0) {
            return null;
        }

        //暂存符合要求类型
        Set<Integer> set = new HashSet<>();

        //遍历查找符合要求类型
        for (Map.Entry<Integer, AuthTypeConfig> entry : map.entrySet()) {
            String strategy = typeStrategy(category, operation, ownInterface, typeOther.changeType(entry.getKey()));
            if (StringUtils.isNotBlank(strategy)) continue;
            set.add(entry.getKey());
        }

        return set;
    }

    /**
     * 类型变化时校验
     *
     * @param category     类型
     * @param ownInterface 类型数据访问对象
     * @param oldType      旧类型
     * @param newType      新类型
     * @param <T>          参数类型
     * @return 操作状态
     */
    public <T extends TypeParam> String changeTypeStrategy(AuthTypeCategory category, AuthTypeOwnInterface ownInterface, T oldType, T newType) {
        //校验目标类型数据是否允许修改
        String strategy = typeStrategy(category, OperationType.UPDATE, ownInterface, oldType);
        if (StringUtils.isNotBlank(strategy)) {
            return strategy;
        }

        //当前修改没有修改类型，不论类型是否允许添加
        if (newType != null && oldType.getType().equals(newType.getType())) {
            return null;
        }

        return typeStrategy(category, OperationType.ADD, ownInterface, newType);
    }
}
