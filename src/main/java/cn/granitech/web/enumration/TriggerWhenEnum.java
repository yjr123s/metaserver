package cn.granitech.web.enumration;

/**
 * @Author lg
 * @Date 2023/8/2 15:47
 * @Description: 触发器触发类型
 */
public enum TriggerWhenEnum {


    CREATE(2,"新建"),
    DELETE(4,"删除"),
    UPDATE(8,"更新"),
    ASSIGN(16,"分配"),
    SHARE(32,"共享"),
    UNSHARE(64,"取消共享"),
    APPROVED(128,"审批通过"),
    REVOKED(256,"审批撤销"),
    TIMER(512,"定时"),
    SUBMIT(1024,"审批提交"),
    REJECTED(2048,"审批驳回/撤回"),

    TASK(0,"审批节点"),
    ;

    private final int maskValue;

    private final String maskLabel;

    TriggerWhenEnum(int maskValue,String maskLabel){
        this.maskValue = maskValue;
        this.maskLabel = maskLabel;
    }


    public boolean check(int maskValue){
        return (this.maskValue & maskValue) != 0;
    }

    public int getMaskValue() {
        return maskValue;
    }

    public String getMaskLabel() {
        return maskLabel;
    }
}
