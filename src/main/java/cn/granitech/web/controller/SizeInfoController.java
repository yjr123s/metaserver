package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.person.PersonYX;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.application.ServiceInfo;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/size")
public class SizeInfoController {
    @Autowired
    private CrudService crudService;
    @Autowired
    private PersonYX personYX;
    @Autowired
    private CallerContext callerContext;

    private static final String ENTITY_NAME = "Clothing_size_info";
    private static final String POLICE_TYPE_1 = "1";
    @Autowired
    private ServiceInfo serviceInfo;

    @PostMapping("/SaveSizeInfo")
    @Transactional
    public ResponseBean<String> SaveSizeInfo(@RequestBody Map<String, Object> dataMap) {
        try {
            String policeType = Optional.ofNullable(dataMap.get("police_type")).map(Object::toString).orElse("");
            String auxiliarypoLice = Optional.ofNullable(dataMap.get("auxiliarypo_lice")).map(Object::toString).orElse("");
            String personnelId = Optional.ofNullable(dataMap.get("personnel_id")).map(Object::toString).orElse("");
            String declaredSize = Optional.ofNullable(dataMap.get("declared_size")).map(Object::toString).orElse("");

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> categoryInfoList = (List<Map<String, Object>>) dataMap.get("category_info_id");

            if (categoryInfoList == null || categoryInfoList.isEmpty()) {
                return ResponseHelper.fail("分类信息为空");
            }

            for (Map<String, Object> categoryInfo : categoryInfoList) {
                processCategoryInfo(categoryInfo, dataMap, policeType, auxiliarypoLice, personnelId, declaredSize);
            }

            return ResponseHelper.ok("保存成功");
        } catch (Exception e) {
            // 可以引入日志框架如 logback 或 log4j
            e.printStackTrace();
            return ResponseHelper.fail("保存失败：" + e.getMessage());
        }
    }

    private void processCategoryInfo(Map<String, Object> categoryInfo,
                                     Map<String, Object> originalDataMap,
                                     String policeType,
                                     String auxiliarypoLice,
                                     String personnelId,
                                     String declaredSize) {
        boolean isSemicolon = Optional.ofNullable(categoryInfo.get("is_semicolon"))
                .map(val -> Boolean.parseBoolean(val.toString()))
                .orElse(false);

        String category = Optional.ofNullable(categoryInfo.get("category")).map(Object::toString).orElse("");
        String setUpId = Optional.ofNullable(categoryInfo.get("sizeUp_id")).map(Object::toString).orElse("");

        if (isSemicolon) {
            String setDownId = Optional.ofNullable(categoryInfo.get("sizeDown_id")).map(Object::toString).orElse("");
            Map<String, Object> sizeUp = Optional.ofNullable((Map<String, Object>) categoryInfo.get("sizeUp")).orElse(new HashMap<>());
            Map<String, Object> sizeDown = Optional.ofNullable((Map<String, Object>) categoryInfo.get("sizeDown")).orElse(new HashMap<>());

            String upId = Optional.ofNullable(sizeUp.get("id")).map(Object::toString).orElse("");
            String downId = Optional.ofNullable(sizeDown.get("id")).map(Object::toString).orElse("");

            saveRecord(ENTITY_NAME, upId, personnelId, auxiliarypoLice, category, declaredSize, setUpId, policeType);
            saveRecord(ENTITY_NAME, downId, personnelId, auxiliarypoLice, category, declaredSize, setDownId, policeType);
        } else {
            saveRecord(ENTITY_NAME, category, personnelId, auxiliarypoLice, category, declaredSize, setUpId, policeType);
        }
    }

