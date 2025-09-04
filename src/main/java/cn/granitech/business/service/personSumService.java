package cn.granitech.business.service;

import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class personSumService {
    @Autowired
    private CrudService crudService;
    @Autowired
    OptionManagerService optionManagerService;

    public Map<String, Object> sum( Map<String, Object> dataMap) {
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;

        String c_unit_id = getStringParam(dataMap, "unitId");
        String type = getStringParam(dataMap, "type");

        // 收集过滤条件
        StringBuilder whereClause = new StringBuilder("and t_User_details.isdeleted = 0 ");
        if (ObjectUtil.isNotEmpty(dataMap.get("userName"))) {
            whereClause.append(" AND ").append("t_User_details.c_user_name").append(" = '" + dataMap.get("userName") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("gender"))) {
            whereClause.append(" AND ").append("t_User_details.c_gender").append(" = '" + dataMap.get("gender") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("idCard"))) {
            whereClause.append(" AND ").append("t_User_details.c_identity_card").append(" = '" + dataMap.get("idCard") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("policeRankLevel"))) {
            whereClause.append(" AND ").append("t_User_details.c_police_rank_level").append(" = '" + dataMap.get("policeRankLevel") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("policeNumber"))) {
            whereClause.append(" AND ").append("t_User_details.c_police_number").append(" = '" + dataMap.get("policeNumber") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("firstReleaseDate"))) {
            whereClause.append(" AND ").append("t_User_details.c_first_release_date").append(" = '" + dataMap.get("firstReleaseDate") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("position"))) {
            whereClause.append(" AND ").append("t_User_details.c_zhiwu").append(" = '" + dataMap.get("position") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("policeSource"))) {
            whereClause.append(" AND ").append("t_User_details.c_police_source").append(" = '" + dataMap.get("policeSource") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("fundsEstablishment"))) {
            whereClause.append(" AND ").append("t_User_details.c_funds_establishment").append(" = '" + dataMap.get("fundsEstablishment") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("awardDate"))) {
            whereClause.append(" AND ").append("t_User_details.c_award_date").append(" = '" + dataMap.get("awardDate") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("firstPromotionYear"))) {
            whereClause.append(" AND ").append("t_User_details.c_first_promotion_year").append(" = '" + dataMap.get("firstPromotionYear") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("phone"))) {
            whereClause.append(" AND ").append("t_User_details.c_phone").append(" = '" + dataMap.get("phone") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("phoneNumber"))) {
            whereClause.append(" AND ").append("t_User_details.c_phone_number").append(" = '" + dataMap.get("phoneNumber") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("increaseDate"))) {
            whereClause.append(" AND ").append("t_User_details.c_increase_date").append(" = '" + dataMap.get("increaseDate") + "'");
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("clothingClassification"))) {
            whereClause.append(" AND ").append("t_User_details.c_clothing_classification").append(" = '" + dataMap.get("clothingClassification") + "'");
        }
        String innerJoinSql="";
        //判断是否有警种的条件 1 辅警 2 民警
        if (ObjectUtil.isNotEmpty(dataMap.get("policeForce"))) {
            if (DataProcessingUtil.parseInteger(dataMap.get("policeForce"))==1){//辅警
                innerJoinSql=" inner join t_clothing_auxiliary\n" +
                        "on c_user_detail=user_detailsid and t_clothing_auxiliary.isdeleted=0 \n";
            }else if (DataProcessingUtil.parseInteger(dataMap.get("policeForce"))==2){//民警
                innerJoinSql=" inner join t_clothing_user\n" +
                        "on c_user_detail=user_detailsid and t_clothing_user.isdeleted=0 \n";
            }
        }
        Map<String, Object> response = new HashMap<>();
        try {
            switch (type) {
                case "c_parent_id":
                    response.putAll(queryByParentUnit(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "c_clothing_classification":
                    response.putAll(queryByClothingClassification(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "c_police_rank_level":
                    response.putAll(queryByPoliceRankLevel(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "c_funds_establishment":
                    response.putAll(queryByFundsEstablishment(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "c_zhiwu":
                    response.putAll(queryByPosition(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "d": // 高警/非高警
                    response.putAll(queryByHighPolice(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "e": // 新警
                    response.putAll(queryByNewPolice(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                case "g": // 单位职能
                    response.putAll(queryByUnitFunction(innerJoinSql,c_unit_id, whereClause.toString(), fromIndex, pageSize, pageNo));
                    break;
                default:
                    response.putAll(queryDefault(innerJoinSql,whereClause.toString(), fromIndex, pageSize, pageNo));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        return response;
    }
    private void addCondition(StringBuilder where, List<String> params, String field, String value) {
        if (ObjectUtil.isNotEmpty(value) && !"null".equals(value)) {
            where.append(" AND ").append(field).append(" = ? ");
            params.add(value);
        }
    }
    private Map<String, Object> queryWithPaging(String sql, int fromIndex, int pageSize,  int pageNo,int type) {
        String limit = String.format(" LIMIT %d OFFSET %d ", pageSize, fromIndex);

        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);

        List<Map<String, Object>> dataList = crudService.queryListBySql(sql + limit);

        // 获取单位名映射
        Set<String> unitIds = dataList.stream()
                .map(map -> map.get("c_unit_id") != null ? map.get("c_unit_id").toString() : "")
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        List<EntityRecord> units = crudService.queryListRecord("Unit", null, null, null, null);
        Map<String, String> unitNameMap = units.stream()
                .collect(Collectors.toMap(r -> r.id().getId(), EntityRecord::getName));
        Map<String, String> unitFunctionnMap = units.stream()
                .collect(Collectors.toMap(r -> r.id().getId(), a->a.getFieldValue("main_function")!=null?a.getFieldValue("main_function").toString():"无单位职能"));
        for (Map<String, Object> item : dataList) {
            String id = (String) item.get("c_unit_id");
            item.put("unitName", unitIds.contains(id) ? unitNameMap.getOrDefault(id, "无单位人员") : "无单位人员");
            if (1==type) {
                item.put("unitFunction", unitIds.contains(id) ? unitFunctionnMap.getOrDefault(id, "无单位职能") : "无单位职能");
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dataList", dataList);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", mapList.size());

        return result;
    }

    private Map<String, Object> queryWithPaging(String name,String sql, int fromIndex, int pageSize,  int pageNo) {
        String limit = String.format(" LIMIT %d OFFSET %d ", pageSize, fromIndex);

        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql + limit);

        // 获取单位名映射
        Set<String> unitIds = dataList.stream()
                .map(map -> map.get("c_unit_id") != null ? map.get("c_unit_id").toString() : "")
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        List<EntityRecord> units = crudService.queryListRecord("Unit", null, null, null, null);
        Map<String, String> unitNameMap = units.stream()
                .collect(Collectors.toMap(r -> r.id().getId(), EntityRecord::getName));

        for (Map<String, Object> item : dataList) {
            String id = (String) item.get("c_unit_id");
            item.put("unitName", name);
            item.put("subordinateUnit", unitIds.contains(id) ? unitNameMap.getOrDefault(id, "无单位人员") : "无单位人员");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dataList", dataList);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", mapList.size());

        return result;
    }
    private Map<String, Object> queryByHighPolice(String innerJoinSql,String unitId, String where,  int fromIndex, int pageSize, int pageNo) {
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id,c_police_rank_level, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE t_User_details.c_unit_id = '%s' %s " +
                        "GROUP BY t_User_details.c_unit_id, c_police_rank_level",
                unitId, where);

        List<Map<String, Object>> levelList = crudService.queryListBySql(baseSql);
        List<String> highLevel = new ArrayList<>();
        List<String> normalLevel = new ArrayList<>();
        List<String> cPoliceRankLevel = levelList.stream().map(r -> r.get("c_police_rank_level").toString()).collect(Collectors.toList());

        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_police_rank", String.format("clothing_police_rankId in ('%s')", String.join("','", cPoliceRankLevel)), null, null, null);
        Map<Boolean, List<String>> clothingPoliceRankMap = entityRecords.stream()
                .collect(Collectors.groupingBy(
                        record -> (Boolean) record.getFieldValue("is_high_police")!=null?record.getFieldValue("is_high_police"): false,
                        Collectors.mapping(record -> record.id().getId(), Collectors.toList())
                ));
        if (clothingPoliceRankMap.containsKey(true)){
            highLevel.addAll(clothingPoliceRankMap.get(true));
        }else {
            normalLevel.addAll(clothingPoliceRankMap.get(false));
        }


        String inClauseHigh = highLevel.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));
        String inClauseNormal = normalLevel.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));

        String highSql = String.format(
                "SELECT " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        "WHERE isdeleted = 0 AND c_unit_id = '%s' AND c_police_rank_level IN (%s) %s",
                unitId, inClauseHigh, where);

        String normalSql = String.format(
                "SELECT " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        "WHERE isdeleted = 0 AND c_unit_id = '%s' AND c_police_rank_level IN (%s) %s",
                unitId, inClauseNormal, where);

        List<Map<String, Object>> policeList = new ArrayList<>();
        if (!highLevel.isEmpty()) {
            List<Map<String, Object>> highResult = crudService.queryListBySql(highSql);
            highResult.forEach(map -> map.put("seniorPolice", "高警"));
            policeList.addAll(highResult);
        }

        if (!normalLevel.isEmpty()) {
            List<Map<String, Object>> normalResult = crudService.queryListBySql(normalSql);
            normalResult.forEach(map -> map.put("seniorPolice", "非高警"));
            policeList.addAll(normalResult);
        }

        int total = policeList.size();
        int toIndex = Math.min(pageNo * pageSize, total);
        List<Map<String, Object>> dataList = policeList.subList(fromIndex, toIndex);

        Map<String, Object> result = new HashMap<>();
        result.put("dataList", dataList);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", total);
        return result;
    }
    private Map<String, Object> queryByNewPolice(String innerJoinSql,String unitId, String where, int fromIndex, int pageSize, int pageNo) {
        String baseSql = String.format(
                "SELECT CASE WHEN EXTRACT(YEAR FROM c_first_release_date::DATE) = EXTRACT(YEAR FROM CURRENT_DATE) " +
                        "THEN '本年度' ELSE '其他年度' END AS newPolice, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE t_User_details.c_unit_id = '%s' AND c_first_release_date IS NOT NULL %s " +
                        "GROUP BY newPolice",
                unitId, where);

        List<Map<String, Object>> dataList = crudService.queryListBySql(baseSql);
        int total = dataList.size();

        int toIndex = Math.min(pageNo * pageSize, total);
        List<Map<String, Object>> paginatedList = dataList.subList(fromIndex, toIndex);
        ID unit=new ID(unitId);
        EntityRecord entityRecord = crudService.queryById(unit);
        String unitName = entityRecord.getName();
        for (Map<String, Object> item : paginatedList) {

            item.put("unitName", unitName);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dataList", paginatedList);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", total);
        return result;
    }
    private Map<String, Object> queryByUnitFunction(String innerJoinSql,String parentId, String where, int fromIndex, int pageSize, int pageNo) {
        String subUnitsSql = String.format("SELECT unitid FROM t_Unit WHERE isdeleted = 0 AND c_parent_id = '%s'", parentId);
        List<Map<String, Object>> subUnits = crudService.queryListBySql(subUnitsSql);
        List<String> allUnitIds = subUnits.stream()
                .map(m -> m.get("unitid").toString())
                .distinct()
                .collect(Collectors.toList());
        allUnitIds.add(parentId);

        String inClause = allUnitIds.stream()
                .map(id -> "'" + id + "'")
                .collect(Collectors.joining(","));

        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE t_User_details.c_unit_id IN (%s) %s " +
                        "GROUP BY t_User_details.c_unit_id",
                inClause, where);

        return queryWithPaging(baseSql, fromIndex, pageSize, pageNo,1);
    }

    private Map<String, Object> queryByParentUnit(String innerJoinSql,String parentId, String where, int from, int size, int pageNo) {
        String subUnitsSql = String.format("SELECT unitid FROM t_Unit WHERE isdeleted = 0 AND c_parent_id = '%s'", parentId);
        List<Map<String, Object>> subUnits = crudService.queryListBySql(subUnitsSql);
        List<String> allUnitIds = subUnits.stream()
                .map(m -> m.get("unitid").toString())
                .distinct()
                .collect(Collectors.toList());
        allUnitIds.add(parentId);

        String inClause = allUnitIds.stream()
                .map(id -> "'" + id + "'")
                .collect(Collectors.joining(","));
        ID id = new ID(parentId);
        EntityRecord entityRecord = crudService.queryById(id);
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE  t_User_details.c_unit_id IN (%s) %s " +
                        " GROUP BY t_User_details.c_unit_id ",
                inClause, where);

        return queryWithPaging(entityRecord.getName(),baseSql, from, size, pageNo);
    }

    private Map<String, Object> queryByClothingClassification(String innerJoinSql,String unitId, String where, int from, int size, int pageNo) {
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id, c_clothing_classification, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE  t_User_details.c_unit_id = '%s' %s " +
                        "GROUP BY t_User_details.c_unit_id, c_clothing_classification",
                unitId, where);

        return queryGroupedData(unitId, "c_clothing_classification", "clothing_classification", baseSql, from, size, pageNo);
    }

    private Map<String, Object> queryByPoliceRankLevel( String innerJoinSql,String unitId, String where, int from, int size, int pageNo) {
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id, c_police_rank_level, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE  t_User_details.c_unit_id = '%s' %s " +
                        "GROUP BY t_User_details.c_unit_id,c_police_rank_level",
                unitId, where);





        return queryGroupedData(unitId, "c_police_rank_level", "police_rank_level", baseSql, from, size, pageNo);
    }

    private Map<String, Object> queryGroupedData(
            String unitId,
            String groupField,
            String groupLabelKey,
            String baseSqlTemplate,
            int fromIndex,
            int pageSize,
            int pageNo) {

        String baseSql = String.format(baseSqlTemplate, unitId);
        List<Map<String, Object>> dataSize = crudService.queryListBySql(baseSql);
        String paginatedSql = baseSql + String.format(" LIMIT %d OFFSET %d", pageSize, fromIndex);

        List<Map<String, Object>> dataList = crudService.queryListBySql(paginatedSql);
        Map<String, String> labelMap = getOptionLabelMap("User_details", groupLabelKey);
        Set<String> unitIds = dataList.stream()
                .map(map -> map.get("c_unit_id") != null ? map.get("c_unit_id").toString() : "")
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        Map<String, Object> result = new HashMap<>();
        List<EntityRecord> units = crudService.queryListRecord("Unit", null, null, null, null);
        Map<String, String> unitNameMap = units.stream()
                .collect(Collectors.toMap(r -> r.id().getId(), EntityRecord::getName));
        if (groupLabelKey.equals("police_rank_level")){
            List<EntityRecord> level=crudService.queryListRecord("Clothing_police_rank", null, null, null, null);
            Map<String, String> levelMap = level.stream()
                    .collect(Collectors.toMap(r -> r.id().getId(), EntityRecord::getName));
            for (Map<String, Object> item : dataList) {
                String id = (String) item.get("c_unit_id");
                item.put("unitName", unitIds.contains(id) ? unitNameMap.getOrDefault(id, "无单位人员") : "无单位人员");
                String levelId = (String) item.get("c_police_rank_level");
                item.put("police_rank_level", levelMap.getOrDefault(levelId, "未知"));
            }
            result.put("dataList", dataList);
            result.put("Total", dataSize.size());
            result.put("pageSize", pageSize);
            result.put("pageNo", pageNo);
        }else{
            for (Map<String, Object> item : dataList) {
                Object value = item.get(groupField);
                String id = (String) item.get("c_unit_id");
                item.put("unitName", unitIds.contains(id) ? unitNameMap.getOrDefault(id, "无单位人员") : "无单位人员");
                if (value != null) {
                    item.put(groupLabelKey, labelMap.getOrDefault(value.toString(), "未知"));
                }
            }


            result.put("dataList", dataList);
            result.put("Total", dataSize.size());
            result.put("pageSize", pageSize);
            result.put("pageNo", pageNo);

        }

        return result;
    }

    private Map<String, Object> queryByFundsEstablishment(String innerJoinSql,String unitId, String where,  int from, int size, int pageNo) {
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id,c_funds_establishment, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE  t_User_details.c_unit_id = '%s' %s " +
                        "GROUP BY t_User_details.c_unit_id,c_funds_establishment",
                unitId, where);

        return queryGroupedData(unitId, "c_funds_establishment", "funds_establishment", baseSql, from, size, pageNo);
    }

    private Map<String, Object> queryByPosition(String innerJoinSql, String unitId, String where, int from, int size, int pageNo) {
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id,c_zhiwu, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE  t_User_details.c_unit_id = '%s' %s " +
                        "GROUP BY t_User_details.c_unit_id,t_User_details.c_zhiwu",
                unitId, where);

        return queryGroupedData(unitId, "c_zhiwu", "zhiwu", baseSql, from, size, pageNo);
    }

//    private Map<String, Object> queryByFirstReleaseYear(String unitId, String where, int from, int size, int pageNo) {
//        String baseSql = String.format(
//                "SELECT CASE WHEN EXTRACT(YEAR FROM c_first_release_date::DATE) = EXTRACT(YEAR FROM CURRENT_DATE) THEN '本年度' ELSE '其他年度' END AS newPolice, " +
//                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
//                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
//                        "COUNT(*) AS all " +
//                        "FROM t_User_details " +
//                        "WHERE  c_unit_id = '%s' AND c_first_release_date IS NOT NULL %s " +
//                        "GROUP BY newPolice",
//                unitId, where);
//
//        return queryGroupedData(unitId, "newPolice", "year_type", baseSql, from, size, pageNo);
//    }

    private Map<String, Object> queryDefault(String innerJoinSql, String where, int from, int size, int pageNo) {
        String baseSql = String.format(
                "SELECT t_User_details.c_unit_id, " +
                        "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                        "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                        "COUNT(*) AS all " +
                        "FROM t_User_details " +
                        innerJoinSql+
                        "WHERE 1=1 %s GROUP BY t_User_details.c_unit_id",
                where);

        return queryWithPaging(baseSql, from, size,  pageNo,0);
    }

    private Map<String, String> getOptionLabelMap(String entity, String field) {
        return optionManagerService.getOptionList(entity, field).stream()
                .collect(Collectors.toMap(a -> a.getValue().toString(), OptionModel::getLabel));
    }

    private String getStringParam(Map<String, Object> dataMap, String key) {
        return String.valueOf(dataMap.getOrDefault(key, ""));
    }

    public Map<String, Object> getSimplifiedGroupedStatistics(Map<String, Object> dataMap) {
        String unitId = ObjectUtil.isNotEmpty(dataMap.get("unitId"))?dataMap.get("unitId").toString():"";
        String employmentType = ObjectUtil.isNotEmpty(dataMap.get("employmentType"))?dataMap.get("employmentType").toString():"";
        boolean includeSubUnits = (boolean) dataMap.get("includeSubUnits");

        int year = LocalDate.now().getYear();
        // 初始化结果结构
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> unitStats = new ArrayList<>();

        // 1. 获取要统计的单位列表
        List<String> unitNames = new ArrayList<>();
        if (unitId != null && !unitId.isEmpty()) {
            unitNames.add(unitId);
        }

        if (includeSubUnits) {
            String subunitSql = "SELECT unitid FROM t_unit WHERE c_parent_id = '%s'";
//            List<Map<String, Object>> subunitList = crudService.queryListBySql(subunitSql, unitName);
            List<Map<String, Object>> subunitList = crudService.queryListBySql(String.format(subunitSql, unitId));
            if (subunitList.size() > 0) {
                subunitList.forEach(map -> unitNames.add(map.get("unitid").toString()));
            }
        }

        // 2. 按单位分组统计
        if (ObjectUtil.isNotEmpty(unitNames)) {
            for (String currentUnit : unitNames) {
                // 3. 查询当前单位的人员基础信息（包含着装分类）
                String personnelSql = String.format("SELECT user_detailsid, c_user_name, c_gender, c_first_release_date, c_clothing_classification FROM t_User_details " +
                        "WHERE c_unit_id = '%s' AND c_funds_establishment = '%s' and isdeleted =0", currentUnit, employmentType);
                List<Map<String, Object>> personnelList = crudService.queryListBySql(personnelSql);

                // 4. 按着装分类分组人员
                Map<String, List<Map<String, Object>>> personnelByUniform = personnelList.stream()
                        .collect(Collectors.groupingBy(
                                person -> person.get("c_clothing_classification") != null ?
                                        person.get("c_clothing_classification").toString() : "未分类"
                        ));

                // 5. 为每个着装分类创建统计条目
                for (Map.Entry<String, List<Map<String, Object>>> entry : personnelByUniform.entrySet()) {
                    String uniformType = entry.getKey();
                    List<Map<String, Object>> uniformPersonnel = entry.getValue();

                    // 初始化统计项
                    Map<String, Integer> initial = new HashMap<>();
                    Map<String, Integer> naturalIncrease = new HashMap<>();
                    Map<String, Integer> transferIncrease = new HashMap<>();
                    Map<String, Integer> decrease = new HashMap<>();
                    Map<String, Integer> finall = new HashMap<>();

                    initial.put("male", 0);
                    initial.put("female", 0);
                    naturalIncrease.put("male", 0);
                    naturalIncrease.put("female", 0);
                    transferIncrease.put("male", 0);
                    transferIncrease.put("female", 0);
                    decrease.put("male", 0);
                    decrease.put("female", 0);
                    finall.put("male", 0);
                    finall.put("female", 0);

                    // 6. 获取当前着装分类人员的异动记录
                    Set<String> personnelIds = uniformPersonnel.stream()
                            .map(person -> (person.get("user_detailsid").toString()))
                            .collect(Collectors.toSet());

                    Map<String, Boolean> transferInMap = queryTransferRecords(personnelIds, true, year);
                    Map<String, Boolean> transferOutMap = queryTransferRecords(personnelIds, false, year);

                    // 7. 统计当前着装分类人员
                    for (Map<String, Object> person : uniformPersonnel) {
                        String id = (person.get("user_detailsid").toString());
                        String gender = person.get("c_gender").toString();
                        String genderKey = gender.equals("1") ? "male" : "female";
                        Date firstHireDate = (Date) person.get("c_first_release_date");
                        int hireYear = getYearFromDate(firstHireDate);

                        // 判断逻辑
                        if (transferOutMap.containsKey(id)) {
                            decrease.put(genderKey, decrease.get(genderKey) + 1);
                            continue;
                        }

                        if (transferInMap.containsKey(id)) {
                            transferIncrease.put(genderKey, transferIncrease.get(genderKey) + 1);
                            finall.put(genderKey, finall.get(genderKey) + 1);
                            continue;
                        }

                        if (hireYear == year) {
                            naturalIncrease.put(genderKey, naturalIncrease.get(genderKey) + 1);
                            finall.put(genderKey, finall.get(genderKey) + 1);
                            continue;
                        }

                        initial.put(genderKey, initial.get(genderKey) + 1);
                        finall.put(genderKey, finall.get(genderKey) + 1);
                    }

                    // 8. 组装当前单位+着装分类的统计结果
                    Map<String, Object> statEntry = new HashMap<>();
                    EntityRecord record = crudService.queryById(new ID(currentUnit));
                    statEntry.put("unit_name", record.getName());
                    List<OptionModel> optionList = optionManagerService.getOptionList("User_details", "funds_establishment");
                    for (OptionModel optionModel : optionList) {
                        if (optionModel.getValue().toString().equals(uniformType)) {
                            statEntry.put("uniform_type", optionModel.getLabel());
                        }
                    }

                    statEntry.put("initial", initial);
                    statEntry.put("increase", of(
                            "natural", naturalIncrease,
                            "transfer", transferIncrease
                    ));
                    statEntry.put("decrease", decrease);
                    statEntry.put("final", finall);
                    statEntry.put("total", finall.get("male") + finall.get("female"));

                    unitStats.add(statEntry);
                }
            }
        }

        // 9. 计算合计数据
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(pageNo * pageSize, unitStats.size());
        List<Map<String, Object>> maps1 = unitStats.subList(fromIndex, toIndex);


        // 10. 最终结果组装
        result.put("units", maps1);
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("Total", unitStats.size());
        return result;
    }

    // 查询异动记录辅助方法
    private Map<String, Boolean> queryTransferRecords(Set<String> personnelIds, boolean type, int year) {
        if (personnelIds.isEmpty()) {
            return Collections.emptyMap();
        }

        // 第一步：查询这些人员对应的被装人员ID
        String inClause = personnelIds.stream()
                .map(id -> "'" + id + "'") // 添加单引号
                .collect(Collectors.joining(","));

        String uniformPersonSql = "SELECT clothing_userId FROM t_Clothing_user " +
                "WHERE c_user_detail IN (" + inClause + ")";
        List<Map<String, Object>> uniformPersons = crudService.queryListBySql(uniformPersonSql);
        if (uniformPersons.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<String> uniformPersonIds = uniformPersons.stream()
                .map(map -> (map.get("clothing_userId").toString()))
                .collect(Collectors.toSet());

        if (uniformPersonIds.isEmpty()) {
            return Collections.emptyMap();
        }

        // 第二步：查询这些被装人员的异动记录
        // 修改后的 transferSql 构建逻辑
        String transferInClause = uniformPersonIds.stream()
                .map(id -> "'" + id + "'")
                .collect(Collectors.joining(","));
        String transferSql = "";
        if (type) {
            transferSql = "SELECT up.clothing_userId " +
                    "FROM t_Clothing_personnel_transfer tr " +
                    "JOIN t_Clothing_user up ON tr.c_personnel_id = up.clothing_userId " +
                    "WHERE tr.c_personnel_id IN (" + transferInClause + ") " +
                    "AND EXTRACT(YEAR FROM tr.c_transfer_in_date) = " + year + " AND tr.isdeleted=0"; // 使用EXTRACT更规范

        } else {
            transferSql = "SELECT up.clothing_userId " +
                    "FROM t_Clothing_personnel_transfer tr " +
                    "JOIN t_Clothing_user up ON tr.c_personnel_id = up.clothing_userId " +
                    "WHERE tr.c_personnel_id IN (" + transferInClause + ") " +
                    "AND EXTRACT(YEAR FROM tr.c_transfer_out_date) = " + year + " AND tr.isdeleted=0"; // 使用EXTRACT更规范
        }


        List<Map<String, Object>> records = crudService.queryListBySql(transferSql);

        return records.stream()
                .map(map -> (map.get("clothing_userId").toString()))
                .collect(Collectors.toMap(id -> id, id -> true, (oldVal, newVal) -> newVal));
    }

    /**
     * 获取所有单位、着装分类和需要查询的年份，并进行统计。
     * TODO
     *
     * @return List<Map < String, Object>> 格式的数据
     */
    public Map<String, Object> getStatistics(Map<String, Object> dataMap) {
        List<String> maps = (List<String>) dataMap.get("startYear");
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int fromIndex = (pageNo - 1) * pageSize;
        Integer startYear = ObjectUtil.isNotEmpty(maps)?Integer.parseInt(maps.get(0)):null;
        Integer endYear = ObjectUtil.isNotEmpty(maps)?Integer.parseInt(maps.get(1)):null;
        List<OptionModel> optionList = optionManagerService.getOptionList("User_details", "clothing_classification");
        Map<Integer, String> option = optionList.stream().collect(Collectors.toMap(OptionModel::getValue, OptionModel::getLabel));
        String sql = String.format("SELECT " +
                "c_unit_id AS unit, " +
                "c_clothing_classification AS category, " +
                "EXTRACT(YEAR FROM c_first_release_date) AS year, " +
                "SUM(CASE WHEN c_gender = '1' THEN 1 ELSE 0 END) AS man, " +
                "SUM(CASE WHEN c_gender = '2' THEN 1 ELSE 0 END) AS woman, " +
                "COUNT(*) AS total " +
                "FROM t_User_details " +
                "WHERE isdeleted = 0 " +
                "AND EXTRACT(YEAR FROM c_first_release_date) BETWEEN %d AND %d " +
                "GROUP BY c_unit_id, c_clothing_classification, year", startYear, endYear);
        String limit = String.format(" LIMIT %d OFFSET %d", pageSize, fromIndex);

        List<Map<String, Object>> totalAll = crudService.queryListBySql(sql);
        List<Map<String, Object>> results = crudService.queryListBySql(sql + limit);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Unit", null, null, null, null, "unit_name","unitId");
        Map<String, String> collect = entityRecords.stream()
                .collect(Collectors.toMap(
                        record -> record.id().getId(),
                        record -> record.getFieldValue("unit_name")!=null?record.getFieldValue("unit_name").toString():"未知单位",
                        (existing, replacement) -> existing // 处理重复 key，默认保留第一个
                ));
        // 用于存储最终结果
        Map<String, Map<Integer, Map<String, Integer>>> unitCategoryYearData = new HashMap<>();

        for (Map<String, Object> result : results) {
            String unit = (String) result.get("unit");
            String category = result.get("category").toString();
            int year = ((Number) result.get("year")).intValue();
            int man = ((Number) result.get("man")).intValue();
            int woman = ((Number) result.get("woman")).intValue();
            int total = ((Number) result.get("total")).intValue();

            // 创建 unit_category 的唯一键
            String unitCategoryKey = unit + "_" + category;

            // 如果 unit_category 不存在，则初始化
            if (!unitCategoryYearData.containsKey(unitCategoryKey)) {
                unitCategoryYearData.put(unitCategoryKey, new HashMap<>());
            }

            // 获取或创建该 unit_category 下的年份数据
            Map<Integer, Map<String, Integer>> yearData = unitCategoryYearData.get(unitCategoryKey);

            // 如果该年份数据不存在，则初始化
            if (!yearData.containsKey(year)) {
                yearData.put(year, new HashMap<>());
            }

            // 获取该年份的数据
            Map<String, Integer> genderData = yearData.get(year);

            // 存储 man, woman, total 数据
            genderData.put("man", man);
            genderData.put("woman", woman);
            genderData.put("total", total);
        }

        // 构建最终结果列表
        List<Map<String, Object>> finalResults = new ArrayList<>();

        for (String unitCategoryKey : unitCategoryYearData.keySet()) {
            Map<Integer, Map<String, Integer>> yearDataMap = unitCategoryYearData.get(unitCategoryKey);

            // 分解 unit 和 category
            String[] parts = unitCategoryKey.split("_");
            String unit = parts[0];
            String category = parts.length > 1 ? option.get(Integer.valueOf(parts[1]))  : "未分类";
            if (ObjectUtil.isNotEmpty(unit)) {
                unit=  collect.get(unit);
            }else{
                unit = "无单位";
            }

            // 创建最终结果项
            Map<String, Object> finalResultItem = new HashMap<>();
            finalResultItem.put("unitName", unit);
            finalResultItem.put("category", category);

            // 构建 years 列表
            List<Map<String, Object>> yearsList = new ArrayList<>();

            for (int year = startYear; year <= endYear; year++) {
                Map<String, Object> yearEntry = new HashMap<>();
                yearEntry.put("year", year);

                if (yearDataMap.containsKey(year)) {
                    Map<String, Integer> genderData = yearDataMap.get(year);
                    yearEntry.put("man", genderData.get("man"));
                    yearEntry.put("woman", genderData.get("woman"));
                    yearEntry.put("total", genderData.get("total"));
                } else {
                    // 如果该年份没有数据，则填充 0
                    yearEntry.put("man", 0);
                    yearEntry.put("woman", 0);
                    yearEntry.put("total", 0);
                }

                yearsList.add(yearEntry);
            }

            // 添加到最终对象中
            finalResultItem.put("years", yearsList);

            // 加入最终结果列表
            finalResults.add(finalResultItem);
        }


        // 准备返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("dataList", finalResults);
        resultMap.put("pageSize", pageSize);
        resultMap.put("pageNo", pageNo);
        resultMap.put("Total", totalAll.size());

        return resultMap;
    }


    // 从Date获取年份
    private int getYearFromDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.YEAR);
    }

    public static <K, V> Map<K, V> of(K k1, V v1, K k2, V v2) {
        Map<K, V> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        return map;
    }
}
