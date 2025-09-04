package cn.granitech.web.pojo;

import java.util.List;

public class ExportEntityBody {

    /**
     * 导出的实体名称集合
     */
    private List<String> names;

    /**
     * 是否导出 表单设计
     */
    private boolean exportFormLayout;
    /**
     * 是否导出 列表设计
     */
    private boolean exportLayoutConfig;
    /**
     * 是否导出 审批配置
     */
    private boolean exportApprovalConfig;



    /**
     * 是否导出 触发器
     */
    private boolean exportTriggerConfig;
    /**
     * 是否导出 报表设计
     */
    private boolean exportReportConfig;
    /**
     * 是否导出 外部表单
     */
    private boolean exportExternalForm;


    public ExportEntityBody() {
    }

    public ExportEntityBody(List<String> names, boolean exportFormLayout, boolean exportLayoutConfig, boolean exportApprovalConfig) {
        this.names = names;
        this.exportFormLayout = exportFormLayout;
        this.exportLayoutConfig = exportLayoutConfig;
        this.exportApprovalConfig = exportApprovalConfig;
    }

    public ExportEntityBody(List<String> names, boolean exportFormLayout, boolean exportLayoutConfig, boolean exportApprovalConfig, boolean exportTriggerConfig, boolean exportChart, boolean exportReportConfig, boolean exportExternalForm) {
        this.names = names;
        this.exportFormLayout = exportFormLayout;
        this.exportLayoutConfig = exportLayoutConfig;
        this.exportApprovalConfig = exportApprovalConfig;
        this.exportTriggerConfig = exportTriggerConfig;
        this.exportReportConfig = exportReportConfig;
        this.exportExternalForm = exportExternalForm;
    }

    public boolean isExportTriggerConfig() {
        return exportTriggerConfig;
    }

    public void setExportTriggerConfig(boolean exportTriggerConfig) {
        this.exportTriggerConfig = exportTriggerConfig;
    }


    public boolean isExportReportConfig() {
        return exportReportConfig;
    }

    public void setExportReportConfig(boolean exportReportConfig) {
        this.exportReportConfig = exportReportConfig;
    }

    public boolean isExportExternalForm() {
        return exportExternalForm;
    }

    public void setExportExternalForm(boolean exportExternalForm) {
        this.exportExternalForm = exportExternalForm;
    }


    public List<String> getNames() {
        return names;
    }

    public void setNames(List<String> names) {
        this.names = names;
    }

    public boolean isExportFormLayout() {
        return exportFormLayout;
    }

    public void setExportFormLayout(boolean exportFormLayout) {
        this.exportFormLayout = exportFormLayout;
    }

    public boolean isExportLayoutConfig() {
        return exportLayoutConfig;
    }

    public void setExportLayoutConfig(boolean exportLayoutConfig) {
        this.exportLayoutConfig = exportLayoutConfig;
    }

    public boolean isExportApprovalConfig() {
        return exportApprovalConfig;
    }

    public void setExportApprovalConfig(boolean exportApprovalConfig) {
        this.exportApprovalConfig = exportApprovalConfig;
    }
}
