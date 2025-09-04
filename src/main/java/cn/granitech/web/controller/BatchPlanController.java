package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.person.PersonYX;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.vo.SelectAllDTO;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/batchPlan")
public class BatchPlanController {
    @Autowired
    private CrudService crudService;
    @Autowired
    private PersonYX personYX;

    /**
     * 查询单位和编制
     *
     * @param selectAll 包含查询条件的DTO对象
     * @return 包含查询结果的ResponseBean
     */

    public List<Map<String, Object>> SelectUnit(SelectAllDTO selectAll) {
        List<Map<String, Object>> list = new ArrayList<>();
        String filter = String.format("Select user_detailsId, c_user_name,c_unit_id,c_funds_establishment from t_User_details where isdeleted=0 and c_first_release_date BETWEEN '%s' and '%s' and  c_unit_id='%s' and c_funds_establishment in (%s)", selectAll.getInitialStartDate(), selectAll.getInitiaReleaseEndDate(), selectAll.getUnitId(), String.join(",", selectAll.getExportTypeList()));
        List<Map<String, Object>> maps = crudService.queryListBySql(filter);
        Map<String, Map<String, Object>> aa = maps.stream().collect(Collectors.toMap(a -> a.get("user_detailsId").toString(), map -> map));
        List<String> keyList = new ArrayList<>(aa.keySet());
        ID unit = ID.valueOf(selectAll.getUnitId());
        String name = crudService.queryById(unit).getName();
        filter = String.format(" user_detail in ('%s')", String.join("','", keyList));
        List<EntityRecord> entityRecords;
        if (1==selectAll.getPolice_type()){
            entityRecords = crudService.queryListRecord("Clothing_user", filter, null, null, null);
        }
        else {
            entityRecords = crudService.queryListRecord("Clothing_auxiliary", filter, null, null, null);

        }
        filter = String.format(" plan_batch_id = '%s'", selectAll.getPlanBatchId());
        List<EntityRecord> entityRecords1 = crudService.queryListRecord("Clothing_plan_other_disabled", filter, null, null, null);
        List<String> idList = entityRecords1.stream()
                .map(entity -> entity.getFieldValue("user_id").toString()) // 提取每个 EntityRecord 的 ID 并转换为 String
                .collect(Collectors.toList());

        for (EntityRecord entityRecord : entityRecords) {

            Map<String, Object> map = new HashMap<>();
            if (idList.contains(entityRecord.id().getId())) {
                map.put("applyFlag", true);
            } else {
                map.put("applyFlag", false);
            }
            map.put("user_detailsId", entityRecord.id().getId());
            map.put("user_name", aa.get(entityRecord.getFieldValue("user_detail").toString()).get("c_user_name"));
            map.put("unit_name", name);
            list.add(map);
        }

        return list;
    }

    /**
     * 查询退休人员信息
     *
     *
     * @param selectAll 包含查询条件的DTO对象
     * @return 包含查询结果的ResponseBean
     */
    @PostMapping("/SelectUsers")
    public ResponseBean<List<Map<String, Object>>> SelectUsers(@RequestBody SelectAllDTO selectAll) {
        List<String> list = new ArrayList<>();
        // 校验是否选择了禁止申领退休日期
        if (ObjectUtil.isEmpty(selectAll.getEntryDate())) {
            return ResponseHelper.fail("请选择禁止申领退休日期");
        }
        // 构造查询过滤条件，根据调动类型和退休日期筛选记录
        String filter = String.format("transfer_type=3 and transfer_sub_type = 3 and transfer_out_date<='%s'", selectAll.getEntryDate());
        List<EntityRecord> clothingFunds = crudService.queryListRecord(
                "Clothing_personnel_transfer",//人员异动表
                filter,
                null, null, null, null
        );
        ID personnelId;
        if (ObjectUtil.isNotEmpty(clothingFunds)) {
            for (EntityRecord clothingFund : clothingFunds) {
                if (1==selectAll.getPolice_type()){
                    personnelId = clothingFund.getFieldValue("personnel_id");
                }else {
                    personnelId = clothingFund.getFieldValue("auxiliarypo_lice");
                }
                EntityRecord UserRecord = crudService.queryById(personnelId);
                if (ObjectUtil.isEmpty(UserRecord)) {
                    return ResponseHelper.ok(null);
                }
                ID userDetail = UserRecord.getFieldValue("user_detail");
                EntityRecord entityRecord = crudService.queryById(userDetail);
                // 获取首次发布日期并进行日期范围校验
                Date firstReleaseDate = entityRecord.getFieldValue("first_release_date");
                if (ObjectUtil.isNotEmpty(firstReleaseDate)) {
                    if (DateUtil.compare(selectAll.getInitialStartDate(), firstReleaseDate) <= 0) {
                        if (DateUtil.compare(selectAll.getInitiaReleaseEndDate(), firstReleaseDate) >= 0) {
                            list.add(personnelId.getId());
                        }
                    }
                }
            }
        }
        SelectAllDTO selectAllDTO = new SelectAllDTO();
        selectAllDTO.setUserList(list);
        selectAllDTO.setPlanBatchId(selectAll.getPlanBatchId());
        selectAllDTO.setType(2);
        add(selectAllDTO);
        return ResponseHelper.ok();
    }

