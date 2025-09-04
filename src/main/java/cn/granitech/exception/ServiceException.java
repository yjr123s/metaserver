package cn.granitech.exception;

import cn.granitech.util.I18nHelper;

/**
 * 业务异常
 *
 * @author Kan XiangGui
 * @date 2023-06-30
 * @Description
 */

public class ServiceException extends RuntimeException {

    public ServiceException() {
    }

    public ServiceException(String message) {
        super(I18nHelper.getMessage(message));
    }

    public ServiceException(String message,String... params) {
        super(String.format(I18nHelper.getMessage(message),params));
    }

    public ServiceException(String message, Throwable cause) {
        super(I18nHelper.getMessage(message), cause);
    }

    public ServiceException(Throwable cause) {
        super(cause);
    }



}
