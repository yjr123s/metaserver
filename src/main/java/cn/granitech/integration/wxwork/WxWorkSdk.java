package cn.granitech.integration.wxwork;

import cn.granitech.business.service.SystemService;
import cn.granitech.exception.ServiceException;
import cn.granitech.integration.dingtalk.UserLoginInfo;
import cn.granitech.util.RedisUtil;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.pojo.application.DingTalkSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.application.WxWorkSetting;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * 企业微信SDK
 *
 * @Author kentkan
 * @Date 2024/4/29
 * @Description
 */
public class WxWorkSdk {

    private static final Logger log = LoggerFactory.getLogger(WxWorkSdk.class);

    //获取部门用户完整信息
    private static String DEPARTMENT_USER_URL = "https://qyapi.weixin.qq.com/cgi-bin/user/list?access_token=%s&department_id=%s";
    //获取企业accessToken
    private static String ACCESS_TOKEN_URL = "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s";
    //获取部门列表
    private static String DEPARTMENT_LIST_URL = "https://qyapi.weixin.qq.com/cgi-bin/department/list?access_token=%s";
    //发送消息
    private static String SEND_MESSAGE_URL = "https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token=%s";
    //获取用户信息
    private static String USER_INFO_URL = "https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo?access_token=%s&code=%s";
    /**
     * 企业微信鉴权地址
     */
    public static String WX_WORK_AUTH_URL = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=%s&redirect_uri=%s&response_type=code&scope=snsapi_base&agentid=%sstate=#wechat_redirect";


    //临时redis token的key
    private static String REDIS_TOKEN_KEY = "WxWorkAccessToken";


    /**
     * 获取用户信息
     *
     * @return
     */
    public static String getUserLoginInfo(String code) {
        String userInfoUrl = String.format(USER_INFO_URL, getAccessToken(), code);
        Map<String, Object> map = sendHttp(userInfoUrl);
        return (String) map.get("userid");
    }


    /**
     * 发送企业微信机器人消息
     */
    public static void sendRobotMessage(String robotWebhookUrl, String message) {
        if (StrUtil.hasBlank(robotWebhookUrl, message)) {
            log.info("企业微信消息机器人配置参数有误！robotWebhookUrl={},message={}", robotWebhookUrl, message);
            throw new ServiceException("企业微信消息机器人配置参数有误！");
        }
        try {
            HttpRequest httpRequest = HttpUtil.createPost(robotWebhookUrl);
            Map<String, Object> textMessageMap = createTextMessageMap(message);
            httpRequest.body(JSON.toJSONString(textMessageMap));

            checkWxApiResult(httpRequest);
        } catch (Exception e) {
            log.info("发送钉钉机器人消息失败！异常信息={}", e);
            throw new RuntimeException(e);
        }

    }

    /**
     * 根据需求更改展现模式,现文本
     *
     * @param message 消息内容
     * @return
     */
    public static Map<String, Object> createTextMessageMap(String message) {
        Map<String, Object> textMap = new HashMap<>();
        textMap.put("content", message);

        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("text", textMap);
        messageMap.put("msgtype", "text");

        return messageMap;
    }

    /**
     * 发送企业微信消息（指定到人）
     */
    public static void sendMessage(String message, String wxWorkUserId) {
        if (StrUtil.isBlank(message) || StrUtil.isBlank(wxWorkUserId)) {
            return;
        }
        WxWorkSetting wxWorkConfig = getWxWorkConfig();
        // 创建一个空的Map对象
        Map<String, Object> wxWorkMap = new HashMap<>();
        wxWorkMap.put("agentid", wxWorkConfig.getWxWorkAgentId());
        wxWorkMap.put("msgtype", "text");
        wxWorkMap.put("touser", wxWorkUserId);

        Map<String, Object> textMap = new HashMap<>();
        textMap.put("content", message);
        wxWorkMap.put("text", textMap);

        String messageUrl = String.format(SEND_MESSAGE_URL, getAccessToken());
        HttpRequest httpRequest = HttpUtil.createPost(messageUrl);
        httpRequest.body(JSON.toJSONString(wxWorkMap));
        checkWxApiResult(httpRequest);
    }

    /**
     * 发送企业微信卡片消息（指定到人）
     */
    public static void sendCardMessage(ID recordId, String message, String wxWorkUserId) {
        if (StrUtil.isBlank(message) || StrUtil.isBlank(wxWorkUserId)) {
            return;
        }
        WxWorkSetting wxWorkConfig = getWxWorkConfig();
        // 创建一个空的Map对象
        Map<String, Object> wxWorkMap = new HashMap<>();
        wxWorkMap.put("agentid", wxWorkConfig.getWxWorkAgentId());
        wxWorkMap.put("msgtype", "textcard");
        wxWorkMap.put("touser", wxWorkUserId);

        Map<String, Object> textMap = new HashMap<>();
        textMap.put("title", "系统通知");
        textMap.put("description", message);
        textMap.put("url", getAuthUrl("/web/notification?recordId=" + recordId
                , "/mobile/list-detail?entityId=" + recordId));
        wxWorkMap.put("textcard", textMap);
        System.out.println(textMap.get("url"));

        String messageUrl = String.format(SEND_MESSAGE_URL, getAccessToken());
        HttpRequest httpRequest = HttpUtil.createPost(messageUrl);
        httpRequest.body(JSON.toJSONString(wxWorkMap));
        checkWxApiResult(httpRequest);
    }


