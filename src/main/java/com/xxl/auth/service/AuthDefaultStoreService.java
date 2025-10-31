package com.xxl.auth.service;

import com.xxl.auth.bean.auth.UserSession;
import com.xxl.auth.bean.base.GroupInterface;
import com.xxl.auth.bean.base.UserKey;
import com.xxl.auth.bean.config.AuthGeneralConfig;
import com.xxl.auth.service.template.AuthStoreService;
import com.xxl.auth.util.DateUtil;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.util.Date;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 认证授权默认持久化（redis）
 */
@Data
public class AuthDefaultStoreService implements AuthStoreService {

    /**
     * redis相关
     */
    private final RedissonClient redissonClient;

    /**
     * 认证授权相关配置
     */
    private final AuthGeneralConfig config;


    /**
     * session 缓存key
     *
     * @param group session组
     * @return session key
     */
    private String getSessionKey(GroupInterface group) {
        if (group == null) {
            return config.getSessionKey();
        }

        return getSessionKey(group.getGroupKey());
    }

    /**
     * session 缓存key
     *
     * @param group session组
     * @return session key
     */
    private String getSessionKey(String group) {
        if (group == null) {
            return config.getSessionKey();
        }

        return config.getSessionKey() + "_" + group;
    }

    /**
     * 图形验证码缓存key
     *
     * @param devId 设备id（分布式场景需要前端凭证）
     * @return 图形验证码缓存key
     */
    private String getPhotoCodeKey(String devId) {
        return config.getCodeKey() + "_" + devId;
    }

    /**
     * url缓存key
     *
     * @param group url组
     * @return uel key
     */
    private String getUrlKey(GroupInterface group) {
        if (group == null) {
            return config.getUserUrlKey();
        }

        return config.getUserUrlKey() + "_" + group.getGroupKey();
    }


    @Override
    public <T extends UserSession, P extends GroupInterface> void saveUserSession(P group, String token, T session) {
        //基本校验
        if (group == null || !group.verify() || StringUtils.isBlank(token) || session == null) {
            return;
        }

        //保存到缓存
        redissonClient.getMap(getSessionKey(group)).put(token, session);
    }

    @Override
    public <P extends UserKey> int saveUserUrls(P key, Set<String> urls) {
        //基本校验
        if (key == null || !key.verify() || urls == null || urls.size() == 0) {
            return 0;
        }

        //保存到缓存
        redissonClient.getMap(getUrlKey(key)).put(key.getId(), urls);
        return 1;
    }

    @Override
    public <T extends UserSession, P extends GroupInterface> T getUserSession(P group, String token) {
        //基本校验
        if (StringUtils.isBlank(token) || group == null) {
            return null;
        }

        //缓存获取session
        RMap<String, T> map = redissonClient.getMap(getSessionKey(group));
        if (map != null && map.size() > 0) {
            return map.get(token);
        }

        return null;
    }

    @Override
    public <P extends UserKey> Set<String> getUserUrls(P key) {

        //基本校验
        if (key == null || !key.verify()) {
            return null;
        }

        //获取用户可访问url
        RMap<String, Set<String>> map = redissonClient.getMap(getUrlKey(key));
        if (map != null && map.size() > 0) {
            return map.get(key.getId());
        }

        return null;
    }

    @Override
    public <T extends UserSession, P extends GroupInterface> T getValidUserSession(P group, String token) {
        //获取session
        T session = getUserSession(group, token);
        if (session == null) {
            return null;
        }

        //计算session存活时间
        Date date = new Date();
        Long diff = DateUtil.getDiffBetweenDate(session.getLoginTime(), date, TimeUnit.MINUTES);

        //校验session是否过期，过期删除session
        if (config.getSessionOverdue() != null && diff > config.getSessionOverdue()) {
            deleteSession(group, token);
            return null;
        }

        //返回未过期session
        return session;
    }

    @Override
    public <P extends GroupInterface> void deleteSession(P group, String token) {
        //基本校验
        if (group == null || StringUtils.isBlank(token)) {
            return;
        }

        //缓存删除session
        redissonClient.getMap(getSessionKey(group)).remove(token);
    }

    @Override
    public void deleteSession(String group, String token) {
        if (StringUtils.isAnyBlank(group, token)) {
            return;
        }

        //缓存删除session
        redissonClient.getMap(getSessionKey(group)).remove(token);
    }

    public void saveVerifyCode(String key, String code) {
        redissonClient.getBucket(getPhotoCodeKey(key)).set(code, 300, TimeUnit.SECONDS);
    }

    public String getVerifyCode(String key) {
        RBucket<String> bucket = redissonClient.getBucket(getPhotoCodeKey(key));
        return bucket.get();
    }

    public void deleteVerifyCode(String key) {
        redissonClient.getBucket(getPhotoCodeKey(key)).delete();
    }
}
