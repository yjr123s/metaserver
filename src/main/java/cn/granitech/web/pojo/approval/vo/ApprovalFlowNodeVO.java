package cn.granitech.web.pojo.approval.vo;

import cn.granitech.web.pojo.approval.node.NodeConfig;

/**
 * @author Kan XiangGui
 * @date 2023-07-11
 * @Description
 */
public class ApprovalFlowNodeVO {

    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 流程配置id
     */
    private String approvalConfigId;
    /**
     * 流程配置
     */
    private NodeConfig nodeConfig;


    public String getFlowName() {
        return flowName;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

    public String getApprovalConfigId() {
        return approvalConfigId;
    }

    public void setApprovalConfigId(String approvalConfigId) {
        this.approvalConfigId = approvalConfigId;
    }

    public NodeConfig getNodeConfig() {
        return nodeConfig;
    }

    public void setNodeConfig(NodeConfig nodeConfig) {
        this.nodeConfig = nodeConfig;
    }
}
