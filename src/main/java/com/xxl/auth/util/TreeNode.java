package com.xxl.auth.util;

import java.util.List;

/**
 * 树型结构基础接口
 */
public interface TreeNode <T extends TreeNode> {

    /**
     * 获取当前节点id
     *
     * @return 当前节点id
     */
    String getId();

    /**
     * 获取父级节点id
     *
     * @return 父级节点id
     */
    String getParentId();

    /**
     * 获取所有子节点
     *
     * @return 所有子节点
     */
    default List<T> getChildren() {
        return null;
    }

    /**
     * 设置子节点
     *
     * @param list 子节点
     */
    void setChildren(List<T> list);

}
