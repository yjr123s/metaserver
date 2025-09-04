package cn.granitech.web.enumration;

/**
 * 内置实体枚举
 *
 * @Author KanXiangGui
 * @Date 2023/10/31
 * @Description
 */
public enum BuiltInEntityEnum {

    FOLLOW_UP("跟进", 54),
    TODO_TASK("待办", 55),
    ATTACHMENT("附件", 59),
    ;
    private final String entityName;
    private final int entityCode;

    BuiltInEntityEnum(String entityName, int entityCode) {
        this.entityName = entityName;
        this.entityCode = entityCode;
    }

    public String getEntityName() {
        return entityName;
    }

    public int getEntityCode() {
        return entityCode;
    }

}
