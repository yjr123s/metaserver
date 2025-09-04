package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.DbHelper;
import cn.granitech.util.I18nHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.FormLayout;
import org.apache.catalina.Server;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.rmi.ServerException;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/11/30 17:50
 * @Version: 1.0
 */

@Service
public class FormLayoutManager extends BaseService {

    private static final String LayoutName = "layoutName";
    private static final String EntityCode = "entityCode";
    private static final String LayoutJson = "layoutJson";
    private static final String ShareTo = "shareTo";

    @Autowired
    EntityManagerService entityManagerService;

    @Autowired
    PersistenceManager persistenceManager;

    @Autowired
    CrudService crudService;

    //TODO: 实现表单缓存管理

    @Transactional
    public ID saveLayout(String entityName, String layoutName, String shareTo, String layoutJson) {
        EntityRecord record = newRecord(SystemEntities.FormLayout);
        int entityCode = entityManagerService.getMetadataManager().getEntity(entityName).getEntityCode();
        record.setFieldValue(LayoutName, layoutName);
        record.setFieldValue(EntityCode, entityCode);
        record.setFieldValue(ShareTo, shareTo);
        record.setFieldValue(LayoutJson, layoutJson);

        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.FormLayout, "layoutName = :layoutName and entityCode = :entityCode", record.getValuesMap(), null, new Pagination(1, 1), LayoutName);
        if(entityRecords!=null && entityRecords.size()>0){
            throw new ServiceException("名称已存在，请修改报表名称");
        }

        return createRecord(record);
    }

    @Transactional
    public ID updateLayout(String layoutId, String layoutJson) {
        EntityRecord record = queryRecordById( ID.valueOf(layoutId) );
        record.setFieldValue(LayoutJson, layoutJson);
        updateRecord(record);
        return record.id();
    }

    @Transactional
    public ID updateName(String layoutId, String layoutName,String shareTo) {
        EntityRecord record = queryRecordById( ID.valueOf(layoutId) );
        record.setFieldValue(ShareTo, shareTo);
        record.setFieldValue(LayoutName, layoutName);
        updateRecord(record);
        return record.id();
    }

    @Transactional
    public FormLayout getLayout(String entityName,String formId,boolean forcefully) {
        //TODO: 实现表单缓存管理
        FormLayout result = crudService.getFormLayout(entityName,formId,forcefully);

        //追加元数据的多语言资源
        String curLang = callerContext.getLanguage();
        if (I18nHelper.hasMetadataRS(curLang)) {
            Entity entity = pm.getMetadataManager().getEntity(entityName);
            
            // TODO: 还需要考虑表单关联展示字段（虚拟字段）
            Map<String, String> rsMap = I18nHelper.getResourceMap(curLang, entity);
            result.setLangResource(rsMap);
        }
        
        return result;
    }

    @Transactional
    public Boolean deleteEntityLayout(int entityCode) {
        String rawDeleteFilter = String.format("%s = %d", DbHelper.getQuotedIdentifier("entityCode"), entityCode);
        persistenceManager.batchDelete(SystemEntities.FormLayout, rawDeleteFilter);

        return true;
    }

    public void deleteLayout(String layoutId) {
        super.deleteRecord(ID.valueOf(layoutId));
    }
}
