package com.xxl.auth.service;

import com.xxl.auth.bean.auth.AuthOtherThreadData;
import com.xxl.auth.bean.auth.AuthThreadData;
import com.xxl.auth.bean.auth.UserPayLoad;
import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.Menu;
import com.xxl.auth.bean.base.User;
import com.xxl.auth.bean.base.UserAccount;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.bean.param.auth.AuthOtherDataParam;
import com.xxl.auth.bean.param.auth.VerifyParam;
import com.xxl.auth.bean.result.CertResult;
import com.xxl.auth.bean.result.ResponseResult;
import com.xxl.auth.service.template.AuthMenuService;
import com.xxl.auth.service.template.AuthStoreService;
import com.xxl.auth.service.template.AuthUserService;
import com.xxl.auth.util.JwtUtil;
import com.xxl.auth.util.UrlUtil;
import com.xxl.auth.util.ValidateCodeUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 认证授权相关
 */
@Slf4j
@AllArgsConstructor
public class AuthService {

    /**
     * 用户相关（下级实现，交互数据）
     */
    private final AuthUserService userService;

    /**
     * 缓存（下级配置，上级使用）
     */
    private final AuthStoreService storeService;

    /**
     * 认证授权通用配置
     */
    private final AuthGeneralConfig config;

    /**
     * 菜单相关
     */
    private final AuthMenuService menuService;


    /**
     * 认证
     *
     * @param key      用户id
     * @param host     当前域
     * @param password 密码
     * @return 认证结果
     */
    public CertResult certification(UserKey key, String host, String password) {
        //基本校验
        if (key == null || !key.verify() || StringUtils.isBlank(password)) {
            throw new RuntimeException("The id and password cannot be empty");
        }

        //获取用户信息
        User user = userService.getUserById(key);
        if (user == null) {
            log.error("目标用户{}，不存在！", key);
            return null;
        }

        return certification(user, host, password);
    }

    /**
     * 认证
     *
     * @param param    用户账号参数
     * @param host     当前域
     * @param password 密码
     * @return 认证结果
     */
    public <T extends UserAccount> CertResult certification(T param, String host, String password) {

        //基本校验
        if (param == null || StringUtils.isAnyBlank(password, param.getAccount())) {
            throw new RuntimeException("The account and password cannot be empty");
        }

        //获取用户信息
        User user = userService.getUserByAccount(param);
        if (user == null || user.getEnable() == null || !user.getEnable()) {
            log.error("目标用户{}，不存在！", param.getAccount());
            return null;
        }

        return certification(user, host, password);
    }

    /**
     * 认证
     *
     * @param user     用户信息
     * @param host     当前域
     * @param password 密码
     * @return 认证结果
     */
    public CertResult certification(User user, String host, String password) {

        //获取用户信息
        if (user == null || StringUtils.isBlank(user.getId())) {
            log.error("目标用户不存在！");
            return null;
        }

        //校验用户密码是否正确
        boolean pwdSure = userService.verifyPassword(password, user.getPassword());
        if (!pwdSure) {
            log.error("目标用户{}，密码错误！", user.getId());
            return null;
        }

        //获取用户菜单（超级用户返回所有）
        boolean isSuper = config.getSuperId() != null && config.getSuperId().contains(user.getId());
        List<Menu> menuList = isSuper ? menuService.getAllEnable(user) : userService.getMenuById(user);
        List<Menu> menus = menuList == null ? null : new ArrayList<>(menuList);

        //整理用户session，url，树型菜单
        Set<String> urls = buildUrlAndMenuTree(menuList);
        UserSession userSession = userService.buildSession(user, host, new Date());

        //保存用户session，用户权限
        storeService.saveUserSession(user, user.getId(), userSession);
        Integer saveUrl = isSuper ? null : storeService.saveUserUrls(user, urls);

        //获取token
        UserPayLoad payLoad = userService.buildPayLoad(user, userSession.getLoginTime());
        String token = JwtUtil.createToken(config.getJwtSecret(), payLoad, config.getTokenOverdue(), TimeUnit.MINUTES);

        //返回参与数据，以及生成数据
        return new CertResult(user, menus, menuList, userSession, token);
    }


    /**
     * 授权
     *
     * @param request 请求
     * @return 授权结果
     */
    public <T extends UserSession> ResponseResult<AuthThreadData<T, AuthOtherThreadData>> authorization(HttpServletRequest request) {

        //基本校验
        if (request == null) {
            return ResponseResult.error();
        }

        //获取参数
        String method = request.getMethod();
        String path = request.getServletPath();
        String hostname = request.getServerName();
        String token = request.getHeader("token");

        //授权
        return authorization(token, new AuthOtherDataParam(path, hostname), method);
    }

