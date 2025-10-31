package com.xxl.auth.bean.param.common;

import lombok.Data;

/**
 * 分页基础参数
 */
@Data
public class PageParam {

    /**
     * 页码
     */
    private Integer pageNumber = 1;

    /**
     * 单页大小
     */
    private Integer pageLength = 10;

}
