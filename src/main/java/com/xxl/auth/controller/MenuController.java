package com.xxl.auth.controller;


import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.auth.AuthThreadLocal;
import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.config.AuthStaticConfig;
import com.xxl.auth.bean.config.OperationType;
import com.xxl.auth.bean.param.menu.*;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.result.ResponseResult;
import com.xxl.auth.bean.type.AuthTypeCategory;
import com.xxl.auth.condition.ConditionalController;
import com.xxl.auth.service.AuthTypeService;
import com.xxl.auth.service.template.AuthMenuService;
import com.xxl.auth.util.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 菜单相关controller
 */
@Slf4j
@RestController
@ConditionalController
@RequestMapping(AuthStaticConfig.URL_PREFIX + "/menu")
@AllArgsConstructor
public class MenuController {

    /**
     * 菜单相关
     */
    private final AuthMenuService menuService;

    /**
     * 类型相关
     */
    private final AuthTypeService typeService;

    /**
     * 添加菜单
     *
     * @param param 菜单参数
     * @return 操作状态
     */
    @PostMapping
    public ResponseResult add(@RequestBody @Validated MenuParam param) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验父级菜单是否存在
        Menu parent = menuService.getMenuByKey(MenuKeyParam.build(operator, param.getParentId()));
        if (parent == null && StringUtils.isNotBlank(param.getParentId())) {
            return ResponseResult.paramsError("The parent menu does not exist");
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, param.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.ADD, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.error(strategy);
        }

        //整理参数，并添加
        Menu bean = param.toBean(operator.getId(), DateUtil.getCurrentTime());
        bean.setId(menuService.createId(null));
        menuService.addMenu(bean);

