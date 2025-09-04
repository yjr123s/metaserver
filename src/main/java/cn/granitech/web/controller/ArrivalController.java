package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.person.PersonYX;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.web.pojo.QueryDetail;
import cn.granitech.web.pojo.QueryRecordParams;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yomahub.liteflow.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/arrival")
public class ArrivalController {
    @Autowired
    PersonYX personYX;
    @Autowired
    CrudService crudService;
    @GetMapping("/select")
    public ResponseBean<List<Map<String, Object>>> select(String batch_id, String unit_id, String enterprise_id) {
        String sql=String.format("select c_category_id category_id,c_num num,clothing_collection_mandateId,c_quantity_arrival arrival " +
                " from t_clothing_collection_mandate where c_batch_id = '%s' and c_unit_id='%s' and c_enterprise_id ='%s' and isdeleted=0 limit 1",batch_id,unit_id,enterprise_id);

        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        if (maps.isEmpty()){
            return ResponseHelper.ok(maps);
        }
        List<String> categoryIds = maps.stream()
                .map(map -> map.get("category_id"))
                .filter(Objects::nonNull) // 过滤掉 null 值
                .map(Object::toString) // 转换为字符串
                .collect(Collectors.toList());
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_category_directory", "clothing_category_directoryId in ('" + String.join("','", categoryIds) + "')", null, null, null);

        Map<String, String> categoryMap = entityRecords.stream()
                .collect(Collectors.toMap(
                        record -> record.id().getId(), // key
                        EntityRecord::getName // value
                ));
        for (Map<String, Object> map : maps){
            map.put("category_name",categoryMap.get(map.get("category_id")));
        }
        return ResponseHelper.ok(maps) ;
    }



    @PostMapping("/save")
    public ResponseBean<String> save(@RequestBody Map<String, Object> dataMap) {
        // 提取基础字段
        String infoCode = getFieldValue(dataMap, "info_code");
        String receiver = getFieldValue(dataMap, "receiver");
        String batchId = getFieldValue(dataMap, "batch_id");
        String unitId = getFieldValue(dataMap, "unit_id");
        String enterpriseId = getFieldValue(dataMap, "enterprise_id");
        String clothingCollectionInfoId = getFieldValue(dataMap, "clothing_collection_infoId");
        String dateString = getFieldValue(dataMap, "collection_date");
        String remark = getFieldValue(dataMap, "remark");
        String fileList = getFieldValue(dataMap, "certificate");

        Date arrivalDate = parseDate(dateString);

        List<Map<String, Object>> storageUpDown = (List<Map<String, Object>>) dataMap.get("storageUpDown");

        if (clothingCollectionInfoId == null) {
            // 新增逻辑
            ID id = createClothingCollectionInfo(infoCode, receiver, batchId, unitId, enterpriseId, arrivalDate, remark, fileList);
            if (storageUpDown != null && !storageUpDown.isEmpty()) {
                handleStorageUpDown(id, storageUpDown);
            }
        } else {
            // 编辑逻辑
            updateClothingCollectionInfo(new ID(clothingCollectionInfoId), infoCode, receiver, arrivalDate, remark, storageUpDown);
        }

        return ResponseHelper.ok();
    }


