package cn.granitech.util;

import cn.granitech.web.pojo.ResponseBean;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/9/3 16:20
 * @Version: 1.0
 */

public class ResponseHelper {
    final private static String SUCCESS = "success";

    public static <T> ResponseBean<T> ok() {
        return ok(null, SUCCESS);
    }

    public static <T> ResponseBean<T> ok(T object) {
        return ok(object, SUCCESS);
    }

    public static <T> ResponseBean<T> ok(T object, String message) {
        return new ResponseBean<>(200, null, message, object);
    }

    public static <T> ResponseBean<T> fail(String error) {
        return new ResponseBean<>(500, I18nHelper.getMessage(error), null, null);
    }

    public static <T> ResponseBean<T> fail(T object, String error) {
        return new ResponseBean<>(500, I18nHelper.getMessage(error), null, object);
    }

    /**
     * 业务异常返回处理
     * todo 状态码暂未封装枚举
     *
     * @return
     */
    public static <T> ResponseBean<T> serviceError(T object, String error) {
        return new ResponseBean<>(201, error, null, object);
    }
}