    /**
     * 查询用户警衔变动信息
     *  添加辅警判断
     *
     * @param selectAll 包含查询条件的DTO对象
     * @return 包含查询结果的ResponseBean
     */
    @PostMapping("/SelectRank")
    public ResponseBean<List<Map<String, Object>>> Selectrank(@RequestBody SelectAllDTO selectAll) {
        List<Map<String, Object>> list = new ArrayList<>();
        // 构造查询过滤条件，根据更新类型筛选记录
        String filter = String.format("update_type=1");
        List<EntityRecord> clothingFunds = crudService.queryListRecord(
                "Clothing_personnel_history",
                filter,
                null, null, null, null
        );
        if (ObjectUtil.isNotEmpty(clothingFunds)) {
            ID personnelId;
            for (EntityRecord clothingFund : clothingFunds) {
                if (1==selectAll.getPolice_type()){
                    personnelId = clothingFund.getFieldValue("personnel_id");
                }else {
                    personnelId = clothingFund.getFieldValue("auxiliarypo_lice");
                }

                EntityRecord userRecord = crudService.queryById(personnelId);
                if (ObjectUtil.isEmpty(userRecord)) {
                    return ResponseHelper.ok(null);
                }
                EntityRecord entityRecord = crudService.queryById(userRecord.getFieldValue("user_detail"));
                Map<String, Object> map = new HashMap<>();
                // 获取首次发布日期并进行日期范围校验
                Date firstReleaseDate = entityRecord.getFieldValue("first_release_date");
                if (ObjectUtil.isNotEmpty(firstReleaseDate)) {
                    if (DateUtil.compare(selectAll.getInitialStartDate(), firstReleaseDate) <= 0) {
                        if (DateUtil.compare(selectAll.getInitiaReleaseEndDate(), firstReleaseDate) >= 0) {
                            map.put("user_name", entityRecord.getFieldValue("user_name"));
                            map.put("user_detailsId", entityRecord.getFieldValue("user_detailsId"));
                            list.add(map);
                        }
                    }
                }
            }
        }
        return ResponseHelper.ok(list);
    }

    /**
     * 添加用户到计划批次
     *
     * @param selectAll 包含用户信息和计划批次ID的DTO对象
     * @return 操作结果的ResponseBean
     */
    @PostMapping("/add")
    public ResponseBean<String> add(@RequestBody SelectAllDTO selectAll) {
        // 校验用户列表是否为空
        Integer policeType = selectAll.getPolice_type();
        if (ObjectUtil.isNotEmpty(selectAll.getUserList())) {
            for (String user : selectAll.getUserList()) {
                ID userId = new ID(user);
                EntityRecord entityRecord = crudService.queryById(userId);
                if (ObjectUtil.isNotEmpty(entityRecord)) {
                    // 创建新的记录并设置字段值
                    EntityRecord entityRecord1 = crudService.newRecord("Clothing_plan_other_disabled");
                    if (1==policeType){
                        entityRecord1.setFieldValue("user_id", userId);
                    }else {
                        entityRecord1.setFieldValue("auxiliarypo_lice", userId);
                    }
                    entityRecord1.setFieldValue("police_type", policeType);
                    entityRecord1.setFieldValue("other_type", selectAll.getType());
                    entityRecord1.setFieldValue("plan_batch_id", selectAll.getPlanBatchId());
                    crudService.create(entityRecord1);
                } else {
                    return ResponseHelper.fail("用户不存在");
                }
            }
        } else {
            return ResponseHelper.fail("请选择用户");
        }
        return ResponseHelper.ok("添加成功");
    }


