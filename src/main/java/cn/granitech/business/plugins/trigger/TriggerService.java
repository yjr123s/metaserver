package cn.granitech.business.plugins.trigger;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.enumration.TriggerWhenEnum;

import java.util.List;
import java.util.Map;

/**
 * @Author lg
 * @Date 2023/10/11 9:17
 * @Description: 触发器接口
 * 触发器为插件逻辑，如果引入插件会自动走插件执行.
 */
public interface TriggerService {


    /**
     * 执行所有符合条件的触发器
     *
     * @param triggerEnum 触发事件
     * @param entityId    实体ID
     */
    void executeTrigger(TriggerWhenEnum triggerEnum, ID entityId,TriggerLock triggerLock);

    /**
     * 执行指定触发器
     *
     * @param triggerConfigId 触发器ID
     * @param entityCode      实体code
     * @param actionFilter    过滤条件
     * @param actionContent   执行内容
     * @param actionType      执行类型
     * @param triggerWhen     触发事件
     */
    void executeTrigger(String triggerConfigId, int entityCode, String actionFilter, String actionContent, int actionType, TriggerWhenEnum triggerWhen);


    void executeTrigger(ID triggerConfigId, ID recordId, TriggerWhenEnum triggerWhen);

    List<String> getDeleteRecordIdList();

    TriggerLock getTriggerLock();


}
