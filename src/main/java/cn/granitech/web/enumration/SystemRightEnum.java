package cn.granitech.web.enumration;

/**
 * @Author lg
 * @Date 2023/8/31 11:00
 * @Description: 勾选类型的权限定义
 */
public enum SystemRightEnum {


    /**
     * 管理员预留权限
     * 无法配置，用于检查 管理员身份
     */
    ADMIN_ROLE("r6000"),

    /**
     * 实体管理
     */
    ENTITY_MANAGE("r6001"),
    /**
     * 删除实体
     */
    ENTITY_DELETE("r6002"),
    /**
     * 设计表单布局
     */
    LAYOUT_FORM_MANAGE("r6003"),
    /**
     * 单选项管理
     */
    OPTION_MANAGE("r6005"),
    /**
     * 多选项管理
     */
    TAG_MANAGE("r6006"),
    /**
     * 配置导航
     */
    NAVIGATION_MANAGE("r6007"),
    /**
     * 实体布局配置
     */
    ENTITY_LAYOUT_MANAGE("r6008"),
    /**
     * 回收站管理
     */
    RECYCLE_BIN_MANAGE("r6009"),
    /**
     * 修改历史查询
     */
    RECYCLE_HISTORY_MANAGE("r6010"),
    /**
     * 数据导入
     */
    RECYCLE_IMPORT_MANAGE("r6011"),
    /**
     * 审批撤销
     */
    APPROVAL_REVOCATION_MANAGE("r6013"),
    /**
     * 登录日志查看
     */
    LOGIN_LOG_MANAGE("r6014"),
    /**
     * 触发器执行日志查看
     */
    TRIGGER_LOG_MANAGE("r6015"),
    /**
     * 流程配置管理
     */
    APPROVAL_MANAGE("r6016"),
    /**
     * 开发应用权限
     */
    DEVELOPMENT("r6017"),
    /**
     * 版本管理权限
     */
    VERSIONING("r6018"),
    /**
     * 系统常量管理
     */
    SYSTEM_CONSTANT_MANAGE("r6019"),
    /**
     * 外置表单
     */
    EXTERNAL_FORM_MANAGE("r6020"),
    /**
     * 数据转化管理
     */
    TRANSFORM_MANAGE("r6021"),
    /**
     * 系统配置
     */
    SYSTEM_SETTING_MANAGE("r6022"),
    /**
     * 数据备份
     */
    BACKUP_DATABASE("r6023"),
    /**
     * 批量修改用户角色
     */
    BATCH_UPDATE_USER_ROLE("r6024"),
    /**
     * 应用管理
     */
    APP_MANAGEMENT("r6025"),


    ;


    String roleCode;

    SystemRightEnum(String roleCode) {
        this.roleCode = roleCode;
    }


    public String getCode() {
        return roleCode;
    }

}
