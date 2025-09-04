package cn.granitech.web.enumration;

/**
 * @Author lg
 * @Date 2023/7/20 10:30
 * @Description: 消息类型枚举
 */
public enum NotificationTypeEnum {


    /*************************审核相关****************************/
    /**
     * 审核通知
     */
    APPROVAL_NOTE(10),
    /**
     * 审核抄送通知
     */
    APPROVAL_SEND_COPY(11),

    /**
     * 系统通知
     */
    SYSTEM_MSG(20),

    /**
     * 分配通知
     */
    ASSIGN_MSG(30),

    /**
     * 分享通知
     */
    SHARE_MSG(35),
    /**
     * 待办任务通知
     */
    TODO_MSG(40),

    ;


    private int type;
    NotificationTypeEnum(int type){this.type=type;};

    public int getType() {
        return type;
    }
}
