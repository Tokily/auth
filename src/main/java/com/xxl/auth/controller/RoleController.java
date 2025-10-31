package com.xxl.auth.controller;

import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.auth.AuthThreadLocal;
import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.config.AuthStaticConfig;
import com.xxl.auth.bean.config.OperationType;
import com.xxl.auth.bean.detail.RoleDetail;
import com.xxl.auth.bean.param.role.*;
import com.xxl.auth.bean.param.type.TypeParam;
import com.xxl.auth.bean.result.ResponseResult;
import com.xxl.auth.bean.type.AuthTypeCategory;
import com.xxl.auth.condition.ConditionalController;
import com.xxl.auth.service.AuthTypeService;
import com.xxl.auth.service.template.AuthMenuService;
import com.xxl.auth.service.template.AuthRoleMenuService;
import com.xxl.auth.service.template.AuthRoleService;
import com.xxl.auth.util.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色相关
 */
@Slf4j
@RestController
@ConditionalController
@RequestMapping(AuthStaticConfig.URL_PREFIX + "/role")
@AllArgsConstructor
public class RoleController {

    /**
     * 菜单相关
     */
    private final AuthMenuService menuService;

    /**
     * 角色菜单相关
     */
    private final AuthRoleMenuService roleMenuService;

    /**
     * 角色相关
     */
    private final AuthRoleService roleService;

    /**
     * 类型相关
     */
    private final AuthTypeService typeService;

    /**
     * 添加角色
     *
     * @param param 添加角色参数
     * @return 操作状态
     */
    @PostMapping
    public ResponseResult add(@RequestBody @Validated RoleParam param) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验父级角色是否存在
        Role role1 = roleService.getRoleById(RoleKeyParam.build(operator, param.getParentId()));
        if (StringUtils.isNotBlank(param.getParentId()) && (role1 == null)) {
            return ResponseResult.paramsError("The parent role does not exist");
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, param.getRoleType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.ADD, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.paramsError(strategy);
        }

        //整理参数
        Role role = param.toBean(operator.getId(), DateUtil.getCurrentTime());
        role.setId(roleService.createId(null));

        //不需要添加菜单
        if (param.getMenuIds() == null || param.getMenuIds().size() == 0) {
            roleService.addRole(role);
            return ResponseResult.success();
        }

        //校验菜单是否存在
        Map<String, Menu> menuMap = menuService.getMenuMap(param.getMenuIds(), operator);
        if (menuMap == null || menuMap.size() != param.getMenuIds().size()) {
            return ResponseResult.paramsError("The target menu does not exist");
        }

