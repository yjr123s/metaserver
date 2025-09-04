package cn.granitech.web.enumration;

/**
 * 系统项枚举
 */
public enum SystemConstantEnum {


    CUSTOM_RIGHT("customRight","自定义权限","权限角色");

    ;

    String systemName;
    String systemLabel;
    String modelLabel;


    SystemConstantEnum(String systemName, String systemLabel, String modelLabel) {
        this.systemName = systemName;
        this.systemLabel = systemLabel;
        this.modelLabel = modelLabel;
    }

    public String getSystemName() {
        return systemName;
    }

    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }

    public String getSystemLabel() {
        return systemLabel;
    }

    public void setSystemLabel(String systemLabel) {
        this.systemLabel = systemLabel;
    }

    public String getModelLabel() {
        return modelLabel;
    }

    public void setModelLabel(String modelLabel) {
        this.modelLabel = modelLabel;
    }
}
