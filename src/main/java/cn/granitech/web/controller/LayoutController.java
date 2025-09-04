package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.LayoutService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.RedisUtil;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.ShareHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.filter.Filter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/8/30 9:49
 * @Description: 布局设置
 */
@RestController
@RequestMapping("/layout")
public class LayoutController {


    @Resource
    LayoutService layoutService;

    @Resource
    RedisUtil redisUtil;

    @Resource
    CallerContext callerContext;

    @Resource
    PersistenceManager pm;


    /**
     * 添加布局配置
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @RequestMapping(value = "/saveConfig", method = RequestMethod.POST)
    public ResponseBean<FormQueryResult> saveLayoutConfig(String recordId,String applyType, @RequestBody Map<String, Object> dataMap) {
        FormQueryResult formQueryResult = layoutService.saveLayoutConfig(recordId,applyType, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    /**
     * 删除布局配置
     *
     * @param recordId
     * @return
     */
    @RequestMapping(value = "/deleteConfig", method = RequestMethod.POST)
    public ResponseBean deleteConfig(String recordId) {
        layoutService.deleteConfig(recordId);
        return ResponseHelper.ok();
    }

    /**
     * 检查table是否显示
     *
     * @param recordId
     * @return
     */
    @RequestMapping(value = "/checkTables", method = RequestMethod.POST)
    public ResponseBean checkTables(@RequestParam String recordId,@RequestBody List<Filter> filterList) {
        Map<String, Object> resultMap = layoutService.checkTables(ID.valueOf(recordId), filterList);
        return ResponseHelper.ok(resultMap);
    }


    /**
     * 获取导航配置
     *
     * @return
     */
    @RequestMapping(value = "/getNavigationList", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getLayoutConfig() {
        List<EntityRecord> navigationList = layoutService.getNavigationList();
        EntityRecord topNavigation = layoutService.getTopNavigation();

        String cacheValue = getUserCache(layoutService.APPLY_TYPE_NAV);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("chosenNavigationId", cacheValue);
        resultMap.put("navigationList", layoutRecordToMap(navigationList));
        resultMap.put("favorites", layoutService.getUserCustomConfig(layoutService.APPLY_TYPE_FAVORITES));
        resultMap.put("topNavigation", topNavigation==null?null:topNavigation.getValuesMap());
        return ResponseHelper.ok(resultMap, "success");
    }

    /**
     * 列表查询
     * 目前只有应用管理使用,用应用管理权限鉴权
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.APP_MANAGEMENT)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.LayoutConfig);
        ListQueryResult listQueryResult = layoutService.queryListMap(requestBody);
        return new ResponseBean<>(200, null, "success", listQueryResult);
    }



    /**
     * 获取导航
     *
     * @return
     */
    @RequestMapping(value = "/getNavigationById", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getNavigationById(String layoutConfigId) {
        EntityRecord navigation = layoutService.getNavigationById(ID.valueOf(layoutConfigId));
        return ResponseHelper.ok(navigation.getValuesMap(), "success");
    }


    /**
     * 获取实体布局配置
     *
     * @param entityName
     * @return
     */
    @RequestMapping(value = "/getLayoutList", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getLayoutConfig(String entityName,@RequestParam(required = false) String modelName) {
        Entity entity = pm.getMetadataManager().getEntity(entityName);
        Map<String, Object> resultMap = layoutService.getLayoutList(entityName,modelName);
        //获取用户操作历史缓存
        resultMap.put("chosenListType", getUserCache(layoutService.APPLY_TYPE_LIST, entityName, modelName));
        resultMap.put("titleWidthForAll", getUserCache(layoutService.APPLY_TYPE_LIST, entityName, modelName, ShareHelper.SHARE_TO_ALL));
        resultMap.put("titleWidthForSelf", getUserCache(layoutService.APPLY_TYPE_LIST, entityName, modelName, ShareHelper.SHARE_TO_SELF));
        resultMap.put("advFilter", getUserCache(layoutService.APPLY_TYPE_FILTER, modelName, entityName));
        //获取快速搜索label
        resultMap.put("quickFilterLabel",layoutService.getQuickFilterFields(entityName,modelName).stream().map(field -> (String)field.get("label")).collect(Collectors.joining("/")));

        resultMap.put("idFieldName",entity.getIdField().getName());
        resultMap.put("nameFieldName",(entity.getNameField()==null?entity.getIdField():entity.getNameField()).getName());

        resultMap.put("mainDetailField",entity.isDetailEntityFlag()?entity.getMainDetailField().getName():null);
        return ResponseHelper.ok(resultMap, "success");
    }


    private List<Map<String, Object>> layoutRecordToMap(List<EntityRecord> navigationList) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (EntityRecord entityRecord : navigationList) {
            Map<String, Object> map = entityRecord.getValuesMap();
            result.add(map);
        }
        return result;
    }


    @RequestMapping("/saveUserLayoutCache")
    public ResponseBean saveUserCache(String cacheKey,String cacheValue) {
        String key = cacheKey + ":" + callerContext.getCallerId();
        redisUtil.set(RedisKeyEnum.USER_LAYOUT_CACHE.getKey(key),cacheValue);
        return ResponseHelper.ok();
    }

    private String getUserCache(String... cacheKeys) {
        List<String> cacheKeyList = Arrays.stream(cacheKeys).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        cacheKeyList.add(callerContext.getCallerId());
        String cacheValue = redisUtil.get(RedisKeyEnum.USER_LAYOUT_CACHE.getKey(cacheKeyList.stream().collect(Collectors.joining(":"))));
        return cacheValue;
    }




    /**
     * 添加布局配置 - 收藏夹
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @RequestMapping(value = "/saveFavoritesConfig", method = RequestMethod.POST)
    public ResponseBean<List<EntityRecord>> saveFavoritesConfig(String recordId, @RequestBody Map<String, Object> dataMap) {
        dataMap.put("applyType", layoutService.APPLY_TYPE_FAVORITES);
        layoutService.saveUserCustomConfig(recordId, dataMap);
        return ResponseHelper.ok(layoutService.getUserCustomConfig(layoutService.APPLY_TYPE_FAVORITES), "success");
    }

    /**
     * 删除布局配置 - 收藏夹
     *
     * @param recordId
     * @return
     */
    @RequestMapping(value = "/deleteFavoritesConfig", method = RequestMethod.POST)
    public ResponseBean<List<EntityRecord>> deleteFavoritesConfig(String recordId) {
        layoutService.deleteConfig(recordId);
        return ResponseHelper.ok(layoutService.getUserCustomConfig(layoutService.APPLY_TYPE_FAVORITES), "success");
    }



}
