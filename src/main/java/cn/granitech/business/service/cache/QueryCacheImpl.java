package cn.granitech.business.service.cache;

import cn.granitech.util.RedisUtil;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.cache.*;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.enumration.RedisKeyEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.NamedThreadLocal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/7/27 10:42
 * @Description: 多引用缓存类
 */
public class QueryCacheImpl implements QueryCache {

    private final RedisUtil redisUtil;

    private final PersistenceManager pm;

    private final OptionCacheManager optionCacheManager;

    private final CodeOptionCacheManager codeOptionCacheManager;
    
    private final CascaderOptionCacheManager cascaderOptionCacheManager;

    private final TagCacheManager tagCacheManager;

    /**
     * 当前线程IDName更新记录
     */
    private static final ThreadLocal<List<String>> CurrentIDNameSaveCache =
            new NamedThreadLocal<>("CurrentIDNameSaveCache");
    /**
     * 当前线程IDNameList更新记录
     */
    private static final ThreadLocal<Map<String,List<String>>> CurrentIDNameListSaveCache =
            new NamedThreadLocal<>("CurrentIDNameListSaveCache");


    /**
     * 回滚当前线程的缓存
     */
    public void doRollback(){
        List<String> updateIdList = CurrentIDNameSaveCache.get();
        if(updateIdList != null && !updateIdList.isEmpty()){
            for (String id : updateIdList) {
                deleteIDName(id);
            }
        }
        Map<String,List<String>> updateMap = CurrentIDNameListSaveCache.get();
        if(updateMap != null && !updateMap.isEmpty()){
            for (String recordId : updateMap.keySet()) {
                if(!ID.isId(recordId)){
                    continue;
                }
                ID recordID = ID.valueOf(recordId);
                List<String> fieldList = updateMap.get(recordId);
                if(fieldList != null){
                    for (String fieldName : fieldList) {
                        reloadReferenceListCache(pm.getMetadataManager().getEntity(recordID.getEntityCode()).getName(),fieldName,recordId);
                    }
                }
            }
        }
    }


    public QueryCacheImpl(RedisUtil redisUtil, PersistenceManager pm) {
        this.redisUtil = redisUtil;
        this.optionCacheManager = new OptionCacheManagerImpl(pm);
        this.codeOptionCacheManager = new CodeOptionCacheManagerImpl(pm);
        this.cascaderOptionCacheManager = new CascaderOptionCacheManagerImpl(pm);
        this.tagCacheManager = new TagCacheManagerImpl(pm);
        this.pm = pm;
    }

    /**
     * 初始化实体数据的名称值对象
     * <p>
     * 会加载所有实体的名称对象，谨慎调用
     */
    @Override
    public void initIDName() {
        pm.getMetadataManager().getEntitySet().forEach(entity -> {
            Field idField = entity.getIdField();
            Field nameField = ObjectUtils.isEmpty(entity.getNameField()) ? idField : entity.getNameField();
            List<EntityRecord> recordList = pm.createRecordQuery().query(entity.getName(), null, null, null, null, idField.getName(), nameField.getName());
            redisUtil.multiSet(recordList.stream().collect(Collectors.toMap(entityRecord -> RedisKeyEnum.REFERENCE_CACHE.getKey(((ID) entityRecord.getFieldValue(idField.getName())).toString()),
                entityRecord -> {
                    ID id = entityRecord.getFieldValue(idField.getName());
                    Object fieldName = entityRecord.getFieldValue(nameField.getName());
                    return fieldName == null ? id.getId() : fieldName.toString();
                }
            )));
        });
    }


    /**
     * 初始化多对多引用（ReferenceList）id指向的记录id和名称值对象列表
     */
    @Override
    public void initIDNameList() {
        initIDNameList(null,null);
    }

    /**
     * 根据条件初始化多对多引用缓存
     * @param filter
     * @param paramMap
     */
    @Override
    public void initIDNameList(String filter,Map<String,Object> paramMap) {
        List<EntityRecord> list = pm.createRecordQuery().query("ReferenceListMap", filter, paramMap, null, null);
        //根据 entityName, refFieldName, objectId 进行分组
        Map<String, List<IDName>> group = list.stream().collect(Collectors.groupingBy(entityRecord -> getReferenceListKey(entityRecord.getFieldValue("entityName")
                        , entityRecord.getFieldValue("fieldName"), ((ID) entityRecord.getFieldValue("objectId")).toString()),
                Collectors.mapping(entityRecord -> {
                    ID toId = entityRecord.getFieldValue("toId");
                    IDName idName = getIDName(toId.toString());
                    return idName == null ? new IDName(toId, null) : idName;
                }, Collectors.toList())));
        redisUtil.multiSet(group);
    }


