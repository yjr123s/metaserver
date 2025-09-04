package cn.granitech.web.constant;

import org.apache.commons.lang.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 被装计划sql
 */
public class ClothingPlanSql {
    //通过计划批次查询设置过一般标准的单位sql
    public static String generalStandardUnitsHaveBeenSetSql(String plannedBatch) {
        String baseSql = "SELECT DISTINCT unit.c_unit_name, unit.unitid " +
                "FROM t_clothing_plan_distribute AS distribute " +
                "INNER JOIN t_unit AS unit " +
                "ON distribute.c_unit_id = unit.unitid AND unit.isdeleted = 0 " +
                "WHERE distribute.isdeleted = 0 ";

        // 只有当 plannedBatch 不为空时才加上这个条件
        if (StringUtils.isNotBlank(plannedBatch)) {
            baseSql += "AND distribute.c_plan_batch_id = '%s' ";
        }

        // 格式化 SQL，如果 plannedBatch 为空，%s 不存在，不会报错
        return String.format(baseSql, plannedBatch);
    }
    // 查询所需要的计划标准
    public static String queryPlanBudgetStandardSql(String plannedBatch,String unitId, String categoryId,String clothingCategory){
        return String.format("SELECT DISTINCT ON (standard.c_clothing_category)\n" +
                "    standard.*,\n" +
                "    batch.c_start_date,\n" +
                "    batch.c_end_date,\n" +
                "    GREATEST(\n" +
                "        standard.c_re_male,\n" +
                "        standard.c_re_female,\n" +
                "        standard.c_re_male_senior,\n" +
                "        standard.c_re_female_senior,\n" +
                "        standard.c_male_new,\n" +
                "        standard.c_female_new,\n" +
                "\t\t\t\tstandard.c_male_new_senior,\n" +
                "        standard.c_female_new_senior\n" +
                "    ) AS max_value   \n" +
                "FROM\n" +
                "    t_clothing_plan_distribute AS standard\n" +
                "INNER JOIN\n" +
                "    t_clothing_plan_batch AS batch\n" +
                "ON\n" +
                "    standard.c_plan_batch_id = batch.clothing_plan_batchid\n" +
                "    AND batch.isdeleted = 0\n" +
                "WHERE\n" +
                "    standard.isdeleted = 0\n" +
                "    AND standard.c_plan_batch_id = '%s'\n" +
                "    AND standard.c_category_id = '%s'\n" +
                "\t\t AND standard.c_unit_id = '%s'\n" +
                "    AND standard.c_clothing_category in (%s)  ORDER BY\n" +
                "    standard.c_clothing_category,\n" +
                "    max_value DESC;\n;",plannedBatch,categoryId,unitId,clothingCategory);
    }

