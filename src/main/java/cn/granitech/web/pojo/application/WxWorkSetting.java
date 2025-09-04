package cn.granitech.web.pojo.application;

import cn.granitech.web.pojo.approval.node.NodeRole;

import java.util.List;

/**
 * 企业微信配置
 *
 * @author kentkan
 * date: 2024/4/29 18:38
 * Description:
 */
public class WxWorkSetting {
    /**
     * 开关状态
     */
    private boolean openStatus;

    /**
     * 企业微信id
     */
    private String wxWorkCorpId;
    /**
     * 企业微信应用id
     */
    private String wxWorkAgentId;

    /**
     * 企业微信应用密钥
     */
    private String wxWorkCorpSecret;

    /**
     * 默认角色
     */
    private List<NodeRole> nodeRole;

    // 提供默认构造函数（如果有其他无参构造函数需求）
    public WxWorkSetting() {
    }

    // 提供构造函数
    public WxWorkSetting(boolean openStatus, String wxWorkCorpId, String wxWorkCorpSecret,String wxWorkAgentId, List<NodeRole> nodeRole) {
        this.openStatus = openStatus;
        this.wxWorkCorpId = wxWorkCorpId;
        this.wxWorkAgentId = wxWorkAgentId;
        this.wxWorkCorpSecret = wxWorkCorpSecret;
        this.nodeRole = nodeRole;
    }

    public boolean getOpenStatus() {
        return openStatus;
    }

    public void setOpenStatus(boolean openStatus) {
        this.openStatus = openStatus;
    }

    public String getWxWorkCorpId() {
        return wxWorkCorpId;
    }

    public void setWxWorkCorpId(String wxWorkCorpId) {
        this.wxWorkCorpId = wxWorkCorpId;
    }

    public String getWxWorkAgentId() {
        return wxWorkAgentId;
    }

    public void setWxWorkAgentId(String wxWorkAgentId) {
        this.wxWorkAgentId = wxWorkAgentId;
    }

    public String getWxWorkCorpSecret() {
        return wxWorkCorpSecret;
    }

    public void setWxWorkCorpSecret(String wxWorkCorpSecret) {
        this.wxWorkCorpSecret = wxWorkCorpSecret;
    }

    public List<NodeRole> getNodeRole() {
        return nodeRole;
    }

    public void setNodeRole(List<NodeRole> nodeRole) {
        this.nodeRole = nodeRole;
    }
}
