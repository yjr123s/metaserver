package cn.granitech.web.constant;


import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 被装预算sql
 */
public class ClothingBudgetSql {
    //查询指定单位下的着装分类和气候
    public static String queryDressAndClimateSql(String unitId){
        return String.format("SELECT DISTINCT\n" +
                "    details.c_clothing_classification,\n" +
                "    item.label AS clothing_classification_name,\n" +
                "    unit.c_climate_type,\n" +
                "    item1.label AS climate_type_name\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "INNER JOIN \n" +
                "    t_user_details AS details \n" +
                "    ON unit.unitid = details.c_unit_id \n" +
                "    AND unit.isdeleted = 0\n" +
                "INNER JOIN t_clothing_user AS clothing_user\n" +
                "    ON clothing_user.isdeleted = 0 AND clothing_user.c_user_detail = details.user_detailsid\t\t\n" +
                "INNER JOIN \n" +
                "    t_option_item AS item \n" +
                "    ON details.c_clothing_classification = item.value \n" +
                "    AND item.entityname = 'User_details' \n" +
                "    AND item.fieldname = 'clothing_classification'\n" +
                "INNER JOIN \n" +
                "    t_option_item AS item1 \n" +
                "    ON unit.c_climate_type = item1.value \n" +
                "    AND item1.entityname = 'Unit' \n" +
                "    AND item1.fieldname = 'climate_type'\n" +
                "WHERE \n" +
                "    unit.unitid = '%s' \n" +
                "    AND details.isdeleted = 0;\t", unitId);
    }
    //查询指定单位下的 首发日期
    public static String queryFirstReleaseDateSql(String unitId){
        return String.format("SELECT \n" +
                "    MIN(c_first_release_date) AS release_year\n" +
                "FROM \n" +
                "    t_user_details AS details\n" +
                "INNER JOIN \n" +
                "    t_clothing_user AS clothing_user\n" +
                "ON \n" +
                "    clothing_user.isdeleted = 0 \n" +
                "    AND clothing_user.c_user_detail = details.user_detailsid\n" +
                "WHERE \n" +
                "    details.isdeleted = 0\n" +
                "    AND details.c_unit_id = '%s';\t\t", unitId);
    }
    // 查询所需要的预算标准
    public static String queryBudgetStandardSql(
            String batchId,
            String climateZones,
            String categoryId,
            String clothingCategories) {

        return String.format("SELECT  DISTINCT ON (standard.c_clothing_category)\n" +
                        "    standard.*,\n" +
                        "    batch.c_start_date, \n" +
                        "    batch.c_end_date,\n" +
                        "    GREATEST(\n" +
                        "        standard.c_male_standard,\n" +
                        "        standard.c_female_standard,\n" +
                        "        standard.c_male_senior_standard,\n" +
                        "        standard.c_female_senior_standard,\n" +
                        "        standard.c_male_new_standard,\n" +
                        "        standard.c_female_new_standard\n" +
                        "    ) AS max_value\n" +
                        "FROM \n" +
                        "    t_clothing_batch_standard AS standard\n" +
                        "INNER JOIN \n" +
                        "    t_clothing_budget_batch AS batch\n" +
                        "ON \n" +
                        "    standard.c_batch_id = batch.clothing_budget_batchid \n" +
                        "    AND batch.isdeleted = 0\n" +
                        "WHERE \n" +
                        "    standard.isdeleted = 0 \n" +
                        "    AND standard.c_batch_id = '%s' \n" +
                        "    AND standard.c_climate_zone IN (%s)\n" +
                        "    AND standard.c_category_id = '%s'\n" +
                        "    AND standard.c_clothing_category IN (%s) ORDER BY\n" +
                        "    standard.c_clothing_category,\n" +
                        "    max_value DESC;",
                batchId, climateZones, categoryId, clothingCategories);
    }