    /**
     * 获取名称缓存
     *
     * @param referenceId 引用id
     * @return IDName对象
     */
    @Override
    public IDName getIDName(String referenceId) {
        String name =  redisUtil.get(RedisKeyEnum.REFERENCE_CACHE.getKey(referenceId));
        IDName idName;
        if (StringUtils.isBlank(name)) {
            idName = loadIDName(ID.valueOf(referenceId));
        } else {
            idName = new IDName(ID.valueOf(referenceId), name);
        }
        return idName;
    }

    /**
     * 添加或更新名称缓存
     *
     * @param idName
     * @return
     */
    @Override
    public boolean updateIDName(IDName idName) {
        addCurrentIDNameSaveCache(idName.getId().toString());
        return redisUtil.set(RedisKeyEnum.REFERENCE_CACHE.getKey(idName.getId().toString()), idName.getName());
    }


    /**
     * 删除名称缓存
     *
     * @param id
     */
    @Override
    public void deleteIDName(String id) {
        redisUtil.remove(RedisKeyEnum.REFERENCE_CACHE.getKey(id));
    }

    /**
     * 删除指定实体的名称缓存
     *
     * @param entityName 实体名称
     */
    @Override
    public void deleteIDByEntity(String entityName) {
        Integer entityCode = pm.getMetadataManager().getEntity(entityName).getEntityCode();
        redisUtil.removePattern(RedisKeyEnum.REFERENCE_CACHE.getKey(String.format("%07d", entityCode)));
    }

    /**
     * 获取多对多引用（ReferenceList）id指向的记录id和名称值对象列表
     *
     * @param entityName   引用字段所属实体名称
     * @param refFieldName 多对多引用字段名称
     * @param recordId     实体记录id
     * @return IDName对象列表
     */
    @Override
    public List<IDName> getIDNameList(String entityName, String refFieldName, String recordId) {
        List<IDName> IDNameList = redisUtil.get(getReferenceListKey(entityName, refFieldName, recordId));
        return IDNameList == null ? null : IDNameList.stream().map(idName -> getIDName(idName.getId().getId())).collect(Collectors.toList());
    }


    /**
     * 添加或更新多对多引用（ReferenceList）缓存
     *
     * @param entityName
     * @param refFieldName
     * @param recordId
     * @return
     */
    @Override
    public boolean updateIDNameList(String entityName, String refFieldName, String recordId, List<IDName> idNameList) {
        addCurrentIDNameListSaveCache(recordId,refFieldName);
        return redisUtil.set(getReferenceListKey(entityName, refFieldName, recordId), idNameList);
    }

    /**
     * 更新指定实体的多引用缓存
     * @param entityName 实体名称
     */
    @Override
    public void updateIDNameList(String entityName) {
        initIDNameList(String.format(" entityName = '%s' ",entityName),null);
    }


    /**
     * 加载一对一引用（Reference）、一对多引用（AnyReference）id指向的记录id-名称值对象
     */
    private IDName loadIDName(ID referenceId) {
        if(!pm.getMetadataManager().containsEntity(referenceId.getEntityCode())){
            return new IDName(referenceId,"实体已删除");
        }
        Entity entity = pm.getMetadataManager().getEntity(referenceId.getEntityCode());
        String filter = String.format("[%s] = :entityId", entity.getIdField().getName());
        Map<String, Object> paramMap = new HashMap<String, Object>() {{
            put("entityId", referenceId);
        }};

        Field idField = entity.getIdField();
        Field nameField = ObjectUtils.isEmpty(entity.getNameField()) ? idField : entity.getNameField();
        EntityRecord record = pm.createRecordQuery().queryOne(entity.getName(), filter, paramMap, null, idField.getName(), nameField.getName());
        //数据已删除
        if(record == null){
            EntityRecord recycleBin = pm.createRecordQuery().queryOne("RecycleBin", "entityId = :entityId", paramMap, "deletedOn DESC", "entityName");
            String name = (recycleBin==null?"":recycleBin.getFieldValue("entityName"))+"[已删除]";
            return new IDName(referenceId,name);
        }
        Object name = record.getFieldValue(nameField.getName());
        IDName idName = new IDName(referenceId, name == null ? referenceId.getId() : name.toString());
        updateIDName(idName);
        return idName;
    }

    /**
     * 重新加载多对多引用（ReferenceList）缓存
     *
     * @param entityName
     * @param fieldName
     * @param objectId
     */
    @Override
    public void reloadReferenceListCache(String entityName, String fieldName, String objectId) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("entityName", entityName);
        paramMap.put("fieldName", fieldName);
        paramMap.put("objectId", objectId);
        List<EntityRecord> list = pm.createRecordQuery().query("ReferenceListMap"
                , "entityName = :entityName AND fieldName = :fieldName AND objectId = :objectId", paramMap, " autoId ASC ", null);

