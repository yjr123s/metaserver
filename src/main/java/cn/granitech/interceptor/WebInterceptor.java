package cn.granitech.interceptor;

import cn.granitech.aop.MethodTimeAspect;
import cn.granitech.util.JsonHelper;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;


@Component
public class WebInterceptor implements HandlerInterceptor {


    public static final String PC_INDEX_PATH = "/index.html";
    public static final String MOBILE_INDEX_PATH = "/mobile.html";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        toStatic(request, response);
        return false;
    }

    public void toStatic(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher rd;
        //TODO inReport页面临时做个处理，后续需要增加移动端外部表单填报页面
        if (request.getServletPath().startsWith("/web/")) {
            rd = request.getRequestDispatcher(PC_INDEX_PATH);
        } else {
            rd = request.getRequestDispatcher(MOBILE_INDEX_PATH);
        }
        rd.forward(request, response);
    }


}