    public static String[] querySupplyStandardSqlWithCount(String climateZone, String clothingCategory,
                                                           String directoryId, Integer pageNo, Integer pageSize) {
        StringBuilder mainQuery = new StringBuilder(); // 主查询
        StringBuilder countQuery = new StringBuilder(); // 总数查询

        // 构造主查询和总数查询的基础部分
        String baseQuery = "FROM t_clothing_supply_standard AS standard\n" +
                "INNER JOIN t_clothing_category_directory AS directory\n" +
                "    ON standard.c_directory_id = directory.clothing_category_directoryid\n" +
                "WHERE directory.isdeleted = 0\n" +
                "  AND directory.c_state = 2\n" +
                "  AND standard.isdeleted = 0";

        // 动态添加查询条件
        if (StringUtils.isNotBlank(climateZone)) {
            String[] climateZones = climateZone.split(",");
            String placeholders = String.join(",", climateZones);
            baseQuery += "\n  AND standard.c_climate_zone IN (" + placeholders+")";
        }

        if (StringUtils.isNotBlank(clothingCategory)) {
            String[] categories = clothingCategory.split(",");
            String placeholders = String.join(",", categories);
            baseQuery += "\n  AND standard.c_clothing_category IN (" + placeholders + ")";
        }
        if (StringUtils.isNotBlank(directoryId)) {
            baseQuery += "\n  AND standard.c_directory_id = '" + directoryId + "'";
        }

        // 构造总数查询
        countQuery.append("SELECT COUNT(*) AS total_count\n").append(baseQuery);

        // 构造主查询
        mainQuery.append("SELECT *\n").append(baseQuery);

        // 添加分页逻辑
        if (pageNo != null && pageSize != null) {
            int offset = (pageNo - 1) * pageSize;
            mainQuery.append("\nLIMIT ").append(pageSize)
                    .append(" OFFSET ").append(offset);
        }

        // 返回两个查询：总数查询和主查询
        return new String[]{countQuery.toString(), mainQuery.toString()};
    }
    //查询年度中指定单位的着装品类是否已经设置过
    public static String queryAnnualIsSettingsSql(String batchId, String deptId, String clothingCategory,
                                                  String categoryId, String year, String climateType, Integer category) {

        // 将 year 字符串按逗号分割并添加单引号
        List<String> yearList = Arrays.asList(year.split(","));
        String yearInClause = yearList.stream()
                .map(y -> "'" + y + "'")
                .collect(Collectors.joining(","));

        // 动态构建 WHERE 条件中的 batch 字段
        String batchCondition;
        if (1==category) {
            batchCondition = "AND standard.c_batch_id = '%s'";
        } else{
            batchCondition = "AND standard.c_planned_batch_id = '%s'";
        }

        String sql = "SELECT " +
                "standard.clothing_first_year_standardid, " +
                "info.c_num, " +
                "item.label, " +
                "standard.c_clothing_category, " +
                "info.c_years  " +
                "FROM t_clothing_first_year_standard AS standard " +
                "INNER JOIN t_clothing_first_year_info AS info " +
                "ON standard.clothing_first_year_standardid = info.mdclothing_first_year_standardid " +
                "AND info.isdeleted = 0 " +
                "INNER JOIN t_option_item AS item " +
                "ON standard.c_clothing_category = item.value " +
                "AND item.entityname = 'User_details' " +
                "AND item.fieldname = 'clothing_classification' " +
                "WHERE standard.isdeleted = 0 " +
                batchCondition + " " +
                "AND standard.c_dept_id = '%s' " +
                "AND standard.c_clothing_category IN (%s) " +
                "AND standard.c_category_id = '%s' " +
                "AND standard.c_climate_zone = '%s' " +
                "AND info.c_years IN (%s)";

        // 按顺序替换占位符
        return String.format(sql,
                batchId,
                deptId,
                clothingCategory,
                categoryId,
                climateType,
                yearInClause);
    }
    //查询发放参照 对应的标准
    public static String queryDistributeReferenceStandardsSql(String batchId,String unitId){
        return String.format("SELECT directory.c_budget_price,reference.c_category_id,reference.c_batch_id,standard.c_climate_zone,standard.c_clothing_category,standard.c_cycle_years,standard.c_first_delay_years,standard.c_male_standard,standard.c_female_standard,standard.c_male_senior_standard,standard.c_female_senior_standard,standard.c_male_new_standard,standard.c_female_new_standard\n" +
                "FROM t_clothing_category_reference AS reference \n" +
                "INNER JOIN t_clothing_batch_standard AS standard \n" +
                "    ON standard.c_batch_id = reference.c_reference_batch_id \n" +
                "    AND reference.c_ref_category_id = standard.c_category_id \n" +
                " AND  standard.c_climate_zone = (select c_climate_type from t_unit where unitid = '%s' and isdeleted=0)"+
                "inner join t_clothing_category_directory as directory\n" +
                        "on directory.clothing_category_directoryid=reference.c_category_id\n" +
                        "  AND directory.c_state = 2 and directory.isdeleted=0 \n" +
                "WHERE standard.isdeleted = 0 \n" +
                "AND reference.isdeleted = 0 \n" +
                "AND reference.c_category = 1 \n" +
                "AND reference.c_batch_id = '%s';",unitId,batchId);
    }
    //查询需要计算的总人数
    public static String querySumClothingPeopleSql(String unitId){
        return String.format("SELECT *\n" +
                "FROM t_user_details AS details\n" +
                "INNER JOIN t_clothing_user AS clothing \n" +
                "    ON clothing.c_user_detail = details.user_detailsid \n" +
                "    AND clothing.isdeleted = 0\n" +
                "INNER JOIN t_clothing_last_distribution AS distribution \n" +
                "    ON distribution.c_personnel_id = clothing.clothing_userid \n" +
                "    AND distribution.isdeleted = 0\n" +
                "WHERE \n" +
                "    details.c_unit_id = '%s'\n" +
                "    AND details.isdeleted = 0;",unitId);
    }
    //查询需要计算的被装人员 并排除不发人员】
    public static String queryPersonnelExcludeNotToSend(String unitId,String batchId,Integer policeType,String expenseControlFilter){
        String expenseControlFilterSql="";
        if (StringUtils.isNotBlank(expenseControlFilter)){
            expenseControlFilterSql =String.format(" inner join t_option_item as item \n"+
                    " on details.c_funds_establishment = item.value and item.entityname='User_details' and item.fieldname='funds_establishment' and item.label in(%s) \n",expenseControlFilter);
        }
        String policeTypeSql;
        if (policeType == 1){//民警
            policeTypeSql=" INNER JOIN t_clothing_user AS clothing\n" +
                    "    ON clothing.c_user_detail = details.user_detailsid\n" +
                    "    AND clothing.isdeleted = 0 \n";
        }else{
            policeTypeSql=" INNER JOIN t_clothing_auxiliary AS clothing\n" +
                    "    ON clothing.c_user_detail = details.user_detailsid\n" +
                    "    AND clothing.isdeleted = 0 \n";
        }
        return String.format("SELECT *\n" +
                "FROM t_user_details AS details\n" +
                        policeTypeSql+
                "inner JOIN t_clothing_police_rank as police \n" +
                "    ON police.clothing_police_rankid = details.c_police_rank_level \n" +
                "    AND police.isdeleted = 0\n" +
                        expenseControlFilterSql+//经费编制sql条件
                "WHERE \n" +
                "    details.c_unit_id = '%s'\n" +
                "    AND details.isdeleted = 0\n" +
                "    AND details.c_employment_status= 1\n"+
                "    AND NOT EXISTS (\n" +
                "        SELECT 1\n" +
                "        FROM t_clothing_personal_non_standard AS non_standard\n" +
                "        WHERE non_standard."+(policeType==1?"c_personal_id":"auxiliarypo_lice")+" = clothing.clothing_userid\n" +
                "          AND non_standard.c_batch_id = '%s'\n" +
                "          AND non_standard.isdeleted = 0\n" +
                "    );",unitId,batchId);
    }
    //查询单位特殊着装批量预算标准
    public static String querySpecialBudgetStandards(String unitId, String batchId) {
        return String.format(
                "SELECT *\n" +
                        "FROM t_clothing_special_batch AS special\n" +
                        "left join t_clothing_police_rank as police\n" +
                        "on special.c_rank_level=police.clothing_police_rankid and police.isdeleted=0 \n" +
                        "left join t_clothing_category_directory as directory\n" +
                        "on directory.clothing_category_directoryid=special.c_category_id\n" +
                        "  AND directory.c_state = 2 and directory.isdeleted=0 \n"+
                        "WHERE\n" +
                        "    special.c_unit_id = '%s'\n" +
                        "    AND special.c_batch_id = '%s'\n" +
                        "    AND special.isdeleted = 0;",
                unitId, batchId );
    }
    //查询个人特殊标准
    public static String queryPersonalSpecialStandards(String unitId, String batchId, Integer policeType) {
        String policeTypeSql;
        if (policeType == 1){//民警
            policeTypeSql=" INNER JOIN t_clothing_user AS clothing\n" +
                    "    ON clothing.c_user_detail = details.user_detailsid\n" +
                    "    AND clothing.isdeleted = 0 \n";
        }else{
            policeTypeSql=" INNER JOIN t_clothing_auxiliary AS clothing\n" +
                    "    ON clothing.c_user_detail = details.user_detailsid\n" +
                    "    AND clothing.isdeleted = 0 \n";
        }
        return String.format(
                "SELECT * \n" +
                        "FROM t_user_details AS details \n" +
                        policeTypeSql+
                        "INNER JOIN t_clothing_special_personal AS special \n" +
                        "    ON special."+(policeType==1?"c_personnel_id":"c_auxiliarypo_lice")+" = clothing.clothing_userid \n" +
                        "    AND special.isdeleted = 0 \n" +
                        "    AND special.c_batch_id = '%s' \n" +
                        "inner join t_clothing_category_directory as directory\n" +
                        "on directory.clothing_category_directoryid=special.c_category_id\n" +
                        "  AND directory.c_state = 2 and directory.isdeleted=0 \n"+
//                        "INNER JOIN t_clothing_batch_standard AS standard \n" +
//                        "    ON standard.isdeleted = 0 \n" +
//                        "    AND standard.c_batch_id = '%s' \n" +
//                        "    AND standard.c_category_id = special.c_category_id \n" +
//                        "    AND standard.c_climate_zone = ( \n" +
//                        "        SELECT c_climate_type \n" +
//                        "        FROM t_unit \n" +
//                        "        WHERE unitid = '%s' \n" +
//                        "          AND isdeleted = 0 \n" +
//                        "    ) \n" +
                        "left join t_clothing_last_distribution as \tdistribution\n" +
                        "on distribution.isdeleted=0 and distribution."+(policeType==1?"c_personnel_id":"c_auxiliarypo_lice")+"=clothing.clothing_userid \n"+
                        "WHERE \n" +
                        "    details.c_unit_id = '%s' \n" +
                        "    AND details.isdeleted = 0 \n"+
                        "    AND NOT EXISTS (\n" +
                        "        SELECT 1\n" +
                        "        FROM t_clothing_personal_non_standard AS non_standard\n" +
                        "        WHERE non_standard."+(policeType==1?"c_personal_id":"c_auxiliarypo_lice")+" = clothing.clothing_userid\n" +
                        "          AND non_standard.c_batch_id = '%s'\n" +
                        "          AND non_standard.isdeleted = 0\n" +
                        "    );",
                batchId, unitId,batchId);
    }
    //查询被装预算标准定义
    public static String queryDefinitionOfBudgetStandards(String batchId, List<String> categoryIds, String unitId) {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT * ");
        sql.append("FROM t_clothing_batch_standard AS standard ");
        sql.append("INNER JOIN t_clothing_category_directory AS directory ");
        sql.append("    ON directory.clothing_category_directoryid = standard.c_category_id ");
        sql.append("    AND directory.c_state = 2 ");
        sql.append("    AND directory.isdeleted = 0 ");
        sql.append("WHERE standard.c_batch_id = '").append(batchId).append("' ");

        // 如果 categoryIds 不为空，则添加 NOT IN 子句
        if (categoryIds != null && !categoryIds.isEmpty()) {
            String excludedIds = categoryIds.stream()
                    .map(id -> "'" + id.replace("'", "''") + "'")  // 防止 SQL 注入
                    .collect(Collectors.joining(", "));
            sql.append("AND standard.c_category_id NOT IN (").append(excludedIds).append(") ");
        }

        sql.append("AND standard.c_climate_zone = ( ");
        sql.append("    SELECT c_climate_type ");
        sql.append("    FROM t_unit ");
        sql.append("    WHERE unitid = '").append(unitId.replace("'", "''")).append("' ");
        sql.append("      AND isdeleted = 0 ");
        sql.append(") ");
        sql.append("AND standard.isdeleted = 0;");

        return sql.toString();
    }
/*    //查询号型值
    public static String querySizeValueSql(String userId,String categoryId ){
        return String.format("select c_category_info_id from t_clothing_size_info \n" +
                "where c_personnel_id='%s' and  c_category=(select c_category_type_id from t_clothing_category_directory\n" +
                " where clothing_category_directoryid ='%s' )",userId,categoryId);
    }*/
    //通过品类id查询号型分类
    public static String querySizeClassification(String categoryId){
        return String.format("select category.* from t_clothing_category_directory as directory\n" +
                "inner join t_clothing_size_category as category\n" +
                "on directory.c_category_type_id=category.clothing_size_categoryid\n" +
                "and category.isdeleted=0 \n" +
                "where directory.clothing_category_directoryid='%s' and directory.isdeleted=0",categoryId);
    }
    //查询年度标准sql
    public static String queryAnnualStandardSql(String unitId, String batchId, String categoryId, Integer type) {
        StringBuilder sql = new StringBuilder();
        sql.append("select standard.*, info.c_years, info.c_num from t_clothing_first_year_standard as standard\n" +
                "inner join t_clothing_first_year_info as info\n" +
                "on standard.clothing_first_year_standardid = info.mdclothing_first_year_standardid\n" +
                "and info.isdeleted = 0\n" +
                "where standard.isdeleted = 0 and standard.c_dept_id = '").append(unitId).append("'");
        if (StringUtils.isNotBlank(batchId)) {
            if (type == 1) { // 预算
                sql.append(" and standard.c_batch_id='").append(batchId).append("'");
            } else { // 计划
                sql.append(" and standard.c_planned_batch_id='").append(batchId).append("'");
            }
        }
        if (StringUtils.isNotBlank(categoryId)) {
            sql.append(" and standard.c_category_id='").append(categoryId).append("'");
        }
        return sql.toString();
    }

}
