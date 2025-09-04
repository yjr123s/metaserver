package cn.granitech.web.controller;


import cn.granitech.autoconfig.SystemConfig;
import cn.granitech.business.service.OpenService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.URLUtil;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * 公开接口
 * 无需登录即可访问
 */
@RestController
@RequestMapping("/open")
public class OpenController {


    @Resource
    OpenService openService;

    @Resource
    SystemConfig systemConfig;

    /**
     * 根据sessionid获取登录用户
     */
    @RequestMapping("/queryUserBySessionId")
    public ResponseBean<Map<String,Object>> queryUserBySessionId(String sessionId) {
        EntityRecord user = openService.getUserBySessionId(sessionId);
        Map<String, Object> map = new HashMap<>();
        map.put("userId",user.getFieldValue("userId"));
        map.put("userName",user.getFieldValue("userName"));
        map.put("loginName",user.getFieldValue("loginName"));
        return ResponseHelper.ok(map);
    }


    /**
     * 添加sessionId重定向
     */
    @GetMapping("/redirectCarrySessionId")
    public void redirect(HttpServletResponse response, HttpServletRequest request, String url) throws IOException {
        url = URLDecoder.decode(url, "UTF-8");
        if(!systemConfig.redirectCheck(url)){
            throw new ServiceException("目标路径不在白名单内，请检查白名单！");
        }
        // 拼接 sessionId 参数
        url += (url.contains("?")?"&":"?") + "sessionId=" + request.getSession().getId();
        // 重定向
        response.sendRedirect(url);
    }

}
