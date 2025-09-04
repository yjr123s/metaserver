package cn.granitech.business.service;

import cn.granitech.aop.MethodTimeAspect;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.JsonHelper;
import cn.granitech.util.RedisUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.hutool.db.Session;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.time.Duration;
import java.util.HashMap;
import java.util.UUID;


@Service
public class OpenService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    RedisUtil redisUtil;
    @Resource
    UserService userService;

    @Value("${server.servlet.session.timeout:}")
    Duration sessionTimeout;

    /**
     * 在redis维护一份登录session信息
     * 目前用于metaApi的用户token接口
     */
    public void loginInfoCache(HttpSession session) {
        try{
            String userId = (String) session.getAttribute(SessionNames.LoginUserId);
            if (StringUtils.isNotBlank(userId)) {
                redisUtil.set(RedisKeyEnum.SESSION_LOGIN_INFO_CACHE.getKey(session.getId()), userId, sessionTimeout == null ? 30 * 60 : sessionTimeout.getSeconds());
            }
        }catch (Exception e){
            log.error("redis添加session信息异常",e);
        }
    }


    public EntityRecord getUserBySessionId(String sessionId){
        String userId = redisUtil.get(RedisKeyEnum.SESSION_LOGIN_INFO_CACHE.getKey(sessionId));
        if(StringUtils.isBlank(userId)){
            throw new ServiceException("登录已过期");
        }
        EntityRecord user = userService.getUserById(ID.valueOf(userId));
        if(user == null){
            throw new ServiceException("指定用户不存在");
        }
        return user;
    }





}
