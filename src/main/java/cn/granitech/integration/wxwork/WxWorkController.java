package cn.granitech.integration.wxwork;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.UserService;
import cn.granitech.integration.dingtalk.DingTalkController;
import cn.granitech.integration.dingtalk.DingTalkSdk;
import cn.granitech.integration.dingtalk.UserLoginInfo;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.application.DingTalkSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.application.WxWorkSetting;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.alibaba.fastjson2.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;

/**
 * 企业微信接口入口
 *
 * @Author KanXiangGui
 * @Date 2024/05/01
 * @Description
 */
@RestController
@RequestMapping("/wxWork")
public class WxWorkController {

    private static final Logger log = LoggerFactory.getLogger(DingTalkController.class);

    @Resource
    CrudService crudService;

    @Resource
    UserService userService;

    @Resource
    SystemSetting systemSetting;

    /**
     * 企业微信配置用户免登入口
     */
    @RequestMapping(value = "/userLogin", method = RequestMethod.GET)
    public void userAuth(HttpServletResponse response) throws IOException {
        //项目地址
        String loginAuthUrl = systemSetting.getHomeURL() + "/wxWork/userAuth";
        if (StrUtil.isBlank(loginAuthUrl)) {
            log.info("未配置外网项目地址，无法使用企业微信！");
            return;
        } else {
            // 判断是否以 "http" 或 "https" 开头
            if (!loginAuthUrl.startsWith("http://") && !loginAuthUrl.startsWith("https://")) {
                // 拼接 "http" 前缀
                loginAuthUrl = "http://" + loginAuthUrl;
            }
        }
        String encodedUrl = URLUtil.encode(loginAuthUrl);
        log.info("授权地址encodedUrl={}", encodedUrl);
        WxWorkSetting wxWorkSetting = WxWorkSdk.getWxWorkConfig();
        String url = String.format(WxWorkSdk.WX_WORK_AUTH_URL, wxWorkSetting.getWxWorkCorpId(), encodedUrl, wxWorkSetting.getWxWorkAgentId());
        log.info("授权地址url={}", url);
        response.sendRedirect(url);
    }

    /**
     * 用户鉴权登录
     */
    @RequestMapping(value = "/userAuth", method = RequestMethod.GET)
    public ResponseBean<String> userAuth(HttpServletRequest request, HttpServletResponse response
            , @RequestParam(value = "code") String code
            , @RequestParam(required = false) String redirectUri) throws IOException {
        log.info("请求授权码={},请求协议={}", code, request.getScheme());

        String wxUserId = WxWorkSdk.getUserLoginInfo(code);
        log.info("授权到用户信息: {}", wxUserId);
        EntityRecord entityRecord = findUserByUserId(wxUserId);
        UserAgent ua = UserAgentUtil.parse(request.getHeader("User-Agent"));
        if (entityRecord != null) {
            String userId = entityRecord.id().getId();
            userService.handleUserSession(request, userId);

            if (redirectUri != null && !redirectUri.isEmpty()) {
                String decodeUrl = new String(Base64.getDecoder().decode(redirectUri));
                RedirectUri uri = JSON.parseObject(decodeUrl, RedirectUri.class);
                redirectUri = (ua.isMobile()?uri.getMobileRedirectUri():uri.getPcRedirectUri());
                response.sendRedirect(systemSetting.getHomeURL() +  redirectUri);
                log.info("sendRedirect:{}",systemSetting.getHomeURL() +  redirectUri);
                return ResponseHelper.ok();
            }

            response.sendRedirect(systemSetting.getHomeURL());
            return ResponseHelper.ok();
        } else {
            request.getSession().setAttribute(SessionNames.WxWorkUserId, wxUserId);
            response.sendRedirect(systemSetting.getHomeURL() + (ua.isMobile()?"/mobile":"/web") +"/login");
            return ResponseHelper.fail("系统内未找到用户信息，登录后自动绑定企业微信！");
        }

    }


    /**
     * 根据 wxWorkUserId 查找用户
     */
    private EntityRecord findUserByUserId(String wxWorkUserId) {
        String filter = String.format("wxWorkUserId = '%s'", wxWorkUserId);
        return crudService.queryOneRecord(SystemEntities.User, filter, null, null);
    }
}
