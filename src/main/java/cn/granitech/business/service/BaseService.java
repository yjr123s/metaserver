package cn.granitech.business.service;

import cn.granitech.aop.annotation.DataPermission;
import cn.granitech.business.service.entity.CustomSqlConfiguration;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.DataQuery;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.RecordQuery;
import cn.granitech.variantorm.persistence.cache.QueryCache;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.constant.ApprovalConstant;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/28 16:43
 * @Version: 1.0
 */

public abstract class BaseService {

    @Resource
    protected CallerContext callerContext;

    @Resource
    protected PersistenceManager pm;

    public EntityRecord newRecord(String entityName) {
        return pm.newRecord(entityName);
    }

    public EntityRecord newRecord(int entityCode) {
        return newRecord(pm.getMetadataManager().getEntity(entityCode).getName());
    }

    /**
     * 获取名称缓存
     *
     * @param referenceId
     * @return
     */
    public IDName getIDName(String referenceId) {
        if (StrUtil.isBlank(referenceId)) {
            return null;
        }
        QueryCache queryCache = pm.getQueryCache();
        return queryCache.getIDName(referenceId);
    }

    /**
     * 获取名称缓存
     *
     * @param referenceIds
     * @return
     */
    public List<IDName> getIDNameByArrays(String referenceIds) {
        List<IDName> idNameList = new ArrayList<>();
        if (!StringUtils.isBlank(referenceIds)) {
            String[] idArray = referenceIds.split(",");
            for (String referenceId : idArray) {
                idNameList.add(getIDName(referenceId));
            }
        }
        return idNameList;
    }

    /**
     * 根据条件查询单条记录
     *
     * @return
     */
    public EntityRecord queryOneRecord(String entityName, String filter, Map<String, Object> paramMap, String sort, String... fieldNames) {
        return pm.createRecordQuery().queryOne(entityName, filter, paramMap, sort, fieldNames);
    }

    /**
     * 获取自定义实体单条数据
     *
     * @param <T>
     * @return
     */
    public <T> T queryOneCustomPojo(Class<T> pojoClass, String entityName, String filter, Map<String, Object> paramMap, String sort, String... fieldNames) {
        List<T> resultList = queryListCustomPojo(pojoClass, entityName, filter, paramMap, sort, null, fieldNames);
        return resultList.size() == 0 ? null : resultList.get(0);
    }

    /**
     * 获取自定义实体单条多条数据
     *
     * @param <T>
     * @return
     */
    @Transactional
    public <T> List<T> queryListCustomPojo(Class<T> pojoClass, String entityName, String filter, Map<String, Object> paramMap, String sort, Pagination pagination, String... fieldNames) {
        RecordQuery recordQuery = pm.createRecordQuery();
        List<EntityRecord> recordList = recordQuery.query(entityName, filter, paramMap, sort, pagination, fieldNames);
        List<T> pojoList = new ArrayList<>();
        for (EntityRecord record : recordList) {
            T pojo = null;
            try {
                pojo = ObjectHelper.entityToObj(record, pojoClass.newInstance());
            } catch (Exception e) {
                e.printStackTrace();
            }
            pojoList.add(pojo);
        }
        return pojoList;
    }

    /**
     * 根据条件获取多条数据
     *
     * @param entityName 实体名称
     * @param filter     过滤条件（sql）
     * @param paramMap   过滤条件中变量对应的参数
     * @param sort       排序规则
     * @param pagination 分页对象
     * @param fieldNames 需要查询的字段名称
     * @return
     */
    public List<EntityRecord> queryListRecord(String entityName, String filter, Map<String, Object> paramMap, String sort, Pagination pagination, String... fieldNames) {
        RecordQuery recordQuery = pm.createRecordQuery();
        return recordQuery.query(entityName, filter, paramMap, sort, pagination, fieldNames);
    }


    /**
     * 获取多条数据（底层QuerySchema）
     *
     * @return
     */
    public List<Map<String, Object>> queryListMap(QuerySchema querySchema, Pagination pagination) {
        Field idField = pm.getMetadataManager().getEntity(querySchema.getMainEntity()).getIdField();
        if (StringUtils.isBlank(querySchema.getGroupBy()) && !MetadataHelper.containsIdField(querySchema, idField)) { //在查询字段中补充id字段！！
            querySchema.setSelectFields(idField.getName() + ", " + querySchema.getSelectFields());
        }
        DataQuery dataQuery = pm.createDataQuery();
        return dataQuery.query(querySchema, pagination);
    }

