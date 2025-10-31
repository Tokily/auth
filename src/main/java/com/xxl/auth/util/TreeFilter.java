package com.xxl.auth.util;

/**
 * 认证授权基础树
 */
public interface TreeFilter<T extends TreeFilter> extends TreeNode<T> {

    /**
     * 是否可用
     */
    Boolean getEnable();

    /**
     * 是否显示
     */
    Boolean getDisplay();
}
