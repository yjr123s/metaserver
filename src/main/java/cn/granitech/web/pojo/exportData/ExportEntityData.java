package cn.granitech.web.pojo.exportData;


import cn.granitech.variantorm.persistence.EntityRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 导出数据
 */
public class ExportEntityData {

    List<ExportEntity> entityList;

    List<Map<String,Object>> formLayoutList;

    List<Map<String,Object>> layoutConfigList;

    List<Map<String,Object>> approvalConfigList;

    Map<String,Map<String,Object>> approvalFlowMap;

    List<Map<String,Object>> triggerConfigList;
    List<Map<String,Object>> reportConfigList;
    List<Map<String,Object>> externalFormList;

    public ExportEntityData(){
        this.entityList = new ArrayList<>();
        this.formLayoutList = new ArrayList<>();
        this.layoutConfigList = new ArrayList<>();
        this.approvalConfigList = new ArrayList<>();
        this.approvalFlowMap = new HashMap<>();

        this.triggerConfigList = new ArrayList<>();
        this.reportConfigList = new ArrayList<>();
        this.externalFormList = new ArrayList<>();
    }

    public List<Map<String, Object>> getTriggerConfigList() {
        return triggerConfigList;
    }

    public void setTriggerConfigList(List<Map<String, Object>> triggerConfigList) {
        this.triggerConfigList = triggerConfigList;
    }


    public List<Map<String, Object>> getReportConfigList() {
        return reportConfigList;
    }

    public void setReportConfigList(List<Map<String, Object>> reportConfigList) {
        this.reportConfigList = reportConfigList;
    }

    public List<Map<String, Object>> getExternalFormList() {
        return externalFormList;
    }

    public void setExternalFormList(List<Map<String, Object>> externalFormList) {
        this.externalFormList = externalFormList;
    }


    public List<ExportEntity> getEntityList() {
        return entityList;
    }

    public void setEntityList(List<ExportEntity> entityList) {
        this.entityList = entityList;
    }

    public List<Map<String, Object>> getFormLayoutList() {
        return formLayoutList;
    }

    public void setFormLayoutList(List<Map<String, Object>> formLayoutList) {
        this.formLayoutList = formLayoutList;
    }

    public List<Map<String, Object>> getLayoutConfigList() {
        return layoutConfigList;
    }

    public void setLayoutConfigList(List<Map<String, Object>> layoutConfigList) {
        this.layoutConfigList = layoutConfigList;
    }

    public List<Map<String, Object>> getApprovalConfigList() {
        return approvalConfigList;
    }

    public void setApprovalConfigList(List<Map<String, Object>> approvalConfigList) {
        this.approvalConfigList = approvalConfigList;
    }

    public Map<String, Map<String, Object>> getApprovalFlowMap() {
        return approvalFlowMap;
    }

    public void setApprovalFlowMap(Map<String, Map<String, Object>> approvalFlowMap) {
        this.approvalFlowMap = approvalFlowMap;
    }
}
