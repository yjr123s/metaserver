package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.lang.ObjectId;
import cn.hutool.core.util.RandomUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * metaApi配置相关方法
 * @Author lg
 * @Date 2024-3-15
 * @Description
 */
@RestController
@RequestMapping("/metaApiConfig")
public class MetaApiConfigController {


    @Resource
    CrudService crudService;

    /**
     * 保存、更新实体接口
     *
     * @param recordId   实体类ID
     * @param dataMap    映射对象
     * @return
     */
    @RequestMapping("/saveRecord")
    public ResponseBean<FormQueryResult> saveRecord( @RequestParam(value = "id", required = false) String recordId, @RequestBody Map<String, Object> dataMap) {
        if(StringUtils.isBlank(recordId)){
            dataMap.put("appId",ObjectId.next());;
            dataMap.put("appSecret",RandomUtil.randomString(64));
        }
        FormQueryResult formQueryResult = crudService.saveRecord(SystemEntities.MetaApi, recordId, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }










}
