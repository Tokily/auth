package com.xxl.auth.controller;

import com.github.pagehelper.PageInfo;
import com.xxl.auth.bean.auth.AuthThreadLocal;
import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.Role;
import com.xxl.auth.bean.base.User;
import com.xxl.auth.bean.base.UserAccount;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.config.AuthStaticConfig;
import com.xxl.auth.bean.detail.UserDetail;
import com.xxl.auth.bean.param.user.*;
import com.xxl.auth.bean.result.CertResult;
import com.xxl.auth.bean.result.ResponseResult;
import com.xxl.auth.bean.result.UserLoginResult;
import com.xxl.auth.condition.ConditionalController;
import com.xxl.auth.service.AuthService;
import com.xxl.auth.service.template.AuthRoleService;
import com.xxl.auth.service.template.AuthUserService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.Map;

/**
 * 用户相关
 */
@RestController
@ConditionalController
@RequestMapping(AuthStaticConfig.URL_PREFIX + "/user")
@AllArgsConstructor
public class UserController {

    /**
     * 用户相关
     */
    protected final AuthUserService userService;

    /**
     * 角色相关
     */
    protected final AuthRoleService roleService;

    /**
     * 认证授权相关
     */
    protected final AuthService authService;

    /**
     * 添加用户
     *
     * @param param 用户参数
     * @return 操作状态
     */
    @PostMapping
    public ResponseResult add(@RequestBody @Validated UserAddParam param) {

        //获取操作人
        UserSession session = AuthThreadLocal.getSession();

        //校验用户是否存在
        User user = userService.getUserByAccount(session.toAccount(param.getAccount()));
        if (user != null) {
            return ResponseResult.paramsError("The account already exists!");
        }

        //校验角色是否存在
        Map<String, Role> roleMap = roleService.getRoleMap(session, param.getRoles());
        if (ObjectUtils.isNotEmpty(param.getRoles()) && (roleMap == null || roleMap.size() != param.getRoles().size())) {
            return ResponseResult.paramsError("Some roles do not exist!");
        }

        //添加用户
        user = param.toBean(session.getId(), new Date());
        user.setPassword(userService.encryptionPassword(user.getPassword()));
        user.setId(userService.createUserId(null));
        userService.addUser(user, param.getRoles());

        return ResponseResult.success();
    }

    /**
     * 删除用户
     *
     * @return 操作状态
     */
    @DeleteMapping
    public ResponseResult delete(@RequestParam String id) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();
        if (operator.getId().equals(id)) {
            return ResponseResult.error("Can't delete yourself!");
        }

        //校验用户是否存在
        UserKey userKey = operator.toKey(id);
        User user = userService.getUserById(userKey);
        if (user == null) {
            return ResponseResult.paramsError("The target user does not exist!");
        }

        //删除用户
        userService.deleteUser(userKey);
        return ResponseResult.success();
    }

    /**
     * 更新用户
     *
     * @return 操作状态
     */
    @PutMapping
    public ResponseResult update(@RequestBody @Validated UserUpdateParam param) {

        //获取操作人
        UserSession session = AuthThreadLocal.getSession();
        UserKey userKey = session.toKey(param.getId());

        //校验目标用户是否存在
        User user = userService.getUserById(userKey);
        if (user == null) {
            return ResponseResult.paramsError("The target user does not exist");
        }

        //校验角色是否存在
        Map<String, Role> roleMap = roleService.getRoleMap(user, param.getRoles());
        if (ObjectUtils.isNotEmpty(param.getRoles()) && (roleMap == null || roleMap.size() != param.getRoles().size())) {
            return ResponseResult.paramsError("Some roles do not exist!");
        }

        //整理数据
        User user1 = param.toBean(user, session.getId(), new Date());
        String password = StringUtils.isBlank(param.getPassword()) ? user.getPassword() : userService.encryptionPassword(param.getPassword());
        user1.setPassword(password);

        //更新用户
        userService.updateUser(user1, param.getRoles());
        return ResponseResult.success();
    }

    /**
     * 更新用户状态
     *
     * @return 操作状态
     */
    @PutMapping("status")
    public ResponseResult updateStatus(@RequestBody @Validated UserUpdateParam param) {

        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        //校验目标用户是否存在
        UserKey userKey = operator.toKey(param.getId());
        User user = userService.getUserById(userKey);
        if (user == null) {
            return ResponseResult.paramsError("The target user does not exist");
        }

        //校验用户状态是否变化
        if (user.getEnable() != null && user.getEnable().booleanValue() == param.getEnable().booleanValue()) {
            return ResponseResult.success();
        }

        //更新用户状态
        userService.updateUserStatus(userKey, param.getEnable(), operator.getId());
        return ResponseResult.success();
    }

    /**
     * 修改个人信息
     *
     * @return 操作状态
     */
    @PutMapping("self")
    public ResponseResult updateSelf(@RequestBody @Validated UserUpdateSelfParam param) {

        //获取操作人
        String operator = AuthThreadLocal.getId();

        //整理参数
        User user = param.toBean(operator, new Date());
        String password = StringUtils.isBlank(param.getPassword()) ? null : userService.encryptionPassword(param.getPassword());
        user.setPassword(password);

        //更新用户个人信息
        userService.updateUser(user);
        return ResponseResult.success();
    }

    /**
     * 用户详情
     *
     * @return 用户详情信息
     */
    @GetMapping
    public ResponseResult details(@RequestParam String id) {
        //获取操作人
        UserSession operator = AuthThreadLocal.getSession();

        UserDetail userDetail = userService.getUserDetail(operator.toKey(id));
        return ResponseResult.success(userDetail);
    }

    /**
     * 获取用户列表
     *
     * @return 用户列表
     */
    @PostMapping("list")
    public ResponseResult list(@RequestBody UserQueryParam param) {
        PageInfo<User> userList = userService.getUserList(param);
        return ResponseResult.success(userList);
    }

    /**
     * 用户登录
     *
     * @param param
     * @return
     */
    @PostMapping("login")
    public ResponseResult login(HttpServletRequest request, @RequestBody @Validated UserLoginParam param) {
        //校验验证码
        boolean isVerify = authService.verifyCode(param.getVerify());

        //认证
        String host = request.getServerName();
        CertResult result = authService.certification(new UserAccount(param.getAccount()), host, param.getPassword());
        if (result == null) {
            return ResponseResult.error("Incorrect account or password!");
        }

        //删除验证码、整理返回
        if (isVerify) authService.deleteVerifyCode(param.getVerify());
        UserLoginResult result1 = new UserLoginResult(result.getMenus(), result.getToken());
        return ResponseResult.success(result1);
    }

    /**
     * 获取图形验证码
     *
     * @param response 响应
     * @param key      请求是设备id或唯一标识
     * @throws IOException io异常
     */
    @GetMapping("get/photo/code")
    public void getValidateCode(HttpServletResponse response, String key) throws IOException {
        authService.getVerifyCode(response, key);
    }

}