        return ResponseResult.success();
    }

    /**
     * 删除菜单（含子孙）
     *
     * @param id 目标菜单
     * @return 操作状态
     */
    @DeleteMapping("all")
    public ResponseResult delete(@RequestParam String id) {

        //获取操作人
        UserSession session = AuthThreadLocal.getSession();

        //校验目标菜单是否存在
        Menu menu = menuService.getMenuByKey(MenuKeyParam.build(session, id));
        if (menu == null) {
            return ResponseResult.paramsError("The menu doesn't exist");
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(session, menu.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.DELETE, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.error(strategy);
        }

        //删除当前菜单及其子节点
        Set<String> children = menuService.getAllChildren(MenuKeyParam.build(session, id));
        if (children == null) {
            children = new HashSet<>();
        }

        //删除当前菜单及其子菜单
        children.add(id);
        log.info("认证授权，默认菜单，用户{}删除菜单{}", session, children);

        menuService.deleteMenu(menu, children.toArray(new String[0]));
        return ResponseResult.success();
    }

    /**
     * 删除菜单（仅当前）
     *
     * @return 操作状态
     */
    @DeleteMapping("self")
    public ResponseResult deleteSelf(@RequestParam String id) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验目标菜单是否存在
        Menu menu = menuService.getMenuByKey(MenuKeyParam.build(operator, id));
        if (menu == null) {
            return ResponseResult.paramsError("The menu doesn't exist");
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, menu.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.DELETE, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.error(strategy);
        }

        //执行删除
        menuService.deleteMenu(menu, id);
        log.info("认证授权，默认菜单，用户{}删除菜单{}", operator, id);

        return ResponseResult.success();
    }

    /**
     * 删除菜单（仅当前，且不存在子节点）
     *
     * @return 操作状态
     */
    @DeleteMapping("only")
    public ResponseResult deleteOnly(@RequestParam String id) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验目标菜单是否存在
        Menu menu = menuService.getMenuByKey(MenuKeyParam.build(operator, id));
        if (menu == null) {
            return ResponseResult.paramsError("The menu doesn't exist");
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, menu.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.DELETE, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.error(strategy);
        }

        //当前菜单不存在子节点时删除
        Set<String> children = menuService.getAllChildren(MenuKeyParam.build(operator, id));
        if (ObjectUtils.isNotEmpty(children)) {
            return ResponseResult.error("The current menu has submenus");
        }

        menuService.deleteMenu(menu, id);
        log.info("认证授权，默认菜单，用户{}删除菜单{}", operator, id);

        return ResponseResult.success();
    }

    /**
     * 更新菜单
     *
     * @return 操作状态
     */
    @PutMapping
    public ResponseResult update(@RequestBody @Validated MenuUpdateParam param) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //父级菜单不能是自己
        if (param.getId().equals(param.getParentId())) {
            return ResponseResult.paramsError("Hierarchy error");
        }

        //校验目标菜单是否存在
        MenuKeyParam param1 = MenuKeyParam.build(operator, param.getId());
        Menu menu = menuService.getMenuByKey(param1);
        if (menu == null) {
            return ResponseResult.paramsError("The menu doesn't exist");
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, menu.getMenuType());
        TypeParam typeParam1 = TypeParam.build(operator, param.getMenuType());
        String strategy = typeService.changeTypeStrategy(AuthTypeCategory.MENU, menuService, typeParam, typeParam1);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.error(strategy);
        }

        //校验父级菜单是否存在
        Menu parent = menuService.getMenuByKey(MenuKeyParam.build(operator, param.getParentId()));
        if (parent == null && StringUtils.isNotBlank(param.getParentId())) {
            return ResponseResult.paramsError("The parent menu does not exist");
        }

        //校验菜单层级
        Set<String> children = menuService.getAllChildren(param1);
        if (children != null && children.contains(param.getParentId())) {
            return ResponseResult.paramsError("Hierarchy error");
        }

        //整理参数
        Menu bean = param.toBean(menu.getCreateId(), menu.getCreateTime());
        bean.setUpdateId(operator.getId());
        bean.setUpdateTime(DateUtil.getCurrentTime());

        menuService.updateMenu(bean);
        return ResponseResult.success();
    }

    /**
     * 更新菜单状态
     *
     * @return 操作状态
     */
    @PutMapping("status")
    public ResponseResult updateStatus(@RequestParam String id, @RequestParam Boolean enable) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验目标菜单是否存在
        Menu menu = menuService.getMenuByKey(MenuKeyParam.build(operator, id));
        if (menu == null) {
            return ResponseResult.paramsError("The menu doesn't exist");
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, menu.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.ENABLE, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.error(strategy);
        }

        //校验状态是否一致
        if (menu.getEnable() != null && menu.getEnable().equals(enable)) {
            return ResponseResult.success();
        }

        //整理参数
        menu.setEnable(enable);
        menu.setUpdateTime(DateUtil.getCurrentTime());
        menu.setUpdateId(operator.getId());

        menuService.updateMenu(menu);
        return ResponseResult.success();
    }

    /**
     * 获取菜单详情
     *
     * @return 菜单详情
     */
    @GetMapping
    public ResponseResult details(@RequestParam String id) {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        Menu menu = menuService.getMenuByKey(MenuKeyParam.build(operator, id));
        if (menu == null) {
            return ResponseResult.success();
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, menu.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.DETAIL, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.success();
        }

        return ResponseResult.success(menu);
    }

    /**
     * 获取菜单详情
     *
     * @return 获取菜单树
     */
    @GetMapping("child")
    public ResponseResult detailsAndChild(@RequestParam String id) {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        Menu menu = menuService.getMenuDetails(MenuKeyParam.build(operator, id));
        if (menu == null) {
            return ResponseResult.success();
        }

        //类型校验
        TypeParam typeParam = TypeParam.build(operator, menu.getMenuType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.MENU, OperationType.DETAIL, menuService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.success();
        }

        return ResponseResult.success(menu);
    }

    /**
     * 获取菜单列表
     *
     * @return 菜单列表
     */
    @PostMapping("list")
    public ResponseResult list(@RequestBody(required = false) MenuQueryParam param) {
        param = param == null ? new MenuQueryParam() : param;
        boolean type = filteringListType(param);
        if (!type) {
            return ResponseResult.success();
        }

        PageInfo<Menu> menuList = menuService.getMenuList(param);
        return ResponseResult.success(menuList);
    }

    /**
     * 获取菜单树
     *
     * @return 菜单树
     */
    @GetMapping("tree/all")
    public ResponseResult tree() {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        Set<Integer> set = typeService.getAllowType(AuthTypeCategory.MENU, OperationType.LIST, menuService, TypeParam.build(operator, null));
        if (set == null || set.size() == 0) {
            return ResponseResult.success();
        }

        MenuTypeParam param = MenuTypeParam.build(operator, null, set);
        List<Menu> list = menuService.getTreeAll(param);

        return ResponseResult.success(list);
    }

    /**
     * 获取菜单树
     *
     * @return 菜单列表
     */
    @PostMapping("tree")
    public ResponseResult tree(@RequestBody(required = false) MenuQueryParam param) {
        // TODO: 2022/12/30 缓存获取注释
        param = param == null ? new MenuQueryParam() : param;
        boolean type = filteringListType(param);
        if (!type) {
            return ResponseResult.success();
        }


        List<Menu> menuTree = menuService.getMenuTree(param);
        return ResponseResult.success(menuTree);
    }

    /**
     * 过滤list菜单类
     *
     * @param param 查询参数
     * @return 是否有类型符合
     */
    private boolean filteringListType(MenuQueryParam param) {
        TypeParam typeParam = TypeParam.build(param, null);
        Set<Integer> set = typeService.getAllowType(AuthTypeCategory.MENU, OperationType.LIST, menuService, typeParam);
        if (set == null || set.size() == 0) {
            return false;
        }

        if (param.getMenuType() != null && param.getMenuType().size() > 0) {
            set.retainAll(param.getMenuType());
        }

        param.setMenuType(set);
        return true;
    }

}
