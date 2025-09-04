package cn.granitech.business.service;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.query.QueryHelper;
import cn.granitech.business.query.SelectStatement;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.filter.Filter;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/8/30 10:16
 * @Description: 布局设置
 */
@Service
public class LayoutService extends BaseService {

    @Resource
    UserService userService;

    @Resource
    RedisUtil redisUtil;

    /**
     * 应用类型：导航
     */
    public final String APPLY_TYPE_NAV = "NAV";
    /**
     * 应用类型：列显示
     */
    public final String APPLY_TYPE_LIST = "LIST";
    /**
     * 应用类型：常用查询
     */
    public final String APPLY_TYPE_FILTER = "FILTER";
    /**
     * 应用类型：快速查询
     */
    public final String APPLY_TYPE_SEARCH = "SEARCH";
    /**
     * 应用类型：关联页签
     */
    public final String APPLY_TYPE_TAB = "TAB";
    /**
     * 应用类型：快捷新建
     */
    public final String APPLY_TYPE_ADD = "ADD";
    /**
     * 应用类型：默认查询
     */
    public final String APPLY_TYPE_DEFAULT_FILTER = "DEFAULT_FILTER";
    /**
     * 应用类型：顶部导航
     */
    public final String APPLY_TYPE_TOP_NAV = "TOP_NAV";
    /**
     * 应用类型：树状分组筛选
     */
    public final String APPLY_TYPE_TREE_GROUP = "TREE_GROUP";
    /**
     * 应用类型：常用树状分组筛选
     */
    public final String APPLY_TYPE_COM_TREE_GROUP = "COM_TREE_GROUP";
    /**
     * 应用类型：批量修改
     */
    public final String APPLY_TYPE_BATCH_UPDATE = "BATCH_UPDATE";
    /**
     * 应用类型：页面样式
     */
    public final String APPLY_TYPE_STYLE = "STYLE";
    /**
     * 应用类型：卡片模式设置
     */
    public final String APPLY_TYPE_CARD = "CARD";
    /**
     * 应用类型：日历模式设置
     */
    public final String APPLY_TYPE_CALENDAR = "CALENDAR";
    /**
     * 应用类型：自定义模板设置
     */
    public final String APPLY_TYPE_CUSTOM_TEMPLATE = "CUSTOM_TEMPLATE";
    /**
     * 应用类型：列表顶部搜索设置
     */
    public final String APPLY_TYPE_TOP_SEARCH = "TOP_SEARCH";
    /**
     * 应用类型：收藏夹
     */
    public final String APPLY_TYPE_FAVORITES = "FAVORITES";