        List<IDName> idNameList = list.stream().map(entityRecord -> {
            ID toId = entityRecord.getFieldValue("toId");
            IDName idName = getIDName(toId.toString());
            return idName == null ? new IDName(toId, null) : idName;
        }).collect(Collectors.toList());

        updateIDNameList(entityName, fieldName, objectId, idNameList);
    }


    @Override
    public OptionCacheManager getOptionCacheManager() {
        return optionCacheManager;
    }

    @Override
    public CodeOptionCacheManager getCodeOptionCacheManager() {
        return codeOptionCacheManager;
    }

    @Override
    public CascaderOptionCacheManager getCascaderOptionCacheManager() {
        return cascaderOptionCacheManager;
    }
    
    @Override
    public TagCacheManager getTagCacheManager() {
        return tagCacheManager;
    }

    @Override
    public OptionModel getOption(String entityName, String fieldName, int optionValue) {
        List<OptionModel> optionModelList = optionCacheManager.getOptions(entityName, fieldName);
        for (OptionModel om : optionModelList) {
            if (om.getValue() == optionValue) {
                return om;
            }
        }
        return null;
    }

    public CodeOptionModel getCodeOption(String entityName, String fieldName, String optionValue) {
        List<CodeOptionModel> optionModelList = codeOptionCacheManager.getOptions(entityName, fieldName);
        for (CodeOptionModel om : optionModelList) {
            if (om.getValue().equalsIgnoreCase(optionValue)) {
                return om;
            }
        }

        return null;
    }

    @Override
    public CascaderOptionModel getCascaderOption(String entityName, String fieldName, String[] optionValues) {
        if (optionValues == null || optionValues.length == 0) {
            return null;
        }

        StringBuilder presentTextSb = new StringBuilder();
        CascaderOptionModel resultOptionModel = null;
        List<CascaderOptionModel> optionModelList = cascaderOptionCacheManager.getOptions(entityName, fieldName);
        for (CascaderOptionModel optionModel : optionModelList) {
            if (optionValues[0].equals(optionModel.getValue())) {
                resultOptionModel = optionModel;
                presentTextSb.append(optionModel.getLabel());
                String childrenPresentText = getChildrenPresentText(optionModel, optionValues, 1);
                presentTextSb.append(childrenPresentText);
                resultOptionModel.setPresentText(presentTextSb.toString());

                return resultOptionModel;
            }
        }

        return null;
    }

    private String getChildrenPresentText(CascaderOptionModel optionModel, String[] optionValues, int level) {
        if (optionValues == null || optionValues.length == 0 || level > optionValues.length) {
            return "";
        }

        StringBuilder presentTextSb = new StringBuilder();
        if (optionModel.getChildren() == null || optionModel.getChildren().length == 0) {
            return "";
        } else {
            String CASCADER_SEPARATOR = "/";
            for (CascaderOptionModel child : optionModel.getChildren()) {
                if (child.getValue().equals(optionValues[level])) {
                    presentTextSb.append(CASCADER_SEPARATOR).append(child.getLabel());
                    if (child.getChildren() != null && child.getChildren().length > 0) {
                        presentTextSb.append(getChildrenPresentText(child, optionValues, level + 1));
                    }
                }
            }

            return presentTextSb.toString();
        }
    }
    
    @Override
    public OptionModel getStatus(String entityName, String fieldName, int statusValue) {
        List<OptionModel> optionModelList = optionCacheManager.getStatuses(fieldName);
        for (OptionModel om : optionModelList) {
            if (om.getValue() == statusValue) {
                return om;
            }
        }
        return null;
    }


    /**
     * 根据参数生成 多对多引用（ReferenceList） 的redisKey
     *
     * @param entityName
     * @param refFieldName
     * @param recordId
     * @return
     */
    private String getReferenceListKey(String entityName, String refFieldName, String recordId) {
        return RedisKeyEnum.REFERENCE_LIST_MAP.getKey(String.format("%s_%s_%s", entityName, refFieldName, recordId));
    }


    private static void addCurrentIDNameSaveCache(String recordId) {
        List<String> idList = CurrentIDNameSaveCache.get();
        if (idList == null) {
            CurrentIDNameSaveCache.set(new ArrayList<>());
        }
        CurrentIDNameSaveCache.get().add(recordId);
    }

    private static void addCurrentIDNameListSaveCache(String recordId, String fieldName) {
        if(!ID.isId(recordId)){
            return;
        }
        Map<String, List<String>> map = CurrentIDNameListSaveCache.get();
        if (map == null) {
            map = new HashMap<>();
            CurrentIDNameListSaveCache.set(map);
        }
        List<String> fieldList = map.computeIfAbsent(recordId, k -> new ArrayList<>());
        if(fieldList.contains(fieldName)){
            return;
        }
        fieldList.add(fieldName);
    }

}
