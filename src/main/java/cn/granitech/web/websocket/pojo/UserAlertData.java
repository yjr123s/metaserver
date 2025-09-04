package cn.granitech.web.websocket.pojo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class UserAlertData extends UnificationMessage{
    private List<Map<String, Object>> warnings = new ArrayList<>();//预警消息
    private List<Map<String, Object>> notices = new ArrayList<>();//重要通知消息

    public List<Map<String, Object>> getNotices() {
        return notices;
    }

    public void setNotices(List<Map<String, Object>> notices) {
        this.notices = notices;
    }

    public List<Map<String, Object>> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<Map<String, Object>> warnings) {
        this.warnings = warnings;
    }
}
