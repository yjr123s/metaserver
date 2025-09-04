package cn.granitech.util;


import cn.granitech.business.service.dataimport.ImportRule;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信对接相关
 */
public class WechatHelper {

    private final static Logger log = LoggerFactory.getLogger(WechatHelper.class);

    public static String jscode2session(String wechatCode, String appid, String secret) {
        Map<String, Object> params = new HashMap<>();
        params.put("appid", appid);
        params.put("secret", secret);
        params.put("js_code", wechatCode);
        params.put("grant_type", "authorization_code");
        String resultStr = HttpUtil.get("https://api.weixin.qq.com/sns/jscode2session", params);
        log.info("jscode2session : {}", resultStr);
        JSONObject result = JSON.parseObject(resultStr);
        String openid = result.getString("openid");
        if (StringUtils.isBlank(openid)) {
            log.error("jscode2session error: {}", result.getString("errmsg"));
            return null;
        }
        return openid;
    }


}
