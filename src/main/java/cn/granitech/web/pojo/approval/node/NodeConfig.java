package cn.granitech.web.pojo.approval.node;


import cn.granitech.web.pojo.Cascade;
import cn.granitech.web.pojo.filter.Filter;

import java.util.List;

/**
 * 节点配置
 *
 * @author Kan XiangGui
 * @date 2023-07-03
 * @Description
 */
public class NodeConfig {
    public NodeConfig() {
    }

    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 默认类型 0 （发起）
     */
    private int type;
    /**
     * 谁可以审批
     */
    private int nodeRoleType;
    /**
     * 指定用户集合
     */
    private List<NodeRole> nodeRoleList;
    /**
     * 发起条件
     */
    private Filter filter;
    /**
     * 发起时自选审批人
     */
    private boolean userSelectFlag;
    /**
     * 子节点
     */
    private ChildNode childNode;


    /**
     * 同步审批相关实体
     */
    List<Cascade> cascades;

    public boolean getUserSelectFlag() {
        return userSelectFlag;
    }

    public void setUserSelectFlag(boolean userSelectFlag) {
        this.userSelectFlag = userSelectFlag;
    }

    public List<Cascade> getCascades() {
        return cascades;
    }

    public void setCascades(List<Cascade> cascades) {
        this.cascades = cascades;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public void setNodeRoleType(int nodeRoleType) {
        this.nodeRoleType = nodeRoleType;
    }

    public int getNodeRoleType() {
        return nodeRoleType;
    }

    public void setNodeRoleList(List<NodeRole> nodeRoleList) {
        this.nodeRoleList = nodeRoleList;
    }

    public List<NodeRole> getNodeRoleList() {
        return nodeRoleList;
    }

    public void setFilter(Filter filter) {
        this.filter = filter;
    }

    public Filter getFilter() {
        return filter;
    }

    public void setChildNode(ChildNode childNode) {
        this.childNode = childNode;
    }

    public ChildNode getChildNode() {
        return childNode;
    }
}