    public static String[] querySupplyBudgetStandardSqlWithCount(
            String batchId,
            String clothingCategory,
            String directoryId,
            Integer pageNo,
            Integer pageSize) {

        StringBuilder mainQuery = new StringBuilder(); // 主查询
        StringBuilder countQuery = new StringBuilder(); // 总数查询

        // 构造主查询和总数查询的基础部分
        String baseQuery = "FROM t_clothing_batch_standard AS standard\n" +
                "INNER JOIN t_clothing_category_directory AS directory\n" +
                "    ON standard.c_category_id = directory.clothing_category_directoryid\n" +
                "inner join t_clothing_budget_batch\tas budget\n" +
                "on budget.clothing_budget_batchid=standard.c_batch_id and budget.isdeleted=0\n"+
                "WHERE directory.isdeleted = 0\n" +
                "  AND directory.c_state = 2\n" +
                "  AND standard.isdeleted = 0";

        // 动态添加查询条件
        if (batchId != null) {
            baseQuery += "\n  AND standard.c_batch_id  = '" + batchId+ "'";
        }

        if (clothingCategory != null && !clothingCategory.isEmpty()) {
            String[] categories = clothingCategory.split(",");
            String placeholders = String.join(",", categories);
            baseQuery += "\n  AND standard.c_clothing_category IN (" + placeholders + ")";
        }

        if (directoryId != null && !directoryId.isEmpty()) {
            baseQuery += "\n  AND standard.c_category_id = '" + directoryId + "'";
        }

        // 构造总数查询
        countQuery.append("SELECT COUNT(*) AS total_count\n").append(baseQuery);

        // 构造主查询
        mainQuery.append("select standard.*,directory.*,budget.c_start_date,budget.c_end_date ")
                .append(baseQuery);

        // 添加分页逻辑
        if (pageNo != null && pageSize != null) {
            int offset = (pageNo - 1) * pageSize;
            mainQuery.append("\nLIMIT ").append(pageSize)
                    .append(" OFFSET ").append(offset);
        }

        // 返回两个查询：总数查询和主查询
        return new String[]{countQuery.toString(), mainQuery.toString()};
    }
    public static String queryPersonnelExcludeNotToSendRetirementSql(String clothingDistributionpersonnelid,
                                                                     String unitId, String plannedBatch,
                                                                     boolean useInCondition, Integer policeType,
                                                                     LocalDate firstIssueStart, LocalDate firstIssueEnd,
                                                                     String fundingStaffFilter) {

        //经费条件
        String fundingStaffFilterSql="";
        if (StringUtils.isNotBlank(fundingStaffFilter)){
            fundingStaffFilterSql=String.format(" and details.c_funds_establishment in (%s) \n", fundingStaffFilter);
        }

        // 1. 处理 otherTypeClause
        String otherTypeClause = "";
        if (useInCondition) {
            otherTypeClause = "AND retirement.c_other_type = 2";
        }




        boolean notBlank = StringUtils.isNotBlank(clothingDistributionpersonnelid);
        String personnelIdField;
        String personalIdField;
        String userIdField;
        String primaryKeyField;
        String entity;
        //关联民警人员表或辅警人员表
        if (policeType==1){
            primaryKeyField="clothing_userid";
            personnelIdField="c_personnel_id";
            personalIdField="c_personal_id";
            userIdField="c_user_id";
            //连接民警人员表
            entity="inner join t_clothing_user as clothing on clothing.c_user_detail=details.user_detailsid \n" +
                    "and clothing.isdeleted = 0 \n";
            if (notBlank){
                entity+=" and clothing.clothing_userid NOT IN ("+clothingDistributionpersonnelid+") \n";
            }
        }else{
            primaryKeyField="clothing_auxiliaryid";
            personnelIdField="c_auxiliarypo_lice";
            personalIdField="c_auxiliarypo_lice";
            userIdField="c_auxiliarypo_lice";
            entity="inner join t_clothing_auxiliary as clothing on clothing.c_user_detail=details.user_detailsid\n" +
                    "and clothing.isdeleted = 0 \n";
            if (notBlank){
                entity+=" and clothing.clothing_auxiliaryid NOT IN ("+clothingDistributionpersonnelid+") \n";
            }
        }

        // 4. 构建SQL（关键修改：将NOT IN移到WHERE子句）
        return "SELECT * " +
                "FROM t_user_details AS details " +
                entity+
                "LEFT JOIN t_clothing_last_distribution AS distribution " +
                "    ON distribution." + personnelIdField + " = clothing. " +primaryKeyField+
                "    AND distribution.isdeleted = 0 " +
                "INNER JOIN t_clothing_police_rank AS police " +
                "    ON police.clothing_police_rankid = details.c_police_rank_level " +
                "    AND police.isdeleted = 0 " +
                "WHERE " +
                "    details.c_unit_id = '" + unitId + "' " +
                "    and details.c_employment_status=1  \n"+
                "    AND details.isdeleted = 0 " +
                fundingStaffFilterSql+
                "  and details.c_first_release_date  BETWEEN '"+firstIssueStart+"' AND '"+firstIssueEnd+"'"+
                "    AND NOT EXISTS ( " +
                "        SELECT 1 " +
                "        FROM t_clothing_personal_non_standard AS non_standard " +
                "        WHERE non_standard." + personalIdField + " = clothing. " +primaryKeyField+
                "          AND non_standard.c_planned_batch_id = '" + plannedBatch + "' " +
                "          AND non_standard.isdeleted = 0 " +
                "    ) " +
                "    AND NOT EXISTS ( " +
                "        SELECT 1 " +
                "        FROM t_clothing_plan_other_disabled AS retirement " +
                "        WHERE retirement.c_plan_batch_id = '" + plannedBatch + "' " +
                "          " + otherTypeClause +
                "          AND retirement." + userIdField + " = clothing. " +primaryKeyField+
                "          AND retirement.isdeleted = 0 " +
                "    )";
    }
    //查询计划批次对应的参照
    public static String queryPlannedBatchCorrespondingReferenceSql(String plannedBatch,String unitId){
        return String.format("SELECT \n" +
                "    reference.c_category_id,\n" +
                "    reference.c_batch_id,\n" +
                "    standard.*,\n" +
                "directory.*\n"+
                "FROM \n" +
                "    t_clothing_category_reference AS reference \n" +
                "INNER JOIN \n" +
                "    t_clothing_plan_distribute AS standard \n" +
                "    ON standard.c_plan_batch_id = reference.c_reference_batch_id \n" +
                "    AND reference.c_ref_category_id = standard.c_category_id \n" +
                "    AND standard.c_unit_id = '%s' \n" +
                "inner join t_clothing_category_directory as directory\n" +
                "on directory.clothing_category_directoryid=reference.c_category_id\n" +
                " and directory.c_state=2   and directory.isdeleted=0\n"+
                "WHERE \n" +
                "    standard.isdeleted = 0 \n" +
                "    AND reference.isdeleted = 0 \n" +
                "    AND reference.c_category = 2\n" +

                "    AND reference.c_planned_batch_id = '%s';",unitId,plannedBatch);
    }
    //查询一般标准 排除已经参照的标准
    public static String queryGeneralCriteriaSql(String plannedBatch, String unitId, List<String> categoryIds) {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT distribute.*, directory.c_apply_price ")
                .append("FROM t_clothing_plan_distribute AS distribute ")
                .append("INNER JOIN t_clothing_category_directory AS directory ")
                .append("ON directory.clothing_category_directoryid = distribute.c_category_id and directory.c_state=2 AND  directory.isdeleted = 0 ")
                .append("WHERE distribute.c_plan_batch_id = '").append(plannedBatch).append("' ")
                .append("AND distribute.c_unit_id = '").append(unitId).append("' ")
                .append("AND distribute.c_distribute_status = 1 ")
                .append("AND distribute.isdeleted = 0 ");

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND distribute.c_category_id NOT IN (");
            String inClause = categoryIds.stream()
                    .map(id -> "'" + id + "'")
                    .collect(Collectors.joining(", "));
            sql.append(inClause).append(") ");
        }

        return sql.toString();
    }
    //查询计划批次个人特殊标准
    public static String queryIndividualSpecialStandards(String unitId, String plannedBatch, Integer policeType){
        String policeTypeSql;
        if (policeType==1){//民警
            policeTypeSql="INNER JOIN t_clothing_user AS clothing\n" +
                    "        ON persont.c_personnel_id = clothing.clothing_userid\n" +
                    "        AND clothing.isdeleted = 0 \n";
        }else{
            policeTypeSql="INNER JOIN t_clothing_auxiliary AS clothing\n" +
                    "        ON persont.c_auxiliarypo_lice = clothing.clothing_auxiliaryId\n" +
                    "        AND clothing.isdeleted = 0 \n";
        }
        return String.format("select * from t_clothing_special_personal as persont\n" +
                        policeTypeSql+
                        "inner join t_user_details as user_details\t\t\n" +
                        "on clothing.c_user_detail=user_details.user_detailsid\n" +
                        "\t\t and user_details.c_unit_id='%s'  and user_details.isdeleted=0\n" +
                        "INNER JOIN t_clothing_category_directory AS directory \n" +
                        "    ON persont.c_category_id = directory.clothing_category_directoryid \n" +
                        "    AND directory.c_state = 2 \n" +
                        "    AND directory.isdeleted = 0\t\t\n" +
                        "LEFT JOIN t_clothing_police_rank AS police_rank\n" +
                        "    ON police_rank.clothing_police_rankid = user_details.c_police_rank_level\n" +
                        "    AND police_rank.isdeleted = 0 \n" +
                        "    AND police_rank.c_r_state = 2\t\t\n" +
                        " where persont.c_planned_batch_id='%s'  AND persont.isdeleted = 0 \n" +
                        "    AND NOT EXISTS ( \n" +
                        "        SELECT 1 \n" +
                        "        FROM t_clothing_personal_non_standard AS non_standard \n" +
                        "        WHERE non_standard."+(policeType==1?"c_personal_id= clothing.clothing_userid":"c_auxiliarypo_lice=clothing.clothing_auxiliaryId")+"  \n" +
                        "          AND non_standard.c_planned_batch_id = '%s' \n" +
                        "          AND non_standard.isdeleted = 0 \n" +
                        "    ) \n" +
                        "    AND NOT EXISTS ( \n" +
                        "        SELECT 1 \n" +
                        "        FROM t_clothing_plan_other_disabled AS retirement \n" +
                        "        WHERE retirement.c_plan_batch_id = '%s' \n" +
                        "          AND retirement.c_other_type = 2 \n" +
                        "          AND retirement."+(policeType==1?"c_user_id= clothing.clothing_userid":"c_auxiliarypo_lice=clothing.clothing_auxiliaryId")+"  \n" +
                        "          AND retirement.isdeleted = 0 \n" +
                        "    );"
                ,unitId,plannedBatch,plannedBatch,plannedBatch);
    }
    //查询计划批量特殊标准
    public static String querySpecialBatchStandardsSql(String unitId,String plannedBatch){
        return String.format("SELECT special.*,police.*,directory.c_apply_price FROM t_clothing_special_batch AS special\n" +
                "left JOIN t_clothing_police_rank AS police\n" +
                "ON special.c_rank_level = police.clothing_police_rankid AND police.isdeleted = 0 \n" +
                "inner join t_clothing_category_directory as directory\n" +
                "on directory.clothing_category_directoryid=special.c_category_id\n" +
                " and directory.c_state=2 and directory.isdeleted=0\n" +
                "WHERE special.c_unit_id = '%s' AND special.c_planned_batch_id = '%s' AND special.isdeleted = 0;",unitId,plannedBatch);
    }
    //补发查询
    public static String queryReissueStandardSql(String unitId, String plannedBatch){
        return String.format("select * from t_clothing_plan_resend as resend \n" +
                "inner join t_clothing_distribution_details as details\n" +
                "on resend.c_old_plan_batch_id=details.c_planned_batch_id\n" +
                "and details.c_unit_id='%s'\n" +
                "and details.isdeleted=0\n" +
                "inner join t_clothing_user as clothing_user\n" +
                "on clothing_user.clothing_userid=details.c_personal_id AND\n" +
                "clothing_user.isdeleted=0\n" +
                "inner join t_user_details as user_details\n" +
                "on  user_details.user_detailsid=clothing_user.c_user_detail\n" +
                "and user_details.isdeleted=0\n" +
                "inner join t_clothing_category_directory as directory\n" +
                "on directory.clothing_category_directoryid=details.c_category_id\n" +
                "and directory.c_state=2  and directory.isdeleted=0\n" +
                "where resend.c_plan_batch_id='%s' and resend.c_resend_status=1\n" +
                "and resend.isdeleted=0",unitId,plannedBatch);
    }
    // 强制申领查询
    public static String mandatoryApplicationSql(String unitId, String plannedBatch){
        return String.format("select apply.*,directory.c_apply_price from t_clothing_plan_apply as apply \n" +
                "inner join t_clothing_category_directory as directory\n" +
                "on directory.clothing_category_directoryid=apply.c_category_id\n" +
                " and directory.c_state=2 and directory.isdeleted=0\n" +
                "where apply.c_plan_batch_id = '%s' and apply.c_unit_id = '%s' and apply.c_apply_status=1 and apply.isdeleted=0",plannedBatch,unitId);
    }
    //查询着装人员变动sql
    public static String queryDressChangePersonnelSql(String unitId, Integer policeType){
        String policeTypeSql;
        if (policeType==1){
            policeTypeSql="INNER JOIN t_clothing_user AS clothing_user\n" +
                    "            ON history.c_personnel_id = clothing_user.clothing_userid\n" +
                    "            AND clothing_user.isdeleted = 0 \n";
        }else{
            policeTypeSql="INNER JOIN t_clothing_auxiliary AS clothing_user\n" +
                    "            ON history.c_auxiliarypo_lice = clothing_user.clothing_auxiliaryId\n" +
                    "            AND clothing_user.isdeleted = 0 \n";
        }
        return String.format("select history.* from t_clothing_personnel_history as history\n" +
                        policeTypeSql+
                "inner join t_user_details as user_details\n" +
                "on clothing_user.c_user_detail=user_details.user_detailsid and user_details.c_unit_id='%s'\n" +
                "and user_details.isdeleted=0\n" +
                "where history.isdeleted=0 and history.c_update_type=2",unitId);
    }
    //查询个人申领的发放人员Sql
    public static String individualApplicationAndIssuancePersonnelSql(String unitId,String plannedBatch){
        return String.format("select distributionpersonnel.* from t_clothing_distributionpersonnel as distributionpersonnel\t\n" +
                "inner join t_clothing_plan_batch as batch\n" +
                "on batch.clothing_plan_batchid=distributionpersonnel.c_planned_batch_id\n" +
                " and batch.c_batch_type=2 and batch.isdeleted=0\n" +
                "where distributionpersonnel.c_unit_id='%s' and\n" +
                " distributionpersonnel.c_planned_batch_id='%s' and distributionpersonnel.isdeleted=0",unitId,plannedBatch);
    }
    //查询个人申领的发放人员明细Sql
    public static String individualApplicationAndDistributionDetailsSql(String unitId,String plannedBatch){
        return String.format("select details.* from t_clothing_distribution_details\t\tas details \n" +
                "inner join t_clothing_plan_batch as batch\n" +
                "on batch.clothing_plan_batchid=details.c_planned_batch_id\n" +
                " and batch.c_batch_type=2 and batch.isdeleted=0\n" +
                "where details.c_unit_id='%s' and details.c_planned_batch_id='%s'\n" +
                " and details.isdeleted=0",unitId,plannedBatch);

    }
    //查询发放明细中的人员 用来排除保留个人申领Sql
    public static String queryDistributionPersonnel(String batchId){
        return String.format("SELECT \n" +
                "    CASE \n" +
                "        WHEN plan_batch.c_police_type = 1 THEN details.c_personal_id\n" +
                "        ELSE details.c_auxiliarypo_lice\n" +
                "    END AS person_id,\n" +
                "    plan_batch.c_police_type\n" +
                "FROM \n" +
                "    t_clothing_plan_batch AS plan_batch\n" +
                "INNER JOIN \n" +
                "    t_clothing_distribution_details AS details\n" +
                "    ON plan_batch.clothing_plan_batchid = details.c_planned_batch_id\n" +
                "    AND details.isdeleted = 0\n" +
                "WHERE \n" +
                "    plan_batch.clothing_plan_batchid = '%s'\n" +
                "    and plan_batch.c_batch_type=2 AND plan_batch.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    CASE \n" +
                "        WHEN plan_batch.c_police_type = 1 THEN details.c_personal_id\n" +
                "        ELSE details.c_auxiliarypo_lice\n" +
                "    END,\n" +
                "    plan_batch.c_police_type;",batchId);
    }

