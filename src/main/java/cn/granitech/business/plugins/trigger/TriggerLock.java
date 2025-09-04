package cn.granitech.business.plugins.trigger;

import org.springframework.scheduling.Trigger;

import java.util.List;
import java.util.Map;

/**
 * @Author lg
 * @Date 2023/10/19 9:39
 * @Description: 触发器 保险
 */
public class TriggerLock {

    /**
     * 递归执行层数
     */
    private int hierarchyNumber;

    /**
     * 当前进程的修改数据Map
     */
    private Map<String, Object> updateDataCache;

    /**
     * 当前进程的修改数据Map
     */
    private Map<String, Object> sourceDataCache;

    /**
     * 整个触发器执行链删除记录的Id集合
     */
    private List<String> deleteRecordIdList;

    /**
     * 整个触发器执行链删除记录的Id集合
     */
    private String executeTriggerId;


    public String getExecuteTriggerId() {
        return executeTriggerId;
    }

    public void setExecuteTriggerId(String executeTriggerId) {
        this.executeTriggerId = executeTriggerId;
    }

    public TriggerLock() {
        this.hierarchyNumber = 1;
    }

    public TriggerLock(int hierarchyNumber) {
        this.hierarchyNumber = hierarchyNumber;
    }

    public TriggerLock getNextHierarchy() {
        return new TriggerLock(this.hierarchyNumber + 1);
    }

    public int getHierarchyNumber() {
        return hierarchyNumber;
    }

    public Map<String, Object> getUpdateDataCache() {
        return updateDataCache;
    }

    public void setUpdateDataCache(Map<String, Object> updateDataCache) {
        this.updateDataCache = updateDataCache;
    }

    public Map<String, Object> getSourceDataCache() {
        return sourceDataCache;
    }

    public void setSourceDataCache(Map<String, Object> sourceDataCache) {
        this.sourceDataCache = sourceDataCache;
    }

    public List<String> getDeleteRecordIdList() {
        return deleteRecordIdList;
    }

    public void setDeleteRecordIdList(List<String> deleteRecordIdList) {
        this.deleteRecordIdList = deleteRecordIdList;
    }
}
