package cn.granitech.web.pojo.approval.node;

import cn.granitech.web.pojo.filter.Filter;

/**
 * 条件路由节点
 * @author Kan XiangGui
 * @date 2023-07-03
 * @Description
 */
public class ConditionNodes {
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 类型默认为4 （条件路由）
     */
    private int type;
    /**
     * 条件
     */
    private Filter filter;
    /**
     * 子节点
     */
    private ChildNode childNode;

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

    public Filter getFilter() {
        return filter;
    }

    public void setFilter(Filter filter) {
        this.filter = filter;
    }

    public ChildNode getChildNode() {
        return childNode;
    }

    public void setChildNode(ChildNode childNode) {
        this.childNode = childNode;
    }
}