    private void saveRecord(String entityName,
                            String id,
                            String personnelId,
                            String auxiliarypoLice,
                            String category,
                            String declaredSize,
                            String categoryId,
                            String policeType) {
        Map<String, Object> dataMap = new HashMap<>();
        String userIdentity = POLICE_TYPE_1.equals(policeType) ? id + personnelId : id + auxiliarypoLice;

        String condition = String.format("user_careory_one='%s'", userIdentity);
        personYX.deleteRecord(entityName, condition);

        dataMap.put("cateory_up", id);
        dataMap.put("category_info_id", categoryId);
        dataMap.put("category", category);
        dataMap.put("declared_size", declaredSize);
        dataMap.put("user_careory_one", userIdentity);
        dataMap.put("police_type", policeType);

        EntityRecord entityRecord;
        if (POLICE_TYPE_1.equals(policeType)) {
            dataMap.put("personnel_id", personnelId);
            entityRecord = crudService.queryRecordById(new ID(personnelId));
        } else {
            dataMap.put("auxiliarypo_lice", auxiliarypoLice);
            entityRecord = crudService.queryRecordById(new ID(auxiliarypoLice));
        }
        dataMap.put("unit_id", entityRecord.getFieldValue("unit_id").toString());
        dataMap.put("user_id", entityRecord.getFieldValue("user_id").toString());

        crudService.saveRecord(entityName, null, dataMap);
    }
    @GetMapping("/getLoggedInPersonModelInformation")
    public ResponseBean getLoggedInPersonModelInformation(){
        //获取登录用户信息
        String callerId = callerContext.getCallerId();
        String sql ="select a.%s as id,\n" +
                "       a.c_unit_id as unit_id,\n" +
                "       tud.c_user_name as user_name,\n" +
                "       tud.c_gender as gender\n" +
                "from %s a\n" +
                "left join t_user_details tud on a.c_user_detail=tud.user_detailsid and tud.isdeleted=0\n" +
                "where a.isdeleted=0 and a.c_user_id='%s'";
        //查询民警
        Map<String, Object> clothing_user = crudService.queryMapBySql(String.format(sql, "clothing_userid", "t_clothing_user", callerId));
        //查询辅警
        Map<String, Object> clothing_auxiliary = crudService.queryMapBySql(String.format(sql, "clothing_auxiliaryid", "t_clothing_auxiliary", callerId));

        //判断登录人是民警还是辅警
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isNotEmpty(clothing_user)){
            ResponseBean responseBean = getModelInformation(clothing_user.get("id").toString(), 1);
            resultMap.put("list", responseBean.getData());
            resultMap.put("unit_id", clothing_user.get("unit_id"));
            resultMap.put("user_name", clothing_user.get("user_name") );
            resultMap.put("gender", clothing_user.get("gender") );
            resultMap.put("police_force", 1 );
            resultMap.put("id", clothing_user.get("id"));

        }else if (CollUtil.isNotEmpty(clothing_auxiliary)){
            ResponseBean responseBean = getModelInformation(clothing_auxiliary.get("id").toString(), 2);
            resultMap.put("list", responseBean.getData());
            resultMap.put("unit_id", clothing_auxiliary.get("unit_id"));
            resultMap.put("user_name", clothing_auxiliary.get("user_name") );
            resultMap.put("gender", clothing_auxiliary.get("gender") );
            resultMap.put("police_force", 2 );
            resultMap.put("id", clothing_auxiliary.get("id"));
        }else {
            return null;
        }
        return ResponseHelper.ok(resultMap);
    }

    /**
     * 获取用户模型信息
     *
     * @param id
     * @return
     */
    @GetMapping("/getModelInformation/{id}")
    public ResponseBean getModelInformation(@PathVariable("id") String id, @RequestParam Integer policeType) {
        //查询用户着装标准和气候区
        StringBuilder entityName;
        StringBuilder entityId;
        StringBuilder fieldName;
        if (policeType == 1) {
            entityName = new StringBuilder("t_clothing_user");
            fieldName = new StringBuilder("c_personnel_id");
            entityId = new StringBuilder("clothing_userid");
        } else {
            entityName = new StringBuilder("t_clothing_auxiliary");
            fieldName = new StringBuilder("c_auxiliarypo_lice");
            entityId = new StringBuilder("clothing_auxiliaryid");
        }
        String userSql = "select  tud.c_gender as gender,\n" +
                "        tud.c_first_release_date as firstReleaseDate,\n" +
                "        tcr.c_is_high_police as isHighPolice,\n" +
                "        tud.c_clothing_classification as clothingClassification,\n" +
                "        tu.c_climate_type as climateType\n" +
                "       from " + entityName.toString() + " tcu\n" +
                "left join t_user_details tud on tcu.c_user_detail = tud.user_detailsid\n" +
                "left join t_clothing_police_rank tcr on tud.c_police_rank_level = tcr.clothing_police_rankid\n" +
                "left join t_unit tu on tud.c_unit_id = tu.unitid\n" +
                "where tcu." + entityId.toString() + " = '" + id + "' and" +
                " tcu.isdeleted=0 and tud.isdeleted=0 and tu.isdeleted=0 and tcr.isdeleted=0 ";

        Map<String, Object> userMap = crudService.queryMapBySql(userSql);

        //获取品类信息
        List<EntityRecord> clothingSizeCategoryList = getEntityRecords(userMap);
        if (CollUtil.isEmpty(clothingSizeCategoryList)) return null;

        List<EntityRecord> fatherCategoryList = clothingSizeCategoryList.stream()
                .filter(x -> x.getFieldValue("top_size_category") != null
                        && x.getFieldValue("bottom_size_category") != null
                        && x.getFieldValue("top_bottom_numbering").toString().equals("1")
                )
                .collect(Collectors.toList());
        List<Object> fatherCategoryId = fatherCategoryList.stream().map(x -> x.getFieldValue("clothing_size_categoryId")).collect(Collectors.toList());
        //获取子品类id
        List<String> sonCategoryIdList = new ArrayList<>();
        fatherCategoryList.stream().forEach(x -> {
            sonCategoryIdList.add(x.getFieldValue("top_size_category").toString());
            sonCategoryIdList.add(x.getFieldValue("bottom_size_category").toString());
        });

        String sql = "select\n" +
                "    tcsi.c_declared_size as declaredSize,\n" +
                "    tccd.c_category_details as categoryDetails\n" +
                "from t_clothing_size_info tcsi\n" +
                "left join t_clothing_size_category_info tccd on tccd.clothing_size_category_infoid = tcsi.c_category_info_id\n" +
                " where " + fieldName.toString() + "='" + id + "' and\n" +
                " tcsi.isdeleted=0 and tccd.isdeleted=0 and" +
                "    c_category='%s'\n" +
                "order by tcsi.modifiedon desc\n" +
                "limit 1;";
        String dictionarySql = "select c_category_details as label,clothing_size_category_infoid as value\n" +
                "from t_clothing_size_category_info\n" +
                "where mdclothing_size_categoryid='%s' and\n" +
                " isdeleted=0  " +
                "order by c_category_sort desc ";
        List<Map<String, Object>> resultList = new ArrayList<>();
        //筛选剩余父品类
        List<Object> singleProductId = clothingSizeCategoryList.stream().map(x -> x.getFieldValue("clothing_size_categoryId")).collect(Collectors.toList())
                .stream().filter(x -> !fatherCategoryId.contains(x)).distinct().collect(Collectors.toList());
        //处理单品数据
        if (CollUtil.isNotEmpty(singleProductId)) {

            singleProductId.forEach(x -> {
                Map<String, Object> map = crudService.queryMapBySql(String.format(sql, x));
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("id", x);
                clothingSizeCategoryList.forEach(y -> {
                    if (x.equals(y.getFieldValue("clothing_size_categoryId"))) {
                        resultMap.put("name", y.getFieldValue("category_name"));
                        resultMap.put("topBottomNumbering", y.getFieldValue("top_bottom_numbering"));
                    }
                });
                resultMap.put("topDressDeclaredSize", "");
                resultMap.put("topDressCategoryInfo", "");
                if (CollUtil.isNotEmpty(map)) {
                    resultMap.put("topDressDeclaredSize", map.get("declaredSize") != null ? map.get("declaredSize") : "");
                    resultMap.put("topDressCategoryInfo", map.get("categoryDetails") != null ? map.get("categoryDetails") : "");
                }
                resultMap.put("bottomDressDeclaredSize", "");
                resultMap.put("bottomDressCategoryInfo", "");

                //获取分类对应的可选值
                List<Map<String, Object>> dictionaryMapList = crudService.queryListBySql(String.format(dictionarySql, x));
                //去重
                List<Map<String, Object>> mapList = dictionaryMapList.stream().collect(Collectors.toMap(
                                k -> k.get("label").toString(),
                                k -> k,
                                (existing, replacement) -> existing

                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());
                resultMap.put("topDictionaryList", mapList);
                resultMap.put("bottomDictionaryList", null);
                resultList.add(resultMap);
            });
        }
        //处理有子类的数据
        if (CollUtil.isNotEmpty(fatherCategoryList)) {
            fatherCategoryList.forEach(x -> {
                Map<String, Object> topMap = crudService.queryMapBySql(String.format(sql, x.getFieldValue("top_size_category").toString()));
                List<Map<String, Object>> topDictionaryMapList = crudService.queryListBySql(String.format(dictionarySql, x.getFieldValue("top_size_category").toString()));
                Map<String, Object> bottomMap = crudService.queryMapBySql(String.format(sql, x.getFieldValue("bottom_size_category").toString()));
                List<Map<String, Object>> bottomDictionaryMapList = crudService.queryListBySql(String.format(dictionarySql, x.getFieldValue("bottom_size_category").toString()));

                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("id", x.getFieldValue("clothing_size_categoryId").toString());
                resultMap.put("name", x.getFieldValue("category_name"));
                resultMap.put("topDressDeclaredSize", "");
                resultMap.put("topDressCategoryInfo", "");
                resultMap.put("bottomDressDeclaredSize", "");
                resultMap.put("bottomDressCategoryInfo", "");
                resultMap.put("topBottomNumbering", x.getFieldValue("top_bottom_numbering"));

                if (CollUtil.isNotEmpty(topMap)) {
                    resultMap.put("bottomDressDeclaredSize", bottomMap.get("declaredSize") != null ? bottomMap.get("declaredSize") : "");
                    resultMap.put("bottomDressCategoryInfo", bottomMap.get("categoryDetails") != null ? bottomMap.get("categoryInfoId") : "");
                }


                if (CollUtil.isNotEmpty(bottomMap)) {
                    resultMap.put("topDressDeclaredSize", topMap.get("declaredSize") != null ? topMap.get("declaredSize") : "");
                    resultMap.put("topDressCategoryInfo", topMap.get("categoryDetails") != null ? topMap.get("categoryInfoId") : "");
                }
                //去重
                List<Map<String, Object>> topMapList = topDictionaryMapList.stream().collect(Collectors.toMap(
                                k -> k.get("label").toString(),
                                k -> k,
                                (existing, replacement) -> existing

                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());

                List<Map<String, Object>> bottomMapList = bottomDictionaryMapList.stream().collect(Collectors.toMap(
                                k -> k.get("label").toString(),
                                k -> k,
                                (existing, replacement) -> existing

                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());

                resultMap.put("topDictionaryList", topMapList);
                resultMap.put("bottomDictionaryList", bottomMapList);

                resultList.add(resultMap);

            });
        }
        return ResponseHelper.ok(resultList);
    }

    private List<EntityRecord> getEntityRecords(Map<String, Object> userMap) {
        if (CollUtil.isEmpty(userMap)) return null;
        Integer clothingClassification = Integer.valueOf(userMap.get("clothingClassification").toString());//着装标准
        Integer climateType = Integer.valueOf(userMap.get("climateType").toString());//气候区
        Integer isHighPolice = Integer.valueOf(userMap.get("isHighPolice").toString());//是否高警
        Integer gender = Integer.valueOf(userMap.get("gender").toString());// 性别
        String firstReleaseDate = userMap.get("firstReleaseDate").toString();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(firstReleaseDate, formatter);
        int year = localDate.getYear();


        //查询品种目录
        String categorySql = String.format("select tccd.c_category_type_id as categoryTypeId\n" +
                "from t_clothing_supply_standard tcss\n" +
                "left join t_clothing_category_directory tccd on tcss.c_directory_id = tccd.clothing_category_directoryid\n" +
                "where c_climate_zone=%s and c_clothing_category=%s and tcss.isdeleted=0 and tccd.isdeleted=0", climateType, clothingClassification);
        //根据性别、年限、是否高警进行判断
        if (gender == 1 && isHighPolice == 1 && year == DateUtil.year(new Date()))
            categorySql += " and tcss.c_male_new_senior_standard!=0";
        if (gender == 2 && isHighPolice == 1 && year == DateUtil.year(new Date()))
            categorySql += " and tcss.c_female_new_senior_standard!=0";
        if (gender == 1 && isHighPolice == 1 && year != DateUtil.year(new Date()))
            categorySql += " and tcss.c_male_senior_standard!=0";
        if (gender == 2 && isHighPolice == 1 && year != DateUtil.year(new Date()))
            categorySql += " and tcss.c_female_senior_standard!=0";
        if (gender == 1 && isHighPolice == 0 && year == DateUtil.year(new Date()))
            categorySql += " and tcss.c_male_new_standard!=0";
        if (gender == 2 && isHighPolice == 0 && year == DateUtil.year(new Date()))
            categorySql += " and tcss.c_female_new_standard!=0";
        if (gender == 1 && isHighPolice == 0 && year != DateUtil.year(new Date()))
            categorySql += " and tcss.c_male_standard!=0";
        if (gender == 2 && isHighPolice == 0 && year != DateUtil.year(new Date()))
            categorySql += " and tcss.c_female_standard!=0";


        List<Map<String, Object>> categoryList = crudService.queryListBySql(categorySql);
        List<String> categoryTypeIdList = categoryList.stream().filter(x -> x.get("categoryTypeId") != null).map(x -> x.get("categoryTypeId").toString()).collect(Collectors.toList());

        //获取品类详细数据
        String condition = String.format("clothing_size_categoryId in ('%s')", String.join("','", categoryTypeIdList));

        List<EntityRecord> clothingSizeCategoryList = crudService.queryListRecord("Clothing_size_category", condition, null, null, null);
        return clothingSizeCategoryList;
    }

    /**
     * 修改型号信息
     *
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/updateModelInformation")
    public ResponseBean updateModelInformation(@RequestBody Map<String, Object> data) {
        ID callerID = callerContext.getCallerID();

        String personnelId = data.get("personnelId").toString();//人员id
        Integer policeClassification = Integer.valueOf(data.get("policeClassification").toString());//警种
        Integer gender = Integer.valueOf(data.get("gender").toString());//性别
        String unitId = data.get("unitId").toString();//单位id
        String remark = data.get("remarks").toString();//申请原因
        if (data.get("data")==null){
            throw new RuntimeException("请添加要修改的号型");
        }
        List<Map<String, Object>> dataMapList = (List<Map<String, Object>>) data.get("data");
//        if (true){
//            throw new RuntimeException("未登录");
//        }

        //判断是否有已有的修改单
        String filter ="%s='%s' and modify_status!=3";
        if (policeClassification==1){
            EntityRecord Personnel_size_modify = crudService.queryOneRecord("Personnel_size_modify",
                    String.format(filter, "personnel_id", personnelId),
                    null, null);
            if (ObjectUtil.isNotEmpty(Personnel_size_modify)){
                throw new RuntimeException("存在未审核完成的修改申报");
            }
        }else {
            EntityRecord Personnel_size_modify = crudService.queryOneRecord("Personnel_size_modify",
                    String.format(filter, "auxiliarypo_lice", personnelId),
                    null, null);
            if (ObjectUtil.isNotEmpty(Personnel_size_modify)){
                throw new RuntimeException("存在未审核完成的修改申报");
            }

        }
        //创建修改单
        EntityRecord modifyRecord = crudService.newRecord("Personnel_size_modify");
        if (policeClassification==1)modifyRecord.setFieldValue("personnel_id", personnelId);
        if (policeClassification==2)modifyRecord.setFieldValue("auxiliarypo_lice", personnelId);
        modifyRecord.setFieldValue("modify_status", 1);
        modifyRecord.setFieldValue("gender", gender);
        modifyRecord.setFieldValue("police_type", policeClassification);
        modifyRecord.setFieldValue("remarks", remark);
        modifyRecord.setFieldValue("unit_id", unitId);
        ID modifyRecordId = crudService.saveOrUpdateRecord(null, modifyRecord);

        for (Map<String, Object> dataMap : dataMapList) {
            String clothingSizeCategoryId = dataMap.get("clothingSizeCategoryId").toString();//分类id
            String topDressCategoryInfo = dataMap.get("topDressCategoryInfo").toString();//上装型号
            String bottomDressCategoryInfo = dataMap.get("bottomDressCategoryInfo").toString();//下装型号
            boolean topBottomNumbering = (boolean) dataMap.get("topBottomNumbering");//是否分上下装

            //添加明细数据

            String filter1= policeClassification==1?"c_personnel_id='%s' and c_category='%s'":"c_auxiliarypo_lice='%s' and c_category='%s'";
            String sql = "select clothing_size_infoid as clothing_size_infoid,\n" +
                    "       c_category_info_id as c_category_info_id,\n" +
                    "       c_declared_size as c_declared_size\n" +
                    "from t_clothing_size_info\n" +
                    "where isdeleted=0 and "+filter1;
            if (topBottomNumbering) {
                //分上下装
                EntityRecord entityRecord = crudService.queryById(new ID(clothingSizeCategoryId), "top_size_category", "bottom_size_category");
                Map<String, String> sizeCategoryMap = new HashMap<>();
                String topSizeCategory = entityRecord.getFieldValue("top_size_category") != null ? entityRecord.getFieldValue("top_size_category").toString() : null;
                String bottomSizeCategory = entityRecord.getFieldValue("bottom_size_category") != null ? entityRecord.getFieldValue("bottom_size_category").toString() : null;
                if (StrUtil.isNotBlank(topSizeCategory)) sizeCategoryMap.put("top_size_category", topSizeCategory);
                if (StrUtil.isNotBlank(bottomSizeCategory))
                    sizeCategoryMap.put("bottom_size_category", bottomSizeCategory);
                if (StrUtil.isBlank(topSizeCategory) && StrUtil.isBlank(bottomSizeCategory)) {
                    sizeCategoryMap.put("top_size_category", clothingSizeCategoryId);
                }
                sizeCategoryMap.forEach((k, v) -> {
                    String modify_category_info_id = k.equals("top_size_category")?topDressCategoryInfo:bottomDressCategoryInfo;
                    Map<String, Object> clothing_size_info = crudService.queryMapBySql(String.format(sql, personnelId, v));
                    if (clothing_size_info!=null && clothing_size_info.get("clothing_size_infoid")!=null){
                        EntityRecord personnel_size_modify_info = crudService.newRecord("Personnel_size_modify_info");
                        personnel_size_modify_info.setFieldValue("mdPersonnel_size_modifyId", modifyRecordId);
                        personnel_size_modify_info.setFieldValue("category",v);
                        personnel_size_modify_info.setFieldValue("clothing_size_infoid", clothing_size_info.get("clothing_size_infoid"));
                        personnel_size_modify_info.setFieldValue("declared_size", clothing_size_info.get("c_declared_size"));
                        personnel_size_modify_info.setFieldValue("category_info_id", clothing_size_info.get("c_category_info_id"));
                        personnel_size_modify_info.setFieldValue("modify_category_info_id", modify_category_info_id);
                        crudService.saveOrUpdateRecord(null, personnel_size_modify_info);
                    }

                });

            } else {
                //不分上下装
                Map<String, Object> clothing_size_info = crudService.queryMapBySql(String.format(sql, personnelId, clothingSizeCategoryId));
                if (clothing_size_info!=null && clothing_size_info.get("clothing_size_infoid")!=null){
                    EntityRecord personnel_size_modify_info = crudService.newRecord("Personnel_size_modify_info");
                    personnel_size_modify_info.setFieldValue("mdPersonnel_size_modifyId", modifyRecordId);
                    personnel_size_modify_info.setFieldValue("category",clothingSizeCategoryId);
                    personnel_size_modify_info.setFieldValue("clothing_size_infoid", clothing_size_info.get("clothing_size_infoid"));
                    personnel_size_modify_info.setFieldValue("declared_size", clothing_size_info.get("c_declared_size"));
                    personnel_size_modify_info.setFieldValue("category_info_id", clothing_size_info.get("c_category_info_id"));
                    personnel_size_modify_info.setFieldValue("modify_category_info_id", topDressCategoryInfo);
                    crudService.saveOrUpdateRecord(null, personnel_size_modify_info);
                }


            }


        }
        return ResponseHelper.ok();

    }

    /**
     * @param unitId               单位id
     * @param callerID             调用者id
     * @param sizeCategory         分类id
     * @param dressCategoryInfo    号型id
     * @param policeClassification 1:民警 2:辅警
     * @param personnelId          人员id
     * @return
     */
    private @NotNull EntityRecord getEntityRecord(String unitId, ID callerID, String sizeCategory, String dressCategoryInfo, Integer policeClassification, String personnelId) {
        EntityRecord entityRecord1 = crudService.newRecord("Clothing_size_info");
        entityRecord1.setFieldValue("unit_id", unitId);
        entityRecord1.setFieldValue("user_id", callerID.toString());
        entityRecord1.setFieldValue("category", sizeCategory);
        entityRecord1.setFieldValue("declared_size", null);
        entityRecord1.setFieldValue("user_careory_one", "0002506" + "-" + RandomUtil.randomString("0123456789abcdef", 32) + "-" + RandomUtil.randomString("0123456789abcdef", 32));
        entityRecord1.setFieldValue("category_info_id", dressCategoryInfo);
        entityRecord1.setFieldValue("police_type", policeClassification);
        if (policeClassification == 1) {
            entityRecord1.setFieldValue("personnel_id", personnelId);
        } else {
            entityRecord1.setFieldValue("auxiliarypo_lice", personnelId);
        }
        return entityRecord1;
    }


    /**
     * 刷新人员型号信息
     *
     * @return
     */
    @GetMapping("/renovateSizeInfo")
    public ResponseBean renovateSizeInfo() {

        ID callerID = callerContext.getCallerID();
        String sizeCategorySql = "select clothing_size_categoryid\n" +
                "from t_clothing_size_category\n" +
                "where isdeleted = 0\n" +
                "and c_top_bottom_numbering=0";
        List<Map<String, Object>> sizeCategoryIdMapList = crudService.queryListBySql(sizeCategorySql);
        if (CollUtil.isEmpty(sizeCategoryIdMapList)) return ResponseHelper.ok();

        List<String> sizeCategoryIdList = sizeCategoryIdMapList.stream()
                .filter(x -> x.get("clothing_size_categoryid") != null)
                .map(x -> x.get("clothing_size_categoryid").toString())
                .collect(Collectors.toList());
        //遍历分类获取对应的供应标准
        int count = 1;
        int size = sizeCategoryIdList.size();
        for (String sizeCategoryId : sizeCategoryIdList) {
            System.out.println("正在处理第" + count + "个分类，总数为" + size);
            String supplyStandardSql = "select tcss.c_male_standard,\n" +
                    "       tcss.c_female_standard,\n" +
                    "       tcss.c_male_senior_standard,\n" +
                    "       tcss.c_female_senior_standard,\n" +
                    "       tcss.c_male_new_standard,\n" +
                    "       tcss.c_female_new_standard,\n" +
                    "       tcss.c_male_new_senior_standard,\n" +
                    "       tcss.c_female_new_senior_standard,\n" +
                    "       tcss.c_climate_zone\n" +
                    "from t_clothing_supply_standard tcss\n" +
                    "left join t_clothing_category_directory tccd on tcss.c_directory_id = tccd.clothing_category_directoryid\n" +
                    "where tcss.isdeleted = 0 and tccd.isdeleted = 0\n" +
                    "and tccd.c_category_type_id='" + sizeCategoryId + "'";
            List<Map<String, Object>> supplyStandardMapList = crudService.queryListBySql(supplyStandardSql);

            //变量供应标准获取对应的人员
            if (CollUtil.isEmpty(supplyStandardMapList)) continue;
            int count1 = 1;
            int size1 = supplyStandardMapList.size();
            for (Map<String, Object> supplyStandardMap : supplyStandardMapList) {
                System.out.println("正在处理第" + count1 + "个供应标准，总数为" + size1);
                //基础sql
                String baseSql = "select tud.c_unit_id as unitId,\n" +
                        "       tcu.%s as userId\n" +
                        "from t_user_details tud\n" +
                        "left join t_clothing_police_rank tcp on tud.c_police_rank_level = tcp.clothing_police_rankid\n" +
                        "left join t_unit tu on tud.c_unit_id = tu.unitid\n" +
                        "left join %s tcu on tud.user_detailsid = tcu.c_user_detail\n" +
                        "where tud.isdeleted = 0 and tu.isdeleted = 0 and tcp.isdeleted = 0 and tcu.isdeleted = 0\n" +
                        " and not exists(select 1 from t_clothing_size_info tcsi  where tcsi.%s=tcu.%s and tcsi.c_category='%s' and tcsi.isdeleted=0)\n" +
                        " and tu.c_climate_type = " + supplyStandardMap.get("c_climate_zone") + "\n";

                //根据条件添加过滤条件
                Integer maleStandard = supplyStandardMap.get("c_male_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_male_standard").toString()) : 0;
                Integer femaleStandard = supplyStandardMap.get("c_female_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_female_standard").toString()) : 0;
                Integer maleSeniorStandard = supplyStandardMap.get("c_male_senior_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_male_senior_standard").toString()) : 0;
                Integer femaleSeniorStandard = supplyStandardMap.get("c_female_senior_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_female_senior_standard").toString()) : 0;
                Integer maleNewStandard = supplyStandardMap.get("c_male_new_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_male_new_standard").toString()) : 0;
                Integer femaleNewStandard = supplyStandardMap.get("c_female_new_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_female_new_standard").toString()) : 0;
                Integer maleNewSeniorStandard = supplyStandardMap.get("c_male_new_senior_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_male_new_senior_standard").toString()) : 0;
                Integer femaleNewSeniorStandard = supplyStandardMap.get("c_female_new_senior_standard") != null ? Integer.valueOf(supplyStandardMap.get("c_female_new_senior_standard").toString()) : 0;

