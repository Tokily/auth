package com.xxl.auth.bean.common;

/**
 * 自检参数接口
 */
public interface VerifyInterface {

    /**
     * 自检方法
     *
     * @return 是否通过
     */
    default boolean verify() {
        return true;
    }

}
