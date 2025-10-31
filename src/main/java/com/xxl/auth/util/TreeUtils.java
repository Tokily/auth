package com.xxl.auth.util;

import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 树型结构工具类
 */
public class TreeUtils {

    /**
     * 明确父级节点构建树（不含自身，双重循环）
     *
     * @param treeNodes 所有节点
     * @param rootId    父级id
     * @param <T>       目标类型
     */
    public static <T extends TreeNode> List<T> build(Collection<T> treeNodes, String rootId) {

        //基本校验
        if (treeNodes == null || treeNodes.size() == 0) {
            return null;
        }

        //存放数据
        List<T> trees = new ArrayList<>();

        //遍历所有节点
        for (T treeNode : treeNodes) {

            //将直接子节点加入暂存
            if (StringUtils.equals(rootId, treeNode.getParentId())) {
                trees.add(treeNode);
            }

            //寻找非直接子节点（更具父子连带关系，构成子孙关系）
            for (T it : treeNodes) {
                if (StringUtils.equals(treeNode.getParentId(), it.getId())) {
                    if (it.getChildren() == null) {
                        it.setChildren(new ArrayList<>());
                    }
                    it.getChildren().add(treeNode);
                    break;
                }
            }
        }

        treeNodes.clear();
        return trees;
    }

    /**
     * 不明确root构建树（双重循环）
     *
     * @param treeNodes 所有节点
     * @param <T>       节点类型
     */
    public static <T extends TreeNode> void build(Collection<T> treeNodes) {

        //基本校验
        if (treeNodes == null || treeNodes.size() == 0) {
            return;
        }

        //定义返回
        List<T> trees = new ArrayList<>(treeNodes);

        //迭代，遍历寻找父节点，找到父节点删除当前节点并结束循环，留下根节点
        Iterator<T> iterator = treeNodes.iterator();
        while (iterator.hasNext()) {
            T t = iterator.next();
            //遍历寻找父节点
            for (T it : trees) {
                //若当前节为其他节点子节点，删除
                if (StringUtils.equals(t.getParentId(), it.getId())) {
                    if (it.getChildren() == null) {
                        it.setChildren(new ArrayList<>());
                    }
                    it.getChildren().add(t);
                    iterator.remove();
                    break;
                }
            }
        }
    }

    /**
     * 更具目标节点查找子节点id（不含自身，双重循环）
     *
     * @param treeNodes 所有节点
     * @param rootId    目标节点id
     * @param <T>       目标节点类型
     * @return s所有子孙节点
     */
    public static <T extends TreeNode> Set<String> findChildIds(Collection<T> treeNodes, String rootId) {

        //基本校验
        if (treeNodes == null || treeNodes.size() == 0) {
            return null;
        }

        //定义返回
        Set<String> ids = new HashSet<>();

        for (TreeNode treeNode : treeNodes) {
            if (StringUtils.equals(rootId, treeNode.getParentId())) {
                ids.add(treeNode.getId());
            }

            for (TreeNode treeNode1 : treeNodes) {
                if (ids.contains(treeNode1.getParentId())) {
                    ids.add(treeNode1.getId());
                }
            }
        }

        return ids;

    }

    /**
     * 更具目标节点查找子节点（不含自身，双重循环）
     *
     * @param treeNodes 所有节点
     * @param rootId    目标节点id
     * @param <T>       目标节点类型
     * @return 所有子孙节点
     */
    public static <T extends TreeNode> List<T> findChildren(Collection<T> treeNodes, Set<String> ids, String rootId) {

        //基本校验
        if (treeNodes == null || treeNodes.size() == 0) {
            return null;
        }

        //定义返回
        ids = ids == null ? new HashSet<>() : ids;
        List<T> child = new ArrayList<>();

        for (T treeNode : treeNodes) {
            if (StringUtils.equals(rootId, treeNode.getParentId()) && !ids.contains(treeNode.getId())) {
                ids.add(treeNode.getId());
                child.add(treeNode);
            }

            for (T treeNode1 : treeNodes) {
                if (ids.contains(treeNode1.getParentId()) && !ids.contains(treeNode1.getId())) {
                    ids.add(treeNode1.getId());
                    child.add(treeNode1);
                }
            }
        }

        return child;
    }

    /**
     * 过滤数据
     *
     * @param data  源数据
     * @param param 参数
     * @param <T>   源数据项类型
     * @return 过滤通过数据
     */
    public static <T extends TreeFilter> List<T> filterList(Collection<T> data, TreeFilter param) {

        Stream<T> tStream = filter(data, param);
        if (tStream == null) {
            return null;
        }

        //返回list
        return tStream.collect(Collectors.toList());
    }


    /**
     * 过滤数据
     *
     * @param data  源数据
     * @param param 参数
     * @param <T>   源数据项类型
     * @return 过滤通过数据
     */
    public static <T extends TreeFilter> Stream<T> filter(Collection<T> data, TreeFilter param) {

        //基本校验
        if (data == null || data.size() == 0) {
            return null;
        }

        //参数不存在，即不执行过滤
        if (param == null) {
            return data.stream();
        }

        //初始化数据，过滤不通过id
        Set<String> disableIds = new HashSet<>();

        //双重循环过滤父子连带无效数据
        for (T item : data) {
            filter(item, param, disableIds);
            for (T item1 : data) filter(item1, param, disableIds);
        }

        //全部无效立即返回
        if (data.size() <= disableIds.size()) {
            return null;
        }

        //删除无效
        Stream<T> stream = data.stream().filter(it -> !disableIds.contains(it.getId()));
        return stream;
    }

    /**
     * 过滤数据
     *
     * @param iterator   源数据迭代
     * @param param      参数
     * @param disableIds 过滤不通过id
     * @param <T>        源数据类型
     */
    private static <T extends TreeFilter> void filter(Iterator<T> iterator, TreeFilter param, Set<String> disableIds) {

        //获取当前数据并过滤
        T next = iterator.next();
        boolean result = filter(next, param, disableIds);

        //若过滤不通过，移除当前数据
        if (!result) iterator.remove();
    }

    /**
     * 过滤单项数据
     *
     * @param data       源数据
     * @param param      参数
     * @param disableIds 暂存过滤不通过id
     * @param <T>        源数据类型
     * @return 过滤是否通过
     */
    private static <T extends TreeFilter> boolean filter(T data, TreeFilter param, Set<String> disableIds) {

        //若父亲被过滤调，则子孙均被过滤
        if (disableIds.contains(data.getParentId())) {
            disableIds.add(data.getId());
            return false;
        }

        //过滤是否可用
        boolean filter = param.getEnable() != null;
        boolean enable = filter ? data.getEnable() != null && data.getEnable().equals(param.getEnable()) : true;
        if (enable == false) {
            disableIds.add(data.getId());
            return false;
        }

        //过滤是否显示
        filter = param.getDisplay() != null;
        enable = filter ? param.getDisplay() != null && param.getDisplay().equals(param.getDisplay()) : true;
        if (enable == false) {
            disableIds.add(data.getId());
            return false;
        }

        //通过过滤
        return true;
    }
}