    @PostMapping("/listSave")
    public ResponseBean<String> listSave(@RequestParam("entity") String entityName, @RequestParam(value = "id", required = false) String recordId, @RequestBody List<Map<String, Object>> dataMap) {
        String filter = String.format("plan_batch_id = '%s' ", recordId);
//        批量保存前清空
        System.err.println(filter);
//        List<EntityRecord> entityRecords = crudService.queryListRecord(entityName, filter, null, null, null, null);
//        if (ObjectUtil.isNotEmpty(entityRecords)) {
//            personYX.deleteRecord(entityName, filter);
//        }

        for (Map<String, Object> map : dataMap) {
            map.put("plan_batch_id", recordId);
            EntityHelper.clearOnlyUpdateByTriggerField(entityName, map);
        }
        personYX.saveRecordList(entityName, dataMap);
        return ResponseHelper.ok();
    }

    @DeleteMapping("/listDelete")
    public ResponseBean<String> listDelete(@RequestParam("entity") String entityName, @RequestParam(value = "id", required = false) String recordId) {
        String filter = String.format("plan_batch_id = '%s' ", recordId);
        System.err.println(filter);
        List<EntityRecord> entityRecords = crudService.queryListRecord(entityName, filter, null, null, null, null);
        if (ObjectUtil.isNotEmpty(entityRecords)) {
            personYX.deleteRecord(entityName, filter);
        }
        return ResponseHelper.ok();
    }

    @Autowired
    private OptionManagerService optionManagerService;

    //
    @GetMapping("/selectUser")
    public ResponseBean<List<Map<String, Object>>> selectUser(String id, String type,Integer police_type) {
        String filter = String.format("plan_batch_id = '%s' and other_type='%s'", id, type);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_plan_other_disabled", filter, null, null, null, null);
        List<Map<String, Object>> entityRecords1 = new ArrayList<>();
        for (EntityRecord entity : entityRecords) {
            EntityRecord entityRecord;
            ID userId = entity.getFieldValue("user_id");
            ID auxiliaryPolice = entity.getFieldValue("auxiliarypo_lice");
            if (1==police_type){
                entityRecord = crudService.queryById(userId);
            }else {
                entityRecord = crudService.queryById(auxiliaryPolice);
            }

            ID userDetail = entityRecord.getFieldValue("user_detail");
            Map<String, Object> stringObjectMap = crudService.queryMapById(userDetail);
            OptionModel option = (OptionModel) stringObjectMap.get("funds_establishment");
            stringObjectMap.put("other_type", entity.getFieldValue("other_type"));
            stringObjectMap.put("funds_establishment", option.getLabel());
            IDName idName = (IDName) stringObjectMap.get("unit_id");
            stringObjectMap.put("unit_name", idName.getName());
            entityRecords1.add(stringObjectMap);
        }

        return ResponseHelper.ok(entityRecords1);
    }

    @DeleteMapping("DeleteBatch")
    public ResponseBean<String> DeleteBatch(@RequestParam(value = "id", required = false) String recordId) {
        ID id = new ID(recordId);
        String[] entityName = {"Clothing_plan_item_ratio", "Clothing_plan_special_category", "Clothing_plan_other_disabled", "Clothing_plan_fund_standards"};
        crudService.deleteRecord(id);
        String filter = String.format("plan_batch_id = '%s' ", recordId);
        for (String s : entityName) {
            List<EntityRecord> entityRecords = crudService.queryListRecord(s, filter, null, null, null, null);
            if (ObjectUtil.isNotEmpty(entityRecords)) {
                personYX.deleteRecord(s, filter);
            }
        }
        return ResponseHelper.ok();
    }

    /**
     * 删除禁止申领经费编制或退休人员或警衔变动
     *
     * @param recordId
     * @param type
     * @return
     */

    @DeleteMapping("/DeleteDisabled")
    public ResponseBean<String> DeleteDisabled(@RequestParam(value = "id", required = false) String recordId, @RequestParam(value = "type", required = false) String type) {
        String filter = String.format("other_type = '%s' and plan_batch_id = '%s'", type, recordId);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_plan_other_disabled", filter, null, null, null, null);
        if (ObjectUtil.isNotEmpty(entityRecords)) {
            personYX.deleteRecord("Clothing_plan_other_disabled", filter);
        }
        return ResponseHelper.ok();
    }