    /**
     * 新增修改 布局配置
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    public FormQueryResult saveLayoutConfig(String recordId, String applyType, Map<String, Object> dataMap) {
        dataMap.put("applyType", applyType);
        if (APPLY_TYPE_NAV.equals(applyType)) {
            return saveNavigationConfig(recordId, dataMap);
        } else if (APPLY_TYPE_TOP_NAV.equals(applyType)) {
            return saveTopNavigationConfig(recordId, dataMap);
        } else if (APPLY_TYPE_LIST.equals(applyType)) {
            return saveListConfig(recordId, dataMap);
        } else if (APPLY_TYPE_FILTER.equals(applyType)) {
            return saveFilterConfig(recordId, dataMap);
        } else if (APPLY_TYPE_COM_TREE_GROUP.equals(applyType)) {
            return saveComTreeGroupConfig(recordId, dataMap);
        } else if (APPLY_TYPE_SEARCH.equals(applyType) || APPLY_TYPE_TAB.equals(applyType) || APPLY_TYPE_ADD.equals(applyType)
                || APPLY_TYPE_DEFAULT_FILTER.equals(applyType)  || APPLY_TYPE_TREE_GROUP.equals(applyType) || APPLY_TYPE_BATCH_UPDATE.equals(applyType)
                || APPLY_TYPE_STYLE.equals(applyType)|| APPLY_TYPE_CARD.equals(applyType)|| APPLY_TYPE_TOP_SEARCH.equals(applyType)
                || APPLY_TYPE_CALENDAR.equals(applyType) || APPLY_TYPE_CUSTOM_TEMPLATE.equals(applyType)) {
            return saveEntityLayoutConfig(recordId, dataMap);
        }else {
            throw new ServiceException("未知的applyType！");
        }
    }

    @Transactional
    public FormQueryResult saveOrUpdateLayoutConfig(String recordId, Map<String, Object> dataMap) {
        EntityRecord entityRecord = pm.newRecord(SystemEntities.LayoutConfig);
        EntityHelper.formatFieldValue(entityRecord, dataMap);

        ID recordID = StringUtils.isBlank(recordId) ? null : ID.valueOf(recordId);
        ID id = super.saveOrUpdateRecord(recordID, entityRecord);

        EntityRecord savedRecord = super.queryRecordById(ID.valueOf(id), null);
        return new FormQueryResult(null, null, savedRecord, null, null);
    }


    /**
     * 新增修改布局配置：导航配置
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    private FormQueryResult saveNavigationConfig(String recordId, Map<String, Object> dataMap) {
        if (!callerContext.checkSystemRight(SystemRightEnum.NAVIGATION_MANAGE)) {
            throw new ServiceException("当前用户没有配置导航的权限!");
        }
        if (StringUtils.isBlank(recordId) && StringUtils.isBlank((String) dataMap.get("configName"))) {
            throw new ServiceException("请填写导航名称!");
        }
        dataMap.remove("modelName");
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }

    /**
     * 新增修改布局配置：顶部导航配置
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @SystemRight(SystemRightEnum.NAVIGATION_MANAGE)
    private FormQueryResult saveTopNavigationConfig(String recordId, Map<String, Object> dataMap) {
//        if (StringUtils.isBlank(recordId) ) {
//            throw new ServiceException("无法新增顶部导航配置!");
//        }
        dataMap.put("shareTo", ShareHelper.SHARE_TO_ALL);
        dataMap.remove("modelName");
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }

    /**
     * 新增修改布局配置： 列显示
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    private FormQueryResult saveListConfig(String recordId, Map<String, Object> dataMap) {
        if (StringUtils.isBlank(recordId)) {
            int entityCode = (int) dataMap.get("entityCode");
            String shareTo = (String) dataMap.get("shareTo");
            String modelName = (String) dataMap.get("modelName");
            if (StringUtils.isBlank(shareTo) || (!ShareHelper.SHARE_TO_ALL.equals(shareTo) && !ShareHelper.SHARE_TO_SELF.equals(shareTo))) {
                throw new ServiceException("shareTo参数异常!");
            }
            //同一个实体只能存在一个全局的配置和一个用户个人配置
            String filter = "applyType = :applyType AND entityCode = :entityCode AND shareTo like :shareTo";
            filter += StringUtils.isBlank(modelName) ? " AND modelName is null " : " AND  modelName = :modelName ";

            if (ShareHelper.SHARE_TO_SELF.equals(shareTo)) {
                filter = filter + " AND createdBy = :createdBy";
            }
            HashMap<String, Object> paramMap = new HashMap<>();
            paramMap.put("applyType", APPLY_TYPE_NAV);
            paramMap.put("entityCode", entityCode);
            paramMap.put("modelName", modelName);
            paramMap.put("shareTo", ShareHelper.SHARE_TO_SELF);
            paramMap.put("createdBy", callerContext.getCallerId());
            List<EntityRecord> layoutConfigId = super.queryListRecord(SystemEntities.LayoutConfig, filter, paramMap, null, null, "layoutConfigId");
            if (layoutConfigId.size() > 0) {
                throw new ServiceException("列显示 配置已存在!");
            }
        } else {
            //不能修改 分享对象
            dataMap.remove("shareTo");

            EntityRecord entityRecord = super.queryRecordById(ID.valueOf(recordId), "shareTo", "createdBy");
            if (ShareHelper.SHARE_TO_SELF.equals(entityRecord.getFieldValue("shareTo"))) {
                if (!callerContext.getCallerId().equals(((ID) entityRecord.getFieldValue("createdBy")).getId())) {
                    throw new ServiceException("不能修改其他用户的 显示列!");
                }
            } else {
                if (!callerContext.checkSystemRight(SystemRightEnum.ENTITY_LAYOUT_MANAGE)) {
                    throw new ServiceException("当前用户没有修改实体布局的权限!");
                }
            }
        }
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }


    /**
     * 新增修改布局配置： 常用树状分组筛选
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    private FormQueryResult saveComTreeGroupConfig(String recordId, Map<String, Object> dataMap) {
        dataMap.put("shareTo",ShareHelper.SHARE_TO_SELF);
        if (StringUtils.isBlank((String) dataMap.get("configName"))) {
            throw new ServiceException("请填写分组筛选名称!");
        }
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }

    /**
     * 新增修改布局配置： 常用筛选筛选
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    private FormQueryResult saveFilterConfig(String recordId, Map<String, Object> dataMap) {
        if (StringUtils.isBlank(recordId)) {
            String shareTo = (String) dataMap.get("shareTo");
            if (shareTo == null) {
                throw new ServiceException("shareTo参数异常!");
            }
            if (StringUtils.isBlank((String) dataMap.get("configName"))) {
                throw new ServiceException("请填写查询名称!");
            }
            if (!shareTo.equals(ShareHelper.SHARE_TO_SELF) && !callerContext.checkSystemRight(SystemRightEnum.ENTITY_LAYOUT_MANAGE)) {
                throw new ServiceException("当前用户没有修改实体布局的权限!");
            }
        } else {
            EntityRecord entityRecord = super.queryRecordById(ID.valueOf(recordId), "shareTo", "createdBy");
            if (!callerContext.checkSystemRight(SystemRightEnum.ENTITY_LAYOUT_MANAGE)) {
                if (ShareHelper.SHARE_TO_SELF.equals(entityRecord.getFieldValue("shareTo")) || ShareHelper.SHARE_TO_SELF.equals(dataMap.get("shareTo"))) {
                    throw new ServiceException("当前用户没有修改实体布局的权限!");
                }
            }
        }
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }

    /**
     * 通用 新增修改布局配置：个性化配置
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    public FormQueryResult saveUserCustomConfig(String recordId, Map<String, Object> dataMap) {
        dataMap.put("shareTo",callerContext.getCallerId());
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }


    /**
     * 新增实体相关的布局设置
     * （同一个实体，同一个类型只有一条数据）
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @SystemRight(SystemRightEnum.ENTITY_LAYOUT_MANAGE)
    private FormQueryResult saveEntityLayoutConfig(String recordId, Map<String, Object> dataMap) {
        dataMap.put("shareTo", ShareHelper.SHARE_TO_ALL);
        int entityCode = (int) dataMap.get("entityCode");
        String applyType = (String) dataMap.get("applyType");
        String modelName = (String) dataMap.get("modelName");
        if (StringUtils.isBlank(recordId)) {
            //同一个实体只能存在一个配置
            String filter = " entityCode = :entityCode AND applyType = :applyType ";
            filter += StringUtils.isBlank(modelName) ? " AND modelName is null " : " AND  modelName = :modelName ";
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("entityCode",entityCode);
            paramMap.put("applyType",applyType);
            paramMap.put("modelName",modelName);
            List<EntityRecord> layoutConfigId = super.queryListRecord(SystemEntities.LayoutConfig, filter, paramMap, null, null);
            if (layoutConfigId.size() > 0) {
                throw new ServiceException("当前实体已有配置，新增配置失败!");
            }
        }
        if(applyType.equals(APPLY_TYPE_SEARCH)){
            Entity entity = pm.getMetadataManager().getEntity(entityCode);
            cacheQuickFilterFields(entity.getName(), dataMap);
        }else if(applyType.equals(APPLY_TYPE_DEFAULT_FILTER)){
            Entity entity = pm.getMetadataManager().getEntity(entityCode);
            String config = (String) dataMap.get("config");
            Filter filter = JSON.parseObject(String.valueOf(config), Filter.class);
            redisUtil.set(RedisKeyEnum.DEFAULT_FILTER.getKey(entity.getName()),filter);
        }
        FormQueryResult formQueryResult = saveOrUpdateLayoutConfig(recordId, dataMap);
        return formQueryResult;
    }


    /**
     * 获取实体的布局配置
     *
     * @return
     */
    public Map<String, Object> getLayoutList(String entityName, String modelName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        String filter = "applyType != :applyType AND entityCode = :entityCode ";
        filter += StringUtils.isBlank(modelName) ? " AND modelName is null " : " AND  modelName = :modelName ";
        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("applyType", APPLY_TYPE_NAV);
        paramMap.put("entityCode", entity.getEntityCode());
        paramMap.put("modelName", modelName);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.LayoutConfig, filter, paramMap, null, 
                null, "layoutConfigId", "entityCode", "applyType", "configName", "config", "shareTo", "createdBy");

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(APPLY_TYPE_FILTER, new ArrayList<>());
        resultMap.put(APPLY_TYPE_COM_TREE_GROUP, new ArrayList<>());
        resultMap.put(APPLY_TYPE_LIST, new HashMap<>());

