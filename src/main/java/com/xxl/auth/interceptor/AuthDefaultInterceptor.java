package com.xxl.auth.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.xxl.auth.bean.auth.*;
import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.bean.result.ResponseResult;
import com.xxl.auth.interceptor.template.AuthInterceptor;
import com.xxl.auth.service.AuthService;
import com.xxl.auth.service.template.AuthUserService;
import com.xxl.auth.util.JwtUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.TimeUnit;

/**
 * 默认拦截器
 */
@AllArgsConstructor
public class AuthDefaultInterceptor implements AuthInterceptor {

    /**
     * 通用配置
     */
    private final AuthGeneralConfig config;

    /**
     * 认证授权
     */
    private final AuthService authService;

    /**
     * 用户相关（下级实现，交互数据）
     */
    private final AuthUserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //执行授权
        ResponseResult<AuthThreadData<UserSession, AuthOtherThreadData>> result = authService.authorization(request);
        if (result == null || result.getCode() != 200) {
            returnJson(response, result);
            return false;
        }

        //校验数据
        AuthThreadData<UserSession, AuthOtherThreadData> data = result.getData();
        if (data == null) {
            returnJson(response, ResponseResult.error());
            return false;
        }

        //保存到线程变量，token续时
        AuthThreadLocal.set(data);
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        continuance(request, response);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //清除线程变量数据
        AuthThreadLocal.remove();
    }

    private void returnJson(HttpServletResponse response, ResponseResult object) {

        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");

        PrintWriter writer = null;
        try {
            writer = response.getWriter();
            writer.write(JSONObject.toJSONString(object));
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (writer != null)
                writer.close();
        }
    }

    /**
     * token续时
     *
     * @param request  请求
     * @param response 响应
     */
    private void continuance(HttpServletRequest request, HttpServletResponse response) {
        //校验是否开启续时
        if (!config.getOpenTokenContinuance()) {
            return;
        }

        //获取token
        String token = request.getHeader("token");
        if (StringUtils.isBlank(token)) {
            return;
        }

        //token续期
        UserPayLoad payLoad = JwtUtil.getPayLoad(token, userService.getPayLoadClass());
        String token1 = JwtUtil.createToken(config.getJwtSecret(), payLoad, config.getTokenOverdue(), TimeUnit.MINUTES);

        //将新token存入响应头
        response.setHeader("token", token1);
    }

}
