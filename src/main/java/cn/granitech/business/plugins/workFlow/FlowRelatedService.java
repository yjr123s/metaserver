package cn.granitech.business.plugins.workFlow;


import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;

/**
 * 对应workFlow插件中MetaRelatedService需要开放的接口
 * @Author lg
 * @Date 2024-4-19
 */
public interface FlowRelatedService {


    /**
     * 启动流程实例
     * @param approvalConfigId 流程配置Id
     * @param recordId 记录Id
     * @return
     */
    String startRelatedProcess(ID approvalConfigId, ID recordId);


    /**
     * 通过配置获取流程xml
     * @param approvalConfigId 流程配置ID
     * @return 流程xml
     */
    String getBpmnXmlStr(ID approvalConfigId);

    /**
     * 通过配置获取流程xml
     * @param approvalFlowId 流程配置ID
     * @return 流程xml
     */
    String getBpmnXmlStrByFlowId(ID approvalFlowId);



    /**
     * 保存model并部署流程
     *
     * @param flowRecord
     * @return
     */
    String deployProcess(EntityRecord configRecord,EntityRecord flowRecord);



}
