package cn.granitech.integration.dingtalk;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.controller.BaseController;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.application.DingTalkSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.StrUtil;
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

/**
 * 钉钉接口入口
 *
 * @Author KanXiangGui
 * @Date 2023/11/24
 * @Description
 */
@RestController
@RequestMapping("/dingTalk")
public class DingTalkController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(DingTalkController.class);

    @Resource
    CrudService crudService;

    @Resource
    UserService userService;

    @Resource
    SystemSetting systemSetting;

    /**
     * 钉钉鉴权地址
     */
    private static String DING_TALK_AUTH_URL = "https://login.dingtalk.com/oauth2/auth?redirect_uri=%s&response_type=code&client_id=%s&scope=openid&state=dddd&prompt=consent";


    /**
     * 钉钉配置用户免登入口
     */
    @RequestMapping(value = "/userLogin", method = RequestMethod.GET)
    public void userAuth(HttpServletResponse response) throws IOException {
        //项目地址
        String loginAuthUrl = systemSetting.getHomeURL() + "/dingTalk/userAuth";
        if (StrUtil.isBlank(loginAuthUrl)) {
            log.info("未配置外网项目地址，无法使用钉钉消息通知！");
            return;
        } else {
            // 判断是否以 "http" 或 "https" 开头
            if (!loginAuthUrl.startsWith("http://") && !loginAuthUrl.startsWith("https://")) {
                // 拼接 "http" 前缀
                loginAuthUrl = "http://" + loginAuthUrl;
            }
        }

        DingTalkSetting dingTalkSetting = DingTalkSdk.getDingTalkConfig();
        String url = String.format(DING_TALK_AUTH_URL, loginAuthUrl, dingTalkSetting.getDingTalkAppKey());
        log.info("授权地址url={}", url);

        response.sendRedirect(url);
    }


    /**
     * 获取用户token
     * 接口地址：注意/auth与钉钉登录与分享的回调域名地址一致
     */
    @RequestMapping(value = "/userAuth", method = RequestMethod.GET)
    public ResponseBean<String> userAuth(HttpServletRequest request, HttpServletResponse response, @RequestParam(value = "authCode") String authCode) throws IOException {
        log.info("请求授权码={},请求协议={}", authCode, request.getScheme());

        String userAccessToken = DingTalkSdk.getUserAccessToken(authCode);
        UserLoginInfo userLoginInfo = DingTalkSdk.getUserLoginInfo(userAccessToken);
        log.info("授权到用户信息: {}", userLoginInfo);
        String byUnionId = DingTalkSdk.getUserIdByUnionId(userLoginInfo.getUnionId());

        EntityRecord entityRecord = findUserByUserId(byUnionId);
        if (entityRecord != null) {
            String userId = entityRecord.id().getId();
            userService.handleUserSession(request, userId);

            response.sendRedirect(systemSetting.getHomeURL());
            return ResponseHelper.ok();
        } else {
            request.getSession().setAttribute(SessionNames.DingTalkUserId, userLoginInfo.getUnionId());
            response.sendRedirect(systemSetting.getHomeURL());
            return ResponseHelper.fail("系统内未找到用户信息，登录后自动绑定钉钉！");
        }

    }

    /**
     * 根据 dingTalkUserId 查找用户
     */
    private EntityRecord findUserByUserId(String  dingTalkUserId) {
        String filter = String.format("dingTalkUserId = '%s'", dingTalkUserId);
        return   crudService.queryOneRecord(SystemEntities.User, filter, null, null);
    }


}
