package cn.granitech.business.service;

import cn.granitech.util.CollectHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.SystemConstantEnum;
import cn.granitech.web.pojo.KeyValueEntry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统项管理
 */
@Service
public class SystemConstantService extends BaseService {


    //系统项缓存
    private final Map<String, List<KeyValueEntry<String, String>>> _systemConstantCache = new LinkedHashMap<>();

    @Resource
    RoleService roleService;

    /**
     * 修改系统项
     *
     * @param systemName
     * @param optionList
     * @return
     */
    @Transactional
    public boolean saveSystemConstantList(String systemName, List<KeyValueEntry<String,String>> optionList) {
        List<String> valueList = optionList.stream().map(KeyValueEntry::getValue).collect(Collectors.toList());
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.SystemConstant, String.format(" systemName = '%s' ", systemName), null, null, null);

        //编辑和删除
        List<String> oldValueList = new ArrayList<>();
        for (EntityRecord entityRecord : entityRecords) {
            String value = entityRecord.getFieldValue("value");
            String label = entityRecord.getFieldValue("label");
            if (valueList.contains(value)) {
                Integer oldDisplayOrder = entityRecord.getFieldValue("displayOrder");
                Integer displayOrder = valueList.indexOf(value);
                int index = valueList.indexOf(value);
                String newLabel = optionList.get(index).getKey();
                if (!label.equals(newLabel) || !displayOrder.equals(oldDisplayOrder)) {
                    entityRecord.setFieldValue("label", newLabel);
                    entityRecord.setFieldValue("displayOrder", displayOrder);
                    super.updateRecord(entityRecord);
                }
                oldValueList.add(value);
            } else {
                super.deleteRecord(entityRecord.id());
            }
        }

        //新增
        optionList.stream().filter(keyValueEntry -> !oldValueList.contains(keyValueEntry.getValue())).forEach(keyValueEntry -> {
            EntityRecord record = super.newRecord(SystemEntities.SystemConstant);
            record.setFieldValue("systemName", systemName);
            record.setFieldValue("label", keyValueEntry.getKey());
            record.setFieldValue("value", keyValueEntry.getValue());
            record.setFieldValue("displayOrder", valueList.indexOf(keyValueEntry.getValue()));
            super.saveOrUpdateRecord(null, record);
        });

        reloadSystemConstant(systemName,optionList);
        return true;
    }

    /**
     * 加载系统项缓存
     */
    public void reloadSystemConstantList() {
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.SystemConstant, null, null, null, null);

        Map<String, List<EntityRecord>> groupMap = entityRecords.stream().collect(Collectors.groupingBy(entityRecord -> (String) entityRecord.getFieldValue("systemName")));
        groupMap.keySet().forEach(key -> {
            List<KeyValueEntry<String, String>> keyValueEntries = groupMap.get(key).stream().map(record -> new KeyValueEntry<String, String>(record.getFieldValue("label"), record.getFieldValue("value"))).collect(Collectors.toList());
            _systemConstantCache.clear();
            reloadSystemConstant(key,keyValueEntries);
        });

    }

    /**
     * 加载系统项缓存
     */
    public void reloadSystemConstant(String systemName,List<KeyValueEntry<String, String>> keyValueEntrieList) {
        _systemConstantCache.put(systemName,keyValueEntrieList);
        if(systemName.equals(SystemConstantEnum.CUSTOM_RIGHT.getSystemName())){
            roleService.loadRoleCache(ID.valueOf(SystemEntityCodes.ADMIN_ROLE_ID));
        }
    }


    public List<Map<String, String>> getSystemConstantBySystemName(String systemName){
        if(_systemConstantCache.isEmpty()){
            reloadSystemConstantList();
        }
        if(!_systemConstantCache.containsKey(systemName)){
            return new ArrayList<>();
        }
        return _systemConstantCache.get(systemName).stream().map(keyValueEntry -> {
            Map<String, String> map = new HashMap<>();
            map.put("label",keyValueEntry.getKey());
            map.put("value",keyValueEntry.getValue());
            return map;
        }).collect(Collectors.toList());
    }

    public Map<String, List<Map<String,String>>> getSystemConstantTree(){
        Map<String, List<Map<String,String>>> result = new HashMap<>();
        Map<String, List<SystemConstantEnum>> groupMap = Arrays.stream(SystemConstantEnum.values()).collect(Collectors.groupingBy(SystemConstantEnum::getModelLabel));
        groupMap.keySet().forEach(key -> {
            result.put(key,groupMap.get(key).stream().map(systemConstantEnum -> {
                Map<String, String> map = new HashMap<>();
                map.put("label",systemConstantEnum.getSystemLabel());
                map.put("value",systemConstantEnum.getSystemName());
                return map;
            }).collect(Collectors.toList()));
        });
        return result;
    }


}
