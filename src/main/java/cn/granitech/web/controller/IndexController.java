package cn.granitech.web.controller;

import cn.granitech.business.service.SystemService;
import cn.granitech.integration.dingtalk.DingTalkController;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.interceptor.WebInterceptor;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Author lg
 * @Date 2024/1/8 11:06
 * @Description: 首页转发
 */
@Controller
public class IndexController {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    CallerContext callerContext;

    @Resource
    SystemService systemService;

    @RequestMapping("/")
    public String index(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userAgent = request.getHeader("User-Agent");
        UserAgent ua = UserAgentUtil.parse(userAgent);

        RequestDispatcher rd;
        if (!ua.isMobile()) {
            rd = request.getRequestDispatcher(WebInterceptor.PC_INDEX_PATH);
        } else {
            rd = request.getRequestDispatcher(WebInterceptor.MOBILE_INDEX_PATH);
        }
        rd.forward(request, response);
        return null;
    }

}
