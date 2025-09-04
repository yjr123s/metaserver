package cn.granitech.interceptor;

import cn.granitech.aop.annotation.VisitLimit;
import cn.granitech.business.service.CrudService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.IPHelper;
import cn.granitech.util.ServletHelper;
import cn.granitech.util.SignHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class ApiAuthInterceptor implements HandlerInterceptor {

    private final Logger log = LoggerFactory.getLogger(getClass());
    private final static String ENTITY_NAME = "MetaApi";
    private final static String APPID = "appId";
    private final static String APP_SECRET = "appSecret";
    private final static String BIND_USER = "bindUser";
    private final static String BIND_IPS = "bindIps";
    private final static String SIGN = "sign";
    private final static String TIMESTAMP = "timestamp";

    @Resource
    CallerContext callerContext;

    @Resource
    CrudService crudService;

    @Resource
    RedissonClient redissonClient;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        //限流检验
        checkLimit(handler, request);

        String requestBody = ServletHelper.getRequestBody(request);
        String appId = request.getHeader(APPID);
        String timeStr = request.getHeader(TIMESTAMP);
        String sign = request.getHeader(SIGN);
        String requestURL = request.getRequestURL().toString();
        // 打印请求头信息和请求地址
        log.info("metaApi请求 -- Url:{},AppId:{},Sign:{} ", requestURL, appId, sign);

        // 在这里执行权限校验操作，检查appid和sign等信息
        if (appId == null || sign == null || timeStr == null) {
            throw new ServiceException("鉴权异常！");
        }

        long userTime = Long.parseLong(timeStr);
        // 有效期前后15S
        DateTime now = DateUtil.date();
        long expireTime = DateUtil.offsetSecond(now, 15).getTime();
        long beginTime = DateUtil.offsetSecond(now, -15).getTime();
        if (userTime < beginTime || userTime > expireTime) {
            throw new ServiceException("时间戳已失效");
        }

        String filter = String.format("%s = :appId", APPID);
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(APPID, appId);
        // 数据查询
        EntityRecord apiRecord = crudService.queryOneRecord(ENTITY_NAME, filter, paramMap, null);
        if (apiRecord == null) {
            throw new ServiceException("appId未找到");
        }

        final String appSecret = apiRecord.getFieldValue(APP_SECRET);
        final String bindIps = apiRecord.getFieldValue(BIND_IPS);
        ID bindUserId = apiRecord.getFieldValue(BIND_USER);
        callerContext.setCallerId(bindUserId.getId());

        //是否有白名单
        if (StrUtil.isNotBlank(bindIps)) {
            String clientIp = IPHelper.getRequestIp(request);
            if (!bindIps.contains(clientIp)) {
                throw new ServiceException("非白名单Ip:%s",clientIp);
            }
        }
        Map<String, String[]> requestParameterMap = request.getParameterMap();
        Map<String, Object> parameterMap = requestParameterMap.keySet().stream().collect(Collectors.toMap(String::toString, key -> {
            String[] vv = requestParameterMap.get(key);
            return vv == null || vv.length == 0 ? null : vv[0];
        }));

        String sign2 = SignHelper.getSign(parameterMap, requestBody, appId, appSecret, timeStr);
        if (!sign.equals(sign2)) {
            throw new ServiceException("签名异常");
        }
        return true;
    }


    // 在这里可以实现postHandle和afterCompletion方法
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清空线程变量
        callerContext.cleanThreadLocal();
    }

    /**
     * 限流操作
     *
     * @param handler
     * @param request
     * @return
     */
    private boolean checkLimit(Object handler, HttpServletRequest request) {
        if (handler instanceof HandlerMethod) {

            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            if (!method.isAnnotationPresent(VisitLimit.class)) {
                return true;
            }
            VisitLimit accessLimit = method.getAnnotation(VisitLimit.class);
            if (accessLimit == null) {
                return true;
            }

            String key = IPHelper.getRequestIp(request) + request.getRequestURI();
            // 获取分布式限流器
            RRateLimiter rateLimiter = redissonClient.getRateLimiter(RedisKeyEnum.TMP_CACHE.getKey(key));

            // 设定限流规则
            rateLimiter.trySetRate(RateType.OVERALL, accessLimit.limit(), accessLimit.sec(), RateIntervalUnit.SECONDS);

            // 设置令牌过期时间
            rateLimiter.expire(accessLimit.sec(), TimeUnit.SECONDS);

            // 尝试获取令牌，如果获取不成功，则异常
            if (!rateLimiter.tryAcquire()) {
                throw new ServiceException("请求过于频繁");
            }

        }
        return true;
    }

}