    @GetMapping("/selectCateory")
    public ResponseBean<List<Map<String, Object>>> selectCateory() {
        String sql = "select * from t_Clothing_size_category where isdeleted = 0";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        for (Map<String, Object> map : maps) {
            String cCategoryTypeId = String.valueOf(map.get("clothing_size_categoryId"));
            String sql1 = String.format("select * from t_Clothing_category_directory where c_category_type_id = '%s' and isdeleted = 0", cCategoryTypeId);
            List<Map<String, Object>> maps1 = crudService.queryListBySql(sql1);
            map.put("cateoryList", maps1);
        }
        return ResponseHelper.ok(maps);
    }

    @GetMapping("/selectUnitByName")
    public ResponseBean<List<Map<String, Object>>> selectUnitByName(String name, String planBatchId) {

        String filter = String.format("select c_unit_name,unitid from t_unit where isdeleted =0 and c_unit_name like '%s'", "%%" + name + "%%");
        List<Map<String, Object>> maps = crudService.queryListBySql(filter);
        Map<String, String> idNameMap = maps.stream()
                .collect(Collectors.toMap(
                        map -> Optional.ofNullable(map.get("unitid")).map(Object::toString).orElse(""),
                        map -> Optional.ofNullable(map.get("c_unit_name")).map(Object::toString).orElse(""),
                        (existing, replacement) -> replacement
                ));
        List<String> keyList = new ArrayList<>(idNameMap.keySet());
        filter = String.format("SELECT * FROM t_Clothing_plan_fund_standards WHERE isdeleted=0 AND c_plan_batch_id='%s' AND LOWER(c_unit_id) IN ('%s')",
                planBatchId,
                keyList.stream().map(String::toLowerCase).collect(Collectors.joining("','")));
        List<Map<String, Object>> maps1 = crudService.queryListBySql(filter);
        for (Map<String, Object> map : maps1) {
            map.put("unitName", idNameMap.get(map.get("c_unit_id").toString()));
        }

        return ResponseHelper.ok(maps1);
    }


    @PostMapping("/selectOther")