    //获取字段值工具方法
    private String getFieldValue(Map<String, Object> dataMap, String key) {
        Object value = dataMap.get(key);
        if (ObjectUtil.isNotEmpty(value)) {
            if (value instanceof List<?>) {
                return JsonUtil.toJsonString(value); // 转换为 JSON 字符串
            }
            return value.toString();
        }
        return null;
    }
    //    解析日期
    private Date parseDate(String dateString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = null;
        try {
            if (ObjectUtil.isNotEmpty(dateString)) {
                localDate = LocalDate.parse(dateString, formatter);
            }
        } catch (DateTimeParseException e) {
            // 可记录日志或抛出异常
        }
        return localDate != null ? Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()) : new Date();
    }
    //    创建主表记录
    private ID createClothingCollectionInfo(String infoCode, String receiver, String batchId, String unitId,
                                            String enterpriseId, Date arrivalDate, String remark, String fileList) {
        EntityRecord entityRecord = crudService.newRecord("Clothing_collection_info");
        setCommonFields(entityRecord, infoCode, receiver, batchId, unitId, enterpriseId, arrivalDate, remark,fileList);
        return crudService.create(entityRecord);
    }
    //    更新主表记录
    private void updateClothingCollectionInfo(ID id, String infoCode, String receiver, Date arrivalDate,
                                              String remark, List<Map<String, Object>> storageUpDown) {
        EntityRecord entityRecord = crudService.queryRecordById(id);
        setCommonFields(entityRecord, infoCode, receiver, null, null, null, arrivalDate, remark, null);
        crudService.update(entityRecord);

        if (storageUpDown != null && !storageUpDown.isEmpty()) {
            for (Map<String, Object> map : storageUpDown) {
                updateDetailAndMandate(map);
            }
        }
    }
    //    设置通用字段
    private void setCommonFields(EntityRecord record, String infoCode, String receiver, String batchId,
                                 String unitId, String enterpriseId, Date arrivalDate, String remark, String fileList) {
        record.setFieldValue("info_code", infoCode);
        record.setFieldValue("receiver", receiver);
        record.setFieldValue("collection_date", arrivalDate);
        record.setFieldValue("remark", remark);
        record.setFieldValue("certificate", fileList);
        record.setFieldValue("info_status", 1);

        if (batchId != null) record.setFieldValue("batch_id", batchId);
        if (unitId != null) record.setFieldValue("unit_id", unitId);
        if (enterpriseId != null) record.setFieldValue("enterprise_id", enterpriseId);
    }
    //    处理明细数据（新增）
    private void handleStorageUpDown(ID id, List<Map<String, Object>> storageUpDown) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> map : storageUpDown) {
            String mandateId = getFieldValue(map, "clothing_collection_mandateid");
            String num = getFieldValue(map, "num");
            String categoryId = getFieldValue(map, "category_id");
            int editableNum = parseInteger(map.get("details_num"), 0);
            int arrival = parseInteger(map.get("arrival"), 0);

            Map<String, Object> detailData = new HashMap<>();
            detailData.put("mandate_id", mandateId);
            detailData.put("mdClothing_collection_infoId", id.getId());
            detailData.put("category_id", categoryId);
            detailData.put("details_num", editableNum);
            result.add(detailData);

            Map<String, Object> mandateData = new HashMap<>();
            mandateData.put("quantity_arrival", editableNum + arrival);
            if (num.equals(String.valueOf(editableNum + arrival))){
                mandateData.put("mandate_state", 2);
            }
            crudService.saveRecord("Clothing_collection_mandate", mandateId, mandateData);
        }
        personYX.saveRecordList("Clothing_collection_details", result);
    }
    //    处理明细数据（编辑）
    private void updateDetailAndMandate(Map<String, Object> map) {
        ObjectMapper objectMapper = new ObjectMapper();
        IDName mandateId = objectMapper.convertValue(map.get("mandate_id"), IDName.class);

        String detailsIdStr = map.get("clothing_collection_detailsId").toString();
        ID detailsId = new ID(detailsIdStr);
        EntityRecord detailRecord = crudService.queryById(detailsId);
        detailRecord.setFieldValue("details_num", map.get("details_num"));
        crudService.update(detailRecord);

        String sql = "select sum(c_details_num) quantity_arrival from t_clothing_collection_details where isdeleted=0 ";
        String filter = String.format("and c_mandate_id='%s'", mandateId.getId().getId());
        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter);

        if (maps != null && !maps.isEmpty()) {
            int quantityArrival =parseInteger(maps.get(0).get("quantity_arrival"),0) ;
            EntityRecord mandateRecord = crudService.queryById(mandateId.getId());
            int num = mandateRecord.getFieldValue("num");
            if (num==quantityArrival){
                mandateRecord.setFieldValue("mandate_state", 2);
            }
            mandateRecord.setFieldValue("quantity_arrival", quantityArrival);
            crudService.update(mandateRecord);
        }
    }
    //    安全转换整数
    private int parseInteger(Object value, int defaultValue) {
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    /**
     * 查询详情
     * @param id
     * @return
     */
    @GetMapping("/queryById")
    public ResponseBean<Map<String, Object>> queryById(String id) {
        QueryRecordParams queryRecordParams = new QueryRecordParams();
        List<QueryDetail> queryDetailList = new ArrayList<>();
        QueryDetail queryDetail =new QueryDetail();
        queryDetail.setEntityName("Clothing_collection_details");
        queryDetail.setQueryFields("mandate_id,category_id,details_num");
        queryDetailList.add(queryDetail);
        queryRecordParams.setQueryDetailList(queryDetailList);
        ID recordId =new ID(id);
        Map<String, Object> stringObjectMap = crudService.queryMapById(recordId, queryRecordParams, "info_code,receiver,batch_id,unit_id,enterprise_id,collection_date,remark,certificate");
        IDName batch_id=(IDName) stringObjectMap.get("batch_id");
        stringObjectMap.put("batch_name",batch_id.getName());
        IDName unit_id=(IDName) stringObjectMap.get("unit_id");
        stringObjectMap.put("unit_name",unit_id.getName());
        IDName enterprise_id=(IDName) stringObjectMap.get("enterprise_id");
        stringObjectMap.put("clothing_name",enterprise_id.getName());
        String filter=String.format("batch_id='%s' and unit_id='%s' and enterprise_id='%s'",batch_id.getId(),unit_id.getId(),enterprise_id.getId());
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_collection_mandate", filter, null, null, null, "quantity_arrival","num","clothing_collection_mandateId");
        Map<String, Object> mandateNumMap = entityRecords.stream()
                .collect(Collectors.toMap(
                        record -> record.id().getId(), // Key: clothing_collection_mandateId
                        record -> record.getFieldValue("num") // Value: num
                ));
        Map<String, Object> mandatearrivalMap = entityRecords.stream()
                .collect(Collectors.toMap(
                        record -> record.id().getId(), // Key: clothing_collection_mandateId
                        record -> record.getFieldValue("quantity_arrival")!=null ? record.getFieldValue("quantity_arrival") : 0 // Value: num
                ));

        List<Map<String, Object>> maps = (List<Map<String, Object>>) stringObjectMap.get("Clothing_collection_details");
        for (Map<String, Object> map : maps) {
            IDName mandate_id=ObjectUtil.isNotEmpty (map.get("mandate_id"))?(IDName) map.get("mandate_id"):null;
            IDName category_id=ObjectUtil.isNotEmpty (map.get("category_id"))?(IDName) map.get("category_id"):null;
            if (ObjectUtil.isNotEmpty(mandate_id)){
                map.put("num",mandateNumMap.get(mandate_id.getId()));
                map.put("arrival",mandatearrivalMap.get(mandate_id.getId()));
                map.put("category_name",category_id.getName());
            }

        }
        stringObjectMap.put("storageUpDown",maps);
        return ResponseHelper.ok(stringObjectMap);
    }

    /**
     * 复核按钮
     */
    @GetMapping("/review")
    public ResponseBean<String> review(String id) {
        EntityRecord record = crudService.queryById(new ID(id));
        record.setFieldValue("info_status", 2);
        crudService.update(record);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_collection_details", String.format("mdClothing_collection_infoId='%s'", id), null, null, null);
        for (EntityRecord entityRecord : entityRecords){
            int num = entityRecord.getFieldValue("details_num");
            ID mandateId = entityRecord.getFieldValue("mandate_id");
            EntityRecord mandateRecord = crudService.queryById(mandateId);
            int quantityReviewed = ObjectUtil.isNotEmpty(mandateRecord.getFieldValue("quantity_reviewed"))?mandateRecord.getFieldValue("quantity_reviewed"):0;
            mandateRecord.setFieldValue("quantity_reviewed", quantityReviewed+num);
            if (quantityReviewed+num==(int)mandateRecord.getFieldValue("num")){
                mandateRecord.setFieldValue("mandate_state", 3);
            }
            crudService.update(mandateRecord);
        }
        return ResponseHelper.ok("复核成功");
    }
}
