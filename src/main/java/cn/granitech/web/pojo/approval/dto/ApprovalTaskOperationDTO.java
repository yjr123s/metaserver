package cn.granitech.web.pojo.approval.dto;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.approval.node.NodeRole;

import java.util.List;

/**
 * 流程任务操作DTO（转审、加签）
 */
public class ApprovalTaskOperationDTO {
    /**
     * 1:转审 2:加签
     */
    private int type;
    /**
     * 实体类ID
     */
    private ID entityId;
    /**
     * 操作用户
     */
    private List<NodeRole> nodeRoleList;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public ID getEntityId() {
        return entityId;
    }

    public void setEntityId(ID entityId) {
        this.entityId = entityId;
    }

    public List<NodeRole> getNodeRoleList() {
        return nodeRoleList;
    }

    public void setNodeRoleList(List<NodeRole> nodeRoleList) {
        this.nodeRoleList = nodeRoleList;
    }
}
