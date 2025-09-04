package cn.granitech.web.pojo.approval.vo;

/**
 * @author Kan XiangGui
 * @date 2023-07-07
 * @Description
 */
public class ApprovalConfigEntityVO {
    /**
     * 实体Code
     */
    private Integer entityCode;
    /**
     * 实体名称
     */
    private String entityName;
    /**
     * 实体标签名称
     */
    private String label;


    public Integer getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(Integer entityCode) {
        this.entityCode = entityCode;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
