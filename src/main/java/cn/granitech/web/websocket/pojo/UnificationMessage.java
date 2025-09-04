package cn.granitech.web.websocket.pojo;

/**
 * websocket 消息返回
 */
public class UnificationMessage {
    private String functionType;//功能类型
    private String requestId;//消息唯一ID

    public String getFunctionType() {
        return functionType;
    }

    public void setFunctionType(String functionType) {
        this.functionType = functionType;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
