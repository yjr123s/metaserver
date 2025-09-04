package cn.granitech.integration.dingtalk;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.RedisUtil;
import cn.granitech.util.SpringHelper;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.pojo.application.DingTalkSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.util.*;

/**
 * 钉钉SDK
 *
 * @Author KanXiangGui
 * @Date 2023/11/23
 * @Description
 */
public class DingTalkSdk {

    private static final Logger log = LoggerFactory.getLogger(DingTalkSdk.class);

    //获取部门用户完整信息
    private static String DEPARTMENT_USER_URL = "https://oapi.dingtalk.com/topapi/v2/user/list?access_token=%s";
    //获取部门详情
    private static String DEPARTMENT_URL = "https://oapi.dingtalk.com/topapi/v2/department/get?access_token=%s";
    //获取部门列表
    private static String DEPARTMENT_LIST_URL = "https://oapi.dingtalk.com/topapi/v2/department/listsub?access_token=%s";
    //获取企业accessToken(企业内部应用)
    private static String ACCESS_TOKEN_URL = "https://api.dingtalk.com/v1.0/oauth2/accessToken";
    //登录用户的授权Token
    private static String USER_ACCESS_TOKEN_URL = "https://api.dingtalk.com/v1.0/oauth2/userAccessToken";
    //获取当前登录用户的个人信息
    private static String USER_INFO_URL = "https://api.dingtalk.com/v1.0/contact/users/me";
    //根据unionid查询用户
    private static String GET_USERID_URL = "https://oapi.dingtalk.com/topapi/user/getbyunionid?access_token=%s";
    //发送异步消息
    private static String SEND_MESSAGE_URL = "https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2?access_token=%s";
    //临时redis token的key
    private static String REDIS_TOKEN_KEY = "DingTalkAccessToken";

    /**
     * 发送钉钉机器人消息
     */
    public static void sendRobotMessage(String robotWebhookUrl, String message, String sign) {
        if (StrUtil.hasBlank(robotWebhookUrl, message, sign)) {
            log.info("钉钉机器人配置参数有误！robotWebhookUrl={},message={},secret={}", robotWebhookUrl, message, sign);
            throw new ServiceException("钉钉消息机器人配置参数有误！");
        }

        try {
            String url = String.format("%s&timestamp=%s&sign=%s", robotWebhookUrl, System.currentTimeMillis(), getRobotSign(sign));
            HttpRequest httpRequest = HttpUtil.createPost(url);

            Map<String, Object> textMessageMap = createTextMessageMap(message);
            httpRequest.body(JSON.toJSONString(textMessageMap));

            checkApiResult(httpRequest);
        } catch (Exception e) {
            log.info("发送钉钉机器人消息失败！异常信息={}", e);
            throw new RuntimeException(e);
        }

    }

    /**
     * 获取钉钉机器人签名
     */
    public static String getRobotSign(String secret) throws Exception {

        if (StrUtil.isBlank(secret)) {
            throw new ServiceException("Secret不能为空！");
        }

        Long timestamp = System.currentTimeMillis();

        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
        byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
        return URLEncoder.encode(new String(Base64.encodeBase64(signData)), "UTF-8");
    }

    /**
     * 根据需求更改展现模式,现文本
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
     * 发送钉钉消息（指定到人）
     */
    public static void sendMessage(String message, String dingTalkUsersId) {
        if (StrUtil.isBlank(message) || StrUtil.isBlank(dingTalkUsersId)) {
            return;
        }
        DingTalkSetting dingTalkConfig = getDingTalkConfig();


        // 创建一个空的Map对象
        Map<String, Object> dingTalkMap = new HashMap<>();
        dingTalkMap.put("agent_id", dingTalkConfig.getDingTalkAgentId());
        dingTalkMap.put("msg", createTextMessageMap(message));
        dingTalkMap.put("userid_list", dingTalkUsersId);

        HttpRequest httpRequest = HttpUtil.createPost(formatUrlByToken(SEND_MESSAGE_URL));
        httpRequest.body(JSON.toJSONString(dingTalkMap));

        checkApiResult(httpRequest);

    }


