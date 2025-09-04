package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.ExternalFormService;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.MetadataHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 外部表单
 */
@RestController
@RequestMapping("/externalForm")
public class ExternalFormController {

    @Resource
    ExternalFormService externalFormService;

    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.EXTERNAL_FORM_MANAGE)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.ExternalForm);
        ListQueryResult listQueryResult = externalFormService.queryListMap(requestBody);
        return new ResponseBean<>(200, null, "success", listQueryResult);
    }


    /**
     * 根据id查询数据
     *
     * @return
     */
    @RequestMapping("/queryById")
    @SystemRight(SystemRightEnum.EXTERNAL_FORM_MANAGE)
    public ResponseBean<Map<String, Object>> queryById(String entityId, String fieldNames) {
        ID recordId = new ID(entityId);
        fieldNames = MetadataHelper.entityFieldFilter(EntityHelper.getEntity(recordId.getEntityCode()), fieldNames);
        Map<String, Object> queryResult = externalFormService.queryMapById(recordId, StringUtils.isBlank(fieldNames) ? null : fieldNames.split(","));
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
    @SystemRight(SystemRightEnum.EXTERNAL_FORM_MANAGE)
    public ResponseBean<FormQueryResult> saveRecord(String recordId, @RequestBody Map<String, Object> dataMap) {
        EntityRecord record = externalFormService.saveRecord(recordId, dataMap);
        FormQueryResult formQueryResult = new FormQueryResult(null, null, record, null, null);
        return ResponseHelper.ok(formQueryResult, "success");
    }


    /**
     * 删除
     *
     * @param recordId 实体类ID
     * @return
     */
    @RequestMapping("/deleteRecord")
    @SystemRight(SystemRightEnum.EXTERNAL_FORM_MANAGE)
    public ResponseBean<Void> deleteRecord(String recordId) {
        externalFormService.deleteRecord(ID.valueOf(recordId));
        return ResponseHelper.ok(null, "success");
    }


}