    /**
     * 获取多条数据
     * 注意，这是底层方法，不要把前端传入的 ListQueryRequestBody 直接传进来
     * 调用前自行做权限处理 以及 检查 requestBody.mainEntity!!
     *
     * @return
     */
    @Transactional
    public ListQueryResult queryListMap(ListQueryRequestBody requestBody) {
        QuerySchema querySchema = requestBody.querySchema();
        Pagination pagination = requestBody.pagination();
        List<Map<String, Object>> resultList = queryListMap(querySchema, pagination);
        ListQueryResult queryResult = new ListQueryResult();
        queryResult.setDataList(resultList);
        queryResult.setPagination(pagination);
        return queryResult;
    }


    /**
     * 通过ID查询记录
     *
     * @param recordId   数据Id
     * @param fieldNames 需要查询的字段
     * @return
     */
    public EntityRecord queryRecordById(ID recordId, String... fieldNames) {
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        RecordQuery recordQuery = pm.createRecordQuery();

        String filter = String.format(" [%s] = :entityId ",entity.getIdField().getName());
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityId", recordId);

        return recordQuery.queryOne(entity.getName(), filter, paramMap, null, fieldNames);
    }


    /**
     * 使用sql查询单条数据
     *
     * @return
     */
    public Map<String, Object> queryMapBySql(String sql) {
        try {
            Map<String, Object> map = pm.getJdbcTemplate().queryForMap(sql);
            return map;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }



    /**
     * 查询记录详情ById
     *
     * @return
     */
    public Map<String, Object> queryMapById(ID recordId, String... fieldNames) {
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(entity.getName());

        if (fieldNames != null && fieldNames.length>0) {
            fieldNames = MetadataHelper.addOwnerFields(entity, fieldNames);
            querySchema.setSelectFields(String.join(",", fieldNames));
        } else {
            //查询字段为空则查询所有字段
            querySchema.setSelectFields(entity.getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        }

        String filter = String.format(" [%s] = :entityId  ", entity.getIdField().getName());
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityId", recordId);
        querySchema.setFilter(filter);

        DataQuery dataQuery = pm.createDataQuery();
        List<Map<String, Object>> query = dataQuery.query(querySchema, new Pagination(1, 1), paramMap);
        if (query == null || query.isEmpty()) {
            return null;
        }
        return query.get(0);
    }


    /**
     * 使用sql查询数据
     *
     * @return
     */
    public List<Map<String, Object>> queryListBySql(String sql) {
        try {
            List<Map<String, Object>> maps = pm.getJdbcTemplate().queryForList(sql);
            return maps;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * 通过ID查询自定义实体记录
     *
     * @return
     */
    public <T> T queryOneCustomPojoById(Class<T> pojoClass, ID entityId) {
        EntityRecord record = queryRecordById(entityId);
        T pojo = null;
        try {
            pojo = ObjectHelper.entityToObj(record, pojoClass.newInstance());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pojo;
    }

    /**
     * 适用于后端
     * 保存或更新记录（object）
     */
    public ID saveOrUpdateRecord(String entityName, ID recordId, Object data) {
        EntityRecord entityRecord;
        if (recordId != null) {
            entityRecord = queryRecordById(recordId);
        } else {
            entityRecord = newRecord(entityName);
        }
        Map<String, Object> dataMap = JsonHelper.writeObjectAsMap(data);
        EntityHelper.formatFieldValue(entityRecord, dataMap);
        return saveOrUpdateRecord(recordId, entityRecord);
    }

    /**
     * 保存或更新记录（entityRecord）
     */
    public ID saveOrUpdateRecord(ID recordId, EntityRecord entityRecord) {
        Entity entity = entityRecord.getEntity();
        if (recordId != null) {
            entityRecord.setFieldValue(entity.getIdField().getName(), recordId);
            updateRecord(entityRecord);
        } else {
            recordId = createRecord(entityRecord);
        }
        return recordId;
    }

    /**
     * 新增数据
     *
     * @param record
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public ID createRecord(EntityRecord record) {
        setSystemField(record);
        return pm.insert(record);
    }

    /**
     * 设置系统字段信息
     * @param record
     */
    private void setSystemField(EntityRecord record) {
        Entity entity = record.getEntity();
        ID callerId = callerContext.getCallerID();
        if (entity.containsField(CommonFields.createdOn)) {
            record.setFieldValue(CommonFields.createdOn, new Date());
        }
        if (entity.containsField(CommonFields.createdBy)) {
            record.setFieldValue(CommonFields.createdBy, callerId);
        }
        if (entity.containsField(CommonFields.modifiedOn)) {
            record.setFieldValue(CommonFields.modifiedOn, new Date());
        }
        if (entity.containsField(CommonFields.modifiedBy)) {
            record.setFieldValue(CommonFields.modifiedBy, callerId);
        }
        if (entity.containsField(CommonFields.ownerUser)) {
            record.setFieldValue(CommonFields.ownerUser, callerId);
        }
        if (entity.containsField(CommonFields.ownerDepartment)) {
            record.setFieldValue(CommonFields.ownerDepartment, callerContext.getDepartmentID());
        }
        if (entity.containsField(CommonFields.approvalStatus) && record.getFieldValue(CommonFields.approvalStatus) == null) {
            record.setFieldValue(CommonFields.approvalStatus, ApprovalConstant.APPROVAL_STATUS_PENDING);
        }
    }


    /**
     * 复制数据
     *
     * @param record
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public ID cloneRecord(EntityRecord record,boolean skipDuplicationCheck) {
        setSystemField(record);
        if(record.getEntity().containsField(CommonFields.approvalStatus)){
            record.setFieldValue(CommonFields.approvalStatus,ApprovalConstant.APPROVAL_STATUS_PENDING);
            record.setFieldValue(CommonFields.approvalConfigId,null);
            record.setFieldValue(CommonFields.lastApprovedBy,null);
            record.setFieldValue(CommonFields.lastApprovalRemark,null);
            record.setFieldValue(CommonFields.lastApprovedOn,null);
        }
        //不跳过唯一性检查需要清除唯一字段
        if(!skipDuplicationCheck){
            record.getEntity().getFieldSet().forEach(field -> {
                if(field.getFieldViewModel() != null && field.getFieldViewModel().getUniqueness() != null && field.getFieldViewModel().getUniqueness()){
                    record.setFieldValue(field.getName(),null);
                }
            });
        }
        return pm.clone(record,skipDuplicationCheck);
    }

    /**
     * 修改数据
     *
     * @param record
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public Boolean updateRecord(EntityRecord record) {
        Entity entity = record.getEntity();

        if (entity.containsField(CommonFields.modifiedOn)) {
            record.setFieldValue(CommonFields.modifiedOn, new Date());
        }
        if (entity.containsField(CommonFields.modifiedBy)) {
            record.setFieldValue(CommonFields.modifiedBy, callerContext.getCallerID());
        }
        if (!record.isModified()) {
            return false;
        }
        return pm.update(record);
    }


    /**
     * 删除数据
     *
     * @param recordId
     * @return
     */
    @Transactional
    public Boolean deleteRecord(ID recordId) {
        if(recordId.toString().equals(SystemEntityCodes.ADMIN_USER_ID)
                || recordId.toString().equals(SystemEntityCodes.ADMIN_ROLE_ID)
                || recordId.toString().equals(SystemEntityCodes.ROOT_DEPARTMENT_ID)){
            throw new ServiceException("系统数据无法删除!");
        }
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        return pm.delete(recordId, entity.getName());
    }


    /**
     * 条件删除数据
     *
     * @param entityName
     * @param filter
     * @return
     */
    @Transactional
    public List<String> batchDeleteRecord(String entityName, String filter) {
        return batchDeleteRecord(entityName,filter,filter);
    }


    @Transactional
    public List<String> batchDeleteRecord(String entityName, String easyFilter, String filter) {
        RecordQuery recordQuery = pm.createRecordQuery();
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        List<EntityRecord> deleteList = recordQuery.query(entityName, easyFilter, null, null, null, entity.getIdField().getName());
        //删除明细实体数据
        pm.batchDelete(entityName, filter);
        return deleteList.stream().map(entityRecord -> entityRecord.id().getId()).collect(Collectors.toList());
    }

    /**
     * 自定义sql权限查询
     * @param sql
     * @param customSqlConfiguration 权限配置
     * @return
     */
    @DataPermission(fieldParamIndex = 1)
    public <T> T queryMapOrListBySqlWithPermission(
            String sql,
            CustomSqlConfiguration customSqlConfiguration) {
        Object result;
        if (customSqlConfiguration.getReturnMultiple()) {
            result = queryListBySql(sql);
        } else {
            result = queryMapBySql(sql);
        }
        return (T)result;
    }

}
