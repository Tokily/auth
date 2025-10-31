package com.xxl.auth.aop.execute;

import com.xxl.auth.aop.annotation.DeleteSession;
import com.xxl.auth.service.template.AuthStoreService;
import com.xxl.auth.util.AopUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * 认证授权相关aop
 */
@Aspect
@AllArgsConstructor
public class AuthAopExecute {

    /**
     * 认证授授权存储相关
     */
    private final AuthStoreService authStoreService;

    /**
     * 用户信息变化时删除session
     *
     * @param joinPoint  切入点
     * @param annotation 注解
     * @return 执行返回
     * @throws Throwable 可能出现的异常
     */
    @Around(value = "@annotation(annotation)")
    public Object deleteSession(ProceedingJoinPoint joinPoint, DeleteSession annotation) throws Throwable {

        //获取key
        String idKey = annotation.idKey();
        String groupKey = annotation.groupKey();
        if (StringUtils.isAnyBlank(idKey, groupKey)) {
            throw new RuntimeException("id key is not blank");
        }

        //获取账号值
        String id = AopUtil.getPointArg(idKey, joinPoint);
        if (StringUtils.isBlank(id)) {
            throw new RuntimeException("id is not blank");
        }

        //获取分组值
        String group = AopUtil.getPointArg(groupKey, joinPoint);
        if (StringUtils.isBlank(group)) {
            throw new RuntimeException("group is not blank");
        }

        //执行切入点，执行成功删除session
        Object proceed = joinPoint.proceed();
        if (proceed instanceof Integer && (Integer) proceed > 0) {
            authStoreService.deleteSession(group, id);
        }

        //返回切入点执行结果
        return proceed;
    }


}
