package cn.granitech.exception;

import cn.granitech.web.pojo.ResponseBean;

public class ResponseBeanException extends RuntimeException {

    private Object resultObj;

    public ResponseBeanException(Object resultObj) {
        this.resultObj = resultObj;
    }

    public Object getResultObj() {
        return resultObj;
    }
}