    /**
     * 获取企业微信身份验证接口url
     * @param pcRedirectUri 验证成功自动跳转路径(相对连接)
     * @param mobileRedirectUri 移动端 验证成功自动跳转路径(相对连接)
     */
    private static String getAuthUrl(String pcRedirectUri,String mobileRedirectUri) {
        SystemSetting systemSetting = SpringHelper.getBean(SystemService.class).getSystemSetting();
        String redirectUri = JSON.toJSONString(new RedirectUri(pcRedirectUri, mobileRedirectUri));
        redirectUri = Base64.getEncoder().encodeToString(redirectUri.getBytes());
        String loginAuthUrl = String.format("%s/wxWork/userAuth?redirectUri=%s",systemSetting.getHomeURL(),redirectUri);
        log.info("跳转路径:{}",loginAuthUrl);
        WxWorkSetting wxWorkSetting = WxWorkSdk.getWxWorkConfig();
        return String.format(WxWorkSdk.WX_WORK_AUTH_URL, wxWorkSetting.getWxWorkCorpId(), URLUtil.encode(loginAuthUrl), wxWorkSetting.getWxWorkAgentId());
    }


    /**
     * 获取企业微信配置
     *
     * @return
     */
    public static WxWorkSetting getWxWorkConfig() {
        SystemSetting systemSetting = SpringHelper.getBean(SystemSetting.class);
        WxWorkSetting wxWorkSetting = systemSetting.getWxWorkSetting();
        if (ObjectUtil.isNull(wxWorkSetting) || !wxWorkSetting.getOpenStatus()) {
            throw new ServiceException("当前未开启企业微信应用功能！");
        }

        if (StrUtil.isBlank(wxWorkSetting.getWxWorkCorpId()) || StrUtil.isBlank(wxWorkSetting.getWxWorkCorpSecret())) {
            throw new ServiceException("企业微信应用配置异常，请检查配置！");
        }
        return wxWorkSetting;
    }

    /**
     * 获取鉴权token
     *
     * @return
     */
    public static String getAccessToken() {
        WxWorkSetting wxWorkSetting = getWxWorkConfig();

        RedisUtil redisUtil = SpringHelper.getBean(RedisUtil.class);
        if (redisUtil.exists(RedisKeyEnum.TMP_CACHE.getKey(REDIS_TOKEN_KEY))) {
            return redisUtil.get(RedisKeyEnum.TMP_CACHE.getKey(REDIS_TOKEN_KEY));
        }
        String tokenUrl = String.format(ACCESS_TOKEN_URL, wxWorkSetting.getWxWorkCorpId(), wxWorkSetting.getWxWorkCorpSecret());
        // 发送请求获取access_token
        HttpRequest httpRequest = HttpUtil.createGet(tokenUrl);
        Map<String, Object> result = checkWxApiResult(httpRequest);

        String token = (String) result.get("access_token");
        redisUtil.set(RedisKeyEnum.TMP_CACHE.getKey(REDIS_TOKEN_KEY), token, 5400L);
        return token;
    }

    /**
     * 查找所有用户
     *
     * @return
     */
    public static List<User> findAllUser() {
        List<Department> allDepartment = findAllDepartment();
        List<User> userList = new ArrayList<>();

        for (Department department : allDepartment) {
            findDepartmentUser(department.getId(), userList);
        }
        return userList;
    }


    /**
     * 查询部门用户完整信息
     */
    public static void findDepartmentUser(long deptId, List<User> userList) {
        String departmentUserUrl = String.format(DEPARTMENT_USER_URL, getAccessToken(), deptId);
        List<User> users = sendGetHttp(departmentUserUrl, "userlist", new TypeReference<List<User>>() {
        });
        userList.addAll(users);
    }


    /**
     * 查找所有部门
     */
    public static List<Department> findAllDepartment() {
        String departmentUrl = String.format(DEPARTMENT_LIST_URL, getAccessToken());
        return sendGetHttp(departmentUrl, "department", new TypeReference<List<Department>>() {
        });
    }

    /**
     * 检查Api结果
     */
    private static Map<String, Object> checkWxApiResult(HttpRequest httpRequest) {
        HttpResponse httpResponse = httpRequest.execute();
        // 解析返回结果
        Map<String, Object> result = JSON.parseObject(httpResponse.body(), Map.class);
        if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
            String message = (String) result.get("message");
            log.info("请求企业微信接口异常！url={}，message={}", httpRequest.getUrl(), message);
            throw new ServiceException(message);
        }
        if (result.containsKey("errcode") && (int) result.get("errcode") != 0) {
            String message = (String) result.get("errmsg");
            log.info("请求企业微信接口异常！url={}，body={}", httpRequest.getUrl(), httpResponse.body());
            throw new ServiceException(message);
        }
        return result;
    }

    /**
     * 发送HTTP请求，构建期望返回对象
     */
    private static <T> T sendGetHttp(String url, String key, TypeReference<T> typeReference) {
        Map<String, Object> apiResult = sendHttp(url);
        // 解析返回结果
        return JSON.parseObject(apiResult.get(key).toString(), typeReference);
    }

    //发送http请求,并校验结果
    private static Map<String, Object> sendHttp(String url) {
        HttpRequest httpRequest = HttpUtil.createGet(url);

        Map<String, Object> apiResult = checkWxApiResult(httpRequest);
        int errcode = (int) apiResult.get("errcode");
        if (errcode != 0) {
            String errmsg = (String) apiResult.get("errmsg");
            log.error("Failed to send request. URL: {},\nerrmsg:{}", httpRequest.getUrl(), errmsg);
            throw new ServiceException(errmsg);
        }
        return apiResult;
    }

}
