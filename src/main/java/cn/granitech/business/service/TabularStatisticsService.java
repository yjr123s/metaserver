package cn.granitech.business.service;

import cn.granitech.business.service.entity.CustomSqlConfiguration;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.pojo.ListQueryRequestBody;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 列表上方统计业务层
 */
@Service
public class TabularStatisticsService {
    @Autowired
    private CrudService crudService;
    @Autowired
    private PersistenceManager pm;
    @Resource
    private CallerContext callerContext;
    //房产房间管理实体别名
    private final String ROOM_ENTITY_ALIAS="estate_room.";
    //用房申请实体别名
    private final String OCCUPANCY="occupancy.";
    //工资明细别名
    private final String SALARY="salary.";
    /**
     * 工资明细统计
     * @param listQueryRequestBody
     * @return
     */
    public Map<String, Object> queryDetailedWageStatistics(ListQueryRequestBody listQueryRequestBody) {
        QuerySchema querySchema = listQueryRequestBody.querySchema();
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());

        // 构建基础 SQL 条件
        StringBuilder whereClause = new StringBuilder(" WHERE isdeleted = 0 ");

        // 获取原始 Filter 并替换字段
        String originalFilter = querySchema.getFilter();
        String replacedFilter = replaceFieldsInCondition(null,originalFilter, entity.getFieldSet(),null);

        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }
        // 如果未指定发放月份，默认查询本月
        if (!containsDistributionMonth(originalFilter)) {
            LocalDate nowMonth = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            String formattedMonth = nowMonth.format(formatter);
            whereClause.append(" AND c_distribution_month = '").append(formattedMonth).append("'");
        }

        // 执行查询
        String detailedWageStatisticsSql = queryDetailedWageStatisticsSql(whereClause.toString());
        CustomSqlConfiguration customSqlConfiguration1=new CustomSqlConfiguration("Salary_details",Arrays.asList("c_affiliated_unit") , false);
        Map<String, Object> resultMap = crudService.queryMapOrListBySqlWithPermission(detailedWageStatisticsSql,customSqlConfiguration1);
        //查询工资明细总人数
        String salaryDetailsNumberOfPeopleSql = querySalaryDetailsNumberOfPeopleSql(whereClause.toString());
        CustomSqlConfiguration customSqlConfiguration2=new CustomSqlConfiguration("Salary_details",Arrays.asList("c_affiliated_unit") , false);
        Map<String, Object> sumPeopleMap = crudService.queryMapOrListBySqlWithPermission(salaryDetailsNumberOfPeopleSql,customSqlConfiguration2);
        // 处理结果
        BigDecimal sumPayableAmount = Optional.ofNullable((BigDecimal) resultMap.get("sum_payable_amount"))
                .orElse(BigDecimal.ZERO);
        BigDecimal sumActualAmount = Optional.ofNullable((BigDecimal) resultMap.get("sum_actual_amount"))
                .orElse(BigDecimal.ZERO);
        BigDecimal deductAmount = sumPayableAmount.subtract(sumActualAmount).max(BigDecimal.ZERO);

        resultMap.put("sum_deduct_amount", deductAmount);
        resultMap.put("sum_people", sumPeopleMap.get("sum_people"));
        return resultMap;
    }
    /**
     * 工资明细统计连表
     * @param listQueryRequestBody
     * @return
     */
    public Map<String, Object> queryDetailedWageStatisticsLinkedList(ListQueryRequestBody listQueryRequestBody) {
        QuerySchema querySchema = listQueryRequestBody.querySchema();
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());

        // 构建基础 SQL 条件
        StringBuilder whereClause = new StringBuilder(" WHERE salary.isdeleted = 0 ");
        Map<String,String> customMapping=new HashMap<>();
        customMapping.put("user_dept", "c_user_dept");
        customMapping.put("user_id", "c_user_id");
        // 获取原始 Filter 并替换字段
        String originalFilter = querySchema.getFilter();
        String replacedFilter = replaceFieldsInCondition(SALARY,originalFilter, entity.getFieldSet(),customMapping);

        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }
        // 如果未指定发放月份，默认查询本月
        if (!containsDistributionMonth(originalFilter)) {
            LocalDate nowMonth = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            String formattedMonth = nowMonth.format(formatter);
            whereClause.append(" AND salary.c_distribution_month = '").append(formattedMonth).append("'");
        }

        // 执行查询
        String detailedWageStatisticsLinkedListSql = queryDetailedWageStatisticsLinkedListSql(whereClause.toString());
        CustomSqlConfiguration customSqlConfiguration1=new CustomSqlConfiguration("Salary_details",Arrays.asList("salary.c_affiliated_unit") , false);
        Map<String, Object> resultMap = crudService.queryMapOrListBySqlWithPermission(detailedWageStatisticsLinkedListSql,customSqlConfiguration1);
        //查询工资明细总人数
        String salaryDetailsNumberOfPeopleLinkedListSql = querySalaryDetailsNumberOfPeopleLinkedListSql(whereClause.toString());
        CustomSqlConfiguration customSqlConfiguration2=new CustomSqlConfiguration("Salary_details",Arrays.asList("salary.c_affiliated_unit") , false);
        Map<String, Object> sumPeopleMap = crudService.queryMapOrListBySqlWithPermission(salaryDetailsNumberOfPeopleLinkedListSql,customSqlConfiguration2);
        // 处理结果
        BigDecimal sumPayableAmount = Optional.ofNullable((BigDecimal) resultMap.get("sum_payable_amount"))
                .orElse(BigDecimal.ZERO);
        BigDecimal sumActualAmount = Optional.ofNullable((BigDecimal) resultMap.get("sum_actual_amount"))
                .orElse(BigDecimal.ZERO);
        BigDecimal deductAmount = sumPayableAmount.subtract(sumActualAmount).max(BigDecimal.ZERO);

        resultMap.put("sum_deduct_amount", deductAmount);
        resultMap.put("sum_people", sumPeopleMap.get("sum_people"));
        return resultMap;
    }
    /**
     * 人员异动统计
     * @return
     */
    public Map<String, Object> queryPersonnelChangesStatistics() {
        // 获取当前日期
        LocalDate today = LocalDate.now();
        // 计算六个月前的第一个天（即：当前月往前推6个月后的1号）
        LocalDate sixMonthsAgoFirstDay = today.minusMonths(6).withDayOfMonth(1);
        // 获取下个月的第一天（用于查询到本月最后一天为止的数据）
        LocalDate nextMonthFirstDay = today.plusMonths(1).withDayOfMonth(1);
        // 格式化日期为字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        String startDate = sixMonthsAgoFirstDay.format(formatter);
        String endDate = nextMonthFirstDay.format(formatter);
        // 执行查询
        String finalSql = queryPersonnelChangesStatisticsSql();
        List<Map<String, Object>> statisticsMap = crudService.queryListBySql(finalSql);

        //按月份统计人员异动
        List<Map<String, Object>> statisticsByMonth = crudService.queryListBySql(queryPersonnelChangesStatisticsByMonthSql(startDate, endDate));
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("statisticsMap",statisticsMap);
        resultMap.put("statisticsByMonth",statisticsByMonth);
        return resultMap;
    }

    /**
     * 房产坐落管理统计
     * @param listQueryRequestBody
     * @return
     */
    public Map<String,Object> queryLocationStatistics(ListQueryRequestBody listQueryRequestBody){
        QuerySchema querySchema = listQueryRequestBody.querySchema();
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());

        // 构建基础 SQL 条件
        StringBuilder whereClause = new StringBuilder(" WHERE isdeleted = 0 ");

        // 获取原始 Filter 并替换字段
        String originalFilter = querySchema.getFilter();
        String replacedFilter = replaceFieldsInCondition(null,originalFilter, entity.getFieldSet(),null);

        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }

        // 执行查询
        String finalSql = queryLocationStatisticsSql(whereClause.toString());
        CustomSqlConfiguration customSqlConfiguration=new CustomSqlConfiguration("Real_estate_located",
                Arrays.asList("c_unit_id"), CustomSqlConfiguration.UNIT_DIMENSION, false);
        Map<String, Object> resultMap = crudService.queryMapOrListBySqlWithPermission(finalSql,customSqlConfiguration);
        return resultMap;
    }

    /**
     * 楼栋用途统计
     * @param listQueryRequestBody
     * @return
     */
    public Map<String,Object> queryBuildingUseStatistics(ListQueryRequestBody listQueryRequestBody){
        QuerySchema querySchema = listQueryRequestBody.querySchema();
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());

        // 构建基础 SQL 条件
        StringBuilder whereClause = new StringBuilder(" WHERE isdeleted = 0 ");

        // 获取原始 Filter 并替换字段
        String originalFilter = querySchema.getFilter();
        String replacedFilter = replaceFieldsInCondition(null,originalFilter, entity.getFieldSet(),null);

        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }

        // 执行查询
        String finalSql = queryBuildingUseStatisticsSql(whereClause.toString());
        CustomSqlConfiguration customSqlConfiguration=new CustomSqlConfiguration("Real_estate_building", Arrays.asList("c_unit_id"), false);
        Map<String, Object> resultMap = crudService.queryMapOrListBySqlWithPermission(finalSql,customSqlConfiguration);
        return resultMap;
    }

    /**
     * 房间管理统计
     * @param listQueryRequestBody
     * @return
     */
    public Map<String,Object> queryRoomManagementStatistics(ListQueryRequestBody listQueryRequestBody){
        QuerySchema querySchema = listQueryRequestBody.querySchema();
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());

        // 构建基础 SQL 条件
        StringBuilder whereClause = new StringBuilder(" WHERE "+ROOM_ENTITY_ALIAS+"isdeleted = 0 ");

        // 获取原始 Filter 并替换字段
        String originalFilter = querySchema.getFilter();
        String replacedFilter = replaceFieldsInCondition(ROOM_ENTITY_ALIAS,originalFilter, entity.getFieldSet(),null);

        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }
        CustomSqlConfiguration customSqlConfiguration=new CustomSqlConfiguration("Real_estate_room", Arrays.asList("estate_room.c_use_unit_id"));
        //房间分类统计
        String roomClassificationStatisticsSql = queryRoomClassificationStatisticsSql(whereClause.toString());
        List<Map<String, Object>> roomClassificationStatistics = crudService.queryMapOrListBySqlWithPermission(roomClassificationStatisticsSql,customSqlConfiguration);
        //房间使用状态统计
        String roomUsageStatisticsSql = queryRoomUsageStatisticsSql(whereClause.toString());
        List<Map<String, Object>> roomUsageStatistics = crudService.queryMapOrListBySqlWithPermission(roomUsageStatisticsSql,customSqlConfiguration);
        Integer used=0;
        Integer notUsed=0;
        //计算已使用和未使用
        for (Map<String, Object> roomUsage:roomUsageStatistics){
            String roomType = String.valueOf(roomUsage.get("name"));
            Integer roomCount = DataProcessingUtil.parseInteger(roomUsage.get("value"));
            if ("闲置".equals(roomType)) {
                used=roomCount;
            }else{
                notUsed+=roomCount;
            }
        }
        Map<String,Object> usedMap=new HashMap<>();
        usedMap.put("name","已使用");
        usedMap.put("value",used);
        Map<String,Object> notUsedMap=new HashMap<>();
        notUsedMap.put("name","未使用");
        notUsedMap.put("value",notUsed);
        //已使用未使用统计结果
        List<Map<String, Object>> notInUse = Arrays.asList(usedMap,notUsedMap);
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("roomClassificationStatistics", roomClassificationStatistics);//房间类型统计
        resultMap.put("roomUsageStatistics", roomUsageStatistics);//使用状态统计
        resultMap.put("notInUse", notInUse);//已未使用统计
        return resultMap;
    }
    /**
     * 用房申请统计
     * @param listQueryRequestBody
     * @return
     */
    public Map<String,Object> queryHousingApplicationStatistics(ListQueryRequestBody listQueryRequestBody){
        QuerySchema querySchema = listQueryRequestBody.querySchema();
        Entity entity = pm.getMetadataManager().getEntity(querySchema.getMainEntity());
        // 获取原始 Filter 并替换字段
        String originalFilter = querySchema.getFilter();
        String replacedFilter = replaceFieldsInCondition(OCCUPANCY,originalFilter, entity.getFieldSet(),null);

        CustomSqlConfiguration customSqlConfiguration=new CustomSqlConfiguration("Real_application_for_occupancy",
                Arrays.asList("occupancy.c_occupancy_unit"), CustomSqlConfiguration.UNIT_DIMENSION, true);
        //用房状态统计结果
        List<Map<String,Object>> statusMap = queryRoomStatusStatistics(replacedFilter,customSqlConfiguration);
        //用房性质统计
        List<Map<String, Object>> housingListMap = queryStatisticsOnTheNatureOfHousing(replacedFilter,customSqlConfiguration);
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("statusMap",statusMap);
        resultMap.put("housingListMap",housingListMap);
        return resultMap;
    }

    //查询并处理用房状态结果
    public List<Map<String,Object>> queryRoomStatusStatistics(String replacedFilter, CustomSqlConfiguration customSqlConfiguration){
        //获取当前年份 默认查询今年的
        String currentYear = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));

        StringBuilder whereClause = new StringBuilder(
                "WHERE occupancy.isdeleted=0 and \n" +
                        "  EXTRACT(YEAR FROM occupancy.createdon) = " + currentYear + "\n"
        );
        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }
        //用房状态统计
        List<Map<String, Object>> roomClassificationStatistics = crudService
                .queryMapOrListBySqlWithPermission(queryRoomStatusStatisticsSql(whereClause.toString()),
                        customSqlConfiguration);
        return roomClassificationStatistics;
    }
    public List<Map<String,Object>> queryStatisticsOnTheNatureOfHousing(String replacedFilter,CustomSqlConfiguration customSqlConfiguration){
        // 获取当前日期
        LocalDate today = LocalDate.now();
        // 计算六个月前的第一个天（即：当前月往前推6个月后的1号）
        LocalDate sixMonthsAgoFirstDay = today.minusMonths(6).withDayOfMonth(1);
        // 获取下个月的第一天（用于查询到本月最后一天为止的数据）
        LocalDate nextMonthFirstDay = today.plusMonths(1).withDayOfMonth(1);
        // 格式化日期为字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        String startDate = sixMonthsAgoFirstDay.format(formatter);
        String endDate = nextMonthFirstDay.format(formatter);

        // 构建 WHERE 子句
        StringBuilder whereClause = new StringBuilder()
                .append("WHERE occupancy.isdeleted = 0\n")
                .append("  AND occupancy.createdon >= DATE('").append(startDate).append("')\n")
                .append("  AND occupancy.createdon < DATE('").append(endDate).append("')");

        // 添加原始查询条件
        if (StringUtils.isNotBlank(replacedFilter)) {
            whereClause.append(" AND ").append(replacedFilter);
        }

        List<Map<String, Object>> resultListMap =crudService.queryMapOrListBySqlWithPermission(
                queryStatisticsOnTheNatureOfHousingSql(whereClause.toString()),customSqlConfiguration);
        return resultListMap;
    }


    /**
     * 用房性质统计sql
     * @param filter
     * @return
     */
    private String queryStatisticsOnTheNatureOfHousingSql(String filter){
        return "SELECT \n" +
                " TO_CHAR(occupancy.createdon, 'YYYY-MM') AS month_abbr, \n" +
                "    item.label, \n" +
                "    COUNT(*) AS total_count\n" +
                "FROM \n" +
                "    t_real_application_for_occupancy as occupancy\n" +
                "inner join t_option_item \tas item\t\n" +
                "on item.entityname='Real_application_for_occupancy' and \n" +
                "item.fieldname='occupancy_nature' and item.\"value\"=occupancy.c_occupancy_nature\n" +
                filter+"\n"+
                "GROUP BY \n" +
                "    item.label, \n" +
                "    TO_CHAR(occupancy.createdon, 'YYYY-MM')\n" +
                "ORDER BY \n" +
                "    TO_CHAR(occupancy.createdon, 'YYYY-MM');";
    }

    /**
     * 用房状态统计sql
     * @param filter
     * @return
     */
    private String queryRoomStatusStatisticsSql(String filter){
        return "SELECT \n" +
                "    item.label AS status_name,\n" +
                "    COUNT(*) AS count\n" +
                "FROM \n" +
                "    t_real_application_for_occupancy AS occupancy\n" +
                "INNER JOIN \n" +
                "    t_option_item AS item\n" +
                "    ON item.\"value\" = occupancy.c_use_status\n" +
                "    AND item.entityname = 'Real_application_for_occupancy'\n" +
                "    AND item.fieldname = 'use_status'\n" +
                filter+"\n"+
                "GROUP BY \n" +
                "    item.label";
    }
    /**
     * 房间使用状态统计
     * @param filter
     * @return
     */
    private String queryRoomUsageStatisticsSql(String filter){
        return "select item.label as name,count(*) as value from t_real_estate_room as estate_room\n" +
                "inner join t_option_item as item\n" +
                "on item.entityname='Real_estate_room' and item.fieldname='use_status'\n" +
                "and item.\"value\"=estate_room.c_use_status\n" +
                filter+"\n"+
                "GROUP BY item.label";
    }
    /**
     * 房间分类统计
     * @param filter
     * @return
     */
    private String queryRoomClassificationStatisticsSql(String filter){
        return "select room_type.c_type_name as name,count(*) as value from t_real_estate_room as estate_room\n" +
                "inner join t_real_estate_room_type as room_type\n" +
                "on room_type.real_estate_room_typeid=estate_room.c_room_type\n" +
                "and room_type.isdeleted=0\n" +
                 filter+"\n"+
                "GROUP BY estate_room.c_room_type,room_type.c_type_name";
    }


    /**
     * 楼栋用途统计sql
     * @param filter
     * @return
     */
    private String queryBuildingUseStatisticsSql(String filter){
        return "select \n" +
                "    SUM(CASE WHEN c_purpose = 3 THEN 1 ELSE 0 END) AS rental,--出租\n" +
                "\t\t SUM(CASE WHEN c_purpose = 4 THEN 1 ELSE 0 END) AS lending,--出借 \n" +
                "    SUM(CASE WHEN c_purpose = 5 THEN 1 ELSE 0 END) AS idle,--闲置\n" +
                "\t\tSUM(CASE WHEN c_purpose = 6 THEN 1 ELSE 0 END) AS relocation--自用\n" +
                "FROM t_real_estate_building "+filter;
    }
    /**
     * 房产坐落管理统计sql
     * @param filter
     * @return
     */
    private String queryLocationStatisticsSql(String filter){
        return "SELECT \n" +
                "    SUM(CASE WHEN c_audit_status = 1 THEN 1 ELSE 0 END) AS draft,\n" +
                "    SUM(CASE WHEN c_audit_status = 2 THEN 1 ELSE 0 END) AS have_audited,\n" +
                "    SUM(CASE WHEN c_audit_status = 3 THEN 1 ELSE 0 END) AS has_been_submitted,\n" +
                "\t\t SUM(CASE WHEN c_audit_status = 4 THEN 1 ELSE 0 END) AS had_rejected,\n" +
                "    SUM(CASE WHEN c_audit_status = 5 THEN 1 ELSE 0 END) AS has_cancelled\n" +
                "FROM t_real_estate_located "+filter;
    }

    /**
     * 按月份统计人员异动
     * @return
     */
    private String queryPersonnelChangesStatisticsByMonthSql(String startMonth, String endMonth) {
        return String.format(
                "select\n" +
                        "    TO_CHAR(changes.createdon, 'YYYY-MM') AS month_abbr,  \n" +
                        "    item.label,                                  \n" +
                        "    COUNT(*) AS sum_people  \n" +
                        "FROM \n" +
                        "    t_salary_personnel_changes AS changes\n" +
                        "INNER JOIN \n" +
                        "    t_option_item AS item\n" +
                        "    ON item.\"value\" = changes.c_change_type          \n" +
                        "    AND item.entityname = 'User_details'         \n" +
                        "    AND item.fieldname = 'personnel_type'   \n" +
                        "WHERE \n" +
                        "    changes.isdeleted = 0  \n" +
                        "\t  AND changes.createdon >= DATE('%s')\n" +
                        "   AND changes.createdon < DATE('%s')\t\t\n" +
                        "GROUP BY \n" +
                        "    TO_CHAR(changes.createdon, 'YYYY-MM'), item.label  \n" +
                        "ORDER BY \n" +
                        "    month_abbr, item.label;           ",
                startMonth, endMonth);
    }
    /**
     * 查询人员异动统计sql
     * @return
     */
    private String queryPersonnelChangesStatisticsSql(){
        return "SELECT \n" +
                "    item.label AS name,          \n" +
                "    COUNT(*) AS value    \n" +
                "FROM \n" +
                "    t_salary_personnel_changes AS changes\n" +
                "INNER JOIN \n" +
                "    t_option_item AS item\n" +
                "    ON item.\"value\" = changes.c_change_type\n" +
                "    AND item.entityname = 'User_details' \n" +
                "    AND item.fieldname = 'personnel_type' \n" +
                "WHERE \n" +
                "    changes.isdeleted = 0     \n" +
                "   \n" +
                "GROUP BY \n" +
                "    item.label;            ";
    }

    /**
     * 工资明细统计sql
     * @param filter
     * @return
     */
    private String queryDetailedWageStatisticsSql(String filter) {
        return "SELECT " +
                "COALESCE(SUM(c_payable_amount), 0.00) AS sum_payable_amount, " +
                "COALESCE(SUM(c_actual_amount), 0.00) AS sum_actual_amount, " +
                "COALESCE(SUM(c_monthly_payment_of_party_dues), 0.00) AS sum_party_fee " +
                "FROM t_salary_details " + filter;
    }
    /**
     * 工资明细统计连表人员sql
     * @param filter
     * @return
     */
    private String queryDetailedWageStatisticsLinkedListSql(String filter) {
        return "SELECT \n" +
                "    COALESCE(SUM(salary.c_payable_amount), 0.00) AS sum_payable_amount,\n" +
                "    COALESCE(SUM(salary.c_actual_amount), 0.00) AS sum_actual_amount,\n" +
                "    COALESCE(SUM(salary.c_monthly_payment_of_party_dues), 0.00) AS sum_party_fee\n" +
                "FROM t_salary_details as salary\n" +
                "inner join t_salary_user as employee_id\n" +
                "on salary.isdeleted=0 and employee_id.salary_userid=salary.c_employee_id" + filter;
    }
    /**
     * 工资明细统计总人数
     */
    private String querySalaryDetailsNumberOfPeopleSql(String filter){
        return "SELECT COUNT(DISTINCT c_employee_id) AS sum_people\n" +
                "FROM t_salary_details "+ filter;
    }
    /**
     * 工资明细统计总人数连表
     */
    private String querySalaryDetailsNumberOfPeopleLinkedListSql(String filter){
        return "SELECT COUNT(DISTINCT salary.c_employee_id) AS sum_people\n" +
                "FROM t_salary_details as salary\n" +
                "inner join t_salary_user as employee_id\n" +
                "on salary.isdeleted=0 and employee_id.salary_userid=salary.c_employee_id"+ filter;
    }


    /**
     * 替换字段方法
     * @param condition
     * @param fieldSet
     * @return
     */
    private String replaceFieldsInCondition(String alias,String condition, Iterable<Field> fieldSet,
                                            Map<String,String> customMapping) {
        // 构建字段映射表
        Map<String, String> fieldMap = new HashMap<>();
        for (Field field : fieldSet) {
            String name = field.getName();
            String physicalName = field.getPhysicalName();
            if (name != null && physicalName != null) {
                physicalName=StringUtils.isNotBlank(alias)?alias+physicalName:physicalName;
                fieldMap.put(name, physicalName);
            }
        }
        //判断是否有自定义映射
        if (!CollectionUtils.isEmpty(customMapping)){
            fieldMap.putAll(customMapping);
        }

        // 构建正则表达式：排除类似 user.name 中的 name 字段
        String regex = "\\b(" +
                fieldMap.keySet().stream()
                        .map(Pattern::quote)
                        .collect(Collectors.joining("|")) +
                ")\\b(?![.$])";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(condition);

        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String matchedField = matcher.group(1);
            String replacement = fieldMap.get(matchedField);
            if (replacement != null) {
                matcher.appendReplacement(result, replacement);
            } else {
                matcher.appendReplacement(result, matchedField);
            }
        }
        matcher.appendTail(result);

        return result.toString();

    }

    // 判断是否包含发放月份字段
    private boolean containsDistributionMonth(String filter) {
        return StringUtils.isNotBlank(filter) && filter.contains("distribution_month");
    }
    /*------------------------------------门户页面统计查询--------------------------------------------------*/

    /**
     * 查询待办事项数量
     * @return
     */
    public Map<String,Object> queryToDoList(){
        String callerId = callerContext.getCallerId();
        Map<String, Object> resultMap = crudService.queryMapBySql(queryToDoListSql(callerId));
        return resultMap;
    }

    /**
     * 按时间范围查询已办事项
     * @return
     */
    public List<Map<String,Object>> queryThingsDone(Integer inRecentDays){

        if (inRecentDays == null || inRecentDays <= 0){
            inRecentDays=1;
        }
        LocalDate endDate = LocalDate.now(); // 当前日期
        LocalDate startDate;
        if (inRecentDays == 1) { // 近7天
            startDate = endDate.minusDays(6);
        } else if (inRecentDays == 2) { // 近30天
            startDate = endDate.minusDays(29);
        } else {
            // 默认设为最近7天
            startDate = endDate.minusDays(7);
        }
        String callerId = callerContext.getCallerId();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(queryThingsDoneSql(startDate,endDate , callerId));
        return resultListMap;
    }

    /**
     * 查询通知公告
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String,Object>> queryImportantNoticeAnnouncement(Integer pageNo, Integer pageSize){
        String callerId = callerContext.getCallerId();
        List<Map<String,Object>> resultListMap = crudService.queryListBySql(queryImportantNoticeAnnouncementSql(callerId, pageNo, pageSize));
        return resultListMap;
    }

    /**
     * 查询预警信息
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String,Object>> queryEarlyWarningInformation(Integer pageNo, Integer pageSize){
        String callerId = callerContext.getCallerId();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(queryEarlyWarningInformationSql(callerId, pageNo, pageSize));
        return resultListMap;
    }

    /**
     * 查询已经处理的预警信息数量
     * @return
     */
    public List<Map<String,Object>> queryAlertsProcessedCount(Integer inRecentDays){
        LocalDate endDate = LocalDate.now(); // 当前日期
        LocalDate startDate;
        if (inRecentDays == 1) { // 近7天
            startDate = endDate.minusDays(6);
        } else if (inRecentDays == 2) { // 近30天
            startDate = endDate.minusDays(29);
        } else {
            // 默认设为最近7天
            startDate = endDate.minusDays(7);
        }

        String callerId = callerContext.getCallerId();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(queryAlertsProcessedCountSql(startDate, endDate, callerId));
        return resultListMap;
    }
    /**
     * 查询已经处理的预警信息数量sql
     * @param startDate
     * @param endDate
     * @param userId
     * @return
     */
    private String queryAlertsProcessedCountSql(LocalDate startDate, LocalDate endDate,String userId){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String startStr = startDate.format(formatter);
        String endStr = endDate.format(formatter);
        return String.format("SELECT \n" +
                "   TO_CHAR(d.createon::date, 'MM-DD') AS createon,\n" +
                "    COUNT(management.warning_managementid) AS count\n" +
                "FROM generate_series('%s'::timestamp, '%s', '1 day') AS d(createon)\n" +
                "LEFT JOIN t_warning_management AS management \n" +
                "    ON management.isdeleted = 0\n" +
                "    AND DATE(management.createdon) = d.createon::date\n" +
                "LEFT JOIN t_reference_list_map AS refer\n" +
                "    ON refer.entityname = 'Warning_management'\n" +
                "    AND refer.fieldname = 'persion'\n" +
                "    AND refer.objectid = management.warning_managementid\n" +
                "    AND refer.toid = '%s'\n" +
                "GROUP BY d.createon::date\n" +
                "ORDER BY d.createon::date;\n" +
                "\n",startStr,endStr,userId);
    }
    /**
     * 查询预警信息sql
     * @param userId
     * @param pageNo
     * @param pageSize
     * @return
     */
    private String queryEarlyWarningInformationSql(String userId, Integer pageNo, Integer pageSize) {
        if (pageNo == null || pageNo < 1) pageNo = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        // 计算 offset
        int offset = (pageNo - 1) * pageSize;
        return String.format(
                "SELECT \n" +
                        "    management.c_pop_up_title,\n" +
                        "    management.c_pop_up_content,\n" +
                        "    management.createdon,\n" +
                        "    management.c_warning_level\n" +
                        "FROM t_warning_management AS management\n" +
                        "INNER JOIN t_reference_list_map AS refer\n" +
                        "    ON refer.entityname = 'Warning_management'\n" +
                        "    AND refer.fieldname = 'persion'\n" +
                        "    AND refer.objectid = management.warning_managementid\n" +
                        "    AND refer.toid = '%s'\n" +
                        "WHERE \n" +
                        "    management.isdeleted = 0\n" +
                        "ORDER BY \n" +
                        "   management.createdon DESC, \n" +
                        "    management.c_warning_level    \n" +
                        "LIMIT %d OFFSET %d;",
                userId,
                pageSize,
                offset
        );
    }
    /**
     * 查询通知公告sql
     * @param userId
     * @param pageNo
     * @param pageSize
     * @return
     */
    private String queryImportantNoticeAnnouncementSql(String userId, Integer pageNo, Integer pageSize) {
        if (pageNo == null || pageNo < 1) pageNo = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        // 计算 offset
        int offset = (pageNo - 1) * pageSize;

        return String.format(
                "SELECT notice.c_title, notice.c_content, notice.c_release_time\n" +
                        "FROM t_salary_notice AS notice\n" +
                        "INNER JOIN t_salary_notice_info AS info\n" +
                        "    ON info.mdsalary_noticeid = notice.salary_noticeid\n" +
                        "    AND info.isdeleted = 0\n" +
                        "    AND info.c_status = 1\n" +
                        "    AND info.c_user_id = '%s'\n" +
                        "WHERE notice.isdeleted = 0 \n" +
                        "ORDER BY \n" +
                        "    (notice.c_notice_type = 4) DESC,\n" +
                        "    notice.c_release_time DESC\n" +
                        "LIMIT %d OFFSET %d;",
                userId,
                pageSize,
                offset
        );
    }
    /**
     * 按时间范围查询已办事项sql
     * @param startDate
     * @param endDate
     * @param userId
     * @return
     */
    private String queryThingsDoneSql(LocalDate startDate, LocalDate endDate, String userId) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String startStr = startDate.format(formatter);
        String endStr = endDate.format(formatter);
        return String.format(
                "SELECT \n" +
                        "    TO_CHAR(d.approvalDate::date, 'MM-DD'),\n" +
                        "    COUNT(task.approvalon) AS count\n" +
                        "FROM generate_series('%s'::timestamp, '%s', '1 day') AS d(approvalDate)\n" +
                        "LEFT JOIN t_approval_task AS task ON DATE(task.approvalon) = d.approvalDate\n" +
                        "                                   AND task.approvalStatus = 3\n" +
                        "                                   AND task.approvaluser = '%s'\n" +
                        "GROUP BY d.approvalDate\n" +
                        "ORDER BY d.approvalDate;",
                startStr, endStr, userId);
    }
    /**
     * 查询待办事项数量sql
     * @param userId
     * @return
     */
    private String queryToDoListSql(String userId){
        return String.format("SELECT\n" +
                "    (SELECT COUNT(*) FROM t_approval_task AS task\n" +
                "     INNER JOIN t_reference_list_map AS refer\n" +
                "         ON refer.entityname = 'ApprovalTask'\n" +
                "         AND refer.fieldname = 'approver'\n" +
                "         AND refer.objectid = task.approvalTaskId\n" +
                "         AND refer.toid = '%s'\n" +
                "     WHERE task.approvalStatus = 1\n" +
                "    ) AS approval_task_count,\n" +
                "\n" +
                "    (SELECT COUNT(*) FROM t_salary_notice AS notice\n" +
                "     INNER JOIN t_salary_notice_info AS info\n" +
                "         ON info.mdsalary_noticeid = notice.salary_noticeid\n" +
                "         AND info.isdeleted = 0\n" +
                "         AND info.c_status = 1\n" +
                "     WHERE \n" +
                "         notice.isdeleted = 0\n" +
                "         AND info.c_user_id = '%s'\n" +
                "         AND notice.c_notice_type = 4\n" +
                "    ) AS salary_notice_count,\n" +
                "\n" +
                "    (SELECT COUNT(*) FROM t_warning_management AS management\n" +
                "     INNER JOIN t_reference_list_map AS refer\n" +
                "         ON refer.entityname = 'Warning_management'\n" +
                "         AND refer.fieldname = 'persion'\n" +
                "         AND refer.objectid = management.warning_managementid\n" +
                "         AND refer.toid = '%s'\n" +
                "     WHERE \n" +
                "         management.isdeleted = 0\n" +
                "         AND management.c_early_warning_status = 2\n" +
                "    ) AS warning_management_count;", userId,userId,userId);
    }






}
