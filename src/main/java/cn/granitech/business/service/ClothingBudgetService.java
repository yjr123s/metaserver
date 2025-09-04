package cn.granitech.business.service;

import cn.granitech.business.service.entity.ClothingStatisticsService;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClothingBudgetService {
    @Autowired
    private CrudService crudService;
    @Autowired
    private ClothingStatisticsService statisticsService;
    @Autowired
    private OptionManagerService optionManagerService;

    /**
     * @Description 预算换发汇总表
     * @param map
     * @Author liding
     * @return List<Map < String, Object>>
     */
    @Transactional
    public Map<String, Object> getBudgetChange(Map<String, Object> map) {
        String batchId = map.get("batchId").toString(); // 批次id
        Integer category = "".equals(map.get("category")) ? null : Integer.parseInt(map.get("category").toString());
        String unitId = "".equals(map.get("unitId")) ? null : map.get("unitId").toString();
        Integer pageSize = (Integer) map.getOrDefault("pageSize", 10); // 默认每页10条记录
        Integer pageNum = (Integer) map.getOrDefault("pageNum", 1); // 默认第1页

        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder(
                "SELECT\n" +
                        "  distribution_details.c_unit_id AS unit, --单位\n" +
                        "  distribution_details.c_batch_id AS batch_id, --批次\n" +
                        "  batch.c_start_date AS start_date, --批次开始日期\n" +
                        "  user_details.c_first_release_date AS first_date, --首发日期\n" +
                        "  user_details.c_clothing_classification AS classification, --着装分类\n" +
                        "  distribution_details.c_category_id AS category, --品类\n" +
                        "  clothing_user.clothing_userid AS clothing_user, --被装人员\n" +
                        "  user_details.user_detailsid AS user_id, --用户Id\n" +
                        "  distribution_details.c_apply_num AS apply_num, --发放数量\n" +
                        "  distribution_details.c_add_num AS add_num, --增发\n" +
                        "  distribution_details.c_re_num AS re_num, --补发\n" +
                        "  directory.c_directory_name AS directory, --品类名称\n" +
                        "  directory.c_budget_price AS price --品类名称\n" +
                        "FROM\n" +
                        "  t_clothing_distribution_details distribution_details\n" +
                        "  LEFT JOIN t_clothing_user clothing_user ON clothing_user.clothing_userId = distribution_details.c_personal_id\n" +
                        "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                        "  LEFT JOIN t_clothing_budget_batch batch ON batch.clothing_budget_batchid = distribution_details.c_batch_id\n" +
                        "  LEFT JOIN t_clothing_category_directory directory ON distribution_details.c_category_id = directory.clothing_category_directoryId\n" +
                        "WHERE\n" +
                        "  distribution_details.isdeleted = 0\n" +
                        "  AND distribution_details.c_category = 1\n" +
                        "  AND distribution_details.c_batch_id = '" + batchId + "'\n"
        );

        if (category != null) {
            baseSQL.append("AND user_details.c_clothing_classification = ").append(category).append("\n");
        }
        if (unitId != null) {
            baseSQL.append("AND distribution_details.c_unit_id = '").append(unitId).append("'\n");
        }

        // 计算总数的SQL
        String countSQL = "SELECT COUNT(*) FROM (" + baseSQL.toString() + ") AS subquery";

        // 数据查询SQL
        String sql = baseSQL.toString() +
                "LIMIT " + pageSize + " OFFSET " + ((pageNum - 1) * pageSize);

        // 查询总数
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);
        Long total = countMap == null || !countMap.containsKey("count") ? 0L : (Long) countMap.get("count");

        // 查询数据
        List<Map<String, Object>> detailMapList = crudService.queryListBySql(sql);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Map<String, Object> detailMap : detailMapList) {
            Map<String, Object> dataMap = new HashMap<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate start_date = LocalDate.parse(detailMap.get("start_date").toString(), formatter); // 批次开始日期
            LocalDate first_date = LocalDate.parse(detailMap.get("first_date").toString(), formatter); // 首发日期
            int addNum = detailMap.get("add_num") == null ? 0 : Integer.parseInt(detailMap.get("add_num").toString()); // 增发
            int reNum = detailMap.get("re_num") == null ? 0 : Integer.parseInt(detailMap.get("re_num").toString()); // 补发
            int newNum = 0; // 新警
            int changeNum = 0; // 着装变化
            int applyNum = 0; // 换发

            String changeSQL = "SELECT *\n" +
                    "FROM t_clothing_category\n" +
                    "WHERE c_personnel_id = '" + detailMap.get("clothing_user").toString() + "'\n" +
                    "ORDER BY ABS(EXTRACT(EPOCH FROM (CURRENT_DATE - modifiedon))) ASC\n" +
                    "LIMIT 1";
            Map<String, Object> changeMap = crudService.queryMapBySql(changeSQL);
            if (ObjectUtil.isNotEmpty(changeMap) && !(changeMap.get("c_clothing_category").equals(changeMap.get("c_new_clothing_category")))) {
                changeNum += Integer.parseInt(detailMap.get("apply_num").toString());
            } else if (start_date.getYear() == first_date.getYear()) {
                newNum += Integer.parseInt(detailMap.get("apply_num").toString());
            } else {
                applyNum += Integer.parseInt(detailMap.get("apply_num").toString());
            }
            int amount = addNum + newNum + reNum + changeNum + applyNum; // 总计
            BigDecimal price = new BigDecimal(detailMap.get("price").toString());
            BigDecimal amountPrice = BigDecimal.valueOf(amount).multiply(price);
            dataMap.put("directory", detailMap.get("directory"));
            dataMap.put("changeNum", changeNum);
            dataMap.put("addNum", addNum);
            dataMap.put("reNum", reNum);
            dataMap.put("newNum", newNum);
            dataMap.put("applyNum", applyNum);
            dataMap.put("price", price);
            dataMap.put("amount", amount);
            dataMap.put("amountPrice", amountPrice);
            dataList.add(dataMap);
        }

        // 返回结果集和总数
        Map<String, Object> result = new HashMap<>();
        result.put("dataList", dataList);
        result.put("total", total);
        return result;
    }

    /**
     * @Description 预算品种统计
     * @param map
     * @Author liding
     * @return List<Map < String, Object>>
     */
    @Transactional
    public Map<String, Object> getBudgetVariety(Map<String, Object> map) {
        // 获取参数
        String batchId = (String) map.get("batchId");
        String unitId = (String) map.get("unitId");
        Integer isHigh = map.get("isHigh") == null || "".equals(map.get("isHigh"))
                ? null : Integer.parseInt(map.get("isHigh").toString());

        // 分页参数（默认第1页，每页10条）
        int pageNum = map.get("pageNum") == null ? 1 : Integer.parseInt(map.get("pageNum").toString());
        int pageSize = map.get("pageSize") == null ? 10 : Integer.parseInt(map.get("pageSize").toString());
        int offset = (pageNum - 1) * pageSize;

        // 构建条件 SQL
        String unitSql = "";
        if (unitId != null && !unitId.isEmpty()) {
            unitSql = "AND distribution_details.c_unit_id = '" + unitId + "'\n";
        }

        String isHighSql = "";
        if (isHigh != null) {
            isHighSql = "AND police_rank.c_is_high_police = " + isHigh + "\n";
        }

        // 主查询 SQL（不含分页）
        String baseSql =
                "SELECT\n" +
                        "  distribution_details.c_category_id AS category, --品类\n" +
                        "  SUM(distribution_details.c_add_num) AS add_num, --增发\n" +
                        "  SUM(distribution_details.c_re_num) AS re_num, --补发\n" +
                        "  SUM(distribution_details.c_apply_num) AS apply_num, --发放数量\n" +
                        "  directory.c_unit AS directory_unit, --计量单位\n" +
                        "  directory.c_budget_price AS price, --单价\n" +
                        "  directory.c_directory_name AS directory --品类名称\n" +
                        "FROM\n" +
                        "  t_clothing_distribution_details distribution_details\n" +
                        "  LEFT JOIN t_clothing_user clothing_user ON clothing_user.clothing_userId = distribution_details.c_personal_id\n" +
                        "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                        "  LEFT JOIN t_clothing_police_rank police_rank ON user_details.c_police_rank_level = police_rank.clothing_police_rankid\n" +
                        "  LEFT JOIN t_clothing_budget_batch batch ON batch.clothing_budget_batchid = distribution_details.c_batch_id\n" +
                        "  LEFT JOIN t_clothing_category_directory directory ON distribution_details.c_category_id = directory.clothing_category_directoryId\n" +
                        "WHERE\n" +
                        "  distribution_details.isdeleted = 0\n" +
                        "  AND distribution_details.c_category = 1\n" +
                        "  AND distribution_details.c_batch_id = '" + batchId + "'\n" +
                        unitSql +
                        isHighSql +
                        "GROUP BY\n" +
                        "  distribution_details.c_category_id,\n" +
                        "  directory.c_unit,\n" +
                        "  directory.c_budget_price,\n" +
                        "  directory.c_directory_name";

        // 查询总条数
        String countSql = "SELECT COUNT(*) FROM (" + baseSql + ") AS total";
        Map<String, Object> countMap = crudService.queryMapBySql(countSql);
        Integer total= DataProcessingUtil.parseInteger(countMap.get("count"));
        // 添加分页的 SQL
        String pagedSql = baseSql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> dataMapList = crudService.queryListBySql(pagedSql);

        // 处理结果
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Map<String, Object> dataMap : dataMapList) {
            Map<String, Object> data = new HashMap<>();
            int applyNum = Integer.parseInt(dataMap.get("apply_num").toString());
            int addNum = Integer.parseInt(dataMap.get("add_num").toString());
            int reNum = Integer.parseInt(dataMap.get("re_num").toString());
            int amount = applyNum + addNum + reNum;

            BigDecimal price = new BigDecimal(dataMap.get("price").toString());
            BigDecimal amountPrice = BigDecimal.valueOf(amount).multiply(price);

            data.put("directory", dataMap.get("directory"));        // 品种名称
            data.put("unit", dataMap.get("directory_unit"));         // 单位
            data.put("price", price);                                // 单价
            data.put("amount", amount);                              // 总数量
            data.put("amountPrice", amountPrice);                    // 金额
            dataList.add(data);
        }

        // 返回分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("dataList", dataList);
        result.put("total", total);
        return result;
    }

    /**
     * @Description 换发单位年度统计
     * @param map
     * @Author liding
     * @return List<Map < String, Object>>
     */
    @Transactional
    public Map<String, Object> getChangeAnnual(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        Integer clothingClassification = map.get("clothingClassification") == "" ? null : Integer.parseInt(map.get("clothingClassification").toString());// 着装分类
        String clothingClassificationSql = "";
        if (clothingClassification != null) {
            clothingClassificationSql = "AND user_details.c_clothing_classification = " + clothingClassification + "\n" +
                    "AND standard.c_clothing_category = " + clothingClassification + "\n";
        }
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                "  distribution_details.c_category_id AS category, --品类\n" +
                "  directory.c_directory_name AS category_name,--品类名称\n" +
                "  standard.c_cycle_years as cycle_years,--周期\n" +
                "  COUNT(distribution_details.c_personal_id) AS personal_num, --人员数量\n" +
                "  SUM(distribution_details.c_apply_num) AS apply_num, --发放数量\n" +
                "  directory.c_unit AS directory_unit, --单位\n" +
                "  user_details.c_user_name,\n" +
                "  directory.c_budget_price AS price --单价.\n" +
                "  FROM\n" +
                "  t_clothing_distribution_details distribution_details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON clothing_user.clothing_userId = distribution_details.c_personal_id\n" +
                "  LEFT JOIN t_clothing_supply_standard standard ON distribution_details.c_category_id = standard.c_directory_id \n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_budget_batch batch ON batch.clothing_budget_batchid = distribution_details.c_batch_id\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON distribution_details.c_category_id = directory.clothing_category_directoryId\n" +
                "WHERE\n" +
                "  distribution_details.isdeleted = 0\n" +
                "  AND distribution_details.c_category = 1\n" +
                "  AND EXTRACT(YEAR FROM batch.c_start_date) <> EXTRACT(YEAR FROM user_details.c_first_release_date)\n" +
                clothingClassificationSql +
                "  AND distribution_details.c_batch_id = '" + batchId + "'\n" +
                "GROUP BY\n" +
                "  distribution_details.c_category_id,\n" +
                "  directory.c_unit,\n" +
                "  directory.c_budget_price,\n" +
                "  user_details.c_user_name,\n" +
                "  directory.c_directory_name,\n" +
                "  standard.c_cycle_years");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        if (CollUtil.isEmpty(countMap)){
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("data", Collections.emptyList());
            resultMap.put("total", 0);
            return resultMap;
        }
        Long count = (Long) countMap.get("count");
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> dataMap : dataMaps) {
            Map<String, Object> resultMap = new HashMap<>();
            BigDecimal amount = new BigDecimal(dataMap.get("apply_num").toString()).multiply(new BigDecimal(dataMap.get("price").toString()));
            resultMap.put("categoryName", dataMap.get("category_name"));
            resultMap.put("unit", dataMap.get("directory_unit"));
            resultMap.put("cycle", dataMap.get("cycle_years"));
            resultMap.put("personalNum", dataMap.get("personal_num"));
            resultMap.put("applyNum", dataMap.get("apply_num"));
            resultMap.put("directory_unit", dataMap.get("apply_num"));
            resultMap.put("price", dataMap.get("price"));
            resultMap.put("amountPrice", amount);
            resultList.add(resultMap);
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("data", resultList);
        resultMap.put("total", count);
        return resultMap;
    }

    /**
     * @Description 新警老警换发
     * @param map
     * @Author liding
     * @return List<Map < String, Object>>
     */
    @Transactional
    public Map<String, Object> getChangeStatistics(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次
        Integer clothingClassification = map.get("clothingClassification") == "" ? null : Integer.parseInt(map.get("clothingClassification").toString());
        Integer type = map.get("type") == "" ? null : Integer.parseInt(map.get("type").toString());// 查询类型
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String typeSql = "";
        if (type != null) {
            if (type.equals(1)) {// 为新警首发
                typeSql = "AND EXTRACT(YEAR FROM batch.c_start_date) = EXTRACT(YEAR FROM user_details.c_first_release_date)\n";
            } else {
                typeSql = "AND EXTRACT(YEAR FROM batch.c_start_date) <> EXTRACT(YEAR FROM user_details.c_first_release_date)\n";
            }
        }
        String clothingClassificationSql = "";
        if (clothingClassification != null) {
            clothingClassificationSql = " AND user_details.c_clothing_classification = " + clothingClassification + "\n";
        }
        Map<Integer, String> option = statisticsService.getOption("User_details", "clothing_classification");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                "  distribution_details.c_category_id AS category, --品类\n" +
                "  directory.c_directory_name AS category_name,--品类名称\\n\" +\n" +
                "  user_details.c_clothing_classification as clothingClassification,--着装分类\n" +
                "  SUM(distribution_details.c_apply_num) AS apply_num, --发放数量\n" +
                "  SUM(distribution_details.c_add_num) AS add_num, --增发\n" +
                "  SUM(distribution_details.c_re_num) AS re_num, --补发\n" +
                "  directory.c_budget_price AS price --单价.\n" +
                "  FROM\n" +
                "  t_clothing_distribution_details distribution_details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON clothing_user.clothing_userId = distribution_details.c_personal_id\n" +
                "  LEFT JOIN t_clothing_supply_standard standard ON distribution_details.c_category_id = standard.c_directory_id\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_budget_batch batch ON batch.clothing_budget_batchid = distribution_details.c_batch_id\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON distribution_details.c_category_id = directory.clothing_category_directoryId\n" +
                "WHERE\n" +
                "  distribution_details.isdeleted = 0\n" +
                "  AND distribution_details.c_category = 1\n" +
                clothingClassificationSql +
                typeSql +
                "  AND standard.c_clothing_category = 1\n" +
                "  AND distribution_details.c_batch_id ='" + batchId + "'\n" +
                "GROUP BY\n" +
                "  distribution_details.c_category_id,\n" +
                "  directory.c_unit,\n" +
                "  directory.c_budget_price,\n" +
                "  directory.c_directory_name,\n" +
                "  user_details.c_clothing_classification\n");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数

        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        Map<String, List<Map<String, Object>>> categoryMap = new HashMap<>();
        List<String> categories = new ArrayList<>();
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> dataMap : dataMaps) {
            categories.add(option.get(Integer.parseInt(dataMap.get("clothingClassification").toString())));
            BigDecimal applyPrice = new BigDecimal(dataMap.get("apply_num").toString()).multiply(new BigDecimal(dataMap.get("price").toString()));// 金额
            Map<String, Object> clothingClassificationMap = new HashMap<>();
            Map<String, Object> dataCloMap = new HashMap<>();
            dataCloMap.put("applyNum", dataMap.get("apply_num"));
            dataCloMap.put("applyPrice", applyPrice);
            clothingClassificationMap.put(option.get(dataMap.get("clothingClassification")), dataCloMap);
            if (categoryMap.containsKey(dataMap.get("category").toString())) {// 将同一品类的着装分类put到一个map中
                categoryMap.get(dataMap.get("category")).add(clothingClassificationMap);
            } else {
                List<Map<String, Object>> dataCloList = new ArrayList<>();
                dataCloList.add(clothingClassificationMap);
                categoryMap.put(dataMap.get("category").toString(), dataCloList);
            }
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("categoryName", dataMap.get("category_name"));
            resultMap.put("price", dataMap.get("price"));
            Map<String, Object> categoryMaps = new HashMap<>();
            int applyNum = 0;
            categoryMap.get(dataMap.get("category")).forEach(item -> {
                // applyNum += item.get("applyNum");
                // item.put("amount",applyNum);
                // item.put("amountPrice",BigDecimal.valueOf(applyNum).multiply(new BigDecimal(dataMap.get("price").toString())));
                categoryMaps.putAll(item);
            });
            resultMap.putAll(categoryMaps);
            resultList.add(resultMap);
        }
        categories = categories.stream().distinct().collect(Collectors.toList());
        Map<String, Object> returnMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            returnMap.put("clothingclassificationList", categories);
            returnMap.put("data", resultList);
            returnMap.put("total", 0);
            return returnMap;
        }
        Long count = (Long) countMap.get("count");
        returnMap.put("clothingclassificationList", categories);
        returnMap.put("data", resultList);
        returnMap.put("total", count);
        return returnMap;
    }

    /**
     * @param map
     * @return List<Map < String, Object>>
     * @Description 晋升经费统计
     * @Author liding
     */
    @Transactional
    public Map<String, Object> getPromotionFund(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次id
        String categoryId = map.get("categoryId") == "" ? null : map.get("categoryId").toString();// 品种
        String procurementMethod = map.get("procurementMethod") == "" ? null : map.get("procurementMethod").toString();// 采购方式
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT * FROM\n" +
                "  t_clothing_batch_promotion_funds\n" +
                "WHERE\n" +
                "isdeleted = 0\n" +
                "AND c_batch_id = '" + batchId + "'\n");
        if (categoryId != null) {
            baseSQL.append("AND c_category_id = '").append(categoryId).append("'\n");
        }
        if (procurementMethod != null) {
            baseSQL.append("AND c_procurement_method =  '").append(procurementMethod).append("'\n");
        }
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        int standardNum = 0;// 数量
        int promotionNum = 0;// 晋升人数
        BigDecimal promotionAmount = BigDecimal.ZERO;// 合计金额
        BigDecimal maney = BigDecimal.ZERO;// 金额小计
        Map<String, Object> promotionMap = new HashMap<>();
        for (Map<String, Object> promotionFundsMap : dataMaps) {
            standardNum += Integer.parseInt(promotionFundsMap.get("c_standard_num").toString());
            promotionNum += Integer.parseInt(promotionFundsMap.get("c_promotion_num").toString());
            promotionAmount = new BigDecimal(promotionFundsMap.get("c_promotion_amount").toString()).add(promotionAmount);
            maney = new BigDecimal(promotionFundsMap.get("c_maney").toString()).add(maney);
        }
        //查询采购方式option
        List<OptionModel> procurementMethodOption = optionManagerService.getOptionList("Clothing_batch_promotion_funds", "procurement_method");
        promotionMap.put("c_category_id", "总合计");
        promotionMap.put("c_standard_num", standardNum);
        promotionMap.put("c_promotion_num", promotionNum);
        promotionMap.put("c_promotion_amount", promotionAmount);
        promotionMap.put("c_maney", maney);
        dataMaps.add(promotionMap);
        if (CollUtil.isEmpty(countMap)){
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("resultList", dataMaps);
            resultMap.put("procurementMethodList", procurementMethodOption);
            resultMap.put("total", 0);
            return resultMap;
        }
        Long count = (Long) countMap.get("count");
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("resultList", dataMaps);
        resultMap.put("procurementMethodList", procurementMethodOption);
        resultMap.put("total", count);
        return resultMap;
    }

    /**
     * @param map
     * @return List<Map < String, Object>>
     * @Description 预算库存被装核对
     * @Author liding
     */
    @Transactional
    public Map<String, Object> getInventoryCheck(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                "  details.c_category_id AS category_id, --品类\n" +
                "  directory.c_unit AS unit, --单位\n" +
                "  SUM(inventory.c_current_quantity) AS num, -- 库存\n" +
                "  SUM(details.c_add_num) AS add_num,\n" +
                "  SUM(details.c_re_num) AS re_num,\n" +
                "  SUM(details.c_apply_num) AS apply_num\n" +
                "  FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_inventory inventory ON inventory.c_category_id = details.c_category_id\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON directory.clothing_category_directoryid = details.c_category_id\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND inventory.isdeleted = 0\n" +
                "  AND inventory.c_state = 1\n" +
                "  AND details.c_batch_id = '" + batchId + "'\n" +
                "GROUP BY\n" +
                "  details.c_category_id,\n" +
                "  directory.c_unit");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> resultList = new ArrayList<>();
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        for (Map<String, Object> data : dataMaps) {
            Integer num = Integer.parseInt(data.get("num").toString());
            Integer reNum = Integer.parseInt(data.get("re_num").toString());
            Integer applyNum = Integer.parseInt(data.get("apply_num").toString());
            Integer addNum = Integer.parseInt(data.get("add_num").toString());
            int amount = reNum + applyNum + addNum;
            double ratioDouble = (double) amount / num * 100;
            String ratio = String.format("%.2f", ratioDouble) + "%";
            EntityRecord record = crudService.queryById(ID.valueOf(data.get("category_id").toString()));
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("categoryName", record.getFieldValue("directory_name"));
            resultMap.put("unit", data.get("unit"));
            resultMap.put("inventoryNum", num);
            resultMap.put("budgetNum", amount);
            resultMap.put("ratio", ratio);
            resultList.add(resultMap);
        }
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", resultList);
            resultMap.put("total", 0);
            return resultMap;
        }
        Long count = (Long) countMap.get("count");
        resultMap.put("data", resultList);
        resultMap.put("total", count);
        return resultMap;
    }

    /**
     * @param map
     * @return List<Map < String, Object>>
     * @Description 预算库存被装核对
     * @Author liding
     */
    @Transactional
    public Map<String, Object> getAddSummary(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");

        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON clothing_user.clothing_userid = details.c_personal_id\n" +
                "  LEFT JOIN t_user_details user_details on clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_police_rank police_rank on police_rank.clothing_police_rankid = user_details.c_police_rank_level\n" +
                "  LEFT JOIN t_clothing_budget_batch budget_catch on budget_catch.clothing_budget_batchid = details.c_batch_id\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND user_details.isdeleted = 0\n" +
                "  AND police_rank.isdeleted = 0\n" +
                "  AND budget_catch.isdeleted = 0\n" +
                "  AND details.c_add_num != 0\n" +
                "  AND c_batch_id ='" + batchId + "'\n" +
                "  GROUP BY details.c_category_id, -- 品种\n" +
                "  directory.c_directory_name, -- 品种名称\n" +
                "  directory.c_unit, --计量单位\n" +
                "  directory.c_budget_price,--单价\n" +
                "  user_details.c_first_release_date,--首发日期\n" +
                "  budget_catch.c_start_date,--批次开始日期\n" +
                "  police_rank.c_is_high_police\n");
        String sql = "SELECT\n" +
                "  details.c_category_id AS category_id, -- 品种\n" +
                "  directory.c_directory_name AS directory_name, -- 品种名称\n" +
                "  directory.c_unit AS unit, --计量单位\n" +
                "  sum(details.c_add_num)  AS add_num,--增发数量\n" +
                "  directory.c_budget_price AS price,--单价\n" +
                "  user_details.c_first_release_date AS first_date,--首发日期\n" +
                "  budget_catch.c_start_date AS start_date,--批次开始日期\n" +
                "  police_rank.c_is_high_police AS is_high--是否高警\n" +
                baseSQL +
                " LIMIT %d OFFSET %d";
        // 计算总组数的SQL
        String countSQL = "SELECT COUNT(*) FROM (" +
                "SELECT 1 " + baseSQL+ " ) AS grouped_data";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        if (CollUtil.isEmpty(countMap)){
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("data", Collections.emptyList());
            resultMap.put("total", 0);
            return resultMap;
        }
        Long count = (Long) countMap.get("count");
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> data : dataMaps) {
            LocalDate firstDate = LocalDate.parse(data.get("first_date").toString());
            LocalDate startDate = LocalDate.parse(data.get("start_date").toString());
            int highNum = 0;// 高警人数
            int highCount = 0;// 高警增发数量
            BigDecimal highPrice = BigDecimal.ZERO;// 高警增发数量
            int newNum = 0;// 新警人数
            int newCount = 0;// 新警增发数量
            BigDecimal newPrice = BigDecimal.ZERO;// 新警增发数量
            int generalNum = 0;// 一般人数
            int generalCount = 0;// 一般增发数量
            BigDecimal generalPrice = BigDecimal.ZERO;// 一般增发数量
            if (data.get("is_high").equals(1)) {
                highNum += 1;
                highCount += Integer.parseInt(data.get("add_num").toString());
            } else if (firstDate.getYear() == startDate.getYear()) {
                newNum += 1;
                newCount += Integer.parseInt(data.get("add_num").toString());
            } else {
                generalNum += 1;
                generalCount += Integer.parseInt(data.get("add_num").toString());
            }
            BigDecimal price = new BigDecimal(data.get("price").toString());
            highPrice = price.multiply(BigDecimal.valueOf(highCount));
            newPrice = price.multiply(BigDecimal.valueOf(newCount));
            generalPrice = price.multiply(BigDecimal.valueOf(generalCount));
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("categoryName", data.get("directory_name"));// 品种名称
            resultMap.put("unit", data.get("unit"));// 单位
            resultMap.put("price", data.get("price"));// 单价
            resultMap.put("amount", highCount + newCount + generalCount);// 总数量
            resultMap.put("amountPrice", generalPrice.add(highPrice).add(newPrice));// 总金额
            resultMap.put("highNum", highNum);// 高警
            resultMap.put("highCount", highCount);
            resultMap.put("highPrice", highPrice);
            resultMap.put("newNum", newNum);// 新警
            resultMap.put("newCount", newCount);
            resultMap.put("newPrice", newPrice);
            resultMap.put("generalNum", generalNum);// 一般
            resultMap.put("generalCount", generalCount);
            resultMap.put("generalPrice", generalPrice);
            resultList.add(resultMap);
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("data", resultList);
        resultMap.put("total", count);
        return resultMap;
    }

    /**
     * @param map
     * @return List<Map < String, Object>>
     * @Description 预算财政综合
     * @Author liding
     */
    @Transactional
    public Map<String, Object> getBudgetFinance(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String sql = "SELECT\n" +
                "  user_details.c_clothing_classification AS clothing_classification,\n" +
                "  COUNT(details.c_personal_id) AS personal_num,\n" +
                "  COUNT(details.c_category_id) AS category_num,\n" +
                "  SUM(details.c_apply_num) AS apply_num,\n" +
                "  SUM(details.c_re_num) AS re_num,\n" +
                "  SUM(details.c_add_num) AS add_num,\n" +
                "  directory.c_budget_price AS price\n" +
                "FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON directory.clothing_category_directoryid = details.c_category_id\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_budget_batch batch ON batch.clothing_budget_batchid = details.c_batch_id\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND user_details.isdeleted = 0\n" +
                "  AND EXTRACT(YEAR FROM batch.c_start_date) <> EXTRACT(YEAR FROM user_details.c_first_release_date)\n" +
                "  AND details.c_batch_id ='" + batchId + "' \n" +
                "GROUP BY\n" +
                "  user_details.c_clothing_classification,\n" +
                "  directory.c_budget_price";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<Integer, List<Map<String, Object>>> clothingMap = new HashMap<>();
        for (Map<String, Object> data : dataList) {
            Integer count = Integer.parseInt(data.get("apply_num").toString()) + Integer.parseInt(data.get("re_num").toString()) + Integer.parseInt(data.get("add_num").toString());
            BigDecimal price = BigDecimal.valueOf(count).multiply(new BigDecimal(data.get("price").toString()));
            data.put("amountPrice", price);
            data.put("clothingCount", count);
            if (clothingMap.containsKey(Integer.parseInt(data.get("clothing_classification").toString()))) {
                clothingMap.get(Integer.parseInt(data.get("clothing_classification").toString())).add(data);
            } else {
                List<Map<String, Object>> clothingList = new ArrayList<>();
                clothingList.add(data);
                clothingMap.put(Integer.parseInt(data.get("clothing_classification").toString()), clothingList);
            }
        }
        Map<Integer, String> option = statisticsService.getOption("User_details", "clothing_classification");
        List<Integer> clothingClassificationList = dataList.stream().map(item -> Integer.parseInt(item.get("clothing_classification").toString())).distinct().collect(Collectors.toList());
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Integer i : clothingClassificationList) {
            List<Map<String, Object>> clothingList = clothingMap.get(i);
            List<BigDecimal> priceList = clothingList.stream().map(item -> new BigDecimal(item.get("amountPrice").toString())).collect(Collectors.toList());
            BigDecimal amountPrice = priceList.stream().reduce(BigDecimal.ZERO, BigDecimal::add);// 服装经费
            Integer clothingCount = clothingList.stream().map(item -> Integer.parseInt(item.get("clothingCount").toString())).reduce(0, Integer::sum);// 品种数量
            Integer personalNum = clothingList.stream().map(item -> Integer.parseInt(item.get("personal_num").toString())).reduce(0, Integer::sum);// 品种数量
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("clothingClassification", option.get(i));
            resultMap.put("personalNum", personalNum);
            resultMap.put("amountPrice", amountPrice);
            resultMap.put("clothingCount", clothingCount);
            resultList.add(resultMap);
        }
        String newSql = "SELECT\n" +
                "  user_details.c_clothing_classification AS clothing_classification,\n" +
                "  COUNT(details.c_personal_id) AS personal_num,\n" +
                "  COUNT(details.c_category_id) AS category_num,\n" +
                "  SUM(details.c_apply_num) AS apply_num,\n" +
                "  SUM(details.c_re_num) AS re_num,\n" +
                "  SUM(details.c_add_num) AS add_num,\n" +
                "  directory.c_budget_price AS price,\n" +
                "  (details.c_apply_num * directory.c_budget_price) AS apply_price,\n" +
                "  (details.c_add_num * directory.c_budget_price) AS add_price,\n" +
                "  (details.c_re_num * directory.c_budget_price) AS re_price\n" +
                "FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON directory.clothing_category_directoryid = details.c_category_id\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_budget_batch batch ON batch.clothing_budget_batchid = details.c_batch_id\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND user_details.isdeleted = 0\n" +
                "  AND EXTRACT(YEAR FROM batch.c_start_date) = EXTRACT(YEAR FROM user_details.c_first_release_date)\n" +
                "  AND details.c_batch_id = '" + batchId + "'\n" +
                "GROUP BY\n" +
                "  user_details.c_clothing_classification,\n" +
                "  directory.c_budget_price,\n" +
                "  (details.c_apply_num * directory.c_budget_price),\n" +
                "  (details.c_add_num * directory.c_budget_price) ,\n" +
                "  (details.c_re_num * directory.c_budget_price)," +
                "  directory.c_budget_price";
        List<Map<String, Object>> newDataList = crudService.queryListBySql(newSql);
        Integer addNum = newDataList.stream().map(item -> Integer.parseInt(item.get("add_num").toString())).reduce(0, Integer::sum);
        Integer reNum = newDataList.stream().map(item -> Integer.parseInt(item.get("re_num").toString())).reduce(0, Integer::sum);
        Integer applyNum = newDataList.stream().map(item -> Integer.parseInt(item.get("apply_num").toString())).reduce(0, Integer::sum);
        Integer personalNum = newDataList.stream().map(item -> Integer.parseInt(item.get("personal_num").toString())).reduce(0, Integer::sum);
        Integer clothingCount = addNum + reNum + applyNum;
        BigDecimal addPrice = newDataList.stream().map(item -> new BigDecimal(item.get("add_price").toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal rePrice = newDataList.stream().map(item -> new BigDecimal(item.get("re_price").toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal applyPrice = newDataList.stream().map(item -> new BigDecimal(item.get("apply_price").toString())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal amountPrice = addPrice.add(rePrice).add(applyPrice);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("clothingClassification", "新警合计");
        resultMap.put("personalNum", personalNum);
        resultMap.put("amountPrice", amountPrice);
        resultMap.put("clothingCount", clothingCount);
        resultList.add(0, resultMap);
        //根据pageNo和pageSize计算出起始索引和结束索引
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, resultList.size());
        Map<String, Object> returnMap = new HashMap<>();
        returnMap.put("total", 0);
        //截取resultList
        if (CollUtil.isNotEmpty(resultList)) {
            Integer total = resultList.size();
            returnMap.put("total", total);
            resultList = resultList.subList(startIndex, endIndex);
        }
        returnMap.put("data", resultList);
        return returnMap;
    }

    /**
     * @param map
     * @return List<Map < String, Object>>
     * @Description 品种面料
     * @Author liding
     */
    @Transactional
    public Map<String, Object> getMaterials(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                " directory.clothing_category_directoryid AS directory_id,\n" +
                " directory.c_directory_name AS directory_name,\n" +
                " directory.c_budget_price AS price,\n" +
                " directory.c_unit AS unit,\n" +
                " SUM(details.c_add_num) AS add_num,\n" +
                " SUM(details.c_re_num) AS re_num,\n" +
                " SUM(details.c_apply_num) AS apply_num,\n" +
                " directory.c_material_desc AS material_desc\n" +
                " FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND details.c_batch_id = '" + batchId + "'\n" +
                "GROUP BY\n" +
                "  directory.clothing_category_directoryid,\n" +
                "  directory.c_directory_name,\n" +
                "  directory.c_budget_price,\n" +
                "  directory.c_material_desc,\n" +
                "  directory.c_unit");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> data : dataMaps) {
            Map<String, Object> resultMap = new HashMap<>();
            Integer amount = (ObjectUtil.isNotEmpty(data.get("re_num"))?Integer.parseInt(data.get("re_num").toString()):0) +
                    (ObjectUtil.isNotEmpty(data.get("add_num"))?Integer.parseInt(data.get("add_num").toString()):0) +
                    (ObjectUtil.isNotEmpty(data.get("apply_num"))?Integer.parseInt(data.get("apply_num").toString()):0);
            BigDecimal amountPrice = BigDecimal.valueOf(amount).multiply(new BigDecimal(data.get("price").toString()));
            resultMap.put("directoryName", data.get("directory_name"));
            resultMap.put("amount", amount);
            resultMap.put("amountPrice", amountPrice);
            resultMap.put("unit", data.get("unit"));
            resultMap.put("material", data.get("material_desc"));
            resultList.add(resultMap);
        }
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", resultList);
            resultMap.put("total", 0);
            return resultMap;
        }
        resultMap.put("data", resultList);
        Long count = (Long) countMap.get("count");
        resultMap.put("total",count);
        return resultMap;
    }

    /**
     * 根据单位和预算批次查询民警用户详情
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param pageSize 分页大小
     * @param pageNum 页码
     * @Author:jqp
     * @Date:2025年8月5日11:37:06
     * @return JSONObject {total:总条数,data:查询数据}
     */
    public JSONObject getPersonCategoryMinJing(String unitId,String batchId,Integer pageSize,Integer pageNum){
        String SQL = "SELECT\n" +
                "  ud.user_detailsid,\n" +//用户详情id
                "  ud.c_user_name,\n" +//用户姓名
                "  ud.c_gender,\n" +//性别
                "  ud.c_zhiwu,\n" +//职务
                "  ud.c_identity_card,\n" +//身份证号
                "  ud.c_police_rank_level,\n" +//警衔级
                "  cpr.c_rank_name,\n" +//警衔级名称
                "  ud.c_first_release_date,\n" +//首发日期
                "  ud.c_phone,\n" +//手机号
                "  ud.c_clothing_classification\n" + //着装类型
                "FROM\n" +
                "  t_user_details ud\n" +
                "  JOIN t_clothing_police_rank cpr ON cpr.clothing_police_rankid = ud.c_police_rank_level AND cpr.isdeleted = 0\n" +
                "  JOIN t_clothing_user cu ON cu.c_user_detail = ud.user_detailsid\n" +//从民警表中获取
                "  AND cu.isdeleted = 0\n" +
                "  JOIN t_clothing_distribution_details cdd ON cdd.c_personal_id = cu.clothing_userid\n" +
                "  AND cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "WHERE\n" +
                "  ud.isdeleted = 0\n" +
                "GROUP BY\n" +
                "  ud.user_detailsid,\n" +
                "  ud.c_user_name,\n" +
                "  ud.c_gender,\n" +
                "  ud.c_zhiwu,\n" +
                "  ud.c_identity_card,\n" +
                "  ud.c_police_rank_level,\n" +
                "  cpr.c_rank_name,\n" +
                "  ud.c_first_release_date,\n" +
                "  ud.c_phone,\n" +
                "  ud.c_clothing_classification\n" +
                "  LIMIT %d OFFSET %d";
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) ){
            return new JSONObject().set("data",new ArrayList<>()).set("total",0);
        }
        if(pageSize == null || pageSize <= 0){
            pageSize = 20;
        }
        if(pageNum == null || pageNum <= 0){
            pageNum = 1;
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, unitId, batchId, pageSize, (pageNum - 1) * pageSize));
        String countSQL = "WITH user_data AS (\n" +
                "  SELECT\n" +
                "    ud.user_detailsid\n" +
                "  FROM\n" +
                "    t_user_details ud\n" +
                "    JOIN t_clothing_police_rank cpr ON cpr.clothing_police_rankid = ud.c_police_rank_level AND cpr.isdeleted = 0\n" +
                "    JOIN t_clothing_user cu ON cu.c_user_detail = ud.user_detailsid AND cu.isdeleted = 0\n" +
                "    JOIN t_clothing_distribution_details cdd ON cdd.c_personal_id = cu.clothing_userid\n" +
                "      AND cdd.isdeleted = 0\n" +
                "      AND cdd.c_status_info != 1\n" +
                "      AND cdd.c_unit_id = '%s'\n" +
                "      AND cdd.c_batch_id = '%s'\n" +
                "  WHERE\n" +
                "    ud.isdeleted = 0\n" +
                "  GROUP BY\n" +
                "    ud.user_detailsid\n" +
                ")\n" +
                "SELECT COUNT(*) FROM user_data";
        Map<String, Object> countMap = crudService.queryMapBySql(String.format(countSQL, unitId, batchId));

        return new JSONObject().set("total",countMap.get("count")).set("data",maps);

    }

    /**
     * 根据回传回来的用户详情id查询该民警发放明细中的品类和数量
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param userDetailId 用户详情id
     * @return 该用户的发放明细的品类和数量
     * @Author:jqp
     * @Date:2025年8月5日14:56:03
     */
    public List<Map<String, Object>> getCategoryByMinJing(String unitId,String batchId,String userDetailId){
        String SQL = "SELECT\n" +
                "  cdd.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  cdd.c_apply_num,\n" +
                "  cdd.c_add_num,\n" +
                "  cdd.c_en_num,\n" +
                "  cdd.c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  JOIN t_user_details ud ON ud.isdeleted = 0\n" +
                "  AND ud.user_detailsid = '%s'\n" +
                "  JOIN t_clothing_user cu ON cu.isdeleted = 0\n" +
                "  AND cu.c_user_detail = ud.user_detailsid\n" +
                "  JOIN t_clothing_category_directory ccd ON ccd.isdeleted = 0\n" +
                "  AND ccd.clothing_category_directoryid = cdd.c_category_id\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_personal_id = cu.clothing_userid\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'";
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) || StrUtil.isBlank(userDetailId) ){
            return new ArrayList<>();
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, userDetailId, unitId, batchId));
        return maps;
    }

    /**
     * 根据单位和预算批次查询辅警用户详情
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param pageSize 分页大小
     * @param pageNum 页码
     * @Author:jqp
     * @Date:2025年8月5日11:52:23
     * @return JSONObject {total:总条数,data:查询数据}
     */
    public JSONObject getPersonCategoryFuJing(String unitId,String batchId,Integer pageSize,Integer pageNum){
        String SQL = "SELECT\n" +
                "  ud.user_detailsid,\n" +//用户详情id
                "  ud.c_user_name,\n" +//用户姓名
                "  ud.c_gender,\n" +//性别
                "  ud.c_zhiwu,\n" +//职务
                "  ud.c_identity_card,\n" +//身份证号
                "  ud.c_police_rank_level,\n" +//警衔级
                "  cpr.c_rank_name,\n" +//警衔级名称
                "  ud.c_first_release_date,\n" +//首发日期
                "  ud.c_phone,\n" +//手机号
                "  ud.c_clothing_classification\n" + //着装类型
                "FROM\n" +
                "  t_user_details ud\n" +
                "  JOIN t_clothing_police_rank cpr ON cpr.clothing_police_rankid = ud.c_police_rank_level AND cpr.isdeleted = 0\n" +
                "  JOIN t_clothing_auxiliary ca ON ca.c_user_detail = ud.user_detailsid\n" +//从辅警表中获取
                "  AND ca.isdeleted = 0\n" +
                "  JOIN t_clothing_distribution_details cdd ON cdd.c_auxiliarypo_lice = ca.clothing_auxiliaryid\n" +
                "  AND cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "WHERE\n" +
                "  ud.isdeleted = 0\n" +
                "GROUP BY\n" +
                "  ud.user_detailsid,\n" +
                "  ud.c_user_name,\n" +
                "  ud.c_gender,\n" +
                "  ud.c_identity_card,\n" +
                "  ud.c_zhiwu,\n" +
                "  ud.c_police_rank_level,\n" +
                "  cpr.c_rank_name,\n" +
                "  ud.c_first_release_date,\n" +
                "  ud.c_phone,\n" +
                "  ud.c_clothing_classification\n" +
                "  LIMIT %d OFFSET %d";
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) ){
            return new JSONObject().set("data",new ArrayList<>()).set("total",0);
        }
        if(pageSize == null || pageSize <= 0){
            pageSize = 20;
        }
        if(pageNum == null || pageNum <= 0){
            pageNum = 1;
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, unitId, batchId, pageSize, (pageNum - 1) * pageSize));
        String countSQL = "WITH user_data AS (\n" +
                "  SELECT\n" +
                "  ud.user_detailsid\n" +
                "FROM\n" +
                "  t_user_details ud\n" +
                "  JOIN t_clothing_police_rank cpr ON cpr.clothing_police_rankid = ud.c_police_rank_level AND cpr.isdeleted = 0\n" +
                "  JOIN t_clothing_auxiliary ca ON ca.c_user_detail = ud.user_detailsid\n" +
                "  AND ca.isdeleted = 0\n" +
                "  JOIN t_clothing_distribution_details cdd ON cdd.c_auxiliarypo_lice = ca.clothing_auxiliaryid\n" +
                "  AND cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "WHERE\n" +
                "  ud.isdeleted = 0\n" +
                "GROUP BY\n" +
                "  ud.user_detailsid\n" +
                ")\n" +
                "SELECT COUNT(*) FROM user_data";
        Map<String, Object> countMap = crudService.queryMapBySql(String.format(countSQL, unitId, batchId));
        return new JSONObject().set("total",countMap.get("count")).set("data",maps);
    }

    /**
     * 根据回传回来的用户详情id查询该辅警发放明细中的品类和数量
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param userDetailId 用户详情id
     * @return 该用户的发放明细的品类和数量
     * @Author:jqp
     * @Date:2025年8月5日14:56:50
     */
    public List<Map<String, Object>> getCategoryByFuJing(String unitId,String batchId,String userDetailId){
        String SQL = "SELECT\n" +
                "  cdd.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  cdd.c_apply_num,\n" +
                "  cdd.c_add_num,\n" +
                "  cdd.c_en_num,\n" +
                "  cdd.c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  JOIN t_user_details ud ON ud.isdeleted = 0\n" +
                "  AND ud.user_detailsid = '%s'\n" +
                "  JOIN t_clothing_auxiliary ca ON ca.isdeleted = 0\n" +
                "  AND ca.c_user_detail = ud.user_detailsid\n" +
                "  JOIN t_clothing_category_directory ccd ON ccd.isdeleted = 0\n" +
                "  AND ccd.clothing_category_directoryid = cdd.c_category_id\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_personal_id = ca.clothing_auxiliaryid\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'";
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) || StrUtil.isBlank(userDetailId) ){
            return new ArrayList<>();
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, userDetailId, unitId, batchId));
        return maps;
    }


    /**
     * 根据单位和预算批次获取发放明细的品类列表
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param pageSize 分页大小
     * @param pageNum 分页页码
     * @return {total:总条数,data:查询数据}
     * @Author:jqp
     * @Date:2025年8月5日17:37:29
     */
    public JSONObject getCategoryPerson(String unitId,String batchId,Integer pageSize,Integer pageNum){
        String SQL = "SELECT\n" +
                "  ccd.clothing_category_directoryid,\n" +
                "  ccd.c_directory_code,\n" +
                "  ccd.c_directory_name\n" +
                "FROM\n" +
                "  t_clothing_category_directory ccd\n" +
                "  JOIN t_clothing_distribution_details cdd ON cdd.isdeleted = 0\n" +
                "  AND cdd.c_category_id = ccd.clothing_category_directoryid\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "WHERE\n" +
                "  ccd.isdeleted = 0 AND cdd.c_status_info != 1\n" +
                "GROUP BY\n" +
                "  ccd.clothing_category_directoryid,\n" +
                "  ccd.c_directory_code,\n" +
                "  ccd.c_directory_name\n" +
                "  LIMIT %d OFFSET %d";
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) ){
            return new JSONObject().set("data",new ArrayList<>()).set("total",0);
        }
        if(pageSize == null || pageSize <= 0){
            pageSize = 20;
        }
        if(pageNum == null || pageNum <= 0){
            pageNum = 1;
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, unitId, batchId, pageSize, (pageNum - 1) * pageSize));
        String countSQL = "WITH category_data AS (\n" +
                "  SELECT\n" +
                "    ccd.clothing_category_directoryid\n" +
                "  FROM\n" +
                "    t_clothing_category_directory ccd\n" +
                "    JOIN t_clothing_distribution_details cdd ON cdd.isdeleted = 0\n" +
                "    AND cdd.c_category_id = ccd.clothing_category_directoryid\n" +
                "    AND cdd.c_unit_id = '%s'\n" +
                "    AND cdd.c_batch_id = '%s'\n" +
                "  WHERE\n" +
                "    ccd.isdeleted = 0 AND cdd.c_status_info != 1\n" +
                "  GROUP BY\n" +
                "    ccd.clothing_category_directoryid\n" +
                ")\n" +
                "SELECT COUNT(*) FROM category_data";
        Map<String, Object> countMap = crudService.queryMapBySql(String.format(countSQL, unitId, batchId));
        return new JSONObject().set("total",countMap.get("count")).set("data",maps);
    }

    /**
     * 根据单位和预算批次以及品类获取发放明细的民警信息
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param categoryId 品类id
     * @param pageSize 分页大小
     * @param pageNum 分页页码
     * @return
     * @Author:jqp
     * @Date:2025年8月5日17:39:02
     */
    public JSONObject getMinJingByCategory(String unitId,String batchId,String categoryId,Integer pageSize,Integer pageNum){
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) || StrUtil.isBlank(categoryId)){
            return new JSONObject().set("total",0).set("data",new ArrayList<>());
        }
        if(pageSize == null || pageSize <= 0){
            pageSize = 20;
        }
        if(pageNum == null || pageNum <= 0){
            pageNum = 1;
        }
        String SQL = "SELECT\n" +
                "  ud.c_user_name,\n" +
                "  ud.c_identity_card,\n" +
                "  cdd.c_apply_num,\n" +
                "  cdd.c_add_num,\n" +
                "  cdd.c_en_num,\n" +
                "  cdd.c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  JOIN t_clothing_user cu ON cu.isdeleted = 0\n" +
                "  AND cu.clothing_userid = cdd.c_personal_id\n" +
                "  JOIN t_user_details ud ON ud.isdeleted = 0\n" +
                "  AND ud.user_detailsid = cu.c_user_detail\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "  AND cdd.c_category_id = '%s'\n" +
                "  ORDER BY ud.c_user_name\n"+
                "  LIMIT %d OFFSET %d";
        String countSQL =  "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  JOIN t_clothing_user cu ON cu.isdeleted = 0\n" +
                "  AND cu.clothing_userid = cdd.c_personal_id\n" +
                "  JOIN t_user_details ud ON ud.isdeleted = 0\n" +
                "  AND ud.user_detailsid = cu.c_user_detail\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "  AND cdd.c_category_id = '%s'";
        Map<String, Object> countMap = crudService.queryMapBySql(String.format(countSQL, unitId, batchId, categoryId));
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, unitId, batchId, categoryId,pageSize, (pageNum - 1) * pageSize));
        return new JSONObject().set("total",countMap.get("count")).set("data",maps);
    }
    /**
     * 根据单位和预算批次以及品类获取发放明细的辅警信息
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param categoryId 品类id
     * @param pageSize 分页大小
     * @param pageNum 分页页码
     * @return
     * @Author:jqp
     * @Date:2025年8月5日17:39:02
     */
    public JSONObject getFuJingByCategory(String unitId,String batchId,String categoryId,Integer pageSize,Integer pageNum){
        if(StrUtil.isBlank(unitId) || StrUtil.isBlank(batchId) || StrUtil.isBlank(categoryId)){
            return new JSONObject().set("total",0).set("data",new ArrayList<>());
        }
        if(pageSize == null || pageSize <= 0){
            pageSize = 20;
        }
        if(pageNum == null || pageNum <= 0){
            pageNum = 1;
        }
        String SQL = "SELECT\n" +
                "  ud.c_user_name,\n" +
                "  ud.c_identity_card,\n" +
                "  cdd.c_apply_num,\n" +
                "  cdd.c_add_num,\n" +
                "  cdd.c_en_num,\n" +
                "  cdd.c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  JOIN t_clothing_auxiliary ca ON ca.isdeleted = 0\n" +
                "  AND ca.clothing_auxiliaryid = cdd.c_auxiliarypo_lice\n" +
                "  JOIN t_user_details ud ON ud.isdeleted = 0\n" +
                "  AND ud.user_detailsid = ca.c_user_detail\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "  AND c_category_id = '%s'\n" +
                "  ORDER BY ud.c_user_name\n"+
                "  LIMIT %d OFFSET %d";
        String countSQL = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  JOIN t_clothing_auxiliary ca ON ca.isdeleted = 0\n" +
                "  AND ca.clothing_auxiliaryid = cdd.c_auxiliarypo_lice\n" +
                "  JOIN t_user_details ud ON ud.isdeleted = 0\n" +
                "  AND ud.user_detailsid = ca.c_user_detail\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info != 1\n" +
                "  AND cdd.c_unit_id = '%s'\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "  AND c_category_id = '%s'";
        Map<String, Object> countMap = crudService.queryMapBySql(String.format(countSQL, unitId, batchId, categoryId));
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, unitId, batchId, categoryId,pageSize,(pageNum - 1) * pageSize));
        return new JSONObject().set("total",countMap.get("count")).set("data",maps);
    }

    /**
     * 预算比较表民警查询
     * @param batchId1 预算批次id1
     * @param batchId2 预算批次id2
     * @param type 着装分类
     * @return
     * @Author:jqp
     * @Date:2025年8月7日11:20:45
     */
    public JSONObject getBudgetComparisonMinJing(String batchId1,String batchId2,Integer type){
        String SQL = "SELECT\n" +
                "  cdd.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  ccd.c_budget_price,\n" +
                "  COUNT(*),\n" +
                "  SUM(cdd.c_apply_num) c_apply_num,\n" +
                "  SUM(cdd.c_add_num) c_add_num,\n" +
                "  SUM(cdd.c_en_num) c_en_num,\n" +
                "  SUM(cdd.c_re_num) c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  LEFT JOIN t_clothing_category_directory ccd ON ccd.isdeleted = 0 AND ccd.clothing_category_directoryid = cdd.c_category_id\n" +
                "  LEFT JOIN t_clothing_user cu ON cu.isdeleted = 0 AND cu.clothing_userid = cdd.c_personal_id\n" +
                "  LEFT JOIN t_user_details ud ON ud.isdeleted = 0 AND ud.user_detailsid = cu.c_user_detail \n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "  AND cdd.c_status_info != 1\n";
//                "  AND ud.c_clothing_classification = 6\n" +
        String SQL1 = "GROUP BY\n" +
                "  cdd.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  ccd.c_budget_price";
        if(type != null){
            SQL = SQL+"  AND ud.c_clothing_classification = "+type+"\n" +SQL1;
        }else{
            SQL = SQL + SQL1;
        }
        return budgetComparisonCommon(batchId1, batchId2, SQL);
    }
    /**
     * 预算比较表辅警查询
     * @param batchId1 预算批次id1
     * @param batchId2 预算批次id2
     * @param type 着装分类
     * @return
     * @Author:jqp
     * @Date:2025年8月7日11:20:59
     */
    public JSONObject getBudgetComparisonFuJing(String batchId1,String batchId2,Integer type){
        String SQL = "SELECT\n" +
                "  cdd.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  ccd.c_budget_price,\n" +
                "  COUNT(*),\n" +
                "  SUM(cdd.c_apply_num) c_apply_num,\n" +
                "  SUM(cdd.c_add_num) c_add_num,\n" +
                "  SUM(cdd.c_en_num) c_en_num,\n" +
                "  SUM(cdd.c_re_num) c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "  LEFT JOIN t_clothing_category_directory ccd ON ccd.isdeleted = 0 AND ccd.clothing_category_directoryid = cdd.c_category_id\n" +
                "  LEFT JOIN t_clothing_auxiliary ca ON ca.isdeleted = 0 AND ca.clothing_auxiliaryid = cdd.c_auxiliarypo_lice\n" +
                "  LEFT JOIN t_user_details ud ON ud.isdeleted = 0 AND ud.user_detailsid = ca.c_user_detail \n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_batch_id = '%s'\n" +
                "  AND cdd.c_status_info != 1\n";
//                "  AND ud.c_clothing_classification = 6\n" +
        String SQL1 = "GROUP BY\n" +
                "  cdd.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  ccd.c_budget_price";
        if(type != null){
            SQL = SQL+"  AND ud.c_clothing_classification = "+type+"\n" +SQL1;
        }else{
            SQL = SQL + SQL1;
        }
        return budgetComparisonCommon(batchId1, batchId2, SQL);
    }

    /**
     * 预算比较表公共处理方法
     * @param batchId1 预算批次id1
     * @param batchId2 预算批次id2
     * @param SQL 拼接后的SQL
     * @return
     * @Author:jqp
     * @Date:2025年8月7日11:21:28
     */
    public JSONObject budgetComparisonCommon(String batchId1,String batchId2,String SQL){
        List<Map<String, Object>> maps1 = crudService.queryListBySql(String.format(SQL, batchId1));
        List<Map<String, Object>> maps2 = crudService.queryListBySql(String.format(SQL, batchId2));


        JSONObject result = new JSONObject();
        for (Map<String, Object> stringObjectMap : maps1) {
            String cCategoryId = ObjectUtil.isNotEmpty(stringObjectMap.get("c_category_id"))?stringObjectMap.get("c_category_id").toString():"";
            String directoryName = ObjectUtil.isNotEmpty(stringObjectMap.get("c_directory_name"))?stringObjectMap.get("c_directory_name").toString():"";
            Long count = ObjectUtil.isNotEmpty(stringObjectMap.get("count"))?Long.parseLong(stringObjectMap.get("count").toString()):0L;
            Long applyNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_apply_num"))?Long.parseLong(stringObjectMap.get("c_apply_num").toString()):0L;
            Long addNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_add_num"))?Long.parseLong(stringObjectMap.get("c_add_num").toString()):0L;
            Long enNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_en_num"))?Long.parseLong(stringObjectMap.get("c_en_num").toString()):0L;
            Long reNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_re_num"))?Long.parseLong(stringObjectMap.get("c_re_num").toString()):0L;
            BigDecimal budgetPrice = (BigDecimal)stringObjectMap.get("c_budget_price");
            Long num = applyNum + addNum + enNum + reNum;
            if(result.containsKey(cCategoryId)){
                JSONObject jsonObject = result.getJSONObject(cCategoryId);
                jsonObject.set("batchId1",new JSONObject().set("count", count).set("num", applyNum + addNum + enNum + reNum).set("budgetPrice", budgetPrice).set("amount",budgetPrice.multiply(new BigDecimal(num))));
            }else{
                JSONObject set = new JSONObject()
                        .set("c_category_id", cCategoryId)
                        .set("c_directory_name", directoryName)
                        .set("batchId1", new JSONObject().set("count", count).set("num", applyNum + addNum + enNum + reNum).set("budgetPrice", budgetPrice).set("amount",budgetPrice.multiply(new BigDecimal(num))))
                        .set("batchId2", new JSONObject());
                result.set(cCategoryId,set);
            }
        }
        for (Map<String, Object> stringObjectMap : maps2) {
            String cCategoryId = ObjectUtil.isNotEmpty(stringObjectMap.get("c_category_id"))?stringObjectMap.get("c_category_id").toString():"";
            String directoryName = ObjectUtil.isNotEmpty(stringObjectMap.get("c_directory_name"))?stringObjectMap.get("c_directory_name").toString():"";
            Long count = ObjectUtil.isNotEmpty(stringObjectMap.get("count"))?Long.parseLong(stringObjectMap.get("count").toString()):0L;
            Long applyNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_apply_num"))?Long.parseLong(stringObjectMap.get("c_apply_num").toString()):0L;
            Long addNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_add_num"))?Long.parseLong(stringObjectMap.get("c_add_num").toString()):0L;
            Long enNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_en_num"))?Long.parseLong(stringObjectMap.get("c_en_num").toString()):0L;
            Long reNum = ObjectUtil.isNotEmpty(stringObjectMap.get("c_re_num"))?Long.parseLong(stringObjectMap.get("c_re_num").toString()):0L;
            BigDecimal budgetPrice = (BigDecimal)stringObjectMap.get("c_budget_price");
            Long num = applyNum + addNum + enNum + reNum;
            if(result.containsKey(cCategoryId)){
                JSONObject jsonObject = result.getJSONObject(cCategoryId);
                jsonObject.set("batchId2",new JSONObject().set("count", count).set("num", applyNum + addNum + enNum + reNum).set("budgetPrice", budgetPrice).set("amount",budgetPrice.multiply(new BigDecimal(num))));
            }else{
                JSONObject set = new JSONObject()
                        .set("c_category_id", cCategoryId)
                        .set("c_directory_name", directoryName)
                        .set("batchId1", new JSONObject())
                        .set("batchId2", new JSONObject().set("count", count).set("num", applyNum + addNum + enNum + reNum).set("budgetPrice", budgetPrice).set("amount",budgetPrice.multiply(new BigDecimal(num))));
                result.set(cCategoryId,set);
            }
        }
        return result;
    }

    /**
     * 获取增发经费统计
     * @param beginDate 查询开始时间
     * @param endDate 查询结束时间
     * @param categoryId 品类id
     * @return
     * @Author:jqp
     * @Date:2025年8月8日11:44:02
     */
    public List<Map<String, Object>> getIncreaseFundsStatistics(String beginDate,String endDate,String categoryId){
        String SQL = "SELECT\n" +
                "  cif.c_clothing_category,\n" +
                "  ccd.c_directory_name,\n" +
                "  cif.c_unit,\n" +
                "  SUM(cif.c_budget_price) c_budget_price,\n" +
                "  SUM(cif.c_people_num) c_people_num,\n" +
                "  SUM(cif.c_total_num) c_total_num,\n" +
                "  SUM(cif.c_amount) c_amount\n" +
                "FROM\n" +
                "  t_clothing_increase_funds cif\n" +
                "  LEFT JOIN t_clothing_category_directory ccd ON ccd.isdeleted = 0\n" +
                "  AND ccd.clothing_category_directoryid = cif.c_clothing_category\n" +
                "  JOIN t_clothing_budget_batch cbb ON cbb.isdeleted = 0\n" +
                "  AND cbb.clothing_budget_batchid = cif.c_batch_id\n";
//                "  AND cbb.createdon BETWEEN '2025-06-01' AND '2025-08-01'\n" +
        String SQL1 = "WHERE\n" +
                "  cif.isdeleted = 0\n";
//                "  AND cif.c_clothing_category = ''\n" +
        String SQL2 ="GROUP BY\n" +
                "  cif.c_clothing_category,\n" +
                "  ccd.c_directory_name,\n" +
                "  cif.c_unit";

        if(StrUtil.isNotBlank(beginDate) && StrUtil.isNotBlank(endDate)){
            SQL = SQL +String.format("  AND cbb.createdon BETWEEN '%s' AND '%s'\n", beginDate+"-01-01", endDate+"-12-31");
        }
        if(StrUtil.isNotBlank(categoryId)){
            SQL1 = SQL1 + String.format("  AND cif.c_clothing_category = '%s'\n", categoryId);
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(SQL + SQL1 + SQL2);
        return maps;
    }
}
