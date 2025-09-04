package cn.granitech.web.pojo.application;

import cn.granitech.web.pojo.approval.node.NodeRole;

import java.util.List;

/**
 * 钉钉配置
 *
 * @Author KanXiangGui
 * @Date 2023/11/29
 * @Description
 */
public class DingTalkSetting {

    private boolean openStatus;

    /**
     * 钉钉appKey
     */
    private String dingTalkAppKey;

    /**
     * 钉钉appSecret
     */
    private String dingTalkAppSecret;

    /**
     * 钉钉应用id
     */
    private String dingTalkAgentId;
    /**
     * 默认角色
     */
    private List<NodeRole> nodeRole;

    // 提供默认构造函数（如果有其他无参构造函数需求）
    public DingTalkSetting() {
    }


    // 提供构造函数
    public DingTalkSetting(boolean openStatus, String dingTalkAppKey, String dingTalkAppSecret, String dingTalkAgentId, List<NodeRole> nodeRole) {
        this.openStatus = openStatus;
        this.dingTalkAppKey = dingTalkAppKey;
        this.dingTalkAppSecret = dingTalkAppSecret;
        this.dingTalkAgentId = dingTalkAgentId;
        this.nodeRole = nodeRole;
    }

    public boolean getOpenStatus() {
        return openStatus;
    }

    public void setOpenStatus(boolean openStatus) {
        this.openStatus = openStatus;
    }

    // 提供 setter 和 getter 方法
    public String getDingTalkAppKey() {
        return dingTalkAppKey;
    }

    public void setDingTalkAppKey(String dingTalkAppKey) {
        this.dingTalkAppKey = dingTalkAppKey;
    }

    public String getDingTalkAppSecret() {
        return dingTalkAppSecret;
    }

    public void setDingTalkAppSecret(String dingTalkAppSecret) {
        this.dingTalkAppSecret = dingTalkAppSecret;
    }

    public String getDingTalkAgentId() {
        return dingTalkAgentId;
    }

    public void setDingTalkAgentId(String dingTalkAgentId) {
        this.dingTalkAgentId = dingTalkAgentId;
    }

    public List<NodeRole> getNodeRole() {
        return nodeRole;
    }

    public void setNodeRole(List<NodeRole> nodeRole) {
        this.nodeRole = nodeRole;
    }
}
