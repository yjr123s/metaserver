package cn.granitech.util;

import cn.hutool.core.date.DateUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2024/2/19 15:13
 * @Description: 签名工具类
 */
public class SignHelper {

    /**
     * 获取签名
     *
     * @return
     */
    public static String getSign(Map<String, Object> paramMap, String requestBody, String appId, String appSecret, String timestamp) {

        //将参数按字典顺序排序
        final Map<String, String> sortedMap = new TreeMap<>();
        if (paramMap != null && !paramMap.keySet().isEmpty()) {
            for (Map.Entry<String, Object> e : paramMap.entrySet()) {
                sortedMap.put(e.getKey(), e.getValue().toString());
            }
        }
        if (StringUtils.isNotBlank(requestBody)) {
            sortedMap.put("body", Base64.getEncoder().encodeToString(requestBody.getBytes()));
        }
        sortedMap.put("appId", appId);
        sortedMap.put("appSecret", appSecret);
        sortedMap.put("timestamp", timestamp);


        String sign = sortedMap.keySet().stream().map(key -> key + "=" + sortedMap.get(key)).collect(Collectors.joining("&"));
        return DigestUtils.md5Hex(sign);
    }

}
