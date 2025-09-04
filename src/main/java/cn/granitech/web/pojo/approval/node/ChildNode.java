package cn.granitech.web.pojo.approval.node;

import java.util.List;

/**
 * 流程节点
 *
 * @author Kan XiangGui
 * @date 2023-07-03
 * @Description
 */
public class ChildNode {
    public ChildNode() {
    }

    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 类型 1 审批
     */
    private int type;
    /**
     * 谁发送审批
     */
    private int nodeRoleType;
    /**
     * 指定用户集合
     */
    private List<NodeRole> nodeRoleList;
    /**
     * 同时允许自选
     */
    private boolean userSelectFlag;
    /**
     * 允许审批人转审
     */
    private boolean transferApproval;
    /**
     * 允许审批人加签
     */
    private boolean addSignaturesApproval;
    /**
     * 多人亩批时
     */
    private int multiPersonApproval;
    /**
     * 部门层级（用于审批类型->发起人部门负责人、数据所属部门负责人）
     */
    private int deptLevel;
    /**
     *  是否亲笔签名
     */
    private boolean autograph;
    /**
     * 可修改字段
     */
    private List<Object> modifiableFields;
    /**
     * 抄送人无读取权限时自动共享
     */
    private boolean automaticSharing;
    /**
     * 审批结果抄送给谁
     */
    private List<NodeRole> nodeUserList;
    /**
     * 抄送外部人员
     */
    private List<Object> externalUserList;
    /**
     * 条件节点
     */
    private List<ConditionNodes> conditionNodes;
    /**
     * 子节点
     */
    private ChildNode childNode;
    /**
     * 完成审批是抄送相关审批人
     */
    private boolean completedCC;

    public boolean isCompletedCC() {
        return completedCC;
    }

    public void setCompletedCC(boolean completedCC) {
        this.completedCC = completedCC;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getNodeRoleType() {
        return nodeRoleType;
    }

    public void setNodeRoleType(int nodeRoleType) {
        this.nodeRoleType = nodeRoleType;
    }

    public List<NodeRole> getNodeRoleList() {
        return nodeRoleList;
    }

    public void setNodeRoleList(List<NodeRole> nodeRoleList) {
        this.nodeRoleList = nodeRoleList;
    }

    public boolean isUserSelectFlag() {
        return userSelectFlag;
    }

    public void setUserSelectFlag(boolean userSelectFlag) {
        this.userSelectFlag = userSelectFlag;
    }


    public boolean isTransferApproval() {
        return transferApproval;
    }

    public void setTransferApproval(boolean transferApproval) {
        this.transferApproval = transferApproval;
    }

    public boolean isAddSignaturesApproval() {
        return addSignaturesApproval;
    }

    public void setAddSignaturesApproval(boolean addSignaturesApproval) {
        this.addSignaturesApproval = addSignaturesApproval;
    }

    public int getMultiPersonApproval() {
        return multiPersonApproval;
    }

    public void setMultiPersonApproval(int multiPersonApproval) {
        this.multiPersonApproval = multiPersonApproval;
    }

    public int getDeptLevel() {
        return deptLevel;
    }

    public void setDeptLevel(int deptLevel) {
        this.deptLevel = deptLevel;
    }

    public boolean getAutograph() {
        return autograph;
    }

    public void setAutograph(boolean autograph) {
        this.autograph = autograph;
    }

    public List<Object> getModifiableFields() {
        return modifiableFields;
    }

    public void setModifiableFields(List<Object> modifiableFields) {
        this.modifiableFields = modifiableFields;
    }

    public boolean isAutomaticSharing() {
        return automaticSharing;
    }

    public void setAutomaticSharing(boolean automaticSharing) {
        this.automaticSharing = automaticSharing;
    }

    public List<NodeRole> getNodeUserList() {
        return nodeUserList;
    }

    public void setNodeUserList(List<NodeRole> nodeUserList) {
        this.nodeUserList = nodeUserList;
    }

    public List<Object> getExternalUserList() {
        return externalUserList;
    }

    public void setExternalUserList(List<Object> externalUserList) {
        this.externalUserList = externalUserList;
    }

    public List<ConditionNodes> getConditionNodes() {
        return conditionNodes;
    }

    public void setConditionNodes(List<ConditionNodes> conditionNodes) {
        this.conditionNodes = conditionNodes;
    }

    public ChildNode getChildNode() {
        return childNode;
    }

    public void setChildNode(ChildNode childNode) {
        this.childNode = childNode;
    }

    @Override
    public String toString() {
        return "ChildNode{" +
                "nodeName='" + nodeName + '\'' +
                ", type=" + type +
                ", nodeRoleType=" + nodeRoleType +
                ", nodeRoleList=" + nodeRoleList +
                ", userSelectFlag=" + userSelectFlag +
                ", transferApproval=" + transferApproval +
                ", addSignaturesApproval=" + addSignaturesApproval +
                ", multiPersonApproval=" + multiPersonApproval +
                ", modifiableFields=" + modifiableFields +
                ", automaticSharing=" + automaticSharing +
                ", nodeUserList=" + nodeUserList +
                ", externalUserList=" + externalUserList +
                ", conditionNodes=" + conditionNodes +
                ", childNode=" + childNode +
                '}';
    }

}
