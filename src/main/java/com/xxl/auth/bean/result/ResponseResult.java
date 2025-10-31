package com.xxl.auth.bean.result;

import lombok.Getter;

import java.io.Serializable;

/**
 * 统一响应
 *
 * @param <T> 响应数据类型
 */
@Getter
public class ResponseResult<T> implements Serializable {

    /**
     * 状态码
     */
    private int code = 200;

    /**
     * 提示消息
     */
    private String message = "success";

    /**
     * 响应数据
     */
    private T data = null;

    /**
     * 无参构造（成功）
     */
    public ResponseResult() {
    }

    /**
     * 状态数据构造
     *
     * @param code 响应状态码枚举
     * @param data 响应数据
     */
    public ResponseResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 状态码构造
     *
     * @param code 响应状态码枚举
     */
    public ResponseResult(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 成功响应工厂
     *
     * @return 成功响应对象
     */
    public static ResponseResult success() {
        return new ResponseResult();
    }

    /**
     * 成功响应工厂
     *
     * @param data 响应数据
     * @return 成功响应对象
     */
    public static <T> ResponseResult success(T data) {
        ResponseResult responseResult = new ResponseResult(200, "success", data);
        return responseResult;
    }

    /**
     * 失败响应工厂
     *
     * @return 失败响应对象
     */
    public static ResponseResult error() {
        return new ResponseResult(500, "error");
    }

    /**
     * 失败响应工厂
     *
     * @param message 消息提示
     * @return 失败响应对象
     */
    public static ResponseResult error(String message) {
        return new ResponseResult(500, message);
    }

    /**
     * 失败响应工厂
     *
     * @param data 响应数据
     * @return 失败响应对象
     */
    public static <T> ResponseResult error(T data) {
        return new ResponseResult(500, "error", data);
    }

    /**
     * 失败响应工厂
     *
     * @param message 提示消息
     * @param data    响应数据
     * @return 失败响应对象
     */
    public static <T> ResponseResult error(String message, T data) {
        return new ResponseResult(500, message, data);
    }

    /**
     * 参数错误响应
     *
     * @param message 消息
     * @return 失败响应对象
     */
    public static ResponseResult paramsError(String message) {
        return new ResponseResult(403, message);
    }

    /**
     * 登录超时
     *
     * @param message 消息
     * @return 失败响应对象
     */
    public static ResponseResult loginTimeOut(String message) {
        return new ResponseResult(401, message);
    }

    /**
     * 登录超时
     *
     * @return 失败响应对象
     */
    public static ResponseResult loginTimeOut() {
        return new ResponseResult(401, "login time out!");
    }

    /**
     * 未找到
     *
     * @return 失败响应对象
     */
    public static ResponseResult notFound() {
        return new ResponseResult(404, "path not found!");
    }

    /**
     * 未找到
     *
     * @return 失败响应对象
     */
    public static ResponseResult notFound(String message) {
        return new ResponseResult(404, message);
    }

    /**
     * 无权限
     *
     * @return 失败响应对象
     */
    public static ResponseResult notPermission(String message) {
        return new ResponseResult(405, message);
    }

    /**
     * 无权限
     *
     * @return 失败响应对象
     */
    public static ResponseResult notPermission() {
        return new ResponseResult(405, "permission denied!");
    }
}
