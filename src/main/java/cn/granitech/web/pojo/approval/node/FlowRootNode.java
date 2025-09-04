package cn.granitech.web.pojo.approval.node;

/**
 * 流程根节点
 *
 * @author Kan XiangGui
 * @date 2023-07-03
 * @Description
 */
public class FlowRootNode {
    public FlowRootNode() {
    }

    /**
     * 流程名称
     */
    private String name;
    /**
     * 流程配置id
     */
    private String approvalConfigId;
    /**
     * 流程配置
     */
    private NodeConfig nodeConfig;

    public String getApprovalConfigId() {
        return approvalConfigId;
    }

    public void setApprovalConfigId(String approvalConfigId) {
        this.approvalConfigId = approvalConfigId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setNodeConfig(NodeConfig nodeConfig) {
        this.nodeConfig = nodeConfig;
    }

    public NodeConfig getNodeConfig() {
        return nodeConfig;
    }

}
