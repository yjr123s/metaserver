package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.EntityHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * 外置表单Service
 */
@Service
public class ExternalFormService extends BaseService {


    /**
     * 获取外置表单数据
     *
     * @param externalFormId 外置表单Id
     */
    public EntityRecord getExternalForm(ID externalFormId) {
        if (externalFormId == null || externalFormId.getEntityCode() != SystemEntityCodes.EXTERNAL_FORM_CODE) {
            throw new ServiceException("外置表单Id异常！");
        }
        EntityRecord externalForm = super.queryRecordById(externalFormId);
        if (externalForm == null) {
            throw new ServiceException("外置表单不存在！");
        }
        return super.queryRecordById(externalFormId);
    }

    public EntityRecord saveRecord(String recordId, Map<String, Object> dataMap) {
        EntityRecord record = super.newRecord(SystemEntities.ExternalForm);
        EntityHelper.formatFieldValue(record, dataMap);
        if(ID.isId(recordId)){
            record.setFieldValue(record.getEntity().getIdField().getName(), recordId);
        }
        ID id = super.saveOrUpdateRecord(!ID.isId(recordId) ? null : ID.valueOf(recordId), record);
        record.setFieldValue(record.getEntity().getIdField().getName(), id);
        return record;
    }
}
