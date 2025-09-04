package cn.granitech.util;

import cn.granitech.exception.ServiceException;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/28 12:38
 * @Version: 1.0
 */

public class JsonHelper {
    private  JsonHelper(){

    }

    public static void writeResponseJson(HttpServletResponse response, Object object) throws IOException {
        //response.setHeader("Content-type", "application/json;charset=UTF-8"); //老版本IE浏览器会弹出下载文件框！！
        response.setHeader("Content-type", "text/plain;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter writer = response.getWriter();
        ObjectMapper objectMapper = new ObjectMapper();
        writer.print( objectMapper.writeValueAsString(object) );
        writer.close();
        response.flushBuffer();
    }

    public static String writeObjectAsString(Object object) {
        ObjectMapper objectMapper = new ObjectMapper();
        //TODO: 日期格式应该系统参数化！！！
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        String result = "";
        try {
            result = objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new ServiceException("对象解析失败:%s" , object.toString());
        }
        return result;
    }

    /* 反序列化不支持泛型，泛型反序列化后得到是map对象，必须指定具体类型！！ */
    /*
    public static<T> T readJsonObject(String jsonStr) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        T result = objectMapper.readValue(jsonStr, new TypeReference<T>(){});
        return result;
    }
    */

//    public static LayoutJsonObject readLayoutJsonObject(String jsonStr) throws JsonProcessingException {
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);  /* 跳过未映射的json属性，不报错！ */
//        return objectMapper.readValue(jsonStr, new TypeReference<LayoutJsonObject>(){});
//    }

    public static <T> T readJsonValue(String content, TypeReference<T> valueTypeRef) {
        if (StrUtil.isBlank(content)) {
            return null;
        }
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);  /* 跳过未映射的json属性，不报错！ */
        T result;
        try {
            result = objectMapper.readValue(content, valueTypeRef);
        } catch (JsonProcessingException e) {
            throw new ServiceException("对象解析失败:%s", content);
        }
        return result;
    }

    public static <T> T readJsonValue(String content, Class<T> valueType) {
        if (StrUtil.isBlank(content)) {
            return null;
        }
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);  /* 跳过未映射的json属性，不报错！ */
        T result;
        try {
            result = objectMapper.readValue(content, valueType);
        } catch (JsonProcessingException e) {
            throw new ServiceException("错误信息：%s\n对象解析失败:%s", e.getMessage(), content);
        }
        return result;
    }

    /**
     * object转map对象
     */
    public static Map<String, Object> writeObjectAsMap(Object object) {
        //检查是否是map对象。如果会传入非<String, Object> 泛型的 map，需要做进一步判断。
        if(object instanceof HashMap){
            return (Map<String, Object>)object;
        }
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return objectMapper.convertValue(object, Map.class);
    }

}
