package cn.granitech.util;

import cn.granitech.exception.ServiceException;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * @Author KanXiangGui
 * @Date 2023/9/27
 * @Description
 */
public class ServletHelper {

    /**
     * 获取body体的字符串
     *
     * @param request
     * @return
     */
    public static String getRequestBody(ServletRequest request) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = request.getReader()) {
            if (br != null) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
        } catch (IOException ex) {
            throw new ServiceException("无法读取请求体！", ex);
        }
        return sb.toString();
    }

}