    /**
     * 查询单位下末次发放人员 最后发放时间的人员及其品类Sql
     * @param unitId
     * @param policeType
     * @return
     */
    public static String queryLastMethodPersonnelSql(String unitId,Integer policeType){
        String linkedListSql="";
        if (policeType==1){//民警
            linkedListSql=String.format("    INNER JOIN t_clothing_user AS personnel\n" +
                    "        ON personnel.clothing_userid = distribution.c_personnel_id\n" +
                    "        AND personnel.isdeleted = 0\n" +
                    "        AND personnel.c_unit_id = '%s'  \n" ,unitId );
        }else{//辅警
            linkedListSql=String.format("INNER JOIN t_clothing_auxiliary AS personnel\n" +
                    "        ON personnel.clothing_auxiliaryid = distribution.c_personnel_id\n" +
                    "        AND personnel.isdeleted = 0\n" +
                    "        AND personnel.c_unit_id = '%s'  ", unitId);
        }
        return String.format("SELECT *\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        distribution.c_category_id,distribution.c_end_release_year,personnel.c_user_id,\n" +
                "        ROW_NUMBER() OVER (\n" +
                "            PARTITION BY distribution.c_personnel_id, distribution.c_category_id \n" +
                "            ORDER BY distribution.c_end_release_year DESC  \n" +
                "        ) AS rn\n" +
                "    FROM t_clothing_last_distribution AS distribution\n" +
                        linkedListSql+
                "    WHERE distribution.isdeleted = 0\n" +
                ") AS ranked\n" +
                "WHERE rn = 1;" );
    }

