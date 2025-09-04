package cn.granitech.interceptor;

import cn.granitech.exception.ResponseBeanException;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.I18nHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: Controller类全局异常处理
 * @Author: VDP 思南
 * @Date: 2021/1/22 12:33
 * @Version: 1.0
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    public ResponseBean exceptionHandler(HttpServletRequest req, Exception e){  /* 必须有HttpServletRequest参数才生效！！ */
        e.printStackTrace();
        return ResponseHelper.fail(null, StringUtils.isBlank(e.getMessage()) ? "后台错误，请联系管理员" : e.getMessage());
    }

    /**
     * 业务异常捕获
     *
     * @param req 请求：可以记录一些穿参的内容，这里没用到。
     * @return 返回一个自定义字符串
     */
    @ExceptionHandler(value = {ServiceException.class})
    @ResponseBody
    @ResponseStatus(value = HttpStatus.OK)
    public ResponseBean serviceException(HttpServletRequest req, ServiceException e) {
//        e.printStackTrace();
        return ResponseHelper.serviceError(null, StringUtils.isBlank(e.getMessage()) ? I18nHelper.getMessage("业务异常") : e.getMessage());
    }

    /**
     * 捕获
     *
     * @param req 请求：可以记录一些穿参的内容，这里没用到。
     * @return 返回ResponseBean
     */
    @ExceptionHandler(value = {ResponseBeanException.class})
    @ResponseBody
    @ResponseStatus(value = HttpStatus.OK)
    public ResponseBean responseBeanException(HttpServletRequest req, ResponseBeanException e) {
        return ResponseHelper.ok(e.getResultObj());
    }
}