    /**
     * 获取登录用户的token
     */
    public static String getUserAccessToken(String authCode) {
        DingTalkSetting dingTalkConfig = getDingTalkConfig();

        // 构造请求参数
        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("clientId", dingTalkConfig.getDingTalkAppKey());
        bodyMap.put("clientSecret", dingTalkConfig.getDingTalkAppSecret());
        bodyMap.put("code", authCode);
        bodyMap.put("grantType", "authorization_code");

        HttpRequest httpRequest = HttpUtil.createPost(USER_ACCESS_TOKEN_URL).body(JSON.toJSONString(bodyMap));
        Map<String, Object> result = checkApiResult(httpRequest);

        return (String) result.get("accessToken");
    }

    /**
     * 获取用户信息
     *
     * @param userAccessToken
     * @return
     */
    public static UserLoginInfo getUserLoginInfo(String userAccessToken) {
        // 构造请求参数
        Map<String, String> headMap = new HashMap<>();
        headMap.put("x-acs-dingtalk-access-token", userAccessToken);
        HttpResponse httpResponse = HttpUtil.createGet(USER_INFO_URL).addHeaders(headMap).execute();
        if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
            log.info("钉钉获取用户信息接口异常！message={}", httpResponse.body());
            throw new ServiceException("钉钉获取用户信息接口异常!");
        }
        return JSON.parseObject(httpResponse.body(), UserLoginInfo.class);
    }

    /**
     * 通过unionId获取用户信息ID
     *
     * @param unionId
     * @return
     */
    public static String getUserIdByUnionId(String unionId) {
        Map<String,Object> dingTalkMap=new HashMap<>();
        dingTalkMap.put("unionid", unionId);
        // 发送POST请求获取用户Id
        Map<String,String> result = sendPostHttp(formatUrlByToken(GET_USERID_URL), dingTalkMap, new TypeReference<Map<String,String>>() {});
        return result.get("userid");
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
            findDepartmentUser(department.getDept_id(), userList, 0);
        }

        return userList;
    }

    /**
     * 查询部门用户完整信息
     */
    public static void findDepartmentUser(long deptId, List<User> userList, long cursor) {
        // 构造请求参数
        Map<String, Object> map = new HashMap<>();
        map.put("dept_id", deptId);
        map.put("cursor", cursor);
        map.put("size", 100);

        // 发送POST请求获取用户列表
        UserPage userPage = sendPostHttp(formatUrlByToken(DEPARTMENT_USER_URL), map, new TypeReference<UserPage>() {
        });

        userList.addAll(userPage.getList());

        //判断是否有下页数据
        if (userPage.isHas_more()) {
            findDepartmentUser(deptId, userList, userPage.getNext_cursor());
        }
    }

    /**
     * 递归查找部门
     */
    public static void findSubDepartments(long parentId, List<Department> departmentList) {
        // 构造请求参数
        Map<String, Object> map = Collections.singletonMap("dept_id", parentId);

        // 发送POST请求获取部门列表
        List<Department> departments = sendPostHttp(formatUrlByToken(DEPARTMENT_LIST_URL), map, new TypeReference<List<Department>>() {
        });

        // 遍历部门列表
        for (Department department : departments) {
            // 构造请求参数
            Map<String, Object> paramsMap = Collections.singletonMap("dept_id", department.getDept_id());
            // 发送POST请求获取根部门
            Department departmentDetail = sendPostHttp(formatUrlByToken(DEPARTMENT_URL), paramsMap,
                    new TypeReference<Department>() {});
            departmentList.add(departmentDetail);

            // 递归查找子部门
            findSubDepartments(department.getDept_id(), departmentList);
        }
    }

    /**
     * 查找所有部门
     */
    public static List<Department> findAllDepartment() {
        List<Department> departmentList = new ArrayList<>();

        // 查找根部门
        Department rootDepartment = findRootDepartment();
        departmentList.add(rootDepartment);

        // 递归查找所有部门
        findSubDepartments(rootDepartment.getDept_id(), departmentList);

        return departmentList;
    }

    /**
     * 查找根部门
     *
     * @return
     */
    public static Department findRootDepartment() {
        // 构造请求参数
        Map<String, Object> map = Collections.singletonMap("dept_id", 1);

        // 发送POST请求获取根部门
        Department department = sendPostHttp(formatUrlByToken(DEPARTMENT_URL), map, new TypeReference<Department>() {
        });
        return department;
    }

    /**
     * 获取钉钉配置
     *
     * @return
     */
    public static DingTalkSetting getDingTalkConfig() {
        SystemSetting systemSetting = SpringHelper.getBean(SystemSetting.class);
        DingTalkSetting dingTalkSetting = systemSetting.getDingTalkSetting();
        if (ObjectUtil.isNull(dingTalkSetting) || !dingTalkSetting.getOpenStatus()) {
            throw new ServiceException("当前未开启钉钉应用功能！");
        }

        if (StrUtil.isBlank(dingTalkSetting.getDingTalkAppKey()) || StrUtil.isBlank(dingTalkSetting.getDingTalkAppSecret()) || StrUtil.isBlank(dingTalkSetting.getDingTalkAgentId())) {
            throw new ServiceException("钉钉应用配置异常，请检查配置！");
        }
        return dingTalkSetting;
    }

    /**
     * 获取AccessToken
     *
     * @return
     */
    public static String getAccessToken() {
        DingTalkSetting dingTalkConfig = getDingTalkConfig();

        RedisUtil redisUtil = SpringHelper.getBean(RedisUtil.class);
        if (redisUtil.exists(RedisKeyEnum.TMP_CACHE.getKey(REDIS_TOKEN_KEY))) {
            return redisUtil.get(RedisKeyEnum.TMP_CACHE.getKey(REDIS_TOKEN_KEY));
        }

        // 构造请求参数
        Map<String, Object> map = new HashMap<>();
        map.put("appKey", dingTalkConfig.getDingTalkAppKey());
        map.put("appSecret", dingTalkConfig.getDingTalkAppSecret());

        // 发送POST请求获取access token
        HttpRequest httpRequest = HttpUtil.createPost(ACCESS_TOKEN_URL).body(JSON.toJSONString(map));
        Map<String, Object> result = checkApiResult(httpRequest);

        String token = (String) result.get("accessToken");
        redisUtil.set(RedisKeyEnum.TMP_CACHE.getKey(REDIS_TOKEN_KEY), token, 5400L);
        return token;
    }

    /**
     * 检查Api结果
     */
    private static Map<String, Object> checkApiResult(HttpRequest httpRequest) {
        HttpResponse httpResponse = httpRequest.execute();
        // 解析返回结果
        Map<String, Object> result = JSON.parseObject(httpResponse.body(), Map.class);
        if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
            String message = (String) result.get("message");
            log.info("请求钉钉接口异常！url={}，message={}", httpRequest.getUrl(), message);
            throw new ServiceException(message);
        }
        if (result.containsKey("errcode") && (int) result.get("errcode") != 0) {
            String message = (String) result.get("errmsg");
            log.info("请求钉钉接口异常！url={}，body={}", httpRequest.getUrl(), httpResponse.body());
            throw new ServiceException(message);
        }
        return result;
    }


    /**
     * 根据token格式化URL
     */
    private static String formatUrlByToken(String url) {
        return String.format(url, getAccessToken());
    }


    /**
     * 发送HTTP请求，构建期望返回对象
     */
    private static <T> T sendPostHttp(String url, Map<String, Object> bodyMap, TypeReference<T> typeReference) {
        HttpRequest httpRequest = HttpUtil.createPost(url);

        if (ObjectUtil.isNotNull(bodyMap)) {
            httpRequest.body(JSON.toJSONString(bodyMap));
        }

        Map<String, Object> apiResult = checkApiResult(httpRequest);
        int errcode = (int) apiResult.get("errcode");
        if (errcode != 0) {
            String errmsg = (String) apiResult.get("errmsg");
            log.error("Failed to send request. URL: {},\nerrmsg:{}", httpRequest.getUrl(), errmsg);
            throw new ServiceException(errmsg);
        }
        // 解析返回结果
        return JSON.parseObject(apiResult.get("result").toString(), typeReference);
    }


}
