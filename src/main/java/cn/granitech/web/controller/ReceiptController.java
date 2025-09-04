package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.person.PersonYX;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/entrust")
public class ReceiptController {
    @Autowired
    PersonYX personYX;
    @Autowired
    CrudService crudService;


    @GetMapping("/select")
    public ResponseBean<List<Map<String, Object>>> select(String batch_id, String unit_id, String enterprise_id) {
        String sql=String.format("select c_category_id category_id,c_allocate_num num,clothing_contract_productionId production_task_id " +
                " from t_clothing_contract_production where c_plan_batch_id = '%s' and c_dept_id='%s' and c_enterprise_id ='%s' and isdeleted=0 limit 1",batch_id,unit_id,enterprise_id);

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
        String batch_id = ObjectUtil.isNotEmpty(dataMap.get("batch_id")) ? dataMap.get("batch_id").toString() : null;
        String unit_id = ObjectUtil.isNotEmpty(dataMap.get("unit_id")) ? dataMap.get("unit_id").toString() : null;
        String enterprise_id = ObjectUtil.isNotEmpty(dataMap.get("enterprise_id")) ? dataMap.get("enterprise_id").toString() : null;
        List<Map<String, Object>> storageUpDown = ObjectUtil.isNotEmpty(dataMap.get("storageUpDown")) ? (List<Map<String, Object>>)dataMap.get("storageUpDown") : null;
        List<Map<String, Object>> result=new ArrayList<>();
        for (Map<String, Object> map : storageUpDown)
        {
            String production_task_id = ObjectUtil.isNotEmpty(map.get("production_task_id")) ? map.get("production_task_id").toString() : null;
            String category_id = ObjectUtil.isNotEmpty(map.get("category_id")) ? map.get("category_id").toString() : null;
            String num = ObjectUtil.isNotEmpty(map.get("num")) ? map.get("num").toString() : null;
            Map<String, Object> dataMap1 = new HashMap<>();
            dataMap1.put("batch_id",batch_id);
            dataMap1.put("unit_id",unit_id);
            dataMap1.put("enterprise_id",enterprise_id);
            dataMap1.put("production_task_id",production_task_id);
            dataMap1.put("category_id",category_id);
            dataMap1.put("num",num);
            dataMap1.put("mandate_state",1);
            result.add(dataMap1);
        }
        personYX.saveRecordList("Clothing_collection_mandate",result);
        return ResponseHelper.ok();
    }
}