    public ResponseBean<Map<String, Object>> selectOther(@RequestBody Map<String, Object> dataMap) {
        Map<String, Object> map = new HashMap<>();
        List<Map<String, Object>> entityRecords = new ArrayList<>();
        String type2 = dataMap.get("modelType").toString();   // 判断是哪个接口
        String otherId = dataMap.get("otherId").toString() != null ? dataMap.get("otherId").toString() : "";  //单位的id或品类的id
        String planBatchId = dataMap.get("planBatchId").toString();   //批次id
        String type = dataMap.get("setType").toString();   //是否是全部设定  是就选3

        //计划批次开始时间

        if (type2.equals("1")) {
            String police_type = dataMap.get("police_type").toString();
            List<String> exportTypeList = (List<String>) dataMap.get("exportTypeList");
            if (type.equals("1")) {
                String initialStartDateStr = (String) dataMap.get("InitialStartDate");

                String initiaReleaseEndDateStr = (String) dataMap.get("InitiaReleaseEndDate");  //计划批次结束时间
                //经费编制
                Date initialStartDate = DateUtil.parse(initialStartDateStr);
                Date initiaReleaseEndDate = DateUtil.parse(initiaReleaseEndDateStr);
                SelectAllDTO selectAllDTO = new SelectAllDTO();
                selectAllDTO.setPlanBatchId(planBatchId);
                selectAllDTO.setUnitId(otherId);
                selectAllDTO.setPolice_type(Integer.parseInt(police_type));
                selectAllDTO.setInitialStartDate(initialStartDate);
                selectAllDTO.setInitiaReleaseEndDate(initiaReleaseEndDate);
                if (ObjectUtil.isEmpty(exportTypeList)) {
                    map.put("data", entityRecords);
                    return ResponseHelper.ok(map);
                }
                selectAllDTO.setExportTypeList(exportTypeList);
                List<Map<String, Object>> maps = SelectUnit(selectAllDTO);
                map.put("data", maps);
                return ResponseHelper.ok(map);
            } else {
                List<Map<String, Object>> entityRecords1 = new ArrayList<>();
                String filter = String.format("plan_batch_id = '%s' ", planBatchId);
                List<EntityRecord> entityRecordsa = crudService.queryListRecord("Clothing_plan_distribute", filter, null, null, null);
                for (EntityRecord entityRecord : entityRecordsa) {
                    String unitId = entityRecord.getFieldValue("unit_id").toString();
                    filter = String.format("unit_id='%s' and funds_establishment in (%s)", unitId, String.join(",", exportTypeList));
                    ID unit = new ID(unitId);
                    EntityRecord unitRecord = crudService.queryById(unit);
                    List<EntityRecord> clothingFunds = crudService.queryListRecord(
                            "User_details",//用户详情表
                            filter,
                            null, null, null, null
                    );
                    Map<String, EntityRecord> aa = clothingFunds.stream().collect(Collectors.toMap(a -> a.id().getId(), EntityRecord -> EntityRecord));
                    List<String> keyList = new ArrayList<>(aa.keySet());

                    filter = String.format(" user_detail in ('%s')", String.join("','", keyList));
                    List<EntityRecord> Clothing_user = crudService.queryListRecord("Clothing_user", filter, null, null, null);
                    filter = String.format(" plan_batch_id = '%s'", planBatchId);
                    List<EntityRecord> asc = crudService.queryListRecord("Clothing_plan_other_disabled", filter, null, null, null);
                    List<String> idList = asc.stream()
                            .map(entity -> entity.getFieldValue("user_id").toString()) // 提取每个 EntityRecord 的 ID 并转换为 String
                            .collect(Collectors.toList());
                    for (EntityRecord entity : Clothing_user) {
                        Map<String, Object> stringObjectMap = new HashMap<>();
                        if (idList.contains(entity.id().getId())) {
                            stringObjectMap.put("applyFlag", true);
                        } else {
                            stringObjectMap.put("applyFlag", false);
                        }
                        stringObjectMap.put("user_detailsId", entity.id().getId());
                        stringObjectMap.put("user_name", aa.get(entity.getFieldValue("user_detail").toString()).getFieldValue("user_name"));
                        stringObjectMap.put("funds_establishment", aa.get(entity.getFieldValue("user_detail").toString()).getFieldValue("funds_establishment"));
                        stringObjectMap.put("unit_name", unitRecord.getName());
                        entityRecords1.add(stringObjectMap);
                    }

                }
                map.put("data", entityRecords1);
                return ResponseHelper.ok(map);
            }
        } else {
            String filter = String.format("select * from t_Clothing_plan_special_category where c_plan_batch_id = '%s'", planBatchId);
            List<Map<String, Object>> entityRecords1 = crudService.queryListBySql(filter);
            if (ObjectUtil.isNotEmpty(entityRecords1)) {
                entityRecords1.forEach(item -> {
                    String categoryId = item.get("c_category_id").toString();
                    EntityRecord entityRecord = crudService.queryById(new ID(categoryId));
                    item.put("category_name", entityRecord.getName());
                    item.put("category_id", categoryId);
                    Integer isGender = (Integer) item.get("c_is_gender");
                    Integer subscription = (Integer) item.get("c_subscription");
                    Integer report_number_type = (Integer) item.get("c_report_number_type");
                    if (1 == isGender) {
                        item.put("is_gender", true);
                    } else {
                        item.put("is_gender", false);
                    }
                    if (1 == subscription) {
                        item.put("subscription", true);
                    } else {
                        item.put("subscription", false);
                    }
                    if (1 == report_number_type) {
                        item.put("report_number_type", true);
                    } else {
                        item.put("report_number_type", false);
                    }
                });
                map.put("data", entityRecords1);
                return ResponseHelper.ok(map);
            }
            if (type.equals("1")) {
                EntityRecord entityRecord = crudService.queryById(new ID(otherId));
                if (ObjectUtil.isEmpty(entityRecord)) {
                    map.put("data", entityRecords);
                    return ResponseHelper.ok(map);
                }
                Integer clothing_category = entityRecord.getFieldValue("clothing_category");
                Integer climate_type = entityRecord.getFieldValue("climate_type");
                if (ObjectUtil.isEmpty(climate_type) || ObjectUtil.isEmpty(clothing_category)) {
                    map.put("data", entityRecords);
                    return ResponseHelper.ok(map);
                }
                filter = String.format("clothing_category = '%s' and climate_zone = '%s' ", clothing_category, climate_type);
                List<EntityRecord> entityRecordsa = crudService.queryListRecord(
                        "Clothing_supply_standard",
                        filter,
                        null,
                        null,
                        null
                );
                List<Map<String, Object>> entityRecords2 = new ArrayList<>();
                for (EntityRecord entityRecord1 : entityRecordsa) {
                    Map<String, Object> stringObjectMap = entityRecord1.getValuesMap();
                    stringObjectMap.put("plan_batch_id", planBatchId);
                    stringObjectMap.put("dept_id", otherId);
                    String category_id = entityRecord1.getFieldValue("category_id");
                    stringObjectMap.put("category_id", category_id);
                    ID categoryId = new ID(category_id);
                    EntityRecord cate = crudService.queryById(categoryId);
                    stringObjectMap.put("category_name", cate.getName());
                    stringObjectMap.put("is_gender", true);
                    stringObjectMap.put("subscription", true);
                    stringObjectMap.put("report_number_type", true);
                    entityRecords2.add(stringObjectMap);
                }
                map.put("data", entityRecords2);
                return ResponseHelper.ok(map);
            } else if (type.equals("2")) {

                filter = String.format("directory_id='%s'", otherId);
                EntityRecord entityRecord = crudService.queryOneRecord("Clothing_supply_standard", filter, null, null);
                if (ObjectUtil.isEmpty(entityRecord)) {

                    List<Map<String, Object>> entityRecordsq = new ArrayList<>();
                    map.put("data", entityRecordsq);
                    return ResponseHelper.ok(map);
                }
                Integer clothing_category = entityRecord.getFieldValue("clothing_category");
                Integer climate_zone = entityRecord.getFieldValue("climate_zone");
                if (ObjectUtil.isEmpty(clothing_category) || ObjectUtil.isEmpty(climate_zone)) {
                    map.put("data", entityRecords);
                    return ResponseHelper.ok(map);
                }
                filter = String.format("clothing_category = '%s' and climate_type = '%s' ", clothing_category, climate_zone);
                List<EntityRecord> entityRecordsa = crudService.queryListRecord(
                        "Unit",
                        filter,
                        null,
                        null,
                        null
                );
                List<Map<String, Object>> entityRecords3 = new ArrayList<>();
                StringBuilder unitName = new StringBuilder();
                for (EntityRecord entityRecord1 : entityRecordsa) {
                    Map<String, Object> stringObjectMap = entityRecord1.getValuesMap();
                    stringObjectMap.put("plan_batch_id", planBatchId);
                    stringObjectMap.put("dept_id", entityRecord1.id());
                    stringObjectMap.put("category_id", otherId);
                    ID categoryId = new ID(otherId);
                    EntityRecord cate = crudService.queryById(categoryId);
                    stringObjectMap.put("category_name", cate.getName());
                    stringObjectMap.put("is_gender", true);
                    stringObjectMap.put("subscription", true);
                    stringObjectMap.put("report_number_type", true);
                    entityRecords3.add(stringObjectMap);
                    unitName.append(entityRecord1.getName()).append(",");
                }
                map.put("data", entityRecords3);
                map.put("unitName", unitName.toString());
                return ResponseHelper.ok(map);
            } else {
                filter = String.format("plan_batch_id = '%s' and category_id='%s'", planBatchId, otherId);
                List<EntityRecord> entityRecordsa = crudService.queryListRecord("Clothing_plan_distribute", filter, null, null, null);
                for (EntityRecord entityRecord : entityRecordsa) {
                    Map<String, Object> stringObjectMap = new HashMap<>();
                    stringObjectMap.put("plan_batch_id", planBatchId);
                    stringObjectMap.put("dept_id", entityRecord.getFieldValue("unit_id"));
                    stringObjectMap.put("category_id", entityRecord.getFieldValue("category_id"));
                    ID categoryId = new ID(otherId);
                    EntityRecord cate = crudService.queryById(categoryId);
                    stringObjectMap.put("category_name", cate.getName());
                    stringObjectMap.put("is_gender", true);
                    stringObjectMap.put("subscription", true);
                    stringObjectMap.put("report_number_type", true);
                    entityRecords1.add(stringObjectMap);
                    map.put("data", entityRecords1);
                    return ResponseHelper.ok(map);
                }

            }

        }
        map.put("data", entityRecords);
        return ResponseHelper.ok(map);
    }
}


