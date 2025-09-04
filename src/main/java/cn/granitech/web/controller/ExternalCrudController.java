package cn.granitech.web.controller;


import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.ExternalFormService;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.web.pojo.FormLayout;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ReferenceQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.filter.Filter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * 外部表单相关方法
 * 提供给外置表单里使用的无需登录的方法
 *
 * @Description:
 * @Author: lg
 * @Date: 2024-3-15 13:32
 */

@RestController
@RequestMapping("/external")
public class ExternalCrudController {


    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    ExternalFormService externalFormService;
    @Resource
    FormLayoutController formLayoutController;
    @Resource
    PersistenceManager pm;
    @Resource
    CrudService crudService;
    @Resource
    CallerContext callerContext;


    @GetMapping("getExternalFormData")
    public ResponseBean<Map<String, Object>> getExternalFormData(String externalFormId) {

        EntityRecord externalForm = externalFormService.getExternalForm(ID.valueOf(externalFormId));
        Integer entityCode = externalForm.getFieldValue("entityCode");
        boolean isDisabled = externalForm.getFieldValue("isDisabled");
        ID bindUsers = externalForm.getFieldValue("bindUsers");
        Entity entity = pm.getMetadataManager().getEntity(entityCode);

        Map<String, Object> resultMap = new HashMap<>();
        //表单已禁用
        if(isDisabled){
            resultMap.put("isDisabled",isDisabled);
            return ResponseHelper.ok(resultMap);
        }

        //临时赋予用户Id
        callerContext.setCallerId(bindUsers.getId());

        ResponseBean<FormLayout> layout = null;
        try {
            layout = formLayoutController.getLayout(entity.getName(),null,false);
        } catch (Exception e) {
            log.error("外置表单获取表单JSON异常", e);
            throw new ServiceException("表单获取异常！");
        }

        resultMap.put("layoutData", layout.getData());
        resultMap.put("entityLabel", entity.getLabel());
        return ResponseHelper.ok(resultMap);
    }


    /**
     * 保存、更新实体接口
     *
     * @param dataMap 映射对象
     * @return
     */
    @RequestMapping("/saveRecord")
    public ResponseBean<FormQueryResult> saveRecord(String externalFormId, @RequestBody Map<String, Object> dataMap) {

        //获取外置表单信息
        EntityRecord externalForm = externalFormService.getExternalForm(ID.valueOf(externalFormId));
        Integer entityCode = externalForm.getFieldValue("entityCode");
        boolean isDisabled = externalForm.getFieldValue("isDisabled");
        ID bindUsers = externalForm.getFieldValue("bindUsers");

        if(isDisabled){
           throw new ServiceException("当前表单已禁用，提交失败！");
        }

        //临时赋予用户Id
        callerContext.setCallerId(bindUsers.getId());

        //保存数据
        Entity entity = pm.getMetadataManager().getEntity(entityCode);
        FormQueryResult formQueryResult = crudService.saveRecord(entity.getName(), null, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }



    /**
     * 引用字段查询
     *
     * @param refFieldName 引用名称
     * @param pageNo       页数
     * @param pageSize     页大小
     * @return
     */
    @RequestMapping("/refFieldQuery")
    public ResponseBean<ReferenceQueryResult> queryReferenceFieldRecord(@RequestParam("externalFormId") String externalFormId,
                                                                        @RequestParam("refField") String refFieldName,
                                                                        @RequestParam("pageNo") Integer pageNo,
                                                                        @RequestParam("pageSize") Integer pageSize,
                                                                        @RequestParam("queryText") String queryText,
                                                                        @RequestParam(value = "sort", required = false) String sort,
                                                                        @RequestParam(value = "extraFilter", required = false) String extraFilter,
                                                                        @RequestBody(required = false) Filter formFilter) {
        //获取外置表单信息
        EntityRecord externalForm = externalFormService.getExternalForm(ID.valueOf(externalFormId));
        Integer entityCode = externalForm.getFieldValue("entityCode");
        boolean isDisabled = externalForm.getFieldValue("isDisabled");
        ID bindUsers = externalForm.getFieldValue("bindUsers");

        if(isDisabled){
            throw new ServiceException("当前表单已禁用，提交失败！");
        }

        //临时赋予用户Id
        callerContext.setCallerId(bindUsers.getId());

        Entity entity = pm.getMetadataManager().getEntity(entityCode);

        ReferenceQueryResult queryResult = crudService.queryReferenceFieldRecord(entity.getName(), refFieldName,
                pageNo, pageSize, queryText, extraFilter, sort,formFilter, null);
        return ResponseHelper.ok(queryResult, "success");
    }



}
