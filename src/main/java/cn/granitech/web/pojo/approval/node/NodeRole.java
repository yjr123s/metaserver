package cn.granitech.web.pojo.approval.node;

import cn.granitech.variantorm.metadata.ID;

import java.io.Serializable;

/**
 * 节点用户
 *
 * @author Kan XiangGui
 * @date 2023-07-05
 * @Description
 */
public class NodeRole implements Serializable {
    /**
     * 类型ID（可能是部门、角色、用户）
     */
    private ID id;
    /**
     * 名称 （仅适用前端回显）
     */
    private String name;

    public NodeRole() {
    }

    public NodeRole(ID id) {
        this.id = id;
    }

    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