    /**
     * 查询符合条件的着装变动人员Sql
     * @param unit
     * @param dressCodes
     * @return
     */
    public static String queryDressCodeChangesPersonnelSql(String unit,String dressCodes){
        return String.format("SELECT ranked.c_user_id,ranked.createdon \n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        category.c_user_id ,category.createdon,\n" +
                "        ROW_NUMBER() OVER (\n" +
                "            PARTITION BY category.c_user_id \n" +
                "            ORDER BY category.createdon DESC  \n" +
                "        ) AS rn\n" +
                "    FROM t_clothing_category AS category\n" +
                "    WHERE category.c_state=2 and  category.isdeleted = 0 \n" +
                "\t\tand category.c_unit_id='%s'\n" +
                "      AND category.c_new_clothing_category in (%s) \n" +
                ") AS ranked\n" +
                "WHERE rn = 1;", unit, dressCodes);
    }

    /**
     * 查询个人特殊经费Sql
     * @param unitId
     * @param plannedBatch
     * @param policeType
     * @return
     */
    public static String queryPersonalSpecialFundsSql(String unitId,String plannedBatch,Integer policeType){
        String unitCondition = "";
        if (policeType==1){//民警
            unitCondition=String.format(" inner join t_clothing_user as clothing_user\n" +
                    "on standards.c_personal_id=clothing_user.clothing_userid\n" +
                    "and clothing_user.c_unit_id='%s' and clothing_user.isdeleted=0 \n" ,unitId);
        }else{//辅警
            unitCondition=String.format("inner join t_clothing_auxiliary as clothing_user\n" +
                    "on standards.c_personal_id=clothing_user.clothing_auxiliaryid\n" +
                    "and clothing_user.c_unit_id='%s' and clothing_user.isdeleted=0 ", unitId);
        }
        return String.format("select standards.* from t_personal_funding_standards as standards\n" +
                        unitCondition +
                "where standards.c_plan_batch_id='%s' and standards.isdeleted=0",plannedBatch );
    }
    /**
     * 查询没有被添加到被装人员中的用户详情Sql
     * @return
     */
    public static String queryUserDetailsExclusionClothingSql(){
        return "SELECT details.user_detailsid\n" +
                "FROM t_user_details details\n" +
                "WHERE NOT EXISTS (\n" +
                "    SELECT 1 \n" +
                "    FROM t_clothing_user po \n" +
                "    WHERE po.c_user_detail = details.user_detailsid and po.isdeleted=0\n" +
                ")\n" +
                "AND NOT EXISTS (\n" +
                "    SELECT 1 \n" +
                "    FROM t_clothing_auxiliary ap \n" +
                "    WHERE ap.c_user_detail = details.user_detailsid and ap.isdeleted=0\n" +
                ")\n" +
                "and details.isdeleted=0";
    }