        roleMenuService.addRoleMenu(role, param.getMenuIds());
        return ResponseResult.success();
    }

    /**
     * 删除角色
     *
     * @return 操作状态
     */
    @DeleteMapping("self")
    public ResponseResult deleteSelf(@RequestParam String id) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();
        RoleKeyParam param = RoleKeyParam.build(operator, id);

        //校验角色是否存在
        Role role = roleService.getRoleById(param);
        if (role == null) {
            return ResponseResult.paramsError("The target role does not exist");
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, role.getRoleType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.DELETE, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.paramsError(strategy);
        }

        //删除角色、角色菜单关联
        roleMenuService.deleteRoleMenu(param, id);
        log.info("认证授权，用户{}，删除角色{}", operator, id);

        return ResponseResult.success();
    }

    /**
     * 删除角色（仅当前，且不存在子节点）
     *
     * @return 操作状态
     */
    @DeleteMapping("only")
    public ResponseResult deleteOnly(@RequestParam String id) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();
        RoleKeyParam param = RoleKeyParam.build(operator, id);

        //校验角色是否存在
        Role role = roleService.getRoleById(param);
        if (role == null) {
            return ResponseResult.paramsError("The target role does not exist");
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, role.getType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.DELETE, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.paramsError(strategy);
        }

        //当前菜单不存在子节点时删除
        Set<String> children = roleService.getAllChildren(param);
        if (ObjectUtils.isNotEmpty(children)) {
            return ResponseResult.error("The current role has submenus");
        }

        //删除角色、角色菜单关联
        roleMenuService.deleteRoleMenu(param, id);
        log.info("认证授权，用户{}，删除角色{}", operator, id);

        return ResponseResult.success();
    }

    /**
     * 删除菜单（含子孙）
     *
     * @param id 目标菜单
     * @return 操作状态
     */
    @DeleteMapping("all")
    public ResponseResult deleteAll(@RequestParam String id) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();
        RoleKeyParam param = RoleKeyParam.build(operator, id);

        //校验角色是否存在
        Role role = roleService.getRoleById(param);
        if (role == null) {
            return ResponseResult.paramsError("The target role does not exist");
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, role.getType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.DELETE, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.paramsError(strategy);
        }

        //删除当前角色及其子节点
        Set<String> children = roleService.getAllChildren(param);
        if (children == null) {
            children = new HashSet<>();
        }

        //删除当前角色及其子角色
        children.add(id);
        log.info("认证授权，用户{}删除角色{}", operator, children);

        //删除角色、角色菜单关联
        roleMenuService.deleteRoleMenu(param, children.toArray(new String[0]));
        return ResponseResult.success();
    }

    /**
     * 更新角色
     *
     * @return 操作状态
     */
    @PutMapping
    public ResponseResult update(@RequestBody @Validated RoleUpdateParam param) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验角色是否存在
        Role role = roleService.getRoleById(RoleKeyParam.build(operator, param.getId()));
        if (role == null) {
            return ResponseResult.paramsError("The target role does not exist");
        }

        //校验父级角色是否存在
        Role parentRole = roleService.getRoleById(RoleKeyParam.build(operator, param.getParentId()));
        if (StringUtils.isNotBlank(param.getParentId()) && parentRole == null) {
            return ResponseResult.paramsError("The parent role does not exist");
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, role.getType());
        TypeParam typeParam1 = TypeParam.build(operator, param.getRoleType());
        String strategy = typeService.changeTypeStrategy(AuthTypeCategory.ROLE, roleService, typeParam, typeParam1);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.paramsError(strategy);
        }

        //校验菜单是否存在
        Set<String> menuIds = param.getMenuIds();
        Map<String, Menu> menuMap = menuService.getMenuMap(menuIds, operator);
        if (ObjectUtils.isNotEmpty(menuIds) && (menuMap == null || menuMap.size() != menuIds.size())) {
            return ResponseResult.paramsError("The target menu does not exist!");
        }

        //整理参数
        Role role1 = param.toBean(role.getCreateId(), role.getCreateTime());
        role1.setUpdateId(operator.getId());
        role1.setUpdateTime(DateUtil.getCurrentTime());

        roleMenuService.updateRoleMenu(role1, menuIds);
        return ResponseResult.success();
    }

    /**
     * 更新角色状态
     *
     * @return 操作状态
     */
    @PutMapping("status")
    public ResponseResult updateStatus(@RequestParam String id, @RequestParam Boolean enable) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验角色是否存在
        Role role = roleService.getRoleById(RoleKeyParam.build(operator, id));
        if (role == null) {
            return ResponseResult.paramsError("The target role does not exist");
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, role.getType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.ENABLE, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.paramsError(strategy);
        }

        //状态无变化立即返回
        if (role.getEnable() != null && role.getEnable().equals(enable)) {
            return ResponseResult.success();
        }

        //整理参数，并执行更改
        role.setId(id);
        role.setEnable(enable);
        role.setUpdateId(operator.getId());
        role.setUpdateTime(DateUtil.getCurrentTime());
        roleService.updateRole(role);

        return ResponseResult.success();
    }

    /**
     * 获取角色详情
     *
     * @return 角色详情
     */
    @GetMapping
    public ResponseResult details(@RequestParam String id) {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        Role roleById = roleService.getRoleById(RoleKeyParam.build(operator, id));
        if (roleById == null) {
            return ResponseResult.success();
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, roleById.getType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.DETAIL, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.success(null);
        }

        return ResponseResult.success(roleById);
    }

    /**
     * 获取角色详情
     *
     * @return 角色详情
     */
    @GetMapping("menu")
    public ResponseResult detailsAndChild(@RequestParam String id) {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        RoleKeyParam param = RoleKeyParam.build(operator, id);
        RoleDetail roleDetail = roleMenuService.getRoleAndMenu(param);
        if (roleDetail == null || roleDetail.getInfo() == null) {
            return ResponseResult.success();
        }

        //校验类型
        TypeParam typeParam = TypeParam.build(operator, roleDetail.getInfo().getRoleType());
        String strategy = typeService.typeStrategy(AuthTypeCategory.ROLE, OperationType.DETAIL, roleService, typeParam);
        if (StringUtils.isNotBlank(strategy)) {
            return ResponseResult.success(null);
        }

        return ResponseResult.success(roleDetail);
    }

    /**
     * 获取角色列表
     *
     * @return 角色列表
     */
    @PostMapping("list")
    public ResponseResult list(@RequestBody(required = false) RoleQueryParam param) {
        param = param == null ? new RoleQueryParam() : param;

        if (!filteringListType(param)) {
            return ResponseResult.success();
        }

        PageInfo<Role> pageInfo = roleService.getList(param);
        return ResponseResult.success(pageInfo);
    }

    /**
     * 获取角色树
     *
     * @return 角色列表
     */
    @PostMapping("tree")
    public ResponseResult tree(@RequestBody(required = false) RoleQueryParam param) {
        // TODO: 2022/12/30 缓存获取时注释
        param = param == null ? new RoleQueryParam() : param;

        if (!filteringListType(param)) {
            return ResponseResult.success();
        }

        List<Role> list = roleService.getTree(param);
        return ResponseResult.success(list);
    }

    /**
     * 获取角色列表树
     *
     * @return 角色列表树
     */
    @GetMapping("tree/all")
    public ResponseResult tree() {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        Set<Integer> set = typeService.getAllowType(AuthTypeCategory.MENU, OperationType.LIST, menuService, TypeParam.build(operator, null));
        if (set == null || set.size() == 0) {
            return ResponseResult.success();
        }

        RoleTypeParam param = RoleTypeParam.build(operator, null, set);

        List<Role> list = roleService.getTreeAll(param);
        return ResponseResult.success(list);
    }

    /**
     * 过滤list角色类
     *
     * @param param 查询参数
     * @return 是否有类型符合
     */
    private boolean filteringListType(RoleQueryParam param) {
        Set<Integer> set = typeService.getAllowType(AuthTypeCategory.ROLE, OperationType.LIST, roleService, TypeParam.build(param, null));
        if (set == null || set.size() == 0) {
            return false;
        }

        if (param.getRoleType() != null && param.getRoleType().size() > 0) {
            set.retainAll(param.getRoleType());
        }

        param.setRoleType(set);
        return true;
    }
}
