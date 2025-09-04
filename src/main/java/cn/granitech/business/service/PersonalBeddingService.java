package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PersonalBeddingService {
    /**
     * 持久层管理器，可以从中获取元数据信息和数据存取接口
     */
    @Autowired
    PersistenceManager pm;

    /**
     * 数据操作service,用于操作实体数据
     */
    @Autowired
    CrudService crudService;

    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Autowired
    CallerContext callerContext;

    @Autowired
    OptionManagerService optionManagerService;

    /**
     * 获取系统配置
     */
    @Autowired
    SystemSetting systemSetting;

    /**
     * 用于发送消息
     */
    @Autowired
    NotificationService notificationService;

    // 日期格式化
    private final static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
    //todo传入个人的被装人员
    public List<Map<String, Object>> queryPlanBatch(String planId,String userId) {
//        if (userId == null || "undefined".equals(userId)) {
//            return new ArrayList<>();
//        }
        ParamResult result = getEffectiveParam(userId);
        if (ObjectUtil.isEmpty(result.param) || "undefined".equals(result.param.toString().trim())) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> resultTwo = new ArrayList<>();
        List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_distributionpersonnel", "status_info");
        ID id2 = new ID(result.param);

        String filter = String.format(result.apex ? "user_id='%s'" : "auxiliarypo_lice='%s'", id2);
        filter += String.format(" and planned_batch_id='%s'", planId);

        Map<String, Object> mapResult = new HashMap<>();
        ID plan = new ID(planId);
        EntityRecord entityRecord = crudService.queryById(plan);
        EntityRecord entityRecords = crudService.queryOneRecord("Clothing_distributionpersonnel", filter, null, null);

        if (ObjectUtil.isEmpty(entityRecords)) {
            return new ArrayList<>();
        }

        mapResult.put("batch_name", entityRecord.getFieldValue("batch_name"));
        mapResult.put("clothing_plan_batchId", planId);
        mapResult.put("end_date", entityRecord.getFieldValue("end_date"));
        mapResult.put("apply_amount", entityRecords.getFieldValue("apply_amount") != null ? entityRecords.getFieldValue("apply_amount") : 0);

        if (ObjectUtil.isEmpty(entityRecords.getFieldValue("status_info"))) {
            mapResult.put("status_info", "未提交");
            mapResult.put("status_info_value", 1);
        } else {
            for (OptionModel optionModel : optionList) {
                if (optionModel.getValue().equals(entityRecords.getFieldValue("status_info"))) {
                    mapResult.put("status_info", optionModel.getLabel());
                    mapResult.put("status_info_value", optionModel.getValue());
                    break;
                }
            }
        }

        String fundFilter = String.format("plan_batch_id='%s'", planId);
        List<EntityRecord> fundRecords = crudService.queryListRecord("Clothing_plan_fund_standards", fundFilter, null, null, null);
        if (ObjectUtil.isNotEmpty(fundRecords)) {
            EntityRecord fundRecord = fundRecords.get(0);
            mapResult.put("standard_amount", fundRecord.getFieldValue("standard_amount"));
            mapResult.put("additional_amount", fundRecord.getFieldValue("additional_amount"));
        } else {
            mapResult.put("standard_amount", 0);
            mapResult.put("additional_amount", 0);
        }

        resultTwo.add(mapResult);
        return resultTwo;
    }

    // 获取当前用户民警/辅警ID
    private String getPoliceAuxiliaryId() {
        String userId = "";
        String sql = "";
        String stringParam = this.getStringParam();
        if (ObjectUtil.isNotEmpty(stringParam)) {
            // 民警
            sql = "select * from t_clothing_user  where isdeleted = 0 and c_user_id = '%s'";
            Map<String, Object> clothingUserMap = crudService.queryMapBySql(String.format(sql, callerContext.getCallerId()));
            userId = ObjectUtil.isNotEmpty(clothingUserMap)?clothingUserMap.get("clothing_userid").toString():"";
        }else {
            // 辅警
            sql = "select * from t_clothing_auxiliary ca left join t_user_details ud on ca.c_user_detail = ud.user_detailsid and ud.isdeleted = 0 \n" +
                    "left join t_user u on u.userid = ud.c_user_id and u.isdeleted = 0 where u.userid = '%s'";
            Map<String, Object> auxiliaryMap = crudService.queryMapBySql(String.format(sql, callerContext.getCallerId()));
            userId = ObjectUtil.isNotEmpty(auxiliaryMap)?auxiliaryMap.get("clothing_auxiliaryid").toString():"";
        }
        return userId;
    }

    public List<Map<String, Object>> queryAllBatch() {
        String sql = "select tcpb.*\n" +
                "from t_clothing_distributionpersonnel tcd\n" +
                "left join t_clothing_plan_batch tcpb on tcd.c_planned_batch_id = tcpb.clothing_plan_batchid\n" +
                "where tcd.isdeleted=0 and tcpb.isdeleted=0\n" +
                "  and tcpb.c_batch_type=2\n";
        String stringPolice = getStringPolice();
        String stringParam = getStringParam();
        sql += StrUtil.isNotBlank(stringPolice) ? " and c_auxiliarypo_lice = '"+stringPolice+"'" : " and c_user_id = '"+stringParam+"'";
        return crudService.queryListBySql(sql);
    }
    private ParamResult getEffectiveParam(String userId) {
        boolean apex = true;
        if (ObjectUtil.isNotEmpty(userId) && !"undedined".equals(userId)){
            return new ParamResult(userId, apex);
        }
        String stringParam = getStringParam();

        if (ObjectUtil.isEmpty(stringParam) || "undefined".equals(stringParam)) {
            stringParam = getStringPolice();
            apex = false;
        }
        return new ParamResult(stringParam, apex);
    }
    public List<Map<String, Object>> selectCateory() {
        String sql = "select * from t_Clothing_size_category where isdeleted = 0";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        for (Map<String, Object> map : maps) {
            String cCategoryTypeId = String.valueOf(map.get("clothing_size_categoryId"));
            String sql1 = String.format("select * from t_Clothing_category_directory where c_category_type_id = '%s' and isdeleted = 0", cCategoryTypeId);
            List<Map<String, Object>> maps1 = crudService.queryListBySql(sql1);
            map.put("cateoryList", maps1);
        }
        return maps;
    }

    public List<Map<String, Object>> selectCateoryone(Map<String, Object> dataMap) {
        String clothing_size_categoryid = getStringParam(dataMap, "clothing_size_categoryid");
        String name = getStringParam(dataMap, "name");
        String c_category_type_id = getStringParam(dataMap, "c_category_type_id");
        String start_price = getStringParam(dataMap, "start_price");
        String end_price = getStringParam(dataMap, "end_price");

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("c_category_type_id", clothing_size_categoryid);
        paramMap.put("clothing_category_directoryid", c_category_type_id);

        StringBuilder conditions = new StringBuilder();
        paramMap.forEach((key, value) -> {
            if (ObjectUtil.isNotEmpty(value) && !"null".equals(value)) {
                conditions.append(String.format(" AND %s = '%s'", "dir." + key, value));
            }
        });

        if (ObjectUtil.isNotEmpty(name)) {
            conditions.append(String.format(" AND dir.c_directory_name LIKE '%s'", "%" + name + "%"));
        }

        if (ObjectUtil.isNotEmpty(start_price) && ObjectUtil.isNotEmpty(end_price)) {
            conditions.append(String.format(" AND dir.c_apply_price BETWEEN '%s' AND '%s'", start_price, end_price));
        }

        String sql = String.format("SELECT \n" +
                        "    dir.clothing_category_directoryid,\n" +
                        "    dir.c_apply_price,\n" +
                        "    dir.c_directory_name,\n" +
                        "    dir.c_images,\n" +
                        "    siz.c_category_name AS size_name,\n" +
                        "    COALESCE(SUM(det.c_apply_num), 0) AS Sales\n" +
                        "FROM \n" +
                        "    t_Clothing_category_directory dir\n" +
                        "    INNER JOIN t_clothing_size_category siz \n" +
                        "        ON dir.c_category_type_id = siz.clothing_size_categoryid\n" +
                        "        AND siz.isdeleted = 0\n" +
                        "    LEFT JOIN t_Clothing_distribution_details det \n" +
                        "        ON det.c_category_id = dir.clothing_category_directoryid\n" +
                        "        AND det.isdeleted = 0\n" +
                        "WHERE \n" +
                        "    dir.isdeleted = 0  %s\n" +
                        "GROUP BY\n" +
                        "    dir.clothing_category_directoryid,\n" +
                        "    dir.c_apply_price,\n" +
                        "    dir.c_directory_name,\n" +
                        "    dir.c_images,\n" +
                        "    siz.c_category_name",
                conditions);

        return crudService.queryListBySql(sql);
    }

    private String getStringParam(Map<String, Object> dataMap, String key) {
        return String.valueOf(dataMap.getOrDefault(key, ""));
    }

    public List<Map<String, Object>> queryWord(String planBatchId) {
        ID callerID = callerContext.getCallerID();
        String filter = String.format("user_id='%s'", callerID.getId());
        String userSql =  "SELECT tud.c_unit_id AS unit_id, tud.c_gender AS gender, " +
                "       tud.c_first_release_date AS first_release_date,tud.c_clothing_classification AS clothing_classification, " +
                "       tcr.c_is_high_police AS high_police, tu.c_climate_type AS climate_type " +
                "FROM t_user_details tud " +
                "LEFT JOIN t_clothing_police_rank tcr ON tud.c_police_rank_level = tcr.clothing_police_rankid " +
                "LEFT JOIN t_unit tu ON tud.c_unit_id = tu.unitid " +
                "WHERE tud.c_"+filter;
        Map<String, Object> user = crudService.queryMapBySql(userSql);

        //判断用户是否存在
        if (CollUtil.isEmpty( user)){
            throw new RuntimeException("用户不存在");
        }

        //获取用户数据数据
        String unitId = user.get("unit_id") != null ? user.get("unit_id").toString() : "";//单位ID
        Integer gender = user.get("gender") != null ? Integer.valueOf(user.get("gender").toString()) : 0;// 性别
        Integer highPolice = user.get("high_police") != null ? Integer.valueOf(user.get("high_police").toString()) : 0;//是否是高警
        Integer climateType = user.get("climate_type") != null ? Integer.valueOf(user.get("climate_type").toString()) : 0;//气候情况
        Integer clothingClassification = user.get("clothing_classification") != null ? Integer.valueOf(user.get("clothing_classification").toString()) : 0;//着装分类
        String firstReleaseDate = user.get("first_release_date").toString();//首次发布时间
        try {
            int year = 0;
            if (StrUtil.isNotBlank(firstReleaseDate)) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date date = sdf.parse(firstReleaseDate);
                year = DateUtil.year(date);

            }

            String Sqls = "SELECT f.c_category_id as category_id FROM t_clothing_first_year_standard f " +
                    "JOIN t_Clothing_first_year_info i ON i.mdClothing_first_year_standardId = f.clothing_first_year_standardId " +
                    "WHERE f.isdeleted = 0 AND i.isdeleted = 0 AND i.c_num != 0 ";

            filter = String.format(" and f.c_planned_batch_id = '%s'", planBatchId);
            if (clothingClassification != 0) filter += String.format(" and f.c_clothing_category ='%s' ", clothingClassification);
            if (ObjectUtil.isNotEmpty(unitId)) filter += String.format(" and f.c_dept_id='%s'", unitId);
            if (ObjectUtil.isNotEmpty(unitId)) filter += String.format(" and f.c_climate_zone='%s'", climateType);
            if (year > 0) filter += String.format(" and i.c_years='%s'", year);

            List<Map<String, Object>> maps = crudService.queryListBySql(Sqls + filter);
            List<String> categories = maps.stream()
                    .map(map -> map.get("category_id").toString())
                    .collect(Collectors.toList());

            String sql = "SELECT tcss.c_directory_id " +
                    "FROM t_clothing_supply_standard tcss " +
                    "WHERE tcss.c_clothing_category ="+ clothingClassification +" AND " +
                    " tcss.c_climate_zone ="+climateType;
            if (CollUtil.isNotEmpty( categories)) {
                String tcss = String.format(" AND tcss.c_directory_id in ('%s')", String.join("','", categories));
                sql += tcss;
            }

            //根据性别、年限、是否高警进行判断
            if (gender==1 && highPolice==1 && year==DateUtil.year(new Date())) sql += " and tcss.c_male_new_senior_standard!=0";
            if (gender==2 && highPolice==1 && year==DateUtil.year(new Date())) sql += " and tcss.c_female_new_senior_standard!=0";
            if (gender==1 && highPolice==1 && year!=DateUtil.year(new Date())) sql += " and tcss.c_male_senior_standard!=0";
            if (gender==2 && highPolice==1 && year!=DateUtil.year(new Date())) sql += " and tcss.c_female_senior_standard!=0";
            if (gender==1 && highPolice==0 && year==DateUtil.year(new Date())) sql += " and tcss.c_male_new_standard!=0";
            if (gender==2 && highPolice==0 && year==DateUtil.year(new Date())) sql += " and tcss.c_female_new_standard!=0";
            if (gender==1 && highPolice==0 && year!=DateUtil.year(new Date())) sql += " and tcss.c_male_standard!=0";
            if (gender==2 && highPolice==0 && year!=DateUtil.year(new Date())) sql += " and tcss.c_female_standard!=0";

            List<Map<String, Object>> clothingSupplyStandardMap = crudService.queryListBySql(sql);
            if (CollUtil.isNotEmpty(clothingSupplyStandardMap)) {
                List<String> cDirectoryId = clothingSupplyStandardMap.stream().map(map -> map.get("c_directory_id").toString()).collect(Collectors.toList());
                String qwe = String.format("clothing_category_directoryId in ('%s')", String.join("','", cDirectoryId));
                List<EntityRecord> catetorys = crudService.queryListRecord("Clothing_category_directory", qwe, null, null, null);

                List<EntityRecord> categoryTypeId = catetorys.stream().filter(record -> record.getFieldValue("category_type_id") != null).collect(Collectors.toList());
                Map<String, List<EntityRecord>> groupedCategories = categoryTypeId.stream()
                        .collect(Collectors.groupingBy(record -> record.getFieldValue("category_type_id").toString()));

                List<Map<String, Object>> resultTwo = new ArrayList<>();
                for (Map.Entry<String, List<EntityRecord>> entry : groupedCategories.entrySet()) {
                    Map<String, Object> stringObjectMap = crudService.queryMapById(new ID(entry.getKey()));
                    if (ObjectUtil.isNotEmpty(stringObjectMap)) {
                        stringObjectMap.put("childrenList", entry.getValue());
                    }
                    if (CollUtil.isNotEmpty(stringObjectMap)) {
                        resultTwo.add(stringObjectMap);
                    }
                }
                return resultTwo;
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }

    public Map<String, Object> cateoryID(String cateoryId) {
        List<EntityRecord> up = new ArrayList<>();
        List<EntityRecord> down = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        ID cateoryId1 = new ID(cateoryId);
        EntityRecord entityRecord = crudService.queryById(cateoryId1);

        if (ObjectUtil.isNotEmpty(entityRecord) && ObjectUtil.isNotEmpty(entityRecord.getFieldValue("category_type_id"))) {
            EntityRecord entityRecord1 = crudService.queryById(entityRecord.getFieldValue("category_type_id"));

            if (ObjectUtil.isNotEmpty(entityRecord1)) {
                boolean top_bottom_numbering = entityRecord1.getFieldValue("top_bottom_numbering");
                if (top_bottom_numbering) {
                    ID topSizeCategory = entityRecord1.getFieldValue("top_size_category");
                    ID bottomSizeCategory = entityRecord1.getFieldValue("bottom_size_category");

                    List<EntityRecord> entityRecords1 = crudService.queryListRecord("Clothing_size_category_info",
                            String.format("mdClothing_size_categoryId='%s'", topSizeCategory.getId()), null, null, null);
                    List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_size_category_info",
                            String.format("mdClothing_size_categoryId='%s'", bottomSizeCategory.getId()), null, null, null);

                    if (entityRecords1.isEmpty()) {
                        map.put("massage", "请添加上装号型明细");
                        map.put("type", 2);
                    }
                    if (entityRecords.isEmpty()) {
                        map.put("massage", "请添加下装号型明细");
                        map.put("type", 2);
                    }
                    up.addAll(entityRecords1);
                    down.addAll(entityRecords);
                    map.put("top", up);
                    map.put("down", down);
                    map.put("type", 0);
                } else {
                    List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_size_category_info",
                            String.format("mdClothing_size_categoryId='%s'", entityRecord1.id().getId()), null, null, null);
                    if (!entityRecords.isEmpty()) {
                        up.addAll(entityRecords);
                        map.put("top", up);
                        map.put("type", 1);
                    } else {
                        map.put("massage", "请添加号型明细");
                        map.put("type", 2);
                    }
                }
            }
        }
        return map;
    }
    //todo传入个人的被装人员
    public List<Map<String, Object>> queryCart(String planBachId, String type, String userId) {
        ParamResult result = getEffectiveParam(userId);
        if (ObjectUtil.isEmpty(result.param)) return new ArrayList<>();

        String sqs = result.apex ?
                String.format("user_id='%s' and planned_batch_id='%s'", result.param, planBachId) :
                String.format("auxiliarypo_lice='%s' and planned_batch_id='%s'", result.param, planBachId);

        EntityRecord entityRecord2 = crudService.queryOneRecord("Clothing_distributionpersonnel", sqs, null, null);
        if (ObjectUtil.isEmpty(entityRecord2)) return new ArrayList<>();

        String sql = String.format("select * from t_Clothing_distribution_details where c_personal_id='%s' and c_planned_batch_id='%s' and isdeleted=0",
                result.param, planBachId);
        if ("1".equals(type)) {
            sql += " and c_status_info in ('6','7')";
        } else {
            sql += " and (c_status_info='1' or c_status_info is null)";
        }

        List<Map<String, Object>> entityRecords = crudService.queryListBySql(sql);
        processEntityRecords(entityRecords);
        return entityRecords;
    }

    private void processEntityRecords(List<Map<String, Object>> entityRecords) {
        for (Map<String, Object> entityRecord : entityRecords) {
            String directory = entityRecord.get("c_directory_id") != null ? entityRecord.get("c_directory_id").toString() : null;
            if (directory != null) {
                EntityRecord entityRecord1 = crudService.queryById(new ID(directory));
                entityRecord.put("directoryName", entityRecord1.getName());
                entityRecord.put("directory_id", entityRecord1.id());
            } else {
                entityRecord.put("directoryName", "未选择企业");
            }

            String categoryId1 = entityRecord.get("c_category_id").toString();
            ID categoryId = new ID(categoryId1);
            EntityRecord entityRecord1 = crudService.queryById(categoryId);
            entityRecord.put("force_request", entityRecord1.getFieldValue("force_request"));

            int cStatusInfo1 = entityRecord.get("c_status_info") != null ? (Integer) entityRecord.get("c_status_info") : 1;
            List<OptionModel> optionList1 = optionManagerService.getOptionList("Clothing_distribution_details", "status_info");
            for (OptionModel optionModel : optionList1) {
                if (optionModel.getValue().equals(cStatusInfo1)) {
                    entityRecord.put("status_info", optionModel.getLabel());
                    break;
                }
            }

            entityRecord.put("claim_time", entityRecord.get("createdOn"));
            entityRecord.put("name", entityRecord1.getName());
            entityRecord.put("images", entityRecord1.getFieldValue("images") != null ? entityRecord1.getFieldValue("images") : "");
            entityRecord.put("unit", entityRecord1.getFieldValue("unit") != null ? entityRecord1.getFieldValue("unit") : "");

            String request_type = entityRecord1.getFieldValue("request_type") != null ? entityRecord1.getFieldValue("request_type").toString() : "";
            List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_category_directory", "request_type");
            for (OptionModel optionModel : optionList) {
                if (optionModel.getValue().toString().equals(request_type)) {
                    entityRecord.put("request_type", optionModel.getLabel());
                    break;
                }
            }

            entityRecord.put("apply_price", entityRecord1.getFieldValue("apply_price") != null ? entityRecord1.getFieldValue("apply_price") : 1);

            String categoryInfoUpId = entityRecord.get("c_category_info_up_id").toString();
            ID sizeUp = new ID(categoryInfoUpId);
            EntityRecord entityRecordUp = crudService.queryById(sizeUp);
            entityRecord.put("top_size_category", entityRecordUp.getName());

            String categoryInfoDownId = entityRecord.get("c_category_info_down_id") != null ? entityRecord.get("c_category_info_down_id").toString() : null;
            if (ObjectUtil.isNotEmpty(categoryInfoDownId)) {
                ID sizeDown = new ID(categoryInfoDownId);
                EntityRecord entityRecordDown = crudService.queryById(sizeDown);
                entityRecord.put("bottom_size_category", entityRecordDown.getName());
            }
        }
    }

    public EntityRecord queryConvention() {
        return crudService.queryOneRecord("Letter_Commitment", "letter_status=1", null, null);
    }
    //todo传入个人的被装人员
    public boolean SaveCart(List<Map<String, Object>> dataList) {
        Map<String, Object> stringObjectMap1 = dataList.get(0);
        String userId = "";
        if (ObjectUtil.isNotEmpty(stringObjectMap1.get("userId"))) {
            userId = stringObjectMap1.get("userId").toString();
        }else {
            userId = getPoliceAuxiliaryId();
        }
        ParamResult result = getEffectiveParam(userId);
        if (ObjectUtil.isEmpty(result.param)) return false;

        BigDecimal applyCount = BigDecimal.ZERO;
        String planBachId = "";

        for (Map<String, Object> map : dataList) {
            planBachId = map.get("planBachId").toString();
            String format = result.apex ?
                    String.format("user_id='%s' and planned_batch_id='%s'", result.param, planBachId) :
                    String.format("auxiliarypo_lice='%s' and planned_batch_id='%s'", result.param, planBachId);

            EntityRecord distributionpersonnel = crudService.queryOneRecord("Clothing_distributionpersonnel", format, null, null, null);
            int statusInfo = distributionpersonnel.getFieldValue("status_info");
            if (statusInfo != 1 && statusInfo != 2) return false;

            EntityRecord entityRecord = crudService.queryById(new ID(map.get("clothing_distribution_detailsId").toString()));
            entityRecord.setFieldValue("status_info", 2);
            entityRecord.setFieldValue("apply_num", map.get("apply_num") != null ? map.get("apply_num") : 1);
            crudService.update(entityRecord);

            int applyNum = Integer.parseInt(map.get("apply_num").toString());
            ID categoryId = entityRecord.getFieldValue("category_id");
            if (ObjectUtil.isNotEmpty(categoryId)) {
                EntityRecord entityRecord1 = crudService.queryById(categoryId);
                BigDecimal applyPrice = entityRecord1.getFieldValue("apply_price");
                applyCount = applyCount.add(applyPrice.multiply(BigDecimal.valueOf(applyNum)));
            }
        }

        String format = String.format("user_id='%s' and planned_batch_id='%s'", result.param, planBachId);
        EntityRecord distributionpersonnel = crudService.queryOneRecord("Clothing_distributionpersonnel", format, null, null, null);
        BigDecimal applyAmount = distributionpersonnel.getFieldValue("apply_amount");
        distributionpersonnel.setFieldValue("apply_amount", applyAmount.add(applyCount));
        distributionpersonnel.setFieldValue("status_info", 2);
        updateUnit();

        Map<String, Object> stringObjectMap = dataList.get(0);
        String letter_id = ObjectUtil.isNotEmpty(stringObjectMap.get("letter_id")) ? stringObjectMap.get("letter_id").toString() : null;
        if (ObjectUtil.isNotEmpty(letter_id)) {
            distributionpersonnel.setFieldValue("letter_id", letter_id);
        }

        crudService.update(distributionpersonnel);
        return true;
    }

    private String getStringParam() {
        String callerId = callerContext.getCallerId();
        EntityRecord entityRecord = crudService.queryOneRecord("User_details", String.format("user_id='%s'", callerId), null, null, null);
        if (ObjectUtil.isNotEmpty(entityRecord)) {
            String userDetailsId = entityRecord.id().getId();
            EntityRecord entityRecords = crudService.queryOneRecord("Clothing_user", String.format("user_detail='%s'", userDetailsId), null, null, null);
            if (ObjectUtil.isNotEmpty(entityRecords)) {
                return entityRecords.id().getId();
            }
        }
        return null;
    }

    private String getStringPolice() {
        String callerId = callerContext.getCallerId();
        EntityRecord entityRecord = crudService.queryOneRecord("User_details", String.format("user_id='%s'", callerId), null, null, null);
        if (ObjectUtil.isNotEmpty(entityRecord)) {
            String userDetailsId = entityRecord.id().getId();
            EntityRecord entityRecords = crudService.queryOneRecord("Clothing_auxiliary", String.format("user_detail='%s'", userDetailsId), null, null, null);
            if (ObjectUtil.isNotEmpty(entityRecords)) {
                return entityRecords.id().getId();
            }
        }
        return null;
    }
    //todo传入个人的被装人员
    public Boolean verify(Map<String, Object> dataMap) {
        String plannedBatchId = dataMap.get("planned_batch_id").toString();
        String categoryId = dataMap.get("category_id").toString();
        String categoryUpId = dataMap.get("category_info_up_id").toString();
        String categoryDownId = dataMap.get("category_info_down_id") != null ? dataMap.get("category_info_down_id").toString() : null;
        String userId = "";
        if (ObjectUtil.isNotEmpty(dataMap.get("userId"))) {
            userId = dataMap.get("userId").toString();
        }else {
            userId = getPoliceAuxiliaryId();
        }

        ParamResult result = getEffectiveParam(userId);
        if (ObjectUtil.isEmpty(result.param)) return false;

        String filter = result.apex ?
                String.format("personal_id='%s' and category_id='%s' and planned_batch_id='%s' and category_info_up_id='%s'",
                        result.param, categoryId, plannedBatchId, categoryUpId) :
                String.format("auxiliarypo_lice='%s' and category_id='%s' and planned_batch_id='%s' and category_info_up_id='%s'",
                        result.param, categoryId, plannedBatchId, categoryUpId);

        if (categoryDownId != null) {
            filter += String.format(" and category_info_down_id='%s'", categoryDownId);
        }

        filter += String.format(" and status_info != %s", 1);
        EntityRecord entityRecord = crudService.queryOneRecord("Clothing_distribution_details", filter, null, null);
        return ObjectUtil.isNotEmpty(entityRecord);
    }
    //todo传入个人的被装人员
    public Boolean validation(Map<String, Object> dataMap) {
        String plannedBatchId = dataMap.get("planned_batch_id").toString();
        String userId = "";
        if (ObjectUtil.isNotEmpty(dataMap.get("userId"))) {
            userId = dataMap.get("userId").toString();
        }else {
            userId = getPoliceAuxiliaryId();
        }
        ParamResult result = getEffectiveParam(userId);
        if (ObjectUtil.isEmpty(result.param)) return false;

        String filter = String.format("(user_id='%s' or auxiliarypo_lice='%s') and plan_batch_id='%s'",
                result.param, result.param, plannedBatchId);
        EntityRecord entityRecord = crudService.queryOneRecord("Clothing_plan_other_disabled", filter, null, null);
        return !ObjectUtil.isNotEmpty(entityRecord);
    }
    //todo传入个人的被装人员
    public int SaveToCart(Map<String, Object> dataMap) {
        String plannedBatchId = dataMap.get("planned_batch_id").toString();
        String categoryId = dataMap.get("category_id").toString();
        String categoryUpId = dataMap.get("category_info_up_id").toString();
        String categoryDownId = dataMap.get("category_info_down_id") != null ? dataMap.get("category_info_down_id").toString() : null;
        String userId = "";
        if (ObjectUtil.isNotEmpty(dataMap.get("userId"))) {
            userId = dataMap.get("userId").toString();
        }else {
            userId = getPoliceAuxiliaryId();
        }
        ParamResult result = getEffectiveParam(userId);
        if (ObjectUtil.isEmpty(result.param)) return 0;

        String filter = result.apex ?
                String.format("personal_id='%s' and category_id='%s' and planned_batch_id='%s' and category_info_up_id='%s'",
                        result.param, categoryId, plannedBatchId, categoryUpId) :
                String.format("auxiliarypo_lice='%s' and category_id='%s' and planned_batch_id='%s' and category_info_up_id='%s'",
                        result.param, categoryId, plannedBatchId, categoryUpId);

        if (categoryDownId != null) {
            filter += String.format(" and category_info_down_id='%s'", categoryDownId);
        }

        EntityRecord entityRecord = crudService.queryOneRecord("Clothing_distribution_details", filter, null, null, null);
        if (ObjectUtil.isNotEmpty(entityRecord)) {
            ID category = new ID(categoryId);
            EntityRecord cate = crudService.queryById(category);
            BigDecimal applyPrice = cate.getFieldValue("apply_price");
            int applyNum = (int) entityRecord.getFieldValue("apply_num") + 1;
            entityRecord.setFieldValue("apply_num", applyNum);

            if (!"1".equals(entityRecord.getFieldValue("status_info").toString())) {
                entityRecord.setFieldValue("status_info", 1);
                String format = result.apex ?
                        String.format("user_id='%s' and planned_batch_id='%s'", result.param, plannedBatchId) :
                        String.format("auxiliarypo_lice='%s' and planned_batch_id='%s'", result.param, plannedBatchId);

                EntityRecord distributionpersonnel = crudService.queryOneRecord("Clothing_distributionpersonnel", format, null, null);
                distributionpersonnel.setFieldValue("status_info", 1);
                BigDecimal applyAmount = distributionpersonnel.getFieldValue("apply_amount");
                distributionpersonnel.setFieldValue("apply_amount", applyAmount.subtract(applyPrice.multiply(BigDecimal.valueOf(applyNum - 1))));
                crudService.updateRecord(distributionpersonnel);
                updateUnit();
            }

            crudService.updateRecord(entityRecord);
            String stringPar = String.format("personal_id='%s' and planned_batch_id='%s'", result.param, plannedBatchId);
            List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_distribution_details", stringPar, null, null, null);
            return entityRecords.size();
        } else {
            EntityRecord userRecord = crudService.queryOneRecord("User_details", String.format("user_id='%s'", callerContext.getCallerId()), null, null, null);
            EntityRecord entityRecord1 = crudService.newRecord("Clothing_distribution_details");
            if (result.apex) {
                entityRecord1.setFieldValue("personal_id", result.param);
                entityRecord1.setFieldValue("police_type", 1);
            } else {
                entityRecord1.setFieldValue("auxiliarypo_lice", result.param);
                entityRecord1.setFieldValue("police_type", 2);
            }

            entityRecord1.setFieldValue("category_id", categoryId);
            entityRecord1.setFieldValue("category", 2);
            entityRecord1.setFieldValue("apply_num", 1);
            entityRecord1.setFieldValue("unit_id", userRecord.getFieldValue("unit_id"));
            entityRecord1.setFieldValue("category_info_up_id", categoryUpId);
            entityRecord1.setFieldValue("status_info", 1);
            if (categoryDownId != null) {
                entityRecord1.setFieldValue("category_info_down_id", categoryDownId);
            }
            entityRecord1.setFieldValue("planned_batch_id", plannedBatchId);

            crudService.create(entityRecord1);
            String filterSql = "";
            if (result.apex) {
                filterSql+=" personal_id='%s' and ";
            } else {
                filterSql+=" auxiliarypo_lice='%s' and ";
            }
            List<EntityRecord> details = crudService.queryListRecord("Clothing_distribution_details", String.format(filterSql+" status_info=1 and planned_batch_id='%s'", result.param,plannedBatchId), null, null,null,null);
            if(ObjectUtil.isNotEmpty(details)&&details.size()>0){
                Integer sum =details.stream().mapToInt(EntityRecord->{
                    Integer add_num = ObjectUtil.isNotEmpty(EntityRecord.getFieldValue("add_num"))?Integer.parseInt(EntityRecord.getFieldValue("add_num").toString()):0;
                    Integer en_num = ObjectUtil.isNotEmpty(EntityRecord.getFieldValue("en_num"))?Integer.parseInt(EntityRecord.getFieldValue("en_num").toString()):0;
                    Integer re_num = ObjectUtil.isNotEmpty(EntityRecord.getFieldValue("re_num"))?Integer.parseInt(EntityRecord.getFieldValue("re_num").toString()):0;
                    Integer apply_num = ObjectUtil.isNotEmpty(EntityRecord.getFieldValue("apply_num"))?Integer.parseInt(EntityRecord.getFieldValue("apply_num").toString()):0;
                    return add_num+en_num+re_num+apply_num;
                }).sum();
                return sum;
            }else{
                return 0;
            }
        }
    }

    public void updateUnit() {
        String callerId = callerContext.getCallerId();
        EntityRecord entityRecord = crudService.queryOneRecord("User_details", String.format("user_id='%s'", callerId), null, null);
        if (ObjectUtil.isNotEmpty(entityRecord)) {
            ID unitId = entityRecord.getFieldValue("unit_id");
            EntityRecord unit = crudService.queryOneRecord("Clothing_distribution_dept", String.format("unit_id='%s'", unitId), null, null);
            if (ObjectUtil.isNotEmpty(unit)) {
                int statusInfo = unit.getFieldValue("status_info");
                if (statusInfo == 2) {
                    unit.setFieldValue("status_info", 3);
                }
                crudService.updateRecord(unit);
            }
        }
    }

    // 公共参数结果类
    private static class ParamResult {
        String param;
        boolean apex;

        ParamResult(String param, boolean apex) {
            this.param = param;
            this.apex = apex;
        }
    }

    /**
     * 验证必配占比
     * @param dataList
     * @return
     */
    public List<Map<String, Object>> verifyPlanItemRadio(List<Map<String, Object>> dataList) {
        List<Map<String, Object>> result = new ArrayList<>();
        // 计划批次
        String planBatchId = dataList.get(0).get("c_planned_batch_id").toString();
        // 警种
        Integer policeType = Integer.parseInt(dataList.get(0).get("c_police_type").toString());
        // 被装人员ID
        String personalId = ObjectUtil.isNotEmpty(dataList.get(0).get("c_personal_id"))?dataList.get(0).get("c_personal_id").toString():"";
        // 辅警ID
        String auxiliarypoLice = ObjectUtil.isNotEmpty(dataList.get(0).get("c_auxiliarypo_lice"))?dataList.get(0).get("c_auxiliarypo_lice").toString():"";
        List<String> categoryIds = dataList.stream()
                .map(map -> map.get("c_category_id").toString())
                .distinct()
                .collect(Collectors.toList());
        for (String categoryId : categoryIds) {
            Map<String, Object> resultMap = new HashMap<>();
            // 查询当前品种是否属于警服
            EntityRecord entityRecord = crudService.queryById(new ID(categoryId));
            Integer requestType = ObjectUtil.isNotEmpty(entityRecord.getFieldValue("request_type"))?entityRecord.getFieldValue("request_type"):-1;
            if (requestType == 1) {
                // 是否设置必配占比
                StringBuffer sql = new StringBuffer("select pir.c_plan_batch_id,pir.c_category_name,pir.c_mandatory_ratio from t_clothing_plan_item_ratio pir left join t_clothing_plan_batch pb on pir.c_plan_batch_id = pb.clothing_plan_batchid and pb.isdeleted = 0\n" +
                        "left join t_user_details ud on ud.c_clothing_classification = pir.c_category_name and ud.isdeleted = 0\n");
                if (policeType == 1) {
                    sql.append("left join t_clothing_user cu on cu.c_user_detail = ud.user_detailsid \n" +
                            "where cu.isdeleted = 0 and cu.clothing_userid = '%s' and pb.clothing_plan_batchid = '%s'");
                }else {
                    sql.append("left join t_clothing_auxiliary ca on ca.c_user_detail = ud.user_detailsid \n" +
                            "where ca.isdeleted = 0 and ca.clothing_auxiliaryid = '%s' and pb.clothing_plan_batchid = '%s'");
                }
                Map<String, Object> itemRadioMap = crudService.queryMapBySql(String.format(String.valueOf(sql), policeType == 1 ? personalId : auxiliarypoLice, planBatchId));
                if (ObjectUtil.isNotEmpty(itemRadioMap)) {
                    BigDecimal mandatoryRatio = ObjectUtil.isNotEmpty(itemRadioMap.get("c_mandatory_ratio"))?BigDecimal.valueOf(Double.parseDouble(itemRadioMap.get("c_mandatory_ratio").toString())):BigDecimal.ZERO;
                    EntityRecord categoryRecord = crudService.queryById(new ID(categoryId));
                    String directoryName = categoryRecord.getFieldValue("directory_name");
                    // 单价
                    BigDecimal applyPrice = categoryRecord.getFieldValue("apply_price");
                    // 数量
                    String userId = policeType == 1 ? personalId : auxiliarypoLice;
                    StringBuffer numSql = new StringBuffer("select sum(c_apply_num) as apply_num from t_clothing_distribution_details cdd \n" +
                            "where isdeleted = 0 \n" +
//                            "and c_category_id = '%s' \n" +
                            "and c_planned_batch_id = '%s' ");
                    if (policeType == 1) {
                        numSql.append("and c_personal_id = '%s'");
                    }else {
                        numSql.append("and c_auxiliarypo_lice = '%s'");
                    }
                    Map<String, Object> sqlMap = crudService.queryMapBySql(String.format(String.valueOf(numSql), planBatchId, userId));
                    Integer num = ObjectUtil.isNotEmpty(sqlMap)?Integer.parseInt(sqlMap.get("apply_num").toString()):0;
                    // 总金额
                    BigDecimal sumPrice = applyPrice.multiply(BigDecimal.valueOf(num));
                    // 选中的金额
                    double totalPrice = dataList.stream()
                            .mapToDouble(map -> {
                                double price = ((Number) map.get("apply_price")).doubleValue();
                                int quantity = ((Number) map.get("c_apply_num")).intValue();
                                return price * quantity;
                            })
                            .sum();
                    BigDecimal actualRate = (BigDecimal.valueOf(totalPrice).divide(sumPrice, 2, RoundingMode.HALF_UP)).multiply(new BigDecimal("100"));
                    if (mandatoryRatio.compareTo(actualRate) >= 0) {
                        resultMap.put("categoryId", categoryId);
                        resultMap.put("categoryName", directoryName);
                        result.add(resultMap);
                    }
                }
            }
        }
        return result;
    }

    /**
     * 验证最大结余金额，允许透支金额限制
     * @param dataList
     * @return
     */
    public Map<String, Object> verifyBalanceOverdrawAmount(List<Map<String, Object>> dataList) {
        Map<String, Object> result = new HashMap<>();
        // 批次ID
        String planId = dataList.get(0).get("c_planned_batch_id").toString();
        // 获取标准总金额
//        List<Map<String, Object>> mapList = queryPlanBatch(planId, null);
        String filter = String.format("plan_batch_id='%s'", planId);
        List<EntityRecord> fundRecords = crudService.queryListRecord("Clothing_plan_fund_standards", filter, null, null, null);
        BigDecimal standardAmount = ObjectUtil.isNotEmpty(fundRecords.get(0).getFieldValue("standard_amount"))?BigDecimal.valueOf(Double.parseDouble(fundRecords.get(0).getFieldValue("standard_amount").toString())):BigDecimal.ZERO;
        BigDecimal additionalAmount = ObjectUtil.isNotEmpty(fundRecords.get(0).getFieldValue("additional_amount"))?BigDecimal.valueOf(Double.parseDouble(fundRecords.get(0).getFieldValue("additional_amount").toString())):BigDecimal.ZERO;
        BigDecimal totalAmount = standardAmount.add(additionalAmount);
        // 查询最大结余金额，允许透支金额
        EntityRecord entityRecord = crudService.queryById(new ID(planId));
        BigDecimal maxBalanceAmount = entityRecord.getFieldValue("max_balance_amount");
        BigDecimal allowedRefundAmount = entityRecord.getFieldValue("allowed_refund_amount");
        // 已用金额
        double totalPrice = dataList.stream()
                .mapToDouble(map -> {
                    double price = ((Number) map.get("apply_price")).doubleValue();
                    int quantity = ((Number) map.get("c_apply_num")).intValue();
                    return price * quantity;
                })
                .sum();
        // 实际结余金额
        BigDecimal actualBalance = totalAmount.subtract(BigDecimal.valueOf(totalPrice));
        if (actualBalance.compareTo(maxBalanceAmount) > 0) {
            result.put("maxBalance", 1);
        }
        // 实际透支金额
        BigDecimal actualOverdraw = BigDecimal.valueOf(totalPrice).subtract(totalAmount);
        if (actualOverdraw.compareTo(allowedRefundAmount) > 0) {
            result.put("allowedRefund", 1);
        }
        return result;
    }

    /**
     * 禁止个人申报号型
     * @param planBatchId
     * @param userId
     * @return
     */
    public Map<String, Object> verifyForbidDeclareSize(String planBatchId, String userId) {
        Map<String, Object> dataMap = new HashMap<>();
        EntityRecord entityRecord = crudService.queryById(new ID(planBatchId));
        String prohibitedReportedSize = ObjectUtil.isNotEmpty(entityRecord.getFieldValue("prohibited_reported_size")) ? entityRecord.getFieldValue("prohibited_reported_size").toString() : "0";
        if ("true".equals(prohibitedReportedSize)) {
            // 禁止个人申报号型
            dataMap.put("flag", 1);
            // 查询个人型号信息
            ParamResult result = getEffectiveParam(userId);
            if (ObjectUtil.isEmpty(result.param)) return new HashMap<>();
            String filter = String.format(result.apex ? "personnel_id='%s'" : "auxiliarypo_lice='%s'", new ID(result.param));
            List<EntityRecord> sizeInfos = crudService.queryListRecord("Clothing_size_info", filter, null, null, null);
            if (ObjectUtil.isNotEmpty(sizeInfos)) {
                dataMap.put("sizeInfo", sizeInfos.get(0));
            }
        }
        return dataMap;
    }

    /**
     * 品种限购数量和限购年限
     * @param dataList
     * @return
     */
    public List<Map<String, Object>> verifyLimitNumberYear(List<Map<String, Object>> dataList) {
        List<Map<String, Object>> result = new ArrayList<>();
        // 警种
        Integer policeType = Integer.parseInt(dataList.get(0).get("c_police_type").toString());
        // 民警ID
        String personalId = ObjectUtil.isNotEmpty(dataList.get(0).get("c_personal_id"))?dataList.get(0).get("c_personal_id").toString():"";
        // 辅警ID
        String auxiliarypoLice = ObjectUtil.isNotEmpty(dataList.get(0).get("c_auxiliarypo_lice"))?dataList.get(0).get("c_auxiliarypo_lice").toString():"";
        String userId = policeType == 1 ? personalId : auxiliarypoLice;
        List<String> categoryIds = dataList.stream()
                .map(map -> map.get("c_category_id").toString())
                .distinct()
                .collect(Collectors.toList());
        for (String categoryId : categoryIds) {
            Map<String, Object> dataMap = new HashMap<>();
            EntityRecord entityRecord = crudService.queryById(new ID(categoryId));
            Integer maxQuantity = entityRecord.getFieldValue("max_quantity");
            // 限制数量
            if (maxQuantity > 0) {
                Map<String, Object> sqlMap = new HashMap<>();
                // 限制年限
                if (ObjectUtil.isNotEmpty(entityRecord.getFieldValue("limit_year")) && !"0".equals(entityRecord.getFieldValue("limit_year").toString())) {
                    Integer limitYear = entityRecord.getFieldValue("limit_year");
                    // 查询指定年限内品类申购数量
                    Integer currentYear = LocalDate.now().getYear();
                    Integer distributionYear = LocalDate.now().getYear() - limitYear;
                    StringBuffer sql = new StringBuffer("select COALESCE(SUM(c_apply_num), 0) as apply_num from t_clothing_distribution_details cdd \n" +
                            "where isdeleted = 0 and c_category_id = '%s' \n" +
                            "and EXTRACT(YEAR FROM createdon) >= '%s' and EXTRACT(YEAR FROM createdon) <= '%s'\n");
                    if (policeType == 1) {
                        sql.append("and c_personal_id = '%s'");
                    }else {
                        sql.append("and c_auxiliarypo_lice = '%s'");
                    }
                    sqlMap = crudService.queryMapBySql(String.format(String.valueOf(sql), categoryId, distributionYear, currentYear, userId));
                }else {
                    StringBuffer sql = new StringBuffer("select COALESCE(SUM(c_apply_num), 0) as apply_num from t_clothing_distribution_details cdd \n" +
                            "where isdeleted = 0 and c_category_id = '%s' \n");
                    if (policeType == 1) {
                        sql.append("and c_personal_id = '%s'");
                    }else {
                        sql.append("and c_auxiliarypo_lice = '%s'");
                    }
                    sqlMap = crudService.queryMapBySql(String.format(String.valueOf(sql), categoryId, userId));
                }
                if (ObjectUtil.isNotEmpty(sqlMap)) {
                    Integer applyNum = Integer.parseInt(sqlMap.get("apply_num").toString());
                    if (applyNum > maxQuantity) {
                        dataMap.put("categoryId", categoryId);
                        dataMap.put("categoryName", entityRecord.getFieldValue("directory_name"));
                        result.add(dataMap);
                    }
                }
            }
        }
        return result;
    }
}
