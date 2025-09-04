package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class IssueService {
    @Autowired
    CrudService crudService;
    @Autowired
    OptionManagerService optionManagerService;

    //品种目录树状图
    public List<Map<String, Object>> category() {
        List<Map<String, Object>> dataList = new ArrayList<>();
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_category_directory", null, null, null, null);
        Map<String, List<EntityRecord>> grouped = entityRecords.stream()
                .collect(Collectors.groupingBy(
                        record -> Objects.toString(record.getFieldValue("category_type_id"), "未分类品类")
                ));
        for (Map.Entry<String, List<EntityRecord>> entry : grouped.entrySet()) {
            String key = entry.getKey();
            if (!key.equals("未分类品类")) {
                ID id = new ID(key);
                EntityRecord entityRecord = crudService.queryById(id);
                if (ObjectUtil.isEmpty(entityRecord)) {
                    continue;
                }
                Map<String, Object> a = new HashMap<>();
                a.put("id", key);
                a.put("name", entityRecord.getFieldValue("category_name"));
                a.put("children", entry.getValue());
                dataList.add(a);
            } else {
                Map<String, Object> a = new HashMap<>();
                a.put("id", key);
                a.put("name", "未分类品类");
                a.put("children", entry.getValue());
                dataList.add(a);
            }

        }
        return dataList;
    }

    //    条件查询
    public Map<String, Object> queryListByCondition(Map<String, Object> queryMap) {
        Map<String, Object> list = new HashMap<>();
        String unit_id = queryMap.get("unit_id") != null ? queryMap.get("unit_id").toString() : null;//单位id
        String category_id = queryMap.get("category_id") != null ? queryMap.get("category_id").toString() : null;
        String startYear = queryMap.get("startYear") != null ? queryMap.get("startYear").toString() : null;
        String endYear = queryMap.get("endYear") != null ? queryMap.get("endYear").toString() : null;


        StringBuilder conditions = new StringBuilder();
        Map<String, String> paramMap = new HashMap<String, String>() {{
            if (unit_id != null) {
                put("c_unit_id", unit_id);
            }
            if (unit_id != null) {
                put("c_category_id", category_id);
            }
        }};
        paramMap.forEach((key, value) -> {
            conditions.append(String.format(" AND %s = '%s' ", key, value));
        });
        List<String> planList = new ArrayList<>();
        if (startYear != null && endYear != null) {
            int start = Integer.parseInt(startYear);
            int end = Integer.parseInt(endYear);
            List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_plan_batch", null, null, null, null);
            for (EntityRecord entityRecord : entityRecords) {
                Object planYearObj = entityRecord.getFieldValue("plan_year");
                if (planYearObj != null) {
                    String planYearStr = planYearObj.toString();
                    try {
                        int planYear = Integer.parseInt(planYearStr);
                        if (planYear >= start && planYear <= end) {
                            // 符合条件，加入 planList（假设你定义的是 List<String> planList）
                            planList.add(entityRecord.id().getId()); // 或者 add(planYearStr)
                        }
                    } catch (NumberFormatException e) {
                        // 忽略无法解析为整数的值
                        // 可以记录日志：log.warn("Invalid plan_year format: {}", planYearStr);
                    }
                }
            }
            if (ObjectUtil.isNotEmpty(planList)) {
                conditions.append(String.format(" AND c_planned_batch_id IN ('%s') ", String.join("','", planList)));
            }
        }


        String filter = conditions.toString();
//         String sql = "SELECT c_unit_id AS unit, c_category_id AS type, " +
//                "SUM(c_apply_num) AS total_quantity, COUNT(*) AS total_people " +
//                "FROM t_clothing_distribution_details where isdeleted=0 and c_status_info in ('6','7')"
//                ;
        String sql = "SELECT c_unit_id AS unit, c_category_id AS type, " +
                "SUM(c_apply_num) AS total_quantity, COUNT(*) AS total_people " +
                "FROM t_clothing_distribution_details where isdeleted=0 ";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter + "GROUP BY c_unit_id, c_category_id ");
        // 9. 计算合计数据
        int pageSize = Integer.parseInt(queryMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(queryMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(pageNo * pageSize, maps.size());
        List<Map<String, Object>> maps1 = maps.subList(fromIndex, toIndex);
        for (Map<String, Object> map : maps1) {
            if (map.get("unit") != null){
                ID unit = new ID(map.get("unit").toString());
                EntityRecord entityRecord = crudService.queryById(unit);
                map.put("unitName", entityRecord.getName());
            }else {
                map.put("unitName","无单位人员");
            }
            if (map.get("type") != null){
                ID type = new ID(map.get("type").toString());
                EntityRecord entityRecord = crudService.queryById(type);
                map.put("typeName", entityRecord.getName());
            }else {
                map.put("typeName","未分类品类");
            }
        }

        // 10. 最终结果组装
        list.put("dataList", maps1);
        list.put("pageSize", pageSize);
        list.put("pageNo", pageNo);
        list.put("Total", maps.size());
        return list;

    }

    public Map<String, Object> getStatistics(Map<String, Object> queryMap) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> dataList = new ArrayList<>();
        String unit_id = queryMap.get("unit_id") != null ? queryMap.get("unit_id").toString() : null;//单位id
        String startYear = queryMap.get("startYear") != null ? queryMap.get("startYear").toString() : null;
        String endYear = queryMap.get("endYear") != null ? queryMap.get("endYear").toString() : null;
        // 如果 startYear 或 endYear 为 null，则设为当前年份
        if (startYear == null || endYear == null) {
            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            startYear = String.valueOf(currentYear);
            endYear = String.valueOf(currentYear);
        }

        List<String> units = getUnits(unit_id);
        List<String> categorys = getCategory(unit_id);
        List<Integer> yearList = getYearList(startYear, endYear);

        for (String unit : units) {
            for (String category : categorys) {
                Map<String, Object> unitStats = new HashMap<>();
                List<Map<String, Object>> list = new ArrayList<>();
                if ("无单位人员".equals(unit)) {
                    unitStats.put("unitName", "无单位人员");
                } else {
                    ID unitId = new ID(unit);
                    EntityRecord entityRecord = crudService.queryById(unitId);
                    unitStats.put("unitName", entityRecord.getName());
                    unitStats.put("unified_credit_code", entityRecord.getFieldValue("unified_credit_code")!=null?entityRecord.getFieldValue("unified_credit_code"):"");
                }
                if ("无品类".equals(category)) {
                    unitStats.put("typeName", "无品类");
                } else {
                    ID categoryId = new ID(category);
                    unitStats.put("typeName", crudService.queryById(categoryId).getName());
                }

                for (int year : yearList) {
                    Map<String, Object> stats = getStatsForUnitCategoryYear(unit, category, year);
                    list.add(stats);
                }
                unitStats.put("dataList", list);

                dataList.add(unitStats);
            }
        }
        int pageSize = Integer.parseInt(queryMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(queryMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(pageNo * pageSize, dataList.size());
        List<Map<String, Object>> maps1 = dataList.subList(fromIndex, toIndex);
        result.put("dataList", maps1);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", dataList.size());
        return result;
    }

    private Map<String, Object> getStatsForUnitCategoryYear(String unit, String category, int year) {
        Map<String, Object> result = new HashMap<>();
        String filter = String.format("plan_year = '%s'", year);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_plan_batch", filter, null, null, null);
        List<String> idList = entityRecords.stream()
                .map(record -> record.id().getId())
                .collect(Collectors.toList());
        String can = " ";
        if (ObjectUtil.isNotEmpty(unit)) {
            if ("无单位人员".equals(unit)) {
                can += " and c_unit_id is null ";
            } else {
                can += String.format(" and c_unit_id = '%s' ", unit);
            }

        }
        if (ObjectUtil.isNotEmpty(category)) {
            if ("无品类".equals(category)) {
                can += " and c_category_id is null ";
            } else {
                can += String.format(" and c_category_id = '%s' ", category);
            }

        }
        if (ObjectUtil.isNotEmpty(idList)) {
            can += String.format("and c_planned_batch_id IN ('%s')", String.join("','", idList));
        }
        String sql = "Select count(c_apply_num) as total from t_Clothing_distribution_details where isdeleted=0";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql + can);
        if (ObjectUtil.isNotEmpty(maps)) {
            result.put("total", maps.get(0).get("total"));
            result.put("year", year);
            return result;
        }
        result.put("total", 0);
        result.put("year", year);
        return result;
    }

    private List<String> getUnits(String unit_id) {
        String sql = "SELECT DISTINCT c_unit_id FROM t_Clothing_distribution_details WHERE isdeleted = 0";
        if (unit_id != null) {
            sql += String.format(" AND c_unit_id = '%s' ", unit_id);
        }
        List<Map<String, Object>> units = crudService.queryListBySql(sql);
        return units.stream()
                .map(unit -> Objects.toString(unit.get("c_unit_id"), "无单位人员"))
                .collect(Collectors.toList());
    }

    private List<String> getCategory(String unit_id) {
        String sql = "SELECT DISTINCT c_category_id FROM t_Clothing_distribution_details WHERE isdeleted = 0 ";
        if (unit_id != null) {
            sql += String.format(" AND c_unit_id = '%s' ", unit_id);
        }
        List<Map<String, Object>> units = crudService.queryListBySql(sql);
        return units.stream()
                .map(unit -> Objects.toString(unit.get("c_category_id"), "无品类"))
                .collect(Collectors.toList());
    }

    //年度获取
    private List<Integer> getYearList(String startYear, String endYear) {
        List<Integer> yearList = new ArrayList<>();
        for (int year = Integer.parseInt(startYear); year <= Integer.parseInt(endYear); year++) {
            yearList.add(year);
        }
        return yearList;
    }


    public Map<String, Object> getSt(Map<String, Object> queryMap) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> dataList = new ArrayList<>();
        String unit_id = queryMap.get("unit_id") != null ? queryMap.get("unit_id").toString() : null;//单位id
        String startYear = queryMap.get("startYear") != null ? queryMap.get("startYear").toString() : null;
        String endYear = queryMap.get("endYear") != null ? queryMap.get("endYear").toString() : null;
        String filter = " ";
        if (ObjectUtil.isNotEmpty(unit_id)) {
            filter += String.format(" and c_unit_id = '%s' ", unit_id);
        }
        String sql = "SELECT c_unit_id, c_category_id, c_planned_batch_id, count(c_apply_num) as total, c_personal_id FROM t_Clothing_distribution_details WHERE isdeleted = 0 ";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter+" GROUP BY c_unit_id,c_category_id,c_planned_batch_id,c_personal_id");
        for (Map<String, Object> map : maps) {
            String cPlannedBatchId = map.get("c_planned_batch_id") != null ? map.get("c_planned_batch_id").toString() : null;
            if (cPlannedBatchId != null) {
                EntityRecord entityRecord = crudService.queryById(new ID(cPlannedBatchId));
                if (startYear != null && endYear != null) {
                    String planYearStr = entityRecord.getFieldValue("plan_year");
                    int start = Integer.parseInt(startYear);
                    int end = Integer.parseInt(endYear);
                    int planYear = Integer.parseInt(planYearStr);
                    if (planYear >= start && planYear <= end) {
                        map.put("plan_year", planYear);
                        dataList.add(map);
                    }
                }
                else {
                    map.put("plan_year", entityRecord.getFieldValue("plan_year"));
                    dataList.add(map);
                }
            }

        }
        for (Map<String, Object> map : dataList) {
            String cPersonalId = map.get("c_personal_id") != null ? map.get("c_personal_id").toString() : null;
            if (cPersonalId != null) {
                EntityRecord stats = getStats(cPersonalId);
                map.put("name", stats.getName());
                map.put("identity_card", stats.getFieldValue("identity_card"));
                int gender = stats.getFieldValue("gender") != null ? stats.getFieldValue("gender") : 1;
                optionManagerService.getOptionList("User_details", "gender").forEach(option -> {
                    if (option.getValue().equals(gender)) {
                        map.put("gender", option.getLabel());
                    }
                });
            }
            String cUnitId = map.get("c_unit_id") != null ? map.get("c_unit_id").toString() : null;
            if (cUnitId != null) {
                EntityRecord stats = crudService.queryRecordById(new ID(cUnitId));
                map.put("unit", stats.getName());
            }
            String cCategoryId = map.get("c_category_id") != null ? map.get("c_category_id").toString() : null;
            if (cCategoryId != null) {
                EntityRecord stats = crudService.queryRecordById(new ID(cCategoryId));
                map.put("category", stats.getName());
            }
        }
        int pageSize = Integer.parseInt(queryMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(queryMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(pageNo * pageSize, dataList.size());
        List<Map<String, Object>> maps1 = dataList.subList(fromIndex, toIndex);
        result.put("dataList", maps1);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", dataList.size());
        return result;

    }

    private EntityRecord getStats(String clothing) {
        ID id = new ID(clothing);
        EntityRecord entityRecord = crudService.queryById(id);
        ID userDetail = entityRecord.getFieldValue("user_detail");
        return crudService.queryById(userDetail);
    }

    public Map<String, Object> getInfo(Map<String, Object> queryMap) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> dataList = new ArrayList<>();
        String unit_id = queryMap.get("unit_id") != null ? queryMap.get("unit_id").toString() : null;//单位id
        String batch_id = queryMap.get("batch_id") != null ? queryMap.get("batch_id").toString() : null;
        String category_id = queryMap.get("category_id") != null ? queryMap.get("category_id").toString() : null;
        String enterprise_id = queryMap.get("enterprise_id") != null ? queryMap.get("enterprise_id").toString() : null;
        String filter = " ";
        if (unit_id != null) {
            filter += String.format(" and info.c_unit_id = '%s' ", unit_id);
        }
        if (batch_id != null) {
            filter += String.format(" and info.c_batch_id = '%s' ", batch_id);
        }
        if (category_id != null) {
            filter += String.format(" and da.c_category_id = '%s' ", category_id);
        }
        if (enterprise_id != null) {
            filter += String.format(" and info.c_enterprise_id = '%s' ", enterprise_id);
        }
//        String sql = "SELECT info.c_unit_id unit_id, da.c_category_id category_id, " +
//                "info.c_batch_id batch_id, info.c_enterprise_id enterprise_id, " +
//                "COUNT(da.c_details_num) total " +
//                "FROM t_Clothing_collection_info info " +
//                "LEFT JOIN t_Clothing_collection_details da ON " +
//                "info.clothing_collection_infoId = da.mdClothing_collection_infoId " +
//                "WHERE info.isdeleted = 0 AND da.isdeleted = 0 ";
        String sql = "SELECT  da.c_category_id category_id, " +
                " info.c_enterprise_id enterprise_id, " +
                "sum(da.c_details_num) totals " +
                "FROM t_Clothing_collection_info info " +
                "LEFT JOIN t_Clothing_collection_details da ON " +
                "info.clothing_collection_infoId = da.mdClothing_collection_infoId " +
                "WHERE info.isdeleted = 0 AND da.isdeleted = 0 ";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter+" group by info.c_enterprise_id,da.c_category_id");
        for (Map<String, Object> map : maps) {
//            String unitId = map.get("unit_id").toString();
//            ID unit = new ID(unitId);
//            map.put("unitName", crudService.queryById(unit).getName());
            String categoryId = map.get("category_id").toString();
            ID category = new ID(categoryId);
            EntityRecord entityRecord1 = crudService.queryById(category);
            if (ObjectUtil.isNotEmpty(entityRecord1)){
                map.put("categoryName",entityRecord1.getName());
                map.put("unit", entityRecord1.getFieldValue("unit")!=null?entityRecord1.getFieldValue("unit"):"");
            }else{
                map.put("categoryName","");
                map.put("unit","");
            }


//            String batchId = map.get("batch_id").toString();
//            ID batch = new ID(batchId);
//            map.put("batchName", crudService.queryById(batch).getName());
            String enterpriseId = map.get("enterprise_id").toString();
            ID enterprise = new ID(enterpriseId);
            map.put("enterpriseName", crudService.queryById(enterprise).getName());
//            String some = String.format("unit_id = '%s' and category_id = '%s' and batch_id = '%s' and enterprise_id = '%s'", unitId, categoryId, batchId, enterpriseId);
            String some = String.format(" and c_category_id = '%s'  and c_enterprise_id = '%s'",  categoryId, enterpriseId);
            sql="SELECT sum(c_num) toNum FROM t_Clothing_collection_mandate WHERE isdeleted=0 ";
            List<Map<String, Object>> maps1 = crudService.queryListBySql(sql + some);
            if (ObjectUtil.isEmpty(maps1)){
                continue;
            }
            Map<String, Object> entityRecord = maps1.get(0);
            if (entityRecord != null) {
                int num =Integer.parseInt(entityRecord.get("toNum")!=null?entityRecord.get("toNum").toString():"0") ;
                map.put("num", num);
                String total = map.get("totals").toString();
                int totalNum = Integer.parseInt(total);
                map.put("totalNum", num - totalNum);
                dataList.add(map);

            }
        }


        int pageSize = Integer.parseInt(queryMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(queryMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(pageNo * pageSize, dataList.size());
        List<Map<String, Object>> maps1 = dataList.subList(fromIndex, toIndex);
        result.put("dataList", maps1);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", dataList.size());
        return result;

    }

    //    明细
    public List<Map<String, Object>> otherInfo(Map<String, Object> queryMap) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        String category_id = queryMap.get("category_id") != null ? queryMap.get("category_id").toString() : null;
        String enterprise_id = queryMap.get("enterprise_id") != null ? queryMap.get("enterprise_id").toString() : null;
        String filter = String.format("  enterprise_id = '%s' ",  enterprise_id);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_collection_info", filter, null, null, null, null);
        for(EntityRecord entityRecord : entityRecords){
            String id = entityRecord.id().getId();
            EntityRecord entityRecord1 = crudService.queryOneRecord("Clothing_collection_details", String.format(" mdClothing_collection_infoId = '%s' and category_id='%s' ", id, category_id), null, null);
            if (ObjectUtil.isNotEmpty(entityRecord1)){
                Map<String, Object> map = new HashMap<>();
                String unitId = entityRecord.getFieldValue("unit_id")!=null?entityRecord.getFieldValue("unit_id").toString():null;
                String info_code = entityRecord.getFieldValue("info_code")!=null?entityRecord.getFieldValue("info_code").toString():"";
                String collection_date = entityRecord.getFieldValue("collection_date").toString();
                String receiver = entityRecord.getFieldValue("receiver").toString();
                String info_status = entityRecord.getFieldValue("info_status").toString();
                List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_collection_info", "info_status");
                for (OptionModel optionModel : optionList) {
                    if (optionModel.getValue().toString().equals(info_status)) {
                        map.put("info_status", optionModel.getLabel());
                        map.put("info_status_value", optionModel.getValue());
                        break;
                    }
                }
                if (unitId!=null){
                    ID  unit = new ID(unitId);
                    map.put("unitName", crudService.queryById(unit).getName());
                }else{
                    map.put("unitName", "");
                }

                map.put("info_code", info_code);
                map.put("collection_date", collection_date);
                map.put("receiver", receiver);

                map.put("address", entityRecord1.getFieldValue("details_num")!=null?entityRecord1.getFieldValue("details_num"):"");
                dataList.add(map);
            }
        }
        return dataList;
    }

    public Map<String, Object> getPerson(Map<String, Object> queryMap) {
        Map<String, Object> result = new HashMap<>();
        String unit_id = queryMap.get("unit_id") != null ? queryMap.get("unit_id").toString() : null;//单位id
        String category_id = queryMap.get("category_id") != null ? queryMap.get("category_id").toString() : null;
        String year = queryMap.get("year") != null ? queryMap.get("year").toString() : null;
        String planYear = queryMap.get("planYear") != null ? queryMap.get("planYear").toString() : null;
        String funds_establishment = queryMap.get("funds_establishment") != null ? queryMap.get("funds_establishment").toString() : null;
        String clothing_classification = queryMap.get("clothing_classification") != null ? queryMap.get("clothing_classification").toString() : null;
        String filter = " ";
        if (unit_id != null) {
            filter += String.format(" and c_unit_id = '%s' ", unit_id);
        }
        if (category_id != null) {
            filter += String.format(" and c_category_id = '%s' ", category_id);
        }
        if (planYear != null){
            String plan = String.format("plan_year = '%s'", year);
            List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_plan_batch", plan, null, null, null);
            List<String> idList = entityRecords.stream()
                    .map(record -> record.id().getId())
                    .collect(Collectors.toList());
            filter  += String.format(" and c_planned_batch_id in ('%s') ", String.join("','", idList));
        }

        List<String> personList = getPersonList(filter, "1", funds_establishment, clothing_classification, year);
        String filter1=filter;
        if (ObjectUtil.isNotEmpty(personList)) {
            filter += String.format(" and c_personal_id in ('%s') ", String.join("','", personList));
        }
        String sql = "SELECT c_unit_id, c_category_id, " +
                "COUNT(DISTINCT c_personal_id) AS total_all, " +
                "COUNT(DISTINCT CASE WHEN c_status_info in( '6','7') THEN c_personal_id END) AS status_total ," +
                "COALESCE(SUM(CASE WHEN c_status_info in( '6','7') THEN c_apply_num ELSE 0 END), 0) AS total "+
                "FROM t_Clothing_distribution_details " +
                "WHERE isdeleted = 0 ";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter + " GROUP BY c_unit_id, c_category_id");
        int man=0;
        int woman=0;
        for (Map<String, Object> map : maps) {
            if (map.get("c_unit_id") == null){
                map.put("unitName", "无单位人员");
            }else{
                ID unit = new ID(map.get("c_unit_id").toString());
                map.put("unitName", crudService.queryById(unit).getName());
            }
            if (map.get("c_category_id") == null){
                map.put("categoryName", "无类别人员");
            }else {
                ID category = new ID(map.get("c_category_id").toString());
                map.put("categoryName", crudService.queryById(category).getName());
            }
            man+=Integer.parseInt(map.get("status_total").toString());
            map.put("gender", "男");
        }
        List<Map<String, Object>> dataList = new ArrayList<>(maps);
        List<String> personList1 = getPersonList(filter1, "2", funds_establishment, clothing_classification, year);
        if (ObjectUtil.isNotEmpty(personList)) {
            filter1 += String.format(" and c_personal_id in ('%s') ", String.join("','", personList1));
        }
        sql = "SELECT c_unit_id, c_category_id, " +
                "COUNT(DISTINCT c_personal_id) AS total_all, " +
                "COUNT(DISTINCT CASE WHEN c_status_info = '6' THEN c_personal_id END) AS status_total, " +
                "COALESCE(SUM(CASE WHEN c_status_info in( '6','7') THEN c_apply_num ELSE 0 END), 0) AS total "+
                "FROM t_Clothing_distribution_details " +
                "WHERE isdeleted = 0 ";

        List<Map<String, Object>> maps1 = crudService.queryListBySql(sql + filter1 + " GROUP BY c_unit_id, c_category_id");

        for (Map<String, Object> map : maps1) {
            if (map.get("c_unit_id") == null){
                map.put("unitName", "无单位人员");
            }else{
                ID unit = new ID(map.get("c_unit_id").toString());
                map.put("unitName", crudService.queryById(unit).getName());
            }
            if (map.get("c_category_id") == null){
                map.put("categoryName", "无类别人员");
            }else {
                ID category = new ID(map.get("c_category_id").toString());
                map.put("categoryName", crudService.queryById(category).getName());
            }
            woman+=Integer.parseInt(map.get("status_total").toString());
            map.put("gender", "女");
        }
        dataList.addAll(maps1);
        int pageSize = Integer.parseInt(queryMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(queryMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(pageNo * pageSize, dataList.size());
        List<Map<String, Object>> maps2 = dataList.subList(fromIndex, toIndex);
        result.put("dataList", maps2);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("man",man);
        result.put("woman",woman);
        result.put("all",man+woman);
        result.put("Total", dataList.size());
        return result;
    }

    private List<String> getPersonList(String filter, String type, String funds_establishment, String clothing_classification, String year) {
        String sql = "SELECT DISTINCT c_personal_id FROM t_Clothing_distribution_details WHERE isdeleted = 0 ";
        if (filter != null) {
            sql += filter;
        }
        List<Map<String, Object>> personal = crudService.queryListBySql(sql);
        List<String> collect = personal.stream()
                .map(unit -> Objects.toString(unit.get("c_personal_id"), "无人员"))
                .collect(Collectors.toList());
        List<String> a = new ArrayList<>();
        for (String personals : collect) {
            if ("无人员".equals(personals)) {
                continue;
            }
            EntityRecord stats = getStats(personals);
            if (year != null) {
                Object releaseDateObj = stats.getFieldValue("first_release_date");
                if (!year.equals(ObjectUtil.isNotEmpty(releaseDateObj) ? releaseDateObj.toString() : null)) {
                    continue;
                }
            }

            if (funds_establishment != null) {
                Object fundEstablishmentObj = stats.getFieldValue("funds_establishment");
                if (!funds_establishment.equals(ObjectUtil.isNotEmpty(fundEstablishmentObj) ? fundEstablishmentObj.toString() : null)) {
                    continue;
                }
            }

            if (clothing_classification != null) {
                Object classificationObj = stats.getFieldValue("clothing_classification");
                if (!clothing_classification.equals(ObjectUtil.isNotEmpty(classificationObj) ? classificationObj.toString() : null)) {
                    continue;
                }
            }


            if (!type.equals(ObjectUtil.isNotEmpty(stats.getFieldValue("gender")) ? stats.getFieldValue("gender").toString() : null)) {
                continue;
            }
            a.add(personals);

        }
        filter = String.format(" user_detail in ('%s') ", String.join("','", a));
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_user", filter, null, null, null);
        return entityRecords.stream()
                .map(unit -> Objects.toString(unit.getFieldValue("clothing_userId"), "无人员"))
                .collect(Collectors.toList());

    }

}
