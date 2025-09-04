package cn.granitech.web.controller;


import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.TransformService;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.MetadataHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.filter.Filter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 记录转化
 */
@RestController
@RequestMapping("/transform")
public class TransformController {

    @Resource
    TransformService transformService;

    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.TRANSFORM_MANAGE)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.Transform);
        ListQueryResult listQueryResult = transformService.queryListMap(requestBody);
        return new ResponseBean<>(200, null, "success", listQueryResult);
    }


    /**
     * 获取指定实体可用的数据转化记录
     * @return
     */
    @RequestMapping("/queryByEntity")
    public ResponseBean<List<Map<String, Object>>> queryByEntity(String sourceEntityName) {
        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(SystemEntities.Transform);
        querySchema.setSelectFields("sourceEntity,targetEntity,transformName,isPreview");
        querySchema.setFilter(String.format(" sourceEntity = '%s' AND disabled = 0 ",sourceEntityName));
        List<Map<String, Object>> maps = transformService.queryListMap(querySchema, null);
        return new ResponseBean<>(200, null, "success", maps);
    }


    /**
     * 根据id查询数据
     *
     * @return
     */
    @RequestMapping("/queryById")
    @SystemRight(SystemRightEnum.TRANSFORM_MANAGE)
    public ResponseBean<Map<String, Object>> queryById(String entityId, String fieldNames) {
        ID recordId = new ID(entityId);
        fieldNames = MetadataHelper.entityFieldFilter(EntityHelper.getEntity(recordId.getEntityCode()), fieldNames);
        Map<String, Object> queryResult = transformService.queryMapById(recordId, StringUtils.isBlank(fieldNames) ? null : fieldNames.split(","));
        return new ResponseBean<>(200, null, "success", queryResult);
    }


    /**
     * 保存、更新
     *
     * @param recordId 实体类ID
     * @param dataMap  映射对象
     * @return
     */
    @RequestMapping("/saveRecord")
    @SystemRight(SystemRightEnum.TRANSFORM_MANAGE)
    public ResponseBean<EntityRecord> saveRecord(String recordId, @RequestBody Map<String, Object> dataMap) {
        EntityRecord record = transformService.saveRecord(recordId, dataMap);
        return ResponseHelper.ok(record, "success");
    }


    /**
     * 删除
     *
     * @param recordId 实体类ID
     * @return
     */
    @RequestMapping("/deleteRecord")
    @SystemRight(SystemRightEnum.TRANSFORM_MANAGE)
    public ResponseBean<Void> deleteRecord(String recordId) {
        transformService.deleteRecord(ID.valueOf(recordId));
        return ResponseHelper.ok(null, "success");
    }


}
