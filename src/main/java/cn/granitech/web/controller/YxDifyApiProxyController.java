package cn.granitech.web.controller;


import cn.granitech.util.ResponseHelper;
import cn.granitech.util.person.YxDifyHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import cn.hutool.json.JSONUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.HttpMethod;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.util.UriComponentsBuilder;
import java.io.IOException;
import java.net.URI;
import java.util.*;

/**
 * API代理控制器
 */
@RestController
@RequestMapping("/dify/proxy")
public class YxDifyApiProxyController {

    @Resource
    YxDifyHelper yxDifyHelper;

    @GetMapping("/**")
    public ResponseBean proxyGet(HttpServletRequest request) {
        Object object = proxyRequest(request, HttpMethod.GET, null);
        return ResponseHelper.ok(object);
    }

    @PostMapping("/**")
    public ResponseBean proxyPost(HttpServletRequest request) {

        try {
            // 处理multipart请求
            if (request instanceof MultipartHttpServletRequest) {
                MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;

                // 设置请求头
                HttpHeaders headers = copyRequestHeaders(request);

                // 添加特定的Authorization头
                headers.set("Authorization", "Bearer " + yxDifyHelper.getApiKey());

                // 构建multipart/form-data请求体
                HttpRequest httpRequest = HttpRequest.of(buildTargetUrl(request))
                        .method(Method.POST)
                        .headerMap(headers.toSingleValueMap(), true);

                // 添加文件参数（增加空文件名检查）
                multipartRequest.getFileMap().forEach((name, file) -> {
                    String fileName = file.getOriginalFilename();
                    try {
                        httpRequest.form(name,
                                file.getBytes(),
                                fileName != null ? fileName : "unnamed_file"  // 处理空文件名
                        );
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });


                // 添加表单参数（修复空值处理）
                multipartRequest.getParameterMap().forEach((key, values) -> {
                    for (String value : values) {
                        if (value != null) {
                            httpRequest.form(key, value);
                        }
                    }
                });

                HttpResponse response = httpRequest.execute();
                Object object = handleResponse(response);
                return ResponseHelper.ok(object);
            }

            // 处理普通POST请求
            Object object = proxyRequest(request, HttpMethod.POST, null);
            return ResponseHelper.ok(object);
        } catch (Exception e) {
            System.err.println("请求处理失败: " + e.getMessage());
            return ResponseHelper.fail("请求处理失败: " + e.getMessage());
        }
    }


    @DeleteMapping("/**")
    public Object proxyDelete(HttpServletRequest request, @RequestBody(required = false) Object body) {
        Object object = proxyRequest(request, HttpMethod.DELETE, body);
        return ResponseHelper.ok(object);
    }



    /**
     * 处理请求代理的核心方法
     *
     * @param request    原始请求
     * @param method     HTTP方法
     * @param body       请求体（如果有）
     * @return 代理响应
     */
    private Object proxyRequest(HttpServletRequest request, HttpMethod method, Object body) {
        try {
            // 获取原始请求URL的路径部分
//            String path = getRequestPath(request);

            // 构建目标URL
//            String targetUrl = "http://" + yxDifyHelper.getApiUrl() + "/v1" + path;

            String targetUrl = buildTargetUrl(request);

            // 处理查询参数
            URI uri = buildUriWithQueryParams(targetUrl, request);

            // 设置请求头
            HttpHeaders headers = copyRequestHeaders(request);

            // 添加特定的Authorization头
            headers.set("Authorization", "Bearer " + yxDifyHelper.getApiKey());


            // 发送请求
            HttpRequest httpRequest = HttpRequest.of(uri.toString())
                    .method(Method.valueOf(method.name()))
                    .headerMap(headers.toSingleValueMap(), true);

            // 处理不同请求体类型
            if (body != null) {
                if (body instanceof byte[]) {
                    httpRequest.body((byte[]) body);
                } else if (body instanceof String) {
                    httpRequest.body((String) body);
                } else {
                    httpRequest.body(JSONUtil.toJsonStr(body));
                }
            }
            HttpResponse response = httpRequest.execute();
            return handleResponse(response);
        } catch (Exception e) {
            return "代理请求失败: " + e.getMessage();
        }
    }




    private Object handleResponse(HttpResponse response) {
        if (response.isOk()) {
            String contentType = response.header("Content-Type");
            if (contentType != null && contentType.contains("application/json")) {
                // 改用更安全的JSON解析方式
                try {
                    return JSONUtil.parse(response.body()).toBean(Object.class);
                } catch (Exception e) {
                    return response.body();
                }
            } else {
                return response.bodyBytes();
            }
        } else {
            return "代理请求失败: " + response.body();
        }
    }

    /**
     * 构建完整目标URL
     */
    private String buildTargetUrl(HttpServletRequest request) {
        String path = getRequestPath(request);
        return "http://" + yxDifyHelper.getApiUrl() + "/v1" + path;
    }


    /**
     * 获取原始请求URL的路径部分
     */
    private String getRequestPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        return requestUri.substring("/dify/proxy".length());
    }

    /**
     * 构建带有查询参数的URI
     */
    private URI buildUriWithQueryParams(String targetUrl, HttpServletRequest request) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(targetUrl);

        // 安全处理所有参数（新增代码）
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String[] paramValues = request.getParameterValues(paramName);
            if (paramValues != null) {
                for (String paramValue : paramValues) {
                    builder.queryParam(paramName, paramValue);
                }
            }
        }

        return builder.encode().build().toUri();  // 添加编码处理
    }

    /**
     * 复制原始请求头
     */
    private HttpHeaders copyRequestHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();

        Enumeration<String> headerNames = request.getHeaderNames();
        if (headerNames != null) {
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                // 跳过某些不应该转发的头部
                if (!"host".equalsIgnoreCase(headerName) &&
                        !"connection".equalsIgnoreCase(headerName) &&
                        !"content-length".equalsIgnoreCase(headerName) &&
                        !"authorization".equalsIgnoreCase(headerName)) {  // 我们会添加自己的authorization

                    String headerValue = request.getHeader(headerName);
                    headers.add(headerName, headerValue);
                }
            }
        }

        return headers;
    }

}
