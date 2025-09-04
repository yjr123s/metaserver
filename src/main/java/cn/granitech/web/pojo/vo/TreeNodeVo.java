package cn.granitech.web.pojo.vo;

import cn.granitech.variantorm.persistence.EntityRecord;

import java.util.List;
import java.util.Map;

public class TreeNodeVo {
    private String id;
    private EntityRecord record;
    private String parentId;
    private List<TreeNodeVo> children;

    // 构造方法、getter和setter
    public TreeNodeVo(String id, EntityRecord dataMap, String parentId) {
        this.id = id;
        this.record = dataMap;
        this.parentId = parentId;
    }

    public TreeNodeVo() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public EntityRecord getRecord() {
        return record;
    }

    public void setRecord(EntityRecord record) {
        this.record = record;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public List<TreeNodeVo> getChildren() {
        return children;
    }

    public void setChildren(List<TreeNodeVo> children) {
        this.children = children;
    }
}