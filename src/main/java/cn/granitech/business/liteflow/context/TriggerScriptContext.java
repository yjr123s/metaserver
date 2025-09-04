package cn.granitech.business.liteflow.context;

import cn.granitech.variantorm.metadata.ID;

import java.util.Map;

public class TriggerScriptContext {

    ID recordId;
    Map<String, Object> updateData;
    Object result;

    public TriggerScriptContext() {
    }

    public TriggerScriptContext(ID recordId, Map<String, Object> updateData) {
        this.recordId = recordId;
        this.updateData = updateData;
    }

    public ID getRecordId() {
        return recordId;
    }

    public void setRecordId(ID recordId) {
        this.recordId = recordId;
    }

    public Map<String, Object> getUpdateData() {
        return updateData;
    }

    public void setUpdateData(Map<String, Object> updateData) {
        this.updateData = updateData;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }
}