//                if (maleStandard==1||femaleStandard==1) {
//                    if (maleStandard==1)baseSql+=" and tud.c_gender = 1";
//                    if (femaleStandard==1)baseSql+=" and tud.c_gender = 2";
//                }else if (maleSeniorStandard==1||femaleSeniorStandard==1){
//                    if (maleSeniorStandard==1)baseSql+=" and tud.c_gender = 1 and tcp.c_is_high_police=1";
//                    if (femaleSeniorStandard==1)baseSql+=" and tud.c_gender = 2 and tcp.c_is_high_police=1";
//                }else if (maleNewStandard==1||femaleNewStandard==1){
//                    if (maleNewStandard==1)baseSql+=" and tud.c_gender = 1 and tud.c_first_release_date>'"+now+"'";
//                    if (femaleNewStandard==1)baseSql+=" and tud.c_gender = 2 and tud.c_first_release_date>'"+now+"'";
//                }else if (maleNewSeniorStandard==1||femaleNewSeniorStandard==1){
//                    if (maleNewSeniorStandard==1)baseSql+=" and tud.c_gender = 1 and tcp.c_is_high_police=1 and tud.c_first_release_date>'"+now+"'";
//                    if (femaleNewSeniorStandard==1)baseSql+=" and tud.c_gender = 2 and tcp.c_is_high_police=1 and tud.c_first_release_date'"+now+"'";
//                }
                // 定义性别条件列表（分别收集男性和女性的子条件，每个子条件用括号包裹增强可读性）
                List<String> maleConditions = new ArrayList<>();
                List<String> femaleConditions = new ArrayList<>();
                String now = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                // 1. 处理男性条件（每个子条件用()包裹，明确逻辑边界）
                if (maleStandard != 0) {
                    // 男性普通：仅性别为男
                    maleConditions.add("(tud.c_gender = 1)");
                }
                if (maleSeniorStandard != 0) {
                    // 男性高警：性别男 + 高级警官
                    maleConditions.add("(tud.c_gender = 1 and tcp.c_is_high_police = 1)");
                }
                if (maleNewStandard != 0) {
                    // 男性新警：性别男 + 新入职
                    maleConditions.add("(tud.c_gender = 1 and tud.c_first_release_date > '" + now + "')");
                }
                if (maleNewSeniorStandard != 0) {
                    // 男性高新警：性别男 + 高级警官 + 新入职
                    maleConditions.add("(tud.c_gender = 1 and tcp.c_is_high_police = 1 and tud.c_first_release_date > '" + now + "')");
                }

                // 2. 处理女性条件（同上，每个子条件用()包裹）
                if (femaleStandard != 0) {
                    // 女性普通：仅性别为女
                    femaleConditions.add("(tud.c_gender = 2)");
                }
                if (femaleSeniorStandard != 0) {
                    // 女性高警：性别女 + 高级警官
                    femaleConditions.add("(tud.c_gender = 2 and tcp.c_is_high_police = 1)");
                }
                if (femaleNewStandard != 0) {
                    // 女性新警：性别女 + 新入职
                    femaleConditions.add("(tud.c_gender = 2 and tud.c_first_release_date > '" + now + "')");
                }
                if (femaleNewSeniorStandard != 0) {
                    // 女性高新警：性别女 + 高级警官 + 新入职
                    femaleConditions.add("(tud.c_gender = 2 and tcp.c_is_high_police = 1 and tud.c_first_release_date > '" + now + "')");
                }

                // 3. 组合性别条件（保持逻辑严谨性）
                List<String> genderGroupConditions = new ArrayList<>();
                // 男性条件组：所有男性子条件用OR连接，整体用()包裹
                if (!maleConditions.isEmpty()) {
                    String maleGroup = "(" + String.join(" or ", maleConditions) + ")";
                    genderGroupConditions.add(maleGroup);
                }
                // 女性条件组：所有女性子条件用OR连接，整体用()包裹
                if (!femaleConditions.isEmpty()) {
                    String femaleGroup = "(" + String.join(" or ", femaleConditions) + ")";
                    genderGroupConditions.add(femaleGroup);
                }

                // 4. 将性别组条件添加到基础SQL（整体用()包裹，与基础条件用AND连接）
                if (!genderGroupConditions.isEmpty()) {
                    String allGenderConditions = " and (" + String.join(" or ", genderGroupConditions) + ")";
                    baseSql += allGenderConditions;
                }

                List<Map<String, Object>> policeList = crudService.queryListBySql(String.format(baseSql, "clothing_userid", "t_clothing_user", "c_personnel_id", "clothing_userid", sizeCategoryId));

                //添加民警信息
                int count2 = 1;
                int size2 = policeList.size();
                if (CollUtil.isEmpty(policeList)) continue;
                for (Map<String, Object> policeMap : policeList) {
                    System.out.println("正在处理第" + count2 + "个民警，总数为" + size2);
                    if (policeMap.get("unitId") == null) continue;
                    if (policeMap.get("userId") == null) continue;
                    String userId = policeMap.get("userId").toString();
                    String unitId = policeMap.get("unitId").toString();


                    EntityRecord entityRecord = getEntityRecord(unitId, callerID, sizeCategoryId, null, 1, userId);
                    crudService.saveOrUpdateRecord(null, entityRecord);
                    count2++;
                }

                List<Map<String, Object>> auxiliaryList = crudService.queryListBySql(String.format(baseSql, "clothing_auxiliaryid", "t_clothing_auxiliary", "c_auxiliarypo_lice", "clothing_auxiliaryid", sizeCategoryId));
                //添加辅警信息
                if (CollUtil.isEmpty(auxiliaryList)) continue;
                int count3 = 1;
                int size3 = auxiliaryList.size();
                for (Map<String, Object> auxiliaryMap : auxiliaryList) {
                    System.out.println("正在处理第" + count3 + "个辅警，总数为" + size3);
                    if (auxiliaryMap.get("unitId") == null) continue;
                    if (auxiliaryMap.get("userId") == null) continue;
                    String userId = auxiliaryMap.get("userId").toString();
                    String unitId = auxiliaryMap.get("unitId").toString();


                    EntityRecord entityRecord = getEntityRecord(unitId, callerID, sizeCategoryId, null, 2, userId);
                    crudService.saveOrUpdateRecord(null, entityRecord);
                    count3++;

                }
                count1++;
            }
            count++;
        }

        return ResponseHelper.ok();
    }


    /**
     * 获取型号不全人员
     *
     * @return
     */
    @GetMapping("/getIncompleteModelPersonnel")
    public ResponseBean getIncompleteModelPersonnel(String name, Integer policeType, Integer pageNo, Integer pageSize) {
        String SizeInfoSql = "select\n" +
                "tcu.c_user_detail\n" +
                "from t_clothing_size_info tcsi\n" +
                "left join %s tcu on tcsi.%s = tcu.%s\n" +
                "where tcsi.c_category_info_id isnull\n" +
                "  and tcsi.isdeleted = 0 and tcu.isdeleted = 0\n" +
                "group by tcsi.%s, tcu.c_user_detail";

        List<String> personnelIdList = null;
        List<String> auxiliarypoLiceList = null;
        if (policeType == null) {
            List<Map<String, Object>> list = crudService.queryListBySql(String.format(SizeInfoSql, "t_clothing_user", "c_personnel_id", "clothing_userid", "c_personnel_id"));
            personnelIdList = list.stream().filter(item -> item.get("c_user_detail") != null).map(item -> item.get("c_user_detail").toString()).collect(Collectors.toList());

            List<Map<String, Object>> list1 = crudService.queryListBySql(String.format(SizeInfoSql, "t_clothing_auxiliary", "c_auxiliarypo_lice", "clothing_auxiliaryid", "c_auxiliarypo_lice"));
            auxiliarypoLiceList = list1.stream().filter(item -> item.get("c_user_detail") != null).map(item -> item.get("c_user_detail").toString()).collect(Collectors.toList());
            if (auxiliarypoLiceList == null && personnelIdList == null) {
                return ResponseHelper.ok();
            }
        } else if (policeType == 1) {
            List<Map<String, Object>> list = crudService.queryListBySql(String.format(SizeInfoSql, "t_clothing_user", "c_personnel_id", "clothing_userid", "c_personnel_id"));
            personnelIdList = list.stream().filter(item -> item.get("c_user_detail") != null).map(item -> item.get("c_user_detail").toString()).collect(Collectors.toList());
            auxiliarypoLiceList = new ArrayList<>();
            if (personnelIdList == null) {
                return ResponseHelper.ok();
            }

        } else {
            List<Map<String, Object>> list1 = crudService.queryListBySql(String.format(SizeInfoSql, "t_clothing_auxiliary", "c_auxiliarypo_lice", "clothing_auxiliaryid", "c_auxiliarypo_lice"));
            auxiliarypoLiceList = list1.stream().filter(item -> item.get("c_user_detail") != null).map(item -> item.get("c_user_detail").toString()).collect(Collectors.toList());
            personnelIdList = new ArrayList<>();
            if (auxiliarypoLiceList == null) {
                return ResponseHelper.ok();
            }

        }

        List<String> idList = Stream.concat(personnelIdList.stream(), auxiliarypoLiceList.stream()).collect(Collectors.toList());


        //基础sql
        String baseSql = "from t_user_details tud\n" +
                "         left join t_unit tu on tud.c_unit_id = tu.unitid\n" +
                "         left join t_clothing_police_rank tcpr on tcpr.clothing_police_rankid = tud.c_police_rank_level\n" +
                "where tud.isdeleted=0\n" +
                "  and tu.isdeleted=0\n" +
                "  and tcpr.isdeleted=0\n" +
                String.format(" and tud.user_detailsid in ('%s')\n", String.join("','", idList));
        if (StrUtil.isNotBlank(name)) baseSql += String.format(" and tud.c_user_name like '%%%s%%'\n", name);
        String countSql = "select count(*)\n" + baseSql;
        int i = (pageNo - 1) * pageSize;
        String sql = "select tud.user_detailsid as userId,\n" +
                "       tud.c_user_name as userName,\n" +
                "       tud.c_gender as gender,\n" +
                "       tud.c_unit_id as unitId,\n" +
                "       tud.c_identity_card as identityCard,\n" +
                "       tud.c_police_number as policeNumber,\n" +
                "       tu.c_unit_name as unitName,\n" +
                "       tcpr.c_rank_name as rankName\n" +

                baseSql +
                "limit " + pageSize + " offset " + i;
        Map<String, Object> countMap = crudService.queryMapBySql(countSql);
        List<Map<String, Object>> listMap = crudService.queryListBySql(sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> map : listMap) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("userId", map.get("userId"));
            resultMap.put("userName", map.get("userName"));
            resultMap.put("gender", map.get("gender"));
            resultMap.put("unitId", map.get("unitId"));
            resultMap.put("unitName", map.get("unitName"));
            resultMap.put("identityCard", map.get("identityCard"));
            resultMap.put("policeNumber", map.get("policeNumber"));
            resultMap.put("rankName", map.get("rankName"));

            //获取警种
            if (policeType == null) {
                String clothingUserSql = "select count(*) as count from t_clothing_user tcu\n" +
                        "where tcu.isdeleted = 0\n" +
                        "and tcu.c_user_detail = '%s'";
                Map<String, Object> clothingUserMap = crudService.queryMapBySql(String.format(clothingUserSql, map.get("userId")));
                if (Integer.parseInt(clothingUserMap.get("count").toString()) > 0) {
                    resultMap.put("policeType", 1);
                } else {
                    resultMap.put("policeType", 2);
                }
            } else {
                resultMap.put("policeType", policeType);
            }
            resultList.add(resultMap);
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count") != null ? countMap.get("count") : 0);
        resultMap.put("pageNo", pageNo);
        resultMap.put("pageSize", pageSize);
        resultMap.put("resultList", resultList);


        return ResponseHelper.ok(resultMap);
    }

    /**
     * 不全人员获取用户模型信息
     *
     * @param id
     * @return
     */
    @GetMapping("/getPartialModelInformation/{id}")
    public ResponseBean getPartialModelInformation(@PathVariable("id") String id, @RequestParam Integer policeType) {
        String sql = "select %s as userId\n" +
                "from %s\n" +
                "where isdeleted = 0\n" +
                "and c_user_detail = '%s'";

        if (policeType == 1) {
            Map<String, Object> map = crudService.queryMapBySql(String.format(sql, "clothing_userid", "t_clothing_user", id));
            if (map == null || map.get("userId") == null) return ResponseHelper.ok();
            return getModelInformation(map.get("userId").toString(), policeType);
        } else {
            Map<String, Object> map = crudService.queryMapBySql(String.format(sql, "clothing_auxiliaryid", "t_clothing_auxiliary", id));
            if (map == null || map.get("userId") == null) return ResponseHelper.ok();
            return getModelInformation(map.get("userId").toString(), policeType);

        }

    }

    /**
     * 不全人员修改型号信息
     *
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/updatePartialModelInformation")
    public ResponseBean updatePartialModelInformation(@RequestBody Map<String, Object> data) {
        String sql = "select %s as userId\n" +
                "from %s\n" +
                "where isdeleted = 0\n" +
                "and c_user_detail = '%s'";
        String personnelId = data.get("personnelId").toString();//人员id
        Integer policeClassification = Integer.valueOf(data.get("policeClassification").toString());//警种


        if (policeClassification == 1) {
            Map<String, Object> map = crudService.queryMapBySql(String.format(sql, "clothing_userid", "t_clothing_user", personnelId));
            if (map == null || map.get("userId") == null) return ResponseHelper.ok();
            data.put("personnelId", map.get("userId"));
        } else {
            Map<String, Object> map = crudService.queryMapBySql(String.format(sql, "clothing_auxiliaryid", "t_clothing_auxiliary", personnelId));
            if (map == null || map.get("userId") == null) return ResponseHelper.ok();
            data.put("personnelId", map.get("userId"));

        }


        return directupdateModelInformation(data);
    }

    /**
     * 修改型号信息
     *
     * @return
     */
    private ResponseBean directupdateModelInformation( Map<String, Object> data) {
        ID callerID = callerContext.getCallerID();
        String personnelId = data.get("personnelId").toString();//人员id
        Integer policeClassification = Integer.valueOf(data.get("policeClassification").toString());//警种
        String unitId = data.get("unitId").toString();//单位id
        if (data.get("data")==null){
            throw new RuntimeException("请添加要修改的号型");
        }

        List<Map<String, Object>> dataMapList = (List<Map<String, Object>>) data.get("data");
        for (Map<String, Object> dataMap : dataMapList) {
            String clothingSizeCategoryId = dataMap.get("clothingSizeCategoryId").toString();//分类id
            String topDressCategoryInfo = dataMap.get("topDressCategoryInfo").toString();//上装型号
            String bottomDressCategoryInfo = dataMap.get("bottomDressCategoryInfo").toString();//下装型号
            boolean topBottomNumbering = (boolean) dataMap.get("topBottomNumbering");//是否分上下装


            if (topBottomNumbering) {
                //分上下装
                EntityRecord entityRecord = crudService.queryById(new ID(clothingSizeCategoryId), "top_size_category", "bottom_size_category");
                Map<String, String> sizeCategoryMap = new HashMap<>();
                String topSizeCategory = entityRecord.getFieldValue("top_size_category") != null ? entityRecord.getFieldValue("top_size_category").toString() : null;
                String bottomSizeCategory = entityRecord.getFieldValue("bottom_size_category") != null ? entityRecord.getFieldValue("bottom_size_category").toString() : null;
                if (StrUtil.isNotBlank(topSizeCategory)) sizeCategoryMap.put("top_size_category", topSizeCategory);
                if (StrUtil.isNotBlank(bottomSizeCategory))
                    sizeCategoryMap.put("bottom_size_category", bottomSizeCategory);
                if (StrUtil.isBlank(topSizeCategory) && StrUtil.isBlank(bottomSizeCategory)) {
                    sizeCategoryMap.put("top_size_category", clothingSizeCategoryId);
                }
                sizeCategoryMap.forEach((k, v) -> {
                    StringBuffer topSql = new StringBuffer("select\n" +
                            "    tcsi.clothing_size_infoid\n" +
                            "from t_clothing_size_info tcsi\n" +
                            "where c_category='" + v + "' and\n" +
                            " tcsi.isdeleted=0 and"
                    );

                    if (policeClassification == 1) topSql.append("    c_personnel_id='" + personnelId + "'\n" +
                            "order by tcsi.modifiedon desc\n" +
                            "limit 1");
                    if (policeClassification == 2) topSql.append("    c_auxiliarypo_lice='" + personnelId + "'\n" +
                            "order by tcsi.modifiedon desc\n" +
                            "limit 1");
                    Map<String, Object> map = crudService.queryMapBySql(topSql.toString());
                    //判断数据是否存在
                    if (CollUtil.isNotEmpty(map) && map.get("clothing_size_infoid") != null) {
                        EntityRecord entityRecord1 = crudService.newRecord("Clothing_size_info");
                        if (k.equals("top_size_category"))
                            entityRecord1.setFieldValue("category_info_id", topDressCategoryInfo);
                        if (k.equals("bottom_size_category"))
                            entityRecord1.setFieldValue("category_info_id", bottomDressCategoryInfo);
                        crudService.saveOrUpdateRecord(new ID(map.get("clothing_size_infoid").toString()), entityRecord1);
                    } else {
                        EntityRecord entityRecord1 = getEntityRecord(unitId, callerID, v, topDressCategoryInfo, policeClassification, personnelId);
                        if (k.equals("top_size_category")) entityRecord1.setFieldValue("cateory_up", v);
                        crudService.saveOrUpdateRecord(null, entityRecord1);
                    }

                });

            } else {
                //不分上下装
                StringBuffer topSql = new StringBuffer("select\n" +
                        "    tcsi.clothing_size_infoid\n" +
                        "from t_clothing_size_info tcsi\n" +
                        "where c_category='" + clothingSizeCategoryId + "' and\n" +
                        " tcsi.isdeleted=0 and"
                );

                if (policeClassification == 1) topSql.append("    c_personnel_id='" + personnelId + "'\n" +
                        "order by tcsi.modifiedon desc\n" +
                        "limit 1");
                if (policeClassification == 2) topSql.append("    c_auxiliarypo_lice='" + personnelId + "'\n" +
                        "order by tcsi.modifiedon desc\n" +
                        "limit 1");
                Map<String, Object> map = crudService.queryMapBySql(topSql.toString());
                //判断数据是否存在
                if (CollUtil.isNotEmpty(map) && map.get("clothing_size_infoid") != null) {
                    EntityRecord entityRecord1 = crudService.newRecord("Clothing_size_info");
                    entityRecord1.setFieldValue("category_info_id", topDressCategoryInfo);
                    crudService.saveOrUpdateRecord(new ID(map.get("clothing_size_infoid").toString()), entityRecord1);
                } else {
                    EntityRecord entityRecord1 = getEntityRecord(unitId, callerID, clothingSizeCategoryId, topDressCategoryInfo, policeClassification, personnelId);
                    entityRecord1.setFieldValue("cateory_up", clothingSizeCategoryId);
                    crudService.saveOrUpdateRecord(null, entityRecord1);
                }
            }


        }
        return ResponseHelper.ok();

    }
}
