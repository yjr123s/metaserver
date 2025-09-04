package cn.granitech.interceptor;

import cn.granitech.aop.MethodTimeAspect;
import cn.granitech.business.service.OpenService;
import cn.granitech.business.service.SystemService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.I18nHelper;
import cn.granitech.util.JsonHelper;
import cn.granitech.util.LoginInterceptorHelper;
import cn.granitech.util.RedisUtil;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.URLUtil;
import cn.hutool.extra.servlet.ServletUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/25 12:26
 * @Version: 1.0
 */

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    CallerContext callerContext;

    @Autowired
    RedisUtil redisUtil;

    @Resource
    UserService userService;

    @Autowired
    OpenService openService;

    @Autowired
    SystemService systemService;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //进行token登录逻辑
        userService.tokenLogin(request);
        //设置国际化语言
        I18nHelper.setLanguage(request.getHeader(SessionNames.Language));
        //在redis维护一份登录session信息
        openService.loginInfoCache(request.getSession());

        String path = request.getServletPath();
        if (LoginInterceptorHelper.check(path,request)) {
            return true;
        }

        ResponseBean<String> rBean = new ResponseBean<String>(403, "请登录", "用户未登录", "");
        String uId = (String) request.getSession().getAttribute(SessionNames.LoginUserId);
        if (!path.contains(MethodTimeAspect.IGNORE)) {
            System.err.println("path: " + path);
            System.err.println("uId 222: " + uId);
        }
        if (StringUtils.isBlank(uId)) {
            JsonHelper.writeResponseJson(response, rBean);
            return false;
        }

//        String headerUId = getHeaderUserId(request);
//        if (StringUtils.isBlank(headerUId)) {
//            JsonHelper.writeResponseJson(response, rBean);
//            return false;
//        }

        HttpSession session = request.getSession(false);
        if ((session == null) || (session.getAttribute(SessionNames.LoginUserId) == null)) {
            JsonHelper.writeResponseJson(response, rBean);
            return false;
        }
        //会话指纹检查
        Boolean sessionFingerprintCheck = systemService.getSystemSetting().getSessionFingerprintCheck();
        SessionFingerprint.checkFingerprint(request,sessionFingerprintCheck);

        String sId = (String) session.getAttribute(SessionNames.LoginUserId);
        //if (!uId.equalsIgnoreCase(sId) || !uId.equals(headerUId)) {
        if (!uId.equalsIgnoreCase(sId)) {
            JsonHelper.writeResponseJson(response, rBean);
            return false;
        } else {
            callerContext.setCallerId(uId);  //设置调用者Id线程变量
            return true;
        }
    }

    private String getCookieUid(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if ("uid".equalsIgnoreCase(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    private String getHeaderUserId(HttpServletRequest request) {
        return request.getHeader("ruId");  // 前端保存在SessionStorage中的登录用户Id
    }


    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清空线程变量
        callerContext.cleanThreadLocal();
    }
}