        entityRecords.forEach(entityRecord -> {
            String applyType = entityRecord.getFieldValue("applyType");
            ID userId = entityRecord.getFieldValue("createdBy");
            String shareTo = entityRecord.getFieldValue("shareTo");
            if (APPLY_TYPE_LIST.equals(applyType)) {
                Map<String, Object> shareMap = (Map<String, Object>) resultMap.get(APPLY_TYPE_LIST);
                // 处理字段label多语言翻译
                translateColumnsOfListLayout(entityRecord);
                shareMap.put(shareTo, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_FILTER.equals(applyType)) {
                boolean roleFlag = callerContext.checkSystemRight(SystemRightEnum.ENTITY_LAYOUT_MANAGE);
                List<Object> filterList = (List<Object>) resultMap.get(APPLY_TYPE_FILTER);
                if(roleFlag || ShareHelper.shareToCaller(entityRecord)){
                    filterList.add(entityRecord.getValuesMap());
                }
            }else if (APPLY_TYPE_COM_TREE_GROUP.equals(applyType)) {
                List filterList = (List) resultMap.get(APPLY_TYPE_COM_TREE_GROUP);
                if(ShareHelper.shareToCaller(entityRecord)){
                    filterList.add(entityRecord.getValuesMap());
                }
            } else if (APPLY_TYPE_TAB.equals(applyType)) {
                resultMap.put(APPLY_TYPE_TAB, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_SEARCH.equals(applyType)) {
                resultMap.put(APPLY_TYPE_SEARCH, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_ADD.equals(applyType)) {
                resultMap.put(APPLY_TYPE_ADD, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_DEFAULT_FILTER.equals(applyType)) {
                resultMap.put(APPLY_TYPE_DEFAULT_FILTER, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_TREE_GROUP.equals(applyType)) {
                resultMap.put(APPLY_TYPE_TREE_GROUP, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_BATCH_UPDATE.equals(applyType)) {
                resultMap.put(APPLY_TYPE_BATCH_UPDATE, entityRecord.getValuesMap());
            } else if (APPLY_TYPE_STYLE.equals(applyType)) {
                resultMap.put(APPLY_TYPE_STYLE, entityRecord.getValuesMap());
            }else if (APPLY_TYPE_CARD.equals(applyType)) {
                resultMap.put(APPLY_TYPE_CARD, entityRecord.getValuesMap());
            }else if (APPLY_TYPE_CALENDAR.equals(applyType)) {
                resultMap.put(APPLY_TYPE_CALENDAR, entityRecord.getValuesMap());
            }else if (APPLY_TYPE_CUSTOM_TEMPLATE.equals(applyType)) {
                resultMap.put(APPLY_TYPE_CUSTOM_TEMPLATE, entityRecord.getValuesMap());
            }else if (APPLY_TYPE_TOP_SEARCH.equals(applyType)) {
                resultMap.put(APPLY_TYPE_TOP_SEARCH, entityRecord.getValuesMap());
            }
        });

        //初始化 列显示
        Map<String, Object> shareMap = (Map<String, Object>) resultMap.get(APPLY_TYPE_LIST);
        if (!shareMap.containsKey(ShareHelper.SHARE_TO_ALL)) {
            shareMap.put(ShareHelper.SHARE_TO_ALL, newLayoutListRecord(entity.getEntityCode(), 
                    APPLY_TYPE_LIST, ShareHelper.SHARE_TO_ALL));
        }
        if (!shareMap.containsKey(ShareHelper.SHARE_TO_SELF)) {
            shareMap.put(ShareHelper.SHARE_TO_SELF, newLayoutListRecord(entity.getEntityCode(), 
                    APPLY_TYPE_LIST, ShareHelper.SHARE_TO_SELF));
        }
        return resultMap;
    }
    
    private void translateColumnsOfListLayout(EntityRecord listConfig) {
        boolean hasMetadataRSFlag = I18nHelper.hasMetadataRS(callerContext.getLanguage());
        if (!hasMetadataRSFlag) {
            return;
        }
        
        int entityCode = listConfig.getFieldValue("entityCode");
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        String columnsConfigStr = listConfig.getFieldValue("config");
        try {
            JSONArray columnArray = JSON.parseArray(columnsConfigStr);
            columnArray.forEach(column -> {
                if (column instanceof JSONObject) {
                    String fieldName = ((JSONObject) column).getString("fieldName");
                    Field field = EntityHelper.getEntityField(entity, fieldName);
                    if (field != null) {
                        String rsLabel = I18nHelper.getFieldLabel(callerContext.getLanguage(), field);
                        if (StringUtils.isNotBlank(rsLabel)) {
                            ((JSONObject) column).put("fieldLabel", rsLabel);
                        }
                    }
                }
            });

            listConfig.setFieldValue("config", JSON.toJSONString(columnArray));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to parse columnsConfig as JSON array");
        }
    }

    /**
     * 获取列表数据
     */
    public EntityRecord getLayoutEntityRecord(String entityName, String applyType, String shareTo) {
        Entity entity = EntityHelper.getEntity(entityName);
        String filter = String.format(" entityCode = '%s' AND applyType = '%s'  AND shareTo like '%s' ", entity.getEntityCode(), applyType, shareTo);
        return queryOneRecord(SystemEntities.LayoutConfig, filter, null, null);
    }


    private EntityRecord newLayoutListRecord(int entityCode, String applyType, String shareTo) {
        EntityRecord entityRecord = pm.newRecord(SystemEntities.LayoutConfig);
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        entityRecord.setFieldValue("shareTo", shareTo);
        entityRecord.setFieldValue("config", JSON.toJSONString(getEntityDefaultList(entity)));
        entityRecord.setFieldValue("entityCode", entityCode);
        entityRecord.setFieldValue("applyType", applyType);
        return entityRecord;
    }


    /**
     * 获取导航配置
     *
     * @return
     */
    public List<EntityRecord> getNavigationList() {
        String filter = String.format("applyType = '%s'", APPLY_TYPE_NAV);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.LayoutConfig, filter, null, "modifiedOn ASC", 
                null, "layoutConfigId", "configName", "config", "shareTo", "applyType", CommonFields.createdBy);
        
        // 处理导航菜单label多语言翻译
        translateNavMenus(entityRecords);
                
        //如果有配置导航菜单的权限，则查所有的导航。
        if (callerContext.checkSystemRight(SystemRightEnum.NAVIGATION_MANAGE)) {
            return entityRecords;
        }
        return entityRecords.stream().filter(ShareHelper::shareToCaller).collect(Collectors.toList());
    }

    private void translateNavMenus(List<EntityRecord> menuList) {
        boolean hasNavMenuRSFlag = I18nHelper.hasNavMenuRS(callerContext.getLanguage());
        if (!hasNavMenuRSFlag) {
            return;
        }
        
        for (EntityRecord menu : menuList) {
            translateNavMenu(menu, callerContext.getLanguage());
        }
    }
    
    private void translateTopMenu(EntityRecord topMenu, String language) {
        String configStr = topMenu.getFieldValue("config");
        try {
            JSONObject tmJsonObject = JSON.parseObject(configStr);
            JSONArray jsonArray = tmJsonObject.getJSONArray("navList");
            jsonArray.forEach(menuItem -> {
                if (menuItem instanceof JSONObject) {
                    JSONObject miJsonObject = (JSONObject) menuItem;
                    String rsLabel = I18nHelper.getMenuLabel(language, miJsonObject.getString("guid"), true);
                    if (StringUtils.isNotBlank(rsLabel)) {
                        miJsonObject.put("configName", rsLabel);
                    }
                }
            });
            tmJsonObject.put("navList", jsonArray);
            topMenu.setFieldValue("config", JSON.toJSONString(tmJsonObject));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to parse configStr as JSON array");
        }
    }
    
    private void translateNavMenu(EntityRecord navMenu, String language) {
        String configStr = navMenu.getFieldValue("config");
        try {
            // 解析 configStr 为 JSONArray
            JSONArray jsonArray = JSON.parseArray(configStr);
            jsonArray.forEach(menuItem -> {
                if (menuItem instanceof JSONObject) {
                    JSONObject miJsonObject = (JSONObject) menuItem;
                    String rsLabel = I18nHelper.getMenuLabel(language, miJsonObject.getString("guid"), false);
                    if (StringUtils.isNotBlank(rsLabel)) {
                        miJsonObject.put("name", rsLabel);
                    }
                    
                    //处理二级菜单
                    if (miJsonObject.containsKey("children")) {
                        JSONArray childrenArray = miJsonObject.getJSONArray("children");
                        childrenArray.forEach(subMenuItem -> {
                            if (subMenuItem instanceof JSONObject) {
                                JSONObject subMenuJsonObject = (JSONObject) subMenuItem;
                                String childRsLabel = I18nHelper.getMenuLabel(language, subMenuJsonObject.getString("guid"), false);
                                if (StringUtils.isNotBlank(rsLabel)) {
                                    subMenuJsonObject.put("name", childRsLabel);
                                }
                            }
                        });
                    }
                }
            });
            navMenu.setFieldValue("config", JSON.toJSONString(jsonArray));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to parse configStr as JSON array");
        }
    }
    
    /**
     * 获取导航配置
     *
     * @return
     */
    public EntityRecord getNavigationById(ID layoutConfigId) {
        EntityRecord entityRecord = super.queryRecordById(layoutConfigId, "layoutConfigId", "configName", "applyType", "config", "shareTo");
        if(entityRecord == null || !entityRecord.getFieldValue("applyType").equals(APPLY_TYPE_NAV)){
            throw new ServiceException("未找到对应导航！");
        }
        return entityRecord;
    }

    /**
     * 获取顶部导航配置
     *
     * @return
     */
    public EntityRecord getTopNavigation() {
        String filter = String.format("applyType = '%s'", APPLY_TYPE_TOP_NAV);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.LayoutConfig, filter, null, null, null, 
                "layoutConfigId", "configName", "config", "shareTo");
        if(entityRecords == null || entityRecords.size()==0){
           return null;
        }

        // 处理顶部导航菜单label多语言翻译
        translateTopMenus(entityRecords);
        
        return entityRecords.get(0);
    }
    /**
     * 获取顶部导航配置
     *
     * @return
     */
    public List<EntityRecord> getUserCustomConfig(String applyType) {
        String filter = String.format("applyType = '%s' AND shareTo = '%s' ", APPLY_TYPE_FAVORITES,callerContext.getCallerId());
        return super.queryListRecord(SystemEntities.LayoutConfig, filter, null, null, null,
                "layoutConfigId", "configName", "config", "shareTo");
    }

    private void translateTopMenus(List<EntityRecord> menuList) {
        boolean hasNavMenuRSFlag = I18nHelper.hasNavMenuRS(callerContext.getLanguage());
        if (!hasNavMenuRSFlag) {
            return;
        }

        for (EntityRecord menu : menuList) {
            translateTopMenu(menu, callerContext.getLanguage());
        }
    }

    /**
     * 删除布局配置
     *
     * @param recordId
     */
    public void deleteConfig(String recordId) {
        ID layoutConfigId = ID.valueOf(recordId);
        EntityRecord entityRecord = super.queryRecordById(layoutConfigId);

        //各个类型的布局配置删除校验
        String applyType = entityRecord.getFieldValue("applyType");
        if (APPLY_TYPE_NAV.equals(applyType)) {
            if (!callerContext.checkSystemRight(SystemRightEnum.NAVIGATION_MANAGE)) {
                throw new ServiceException("当前用户没有配置导航的权限！");
            }
//            String filter = String.format("applyType = '%s' AND shareTo = 'ALL'", APPLY_TYPE_NAV);
//            List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.LayoutConfig, filter, null, null, null, "layoutConfigId");
//            if (entityRecords != null && entityRecords.size() == 1) {
//                if (layoutConfigId.equals(entityRecords.get(0).getFieldValue("layoutConfigId"))) {
//                    throw new ServiceException("无法删除该导航！至少需要一个全部用户可用的导航。");
//                }
//            }
        } else if (APPLY_TYPE_FILTER.equals(applyType)) {
            ID userId = entityRecord.getFieldValue("createdBy");
            String shareTo = entityRecord.getFieldValue("shareTo");
            if (!callerContext.checkSystemRight(SystemRightEnum.ENTITY_LAYOUT_MANAGE)
                    && !shareTo.equals(ShareHelper.SHARE_TO_SELF)) {
                throw new ServiceException("当前用户没有配置实体布局的权限！");
            }
            if (!userId.getId().equals(callerContext.getCallerId())) {
                throw new ServiceException("不能删除其他用户的常用查询！");
            }
        } else if (APPLY_TYPE_COM_TREE_GROUP.equals(applyType)) {
            ID userId = entityRecord.getFieldValue("createdBy");
            if (!userId.getId().equals(callerContext.getCallerId())) {
                throw new ServiceException("不能删除其他用户的常用查询！");
            }
        }  else if (APPLY_TYPE_FAVORITES.equals(applyType)) {
            String shareTo = entityRecord.getFieldValue("shareTo");
            if (!shareTo.equals(callerContext.getCallerId())) {
                throw new ServiceException("不能删除其他用户的收藏！");
            }
        } else if (APPLY_TYPE_LIST.equals(applyType)) {
            throw new ServiceException("列显示无法删除！");
        } else if (APPLY_TYPE_TAB.equals(applyType)) {
            throw new ServiceException("关联页签无法删除！");
        } else if (APPLY_TYPE_ADD.equals(applyType)) {
            throw new ServiceException("快捷新建无法删除！");
        } else if (APPLY_TYPE_SEARCH.equals(applyType)) {
            throw new ServiceException("快速搜索无法删除！");
        } else {
            throw new ServiceException("未知的应用类型！");
        }
        super.deleteRecord(layoutConfigId);
    }


    /**
     * 获取快速查询字段
     *
     * @param entityName
     * @return
     */
    public List<Map<String, Object>> getQuickFilterFields(String entityName,String modelName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        List<Map<String, Object>> fields = redisUtil.get(RedisKeyEnum.QUICK_FILTER.getKey(entityName));
        if (fields == null) {
            String filter = " applyType = :applyType AND entityCode = :entityCode ";
            filter += StringUtils.isBlank(modelName) ? " AND modelName is null " : " AND  modelName = :modelName ";
            HashMap<String, Object> paramMap = new HashMap<>();
            paramMap.put("applyType", APPLY_TYPE_NAV);
            paramMap.put("entityCode", entity.getEntityCode());
            paramMap.put("modelName", modelName);
            EntityRecord entityRecord = super.queryOneRecord(SystemEntities.LayoutConfig, filter, paramMap, null, "config");
            return cacheQuickFilterFields(entityName, entityRecord == null ? null : entityRecord.getValuesMap());
        }
        return fields;
    }
    /**
     * 获取默认查询字段
     *
     * @param entityName
     * @return
     */
    public Filter getDefaultFilter(String entityName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Filter filter = redisUtil.get(RedisKeyEnum.DEFAULT_FILTER.getKey(entityName));
        if (filter == null) {
            EntityRecord entityRecord = super.queryOneRecord(SystemEntities.LayoutConfig, String.format("applyType = '%s' AND entityCode = %s", APPLY_TYPE_DEFAULT_FILTER, entity.getEntityCode()), null, null, "config");
            if(entityRecord != null){
                String config = entityRecord.getFieldValue("config");
                if(StringUtils.isNotBlank(config)){
                    filter = JSON.parseObject(config, Filter.class);
                    redisUtil.set(RedisKeyEnum.DEFAULT_FILTER.getKey(entityName),filter);
                }
            }
        }
        return filter;
    }


    /**
     * 缓存快速查询字段
     *
     * @param entityName
     */
    public List<Map<String, Object>> cacheQuickFilterFields(String entityName, Map<String, Object> layout) {
        if (layout == null) {
            List<Map<String, Object>> fieldList = new ArrayList<>();
            Entity entity = pm.getMetadataManager().getEntity(entityName);
            if (entity.getNameField() != null) {
                String name = entity.getNameField().getName();
                String label = entity.getNameField().getLabel();
                Map<String, Object> fieldMap = new HashMap<>();
                fieldMap.put("name", name);
                fieldMap.put("label", label);
                fieldList.add(fieldMap);
            }
            return fieldList;
        }
        String config = (String) layout.get("config");
        JSONArray fields = JSON.parseArray(config);
        List<Map<String, Object>> fieldList = fields.stream().map(obj -> {
            Map<String, Object> innerMap = JSON.parseObject(JSON.toJSONString(obj), HashMap.class);
            return innerMap;
        }).collect(Collectors.toList());
        redisUtil.set(RedisKeyEnum.QUICK_FILTER.getKey(entityName), fieldList);
        return fieldList;
    }


    /**
     * 获取实体默认列显示
     *
     * @param entity
     * @return
     */
    private List<Map<String, Object>> getEntityDefaultList(Entity entity) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        boolean hasMetadataRSFlag = I18nHelper.hasMetadataRS(callerContext.getLanguage());
        entity.getFieldSet().forEach(field -> {
            if (field.isDefaultMemberOfListFlag()) {
                // 处理字段label多语言翻译
                if (hasMetadataRSFlag) {
                    String rsLabel = I18nHelper.getFieldLabel(callerContext.getLanguage(), field);
                    if (StringUtils.isNotBlank(rsLabel)) {
                        field.setLabel(rsLabel);
                    }
                }
                
                resultList.add(EntityHelper.field2Map(field));
            }
        });
        return resultList;
    }


    /**
     * 过滤没有权限的目录
     *
     * @return
     */
    private JSONArray filterNavByRight(JSONArray navArray) {
        JSONArray result = new JSONArray();
        navArray.forEach(object -> {
            JSONObject nva = (JSONObject) object;
            JSONArray children = nva.getJSONArray("children");
            if (children != null && children.size() > 0) {
                children = filterNavByRight(children);
                if (children.size() > 0) {
                    nva.put("children", children);
                    result.add(nva);
                }
            } else {
                Integer entityCode = (Integer) nva.get("entityCode");
                if (entityCode != null && callerContext.checkQueryRight(entityCode)) {
                    result.add(nva);
                }
            }
        });
        return result;
    }


    public Map<String, Object> checkTables(ID recordId, List<Filter> filterList) {
        Entity entity = pm.getMetadataManager().getEntity(recordId.getEntityCode());
        StringBuffer checkSql = EasySqlHelper.getCheckSql(entity, recordId, filterList);
        SelectStatement selectStatement = QueryHelper.cretedQueryHelper().compileEasySql(pm.getMetadataManager(), checkSql.toString());
        Map<String, Object> map = super.queryMapBySql(String.valueOf(selectStatement));
        return map;
    }
}
