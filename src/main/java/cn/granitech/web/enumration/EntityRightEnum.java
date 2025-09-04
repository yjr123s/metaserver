package cn.granitech.web.enumration;

/**
 * @Author lg
 * @Date 2023/9/18 9:40
 * @Description: 实体权限
 */
public enum EntityRightEnum {


    /**
     * 查询权限
     */
    query(1),

    /**
     * 新建权限
     */
    create(2),

    /**
     * 更新权限
     */
    update(3),


    /**
     * 删除权限
     */
    delete(4),

    /**
     * 分配权限
     */
    assign(5),

    /**
     * 分享权限
     */
    share(6),

    ;

    private Integer rightType;

    EntityRightEnum(Integer rightType) {
        this.rightType = rightType;
    }

    public Integer getRightType() {
        return rightType;
    }

    public String getCode(Integer entityCode) {
        return new StringBuffer("r").append(entityCode).append("-").append(rightType).toString();
    }

}
