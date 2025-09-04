package cn.granitech.web.enumration;

import cn.granitech.util.I18nHelper;

/**
 * @Author lg
 * @Date 2023/9/21 17:23
 * @Description: 发送消息文本 统一管理
 */
public enum MessageEnum {



    /**
     * 登录验证码通知
     */
    LOGIN_SMS_CODE_MSG("验证码：%s,10分钟有效。如果非本人操作，请忽略。"),

    /**
     * 分配数据时发送给原负责人的消息文本
     */
    ASSIGN_MSG_TO_OWNER("您负责的 %s(%s) 被 %s 分配给 %s。"),

    /**
     * 分配数据时发送给接收人的消息文本
     */
    ASSIGN_MSG_TO_USER("%s 分配了一条新的 %s(%s) 给您。"),
    /**
     * 审核任务发送待审核人的消息文本
     */
    APPROVAL_MSG_REVIEW("有一条 %s(%s) 审核任务请你审批。"),
    /**
     * 审核抄送发送抄送人的消息文本
     */
    APPROVAL_MSG_SEND("有一条 %s(%s) 审核任务抄送给你。"),
    /**
     * 审核驳回发送负责人的消息文本
     */
    APPROVAL_MSG_REJECTED("您有一条 %s(%s) 审核任务被驳回。"),
    /**
     * 审核结束发送负责人的消息文本
     */
    APPROVAL_MSG_COMPLETED("您有一条 %s(%s) 审核任务已完成。"),
    /**
     * 审核撤销发送负责人的消息文本
     */
    APPROVAL_MSG_REVOCATION("您有一条 %s(%s) 审核任务被撤销。"),

    /**
     * 审核转审发送转审人的消息文本
     */
    APPROVAL_MSG_REFERRAL("有一条 %s(%s) 审核任务转审给你。"),
    /**
     * 审核加签发送加签人的消息文本
     */
    APPROVAL_MSG_SIGN("有一条 %s(%s) 审核任务加签给你。");


    private String message;

    MessageEnum(String message) {
        this.message = message;
    }

    public String getMessage(Object... args) {
        //TODO 名称字段非必填项，数据名称字段为空时，消息会存在 (null) , 这里做个统一的处理。 后续看看如何优化。
        return String.format(message, args).replace("(null)","");
    }
}
