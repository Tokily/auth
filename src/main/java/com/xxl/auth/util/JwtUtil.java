package com.xxl.auth.util;

import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.xxl.auth.util.DateUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * jwt工具
 */
public class JwtUtil {

    /**
     * 创建token
     *
     * @param secret     密钥
     * @param payLoad    负载
     * @param expireDate 到期时间
     * @return token
     */
    public static String createToken(String secret, String payLoad, Date expireDate) {

        //密钥不能为空
        if (StringUtils.isBlank(secret)) {
            return null;
        }

        //初始化builder
        JWTCreator.Builder builder = JWT.create();

        //设置负载
        if (StringUtils.isNotBlank(payLoad)) {
            builder = builder.withAudience(payLoad);
        }

        //设置过期时间
        if (expireDate != null) {
            builder = builder.withExpiresAt(expireDate);
        }

        //加密生成token
        String token = builder.sign(getAlgorithm(secret));
        return token;
    }

    /**
     * 创建token
     *
     * @param secret  密钥
     * @param payLoad 负载
     * @param time    有效时长
     * @param unit    有效时长类型
     * @return token
     */
    public static String createToken(String secret, String payLoad, Integer time, TimeUnit unit) {

        //基本校验
        if (StringUtils.isBlank(secret)) {
            return null;
        }

        //整理到期时
        Date expire = null;
        if (time != null && unit != null) {
            expire = DateUtil.currentAdd(time, unit);
        }

        //创建token
        return createToken(secret, payLoad, expire);
    }

    /**
     * 创建token
     *
     * @param secret     密钥
     * @param payLoad    负载
     * @param expireDate 到期时间
     * @return token
     */
    public static String createToken(String secret, Object payLoad, Date expireDate) {

        //密钥不能为空
        if (StringUtils.isBlank(secret)) {
            return null;
        }

        //整理负载
        String payLoadStr = null;
        if (payLoad != null) {
            payLoadStr = JSONObject.toJSONString(payLoad);
        }

        //加密生成token
        return createToken(secret, payLoadStr, expireDate);
    }

    /**
     * 创建token
     *
     * @param secret  密钥
     * @param payLoad 负载
     * @param time    有效时长
     * @param unit    有效时长类型
     * @return token
     */
    public static String createToken(String secret, Object payLoad, Integer time, TimeUnit unit) {

        //基本校验
        if (StringUtils.isBlank(secret)) {
            return null;
        }

        //整理到期时
        Date expire = time == null || unit == null ? null : DateUtil.currentAdd(time, unit);

        //创建token
        return createToken(secret, payLoad, expire);
    }

    /**
     * 获取负载
     *
     * @param token token
     * @return 负载
     */
    public static String getPayLoad(String token) {

        if (StringUtils.isBlank(token)) {
            return null;
        }

        try {
            return getPayLoad(JWT.decode(token));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取负载
     *
     * @param token token
     * @param type  负载类型
     * @param <T>   负载类型
     * @return 负载对象
     */
    public static <T> T getPayLoad(String token, Class<T> type) {
        String payLoad = getPayLoad(token);

        if (StringUtils.isBlank(payLoad)) {
            return null;
        }

        try {
            return JSONObject.parseObject(payLoad, type);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 校验token
     *
     * @param token  token
     * @param secret 密钥
     * @return DecodedJWT
     */
    public static DecodedJWT verifyToken(String token, String secret) {

        //基本校验
        if (StringUtils.isAnyBlank(token, secret)) {
            return null;
        }

        //校验token
        try {
            return JWT.require(getAlgorithm(secret)).build().verify(token);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取有效负载
     *
     * @param token  token
     * @param secret 密钥
     * @return 有效负载
     */
    public static String getPayLoad(String token, String secret) {

        DecodedJWT decodedJWT = verifyToken(token, secret);
        if (decodedJWT == null) {
            return null;
        }

        try {
            return getPayLoad(decodedJWT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取有效负载
     *
     * @param token  token
     * @param secret 密钥
     * @param type   负载类型
     * @param <T>    负载类型
     * @return 有效负载
     */
    public static <T> T getPayLoad(String token, String secret, Class<T> type) {
        String payLoad = getPayLoad(token, secret);
        if (StringUtils.isBlank(payLoad)) {
            return null;
        }

        return JSONObject.parseObject(payLoad, type);
    }

    /**
     * 获取负载
     *
     * @param decodedJWT jwt解码
     * @return 负载
     */
    public static String getPayLoad(DecodedJWT decodedJWT) {

        //基本校验
        if (decodedJWT == null) {
            return null;
        }

        //获取负载
        try {
            return decodedJWT.getAudience().get(0);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取加解密方式
     *
     * @param secret 密钥
     * @return 加解密方式
     */
    public static Algorithm getAlgorithm(String secret) {

        //基本校验
        if (StringUtils.isBlank(secret)) {
            return null;
        }

        //返回加解密方式
        return Algorithm.HMAC256(secret);
    }
}
