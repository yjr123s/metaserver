package cn.granitech.web.pojo;

import cn.granitech.variantorm.pojo.Entity;

/**
 * 复制实体
 * @Author KanXiangGui
 * @Date 2023/12/19
 * @Description
 */
public class CopyEntityBody {
    /**
     * 原实体
     */
    private Entity sourceEntity;
    /**
     * 主实体名
     */
    private String mainEntityName;
    /**
     * 使用位掩码表示需要执行的操作
     */
    private int operations;

    public Entity getSourceEntity() {
        return sourceEntity;
    }

    public void setSourceEntity(Entity sourceEntity) {
        this.sourceEntity = sourceEntity;
    }

    public String getMainEntityName() {
        return mainEntityName;
    }

    public void setMainEntityName(String mainEntityName) {
        this.mainEntityName = mainEntityName;
    }

    public int getOperations() {
        return operations;
    }

    public void setOperations(int operations) {
        this.operations = operations;
    }
}