    /**
     * 授权
     *
     * @param token 用户token
     * @param <T>   session类型
     * @return session
     */
    public <T extends UserSession, A extends AuthOtherThreadData, P extends AuthOtherDataParam> ResponseResult<AuthThreadData<T, A>> authorization(String token, P param, String method) {

        //基本校验，token不能为空
        if (StringUtils.isBlank(token)) {
            return ResponseResult.loginTimeOut();
        }

        //基本校验，url、requestType均不能为空
        if (param == null || StringUtils.isAnyBlank(param.getUrl(), method)) {
            return ResponseResult.notFound();
        }

        //通过token获取用户负载
        UserPayLoad payLoad = JwtUtil.getPayLoad(token, config.getJwtSecret(), userService.getPayLoadClass());
        if (payLoad == null || StringUtils.isBlank(payLoad.getId())) {
            return ResponseResult.loginTimeOut();
        }

        //获取用户有效session
        T session = storeService.getValidUserSession(payLoad, payLoad.getId());
        if (session == null) {
            return ResponseResult.loginTimeOut();
        }

        //校验是否多域名共享session
        if (!config.getOpenMultiHost() && !param.getHostname().equals(session.getLoginHost())) {
            return ResponseResult.loginTimeOut();
        }

        //校验是否允许多登录
        if (!config.getAllowMoreSession() && !payLoad.getLoginTime().equals(session.getLoginTime())) {
            return ResponseResult.loginTimeOut();
        }

        //校验是否超级用户
        if (config.getSuperId() != null && config.getSuperId().contains(payLoad.getId())) {
            A data = userService.buildAuthOtherThreadData(param);
            return ResponseResult.success(new AuthThreadData(session, data));
        }

        //获取用户可访问url，校验用户是否可访问当前url
        String url = UrlUtil.buildFullUrl(param.getUrl(), method);

        //校验是否登录即可访问
        if (!CollectionUtils.isEmpty(config.getLoginAllowUrl()) && config.getLoginAllowUrl().contains(url)) {
            A data = userService.buildAuthOtherThreadData(param);
            return ResponseResult.success(new AuthThreadData(session, data));
        }

        //校验用户是否可访问当前url
        Set<String> urls = storeService.getUserUrls(session);
        if (urls == null || !urls.contains(url)) {
            return ResponseResult.notPermission();
        }

        A data = userService.buildAuthOtherThreadData(param);
        return ResponseResult.success(new AuthThreadData(session, data));
    }


    /**
     * 构建菜单树，并整理url
     *
     * @param menuList 非树型菜单
     * @return urls
     */
    private Set<String> buildUrlAndMenuTree(List<Menu> menuList) {

        //基本校验
        if (menuList == null || menuList.size() == 0) {
            return null;
        }

        //过滤不显示和不可用
        //Stream<Menu> stream = menuList.stream().filter(it -> it.isDisplay() != null && it.isDisplay());
        //stream = stream.filter(it -> it.isEnable() != null && it.isEnable());
        //menuList = stream.collect(Collectors.toList());

        //拷贝数据，获取迭代器，当节点找到父级节点时将其移除避免出现在顶层
        List<Menu> menus = new ArrayList<>(menuList);
        Iterator<Menu> iterator = menuList.iterator();

        //暂存用户可访问url
        Set<String> urls = new HashSet<>();

        //双重循环；整理用户可访问url；更具父子节点关系，找到所有节点的父节点，构成树型结构。
        while (iterator.hasNext()) {
            Menu menu = iterator.next();
            buildUserAllowUrl(menu, urls);
            buildMenuChildren(menus, menu, iterator);
        }

        //返回用户可访问url
        return urls;
    }

    /**
     * 整理restFul类型url
     *
     * @param menu
     * @param urls
     */
    private void buildUserAllowUrl(Menu menu, Set<String> urls) {

        //基本校验
        if (menu == null || urls == null) {
            return;
        }

        //忽略不是接口地址的菜单
        String url = UrlUtil.buildFullUrl(menu);
        if (StringUtils.isBlank(url)) {
            return;
        }

        //url加入
        urls.add(url);
    }

    /**
     * 寻找直接父菜单
     *
     * @param menus    菜单范围
     * @param menu     目标菜单
     * @param iterator 目标菜单迭代器（找到父级菜单删除，避免出现在父级）
     */
    private void buildMenuChildren(List<Menu> menus, Menu menu, Iterator<Menu> iterator) {

        //基本校验
        if (menu == null || menus == null || iterator == null) {
            return;
        }

        //构成树型结构
        for (Menu menu1 : menus) {
            if (!StringUtils.equals(menu1.getParentId(), menu1.getId())) {
                continue;
            }

            if (menu1.getChildren() == null) {
                menu1.setChildren(new ArrayList<>());
            }
            menu1.getChildren().add(menu);
            iterator.remove();
            break;
        }

    }


    /**
     * 认证前置校验
     *
     * @param param 参数
     * @return 是否参与校验
     */
    public boolean verifyCode(VerifyParam param) {
        //未开启则不校验
        if (!config.getOpenCode()) return false;

        //校验参数是否完整
        String verifyResult = param.verify();
        if (verifyResult != null) throw new RuntimeException(verifyResult);

        //获取验证码并校验是否失效
        String code = storeService.getVerifyCode(param.getKey());
        if (code == null) {
            throw new RuntimeException("Verification code failure");
        }

        //获取验证码并校验是否正确
        if (!param.getCode().equals(code)) {
            throw new RuntimeException("Verification code error");
        }
        return true;
    }

    /**
     * 获取图形验证码
     *
     * @param response 响应
     * @param key      请求是设备id或唯一标识
     * @throws IOException io异常
     */
    public void getVerifyCode(HttpServletResponse response, String key) throws IOException {
        //获取验证码
        ValidateCodeUtil validateCodeUtil = new ValidateCodeUtil();
        String generateVerifyCode = validateCodeUtil.getString();

        //将验证码存入session
        storeService.saveVerifyCode(key, generateVerifyCode);

        //获取验证码图片
        BufferedImage image = validateCodeUtil.getImage();
        OutputStream outputStream = response.getOutputStream();

        //写入流
        try {
            ImageIO.write(image, "png", outputStream);
        } finally {
            //关流
            outputStream.flush();
            outputStream.close();
        }
    }

    /**
     * 删除验证码
     *
     * @param param 验证码参数
     */
    public void deleteVerifyCode(VerifyParam param) {
        storeService.deleteVerifyCode(param.getKey());
    }

}
