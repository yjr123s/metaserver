package cn.granitech.interceptor;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.IPHelper;
import cn.granitech.util.RedisUtil;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.hutool.extra.spring.SpringUtil;
import org.apache.commons.codec.digest.DigestUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Set;

public class SessionFingerprint {


    private final static String FORCE_OUT_FINGERPRINT  = "FORCE_OUT";


    /**
     * 缓存登录指纹
     * @param request 会话
     * @param singleLogin 是否单点登录（单账号无法多地登录，会挤出）
     */
    public static void addFingerprint(HttpServletRequest request,boolean singleLogin){
        HttpSession session = request.getSession();
        String fingerprint = generateFingerprint(request);
        String sessionId = session.getId();
        String userId = (String) session.getAttribute(SessionNames.LoginUserId);
        if(userId == null || userId.isEmpty()){
            return;
        }
        RedisUtil redisUtil = getRedisUtil();
        //单点登录挤出其他地方的登录信息
        if(singleLogin){
            Set<String> keys = redisUtil.getKeys(RedisKeyEnum.SESSION_FINGERPRINT.getKey(userId,"*"));
            keys.forEach(key -> redisUtil.set(key,FORCE_OUT_FINGERPRINT,60 * 30L));
        }
        redisUtil.set(RedisKeyEnum.SESSION_FINGERPRINT.getKey(userId,sessionId),fingerprint);
    }

    public static void checkFingerprint(HttpServletRequest request,Boolean sessionFingerprintCheck){
        HttpSession session = request.getSession();
        String fingerprint = generateFingerprint(request);
        String sessionId = session.getId();
        String userId = (String) session.getAttribute(SessionNames.LoginUserId);
        String fingerprintCache = getRedisUtil().get(RedisKeyEnum.SESSION_FINGERPRINT.getKey(userId,sessionId));
        if(fingerprintCache != null && fingerprintCache.equals(FORCE_OUT_FINGERPRINT)){
            session.removeAttribute(SessionNames.LoginUserId);
            throw new ServiceException("当前账号在其他设备登录，登录挤出！");
        }
        if((sessionFingerprintCheck != null && sessionFingerprintCheck) && (fingerprintCache == null || !fingerprintCache.equals(fingerprint))){
            session.removeAttribute(SessionNames.LoginUserId);
            throw new ServiceException("登录账号身份验证异常，请重新登录！");
        }
    }


    public static void removeFingerprint(HttpSession session){
        String sessionId = session.getId();
        String userId = (String) session.getAttribute(SessionNames.LoginUserId);
        getRedisUtil().remove(RedisKeyEnum.SESSION_FINGERPRINT.getKey(userId,sessionId));
    }


    private static RedisUtil getRedisUtil() {
        return SpringUtil.getBean(RedisUtil.class);
    }


    /**
     * 获取会话指纹
     */
    private static String generateFingerprint(HttpServletRequest request) {
        // 组合IP+UA+设备特征（无需存储敏感信息）
        String raw = IPHelper.getRequestIp(request)
                + "|" + request.getHeader("User-Agent");
        return DigestUtils.sha256Hex(raw);
    }



}
