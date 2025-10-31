package com.xxl.auth.util;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;

/**
 * aop工具
 */
public class AopUtil {

    /**
     * 获取资源id
     *
     * @param key       资源id属性名称
     * @param joinPoint 切入点
     * @return 资源id
     */
    public static String getPointArg(String key, ProceedingJoinPoint joinPoint) {
        //获取切入方法的对象
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        //获取参数
        Object[] args = joinPoint.getArgs();
        Object value = elValue(key, args, method);
        return value.toString();
    }

    /**
     * 更具参数名称获取参数值
     *
     * @param key    参数名称key
     * @param args   参数值数组
     * @param method 方法
     * @return 目标参数值
     */
    private static Object elValue(String key, Object[] args, Method method) {

        //创建解析器、获取表达式、设置解析上下文(有哪些占位符，以及每种占位符的值)
        SpelExpressionParser parser = new SpelExpressionParser();
        Expression expression = parser.parseExpression(key);
        EvaluationContext context = new StandardEvaluationContext();

        //获取参数值、运行时参数的名称
        DefaultParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();
        String[] parameterNames = discoverer.getParameterNames(method);
        for (int i = 0; i < parameterNames.length; i++) {
            context.setVariable(parameterNames[i], args[i]);
        }

        //解析,获取替换后的结果
        return expression.getValue(context);
    }

}