    /**
     * 通过单位id递归查询上级id
     * @param unitId
     * @return
     */
    public static String queryGenerateRecursiveParentIdChainSql(String unitId){
        return String.format("WITH RECURSIVE unit_hierarchy AS ( \n" +
                "    SELECT \n" +
                "        unitid AS current_unit_id,\n" +
                "        c_parent_id,\n" +
                "        0 AS level\n" +
                "    FROM t_unit\n" +
                "    WHERE unitid = '%s'\n" +
                "    \n" +
                "    UNION ALL\n" +
                "    \n" +
                "    -- 递归部分：查询上级单位\n" +
                "    SELECT \n" +
                "        t.unitid AS current_unit_id,\n" +
                "        t.c_parent_id,\n" +
                "        uh.level + 1 AS level\n" +
                "    FROM t_unit t  -- 明确引用原表\n" +
                "    INNER JOIN unit_hierarchy uh ON t.unitid = uh.c_parent_id \n" +
                "    WHERE uh.c_parent_id IS NOT NULL\n" +
                ")\n" +
                "SELECT \n" +
                "    current_unit_id,\n" +
                "    c_parent_id ,\n" +
                "    level\n" +
                "FROM unit_hierarchy\n" +
                "ORDER BY level;\n", unitId);
    }

    /**
     * 查询个人订单sql
     * @param policeType
     * @param status
     * @param clothingUserId
     * @param batchId
     * @param pageNo
     * @param pageSize
     * @return
     */
    public static String queryIndividualOrdersSql(
            Integer policeType,
            Integer status,
            String clothingUserId,
            String batchId,
            Integer pageNo,
            Integer pageSize
    ) {
        String clothingUserFilterSql;
        if (policeType == 1) { // 民警人员
            clothingUserFilterSql = String.format(" AND distribution_details.c_personal_id = '%s'", clothingUserId);
        } else { // 辅警人员
            clothingUserFilterSql = String.format(" AND distribution_details.c_auxiliarypo_lice = '%s'", clothingUserId);
        }

        String batchFilterSql = "";
        if (StringUtils.isNotBlank(batchId)) {
            batchFilterSql = String.format(" AND distribution_details.c_planned_batch_id = '%s'", batchId);
        }

        String statusFilterSql = "";
        if (status != null && status != 0) {
            statusFilterSql = String.format(" AND distribution_details.c_status_info = %d", status);
        }

        int offset = (pageNo - 1) * pageSize;

        return String.format(
                "SELECT \n" +
                        "    distribution_details.clothing_distribution_detailsid,\n" +
                        "    distribution_details.c_category_id,\n"+
                        "    distribution_details.c_test_certificate,\n"+
                        "    plan_batch.c_batch_name,\n"+
                        "    directory.c_images,\n" +
                        "    directory.c_directory_name,\n" +
                        "    directory.c_unit,\n" +
                        "    COALESCE(\n" +
                        "        SUM(\n" +
                        "            COALESCE(distribution_details.c_apply_num, 0) +\n" +
                        "            COALESCE(distribution_details.c_add_num, 0) +\n" +
                        "            COALESCE(distribution_details.c_en_num, 0) +\n" +
                        "            COALESCE(distribution_details.c_re_num, 0)\n" +
                        "        ), \n" +
                        "        0\n" +
                        "    ) AS total_quantity,\n" +
                        "    distribution_details.c_claim_amount,\n" +
                        "    category_info_bottom.c_category_details AS bottom_category_details,\n" +
                        "    category_info_top.c_category_details AS top_category_details,\n" +
                        "    distribution_details.modifiedon,\n" +
                        "    distribution_details.c_status_info,\n" +
                        "    option_item.label AS status_info_label,\n" +
                        "    enterprise_directory.c_clothing_name, \n" +
                        "    COALESCE(distribution_details.c_apply_num, 0) AS c_apply_num,\n" +
                        "    COALESCE(distribution_details.c_add_num, 0) AS c_add_num,\n" +
                        "    COALESCE(distribution_details.c_en_num, 0) AS c_en_num,\n" +
                        "    COALESCE(distribution_details.c_re_num, 0) AS c_re_num\n" +
                        "FROM \n" +
                        "    t_clothing_distribution_details AS distribution_details\n" +
                        "LEFT JOIN \n" +
                        "    t_clothing_category_directory AS directory \n" +
                        "    ON directory.clothing_category_directoryid = distribution_details.c_category_id\n" +
                        "    AND directory.isdeleted = 0\n" +
                        "LEFT JOIN \n" +
                        "    t_clothing_size_category_info AS category_info_bottom\n" +
                        "    ON category_info_bottom.clothing_size_category_infoid = distribution_details.c_category_info_down_id \n" +
                        "    AND category_info_bottom.isdeleted = 0\n" +
                        "LEFT JOIN \n" +
                        "    t_clothing_size_category_info AS category_info_top\n" +
                        "    ON category_info_top.clothing_size_category_infoid = distribution_details.c_category_info_up_id \n" +
                        "    AND category_info_top.isdeleted = 0\n" +
                        "LEFT JOIN \n" +
                        "    t_option_item AS option_item\n" +
                        "    ON option_item.entityname = 'Clothing_distribution_details' \n" +
                        "    AND option_item.fieldname = 'status_info' \n" +
                        "    AND option_item.value = distribution_details.c_status_info\n" +
                        "LEFT JOIN\n" +
                        "    t_clothing_enterprise_directory AS enterprise_directory\n" +
                        "    ON enterprise_directory.clothing_enterprise_directoryid = distribution_details.c_directory_id \n" +
                        "    AND enterprise_directory.isdeleted = 0\n" +
                        "LEFT JOIN\n" +
                        "      t_clothing_plan_batch AS plan_batch\n" +
                        "    ON plan_batch.clothing_plan_batchid = distribution_details.c_planned_batch_id \n" +
                        "    AND plan_batch.c_batch_type=2\n"+
                        "    AND plan_batch.isdeleted = 0\n" +
                        "WHERE \n" +
                        "    distribution_details.isdeleted = 0 and c_category=2 \n" +
                        "%s\n" +
                        "%s\n" +
                        "%s\n" +
                        "GROUP BY \n" +
                        "    distribution_details.c_category_id,\n"+
                        "    plan_batch.c_batch_name,\n"+
                        "    distribution_details.clothing_distribution_detailsid,\n" +
                        "    distribution_details.c_test_certificate,\n" +
                        "    directory.c_images,\n" +
                        "    directory.c_directory_name,\n" +
                        "    directory.c_unit,\n" +
                        "    distribution_details.c_claim_amount,\n" +
                        "    category_info_bottom.c_category_details,\n" +
                        "    category_info_top.c_category_details,\n" +
                        "    distribution_details.modifiedon,\n" +
                        "    distribution_details.c_status_info,\n" +
                        "    option_item.label,\n" +
                        "    enterprise_directory.c_clothing_name,\n" +
                        "    distribution_details.c_apply_num,\n" +
                        "    distribution_details.c_add_num,\n" +
                        "    distribution_details.c_en_num,\n" +
                        "    distribution_details.c_re_num\n" +
                        "ORDER BY \n" +
                        "    distribution_details.modifiedon DESC\n" +
                        "LIMIT %d OFFSET %d;",
                batchFilterSql,
                clothingUserFilterSql,
                statusFilterSql,
                pageSize,
                offset
        );
    }
    /**
     * 查询个人订单总条数sql
     * @param policeType
     * @param status
     * @param clothingUserId
     * @param batchId
     * @return
     */
    public static String queryIndividualOrdersCountSql(Integer policeType,Integer status,String clothingUserId,String batchId){
        String clothingUserFilterSql;
        if (policeType==1){//民警人员
            clothingUserFilterSql=String.format(" and distribution_details.c_personal_id = '%s' ", clothingUserId);
        }else{//辅警人员
            clothingUserFilterSql=String.format(" and distribution_details.c_auxiliarypo_lice = '%s' ", clothingUserId);
        }
        String batchFilterSql="";
        if (StringUtils.isNotBlank(batchId)){
            batchFilterSql=String.format("  AND distribution_details.c_planned_batch_id = '%s' ",batchId);
        }
        String statusFilterSql="";
        if (status!=null && status!=0){
            statusFilterSql=String.format(" and distribution_details.c_status_info = %d ", status);
        }
        return "select count(*) as total from t_clothing_distribution_details as distribution_details\n" +
                "LEFT JOIN\n" +
                "      t_clothing_plan_batch AS plan_batch\n" +
                "    ON plan_batch.clothing_plan_batchid = distribution_details.c_planned_batch_id \n" +
                "    AND plan_batch.c_batch_type=2\n"+
                "    AND plan_batch.isdeleted = 0\n" +
                "where distribution_details.isdeleted=0 and distribution_details.c_category=2 " +clothingUserFilterSql + batchFilterSql + statusFilterSql;
    }
}
