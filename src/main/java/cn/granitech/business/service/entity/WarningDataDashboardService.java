package cn.granitech.business.service.entity;

import cn.granitech.business.service.CrudService;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import com.ibm.icu.impl.number.MacroProps;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.stringtemplate.v4.ST;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 预警数据大屏
 */
@Service
public class WarningDataDashboardService {
    public static final int TODAY=1;//今日
    public static final int NEARLY_THIRTY_DAYS=2;//近三十天
    public static final int THIS_YEAR=3;//本年
    @Autowired
    private CrudService crudService;

    private static Map<String, LocalDateTime> getTimeRange(Integer timeRangeCode) {
        Map<String, LocalDateTime> result = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        switch (timeRangeCode) {
            case TODAY:
                // 今日：从今天 00:00:00 到当前时间
                result.put("start", LocalDate.now().atStartOfDay());
                result.put("end", now);
                break;
            case NEARLY_THIRTY_DAYS:
                // 近30天：从当前日期 - 30天 00:00:00 到当前时间
                result.put("start", LocalDate.now().minusDays(30).atStartOfDay());
                result.put("end", now);
                break;
            case THIS_YEAR:
                // 本年：从今年 1月1日 00:00:00 到当前时间
                result.put("start", LocalDate.now().withDayOfYear(1).atStartOfDay());
                result.put("end", now);
                break;
        }

        return result;
    }
    /**
     * 查询预警数量
     * @param timeRangeCode
     * @return
     */
    public Map<String,Object> queryTotalNumberOfWarnings(Integer timeRangeCode){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryMapBySql(queryTotalNumberOfWarningsSql(start,end));
    }

    /**
     * 按预警状态查询数量
     * @param timeRangeCode
     * @return
     */
    public Map<String,Object> queryNumberOfAlertStatus(Integer timeRangeCode){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryMapBySql(queryNumberOfAlertStatusSql(start,end));
    }

    /**
     * 预警分布
     * @param timeRangeCode
     * @return
     */
    public Map<String,Object> queryEarlyWarningDistribution(Integer timeRangeCode){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryMapBySql(queryEarlyWarningDistributionSql(start,end));
    }

    /**
     * 预警分类占比
     * @param timeRangeCode
     * @return
     */
    public List<Map<String,Object>> queryEarlyWarningClassificationProportion(Integer timeRangeCode){
        return crudService.queryListBySql(queryEarlyWarningClassificationProportionSql(timeRangeCode));
    }

    /**
     * 预警趋势统计
     * @param timeRangeCode
     * @return
     */
    public List<Map<String,Object>> queryWarningTrend(Integer timeRangeCode){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryListBySql(queryWarningTrendSql(start,end));
    }

    /**
     * 预警动态
     * @param timeRangeCode
     * @return
     */
    public List<Map<String,Object>> queryEarlyWarningUpdates(Integer timeRangeCode,Integer pageNo,Integer pageSize){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryListBySql(queryEarlyWarningUpdatesSql(start, end, pageNo, pageSize));
    }

    /**
     * 单位预警排名统计
     * @param timeRangeCode
     * @return
     */
    public List<Map<String,Object>> queryEarlyWarningHandling(Integer timeRangeCode){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryListBySql(queryEarlyWarningHandlingSql(start,end));
    }


    /**
     * 预警处理统计
     * @param timeRangeCode
     * @return
     */
    public List<Map<String,Object>> queryUnitEarlyWarningRanking(Integer timeRangeCode,Integer pageNo,Integer pageSize){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryListBySql(queryUnitEarlyWarningRankingSql(start,end,pageNo,pageSize));
    }

    /**
     * 预警处理统计
     * @param timeRangeCode
     * @return
     */
    public List<Map<String,Object>> queryEarlyWarningProcessingRate(Integer warningLevel,Integer timeRangeCode){
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        String start = timeRange.get("start").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String end = timeRange.get("end").format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return crudService.queryListBySql(queryEarlyWarningProcessingRateSql(warningLevel,start,end));
    }



    private String queryEarlyWarningUpdatesSql(String startDate,String endDate,Integer pageNo,Integer pageSize){
        int offset = (pageNo - 1) * pageSize;
        return String.format("select unit.c_unit_name,item.label as warning_level,management.c_early_warning_module,management.c_pop_up_title,management.createdon,item1.label as status from t_warning_management as management\n" +
                "inner join t_unit as unit on management.c_unit=unit.unitid \n" +
                "and unit.isdeleted=0 \n" +
                "inner join t_option_item as item on item.entityname='Warning_management'\n" +
                "and item.fieldname='warning_level' and item.value=management.c_warning_level\n" +
                "inner  join t_option_item as item1 on item1.entityname='Warning_management'\n" +
                "and item1.fieldname='early_warning_status' and item1.value=management.c_early_warning_status\n" +
                "where management.isdeleted=0 and management.createdon BETWEEN '%s' and '%s'\n" +
                "ORDER BY management.createdon desc LIMIT %d OFFSET %d;",startDate,endDate,pageSize,offset);
    }

    /**
     * 预警处理率sql
     * @return
     */
    private String queryEarlyWarningProcessingRateSql(Integer warningLevel,String startDate,String endDate){
        return String.format("SELECT\n" +
                "    SUM(CASE WHEN c_warning_level = %d AND c_early_warning_status = 1 THEN 1 ELSE 0 END) AS level_four_handled_count,\n" +
                "    SUM(CASE WHEN c_early_warning_status = 1 THEN 1 ELSE 0 END) AS total_handled_count\n" +
                "FROM t_warning_management\n" +
                "WHERE isdeleted = 0 \n" +
                "  AND createdon BETWEEN '%s' AND '%s';",warningLevel,startDate,endDate);


    }


    /**
     * 单位预警问题排名统计sql
     * @param startDate
     * @param endDate
     * @return
     */
    private String queryUnitEarlyWarningRankingSql(String startDate, String endDate, int page, int pageSize) {
        // 计算 offset
        int offset = (page - 1) * pageSize;

        // 主 SQL 模板
        String sqlTemplate =
                "SELECT \n" +
                        "    unit.c_unit_name,\n" +
                        "    COALESCE(COUNT(management.warning_managementid) FILTER (WHERE management.c_early_warning_status = 1), 0) AS dealt_with,\n" +
                        "    COALESCE(COUNT(management.warning_managementid) FILTER (WHERE management.c_early_warning_status = 2), 0) AS unprocessed\n" +
                        "FROM t_warning_management AS management\n" +
                        "INNER JOIN t_unit AS unit \n" +
                        "    ON management.c_unit = unit.unitid \n" +
                        "    AND unit.isdeleted = 0\n" +
                        "WHERE \n" +
                        "    management.isdeleted = 0 \n" +
                        "    AND management.createdon BETWEEN '%s' AND '%s'\n" +
                        "GROUP BY unit.c_unit_name\n" +
                        "ORDER BY (COALESCE(COUNT(management.warning_managementid) FILTER (WHERE management.c_early_warning_status = 1), 0) + \n" +
                        "          COALESCE(COUNT(management.warning_managementid) FILTER (WHERE management.c_early_warning_status = 2), 0)) DESC\n" +
                        "LIMIT %d OFFSET %d;";

        return String.format(sqlTemplate, startDate, endDate, pageSize, offset);
    }

    /**
     * 预警处理统计sql
     * @return
     */
    private String queryEarlyWarningHandlingSql(String startDate,String endDate) {

        return String.format("SELECT \n" +
                "    TO_CHAR(d.month_start, 'YYYY-MM') AS month,\n" +
                "    COALESCE(COUNT(t.warning_managementid) FILTER (WHERE t.c_early_warning_status = 1), 0) AS dealt_with,\n" +
                "\t\t--已处理\n" +
                "    COALESCE(COUNT(t.warning_managementid) FILTER (WHERE t.c_early_warning_status = 2), 0) AS unprocessed\n" +
                "\t\t--未处理\n" +
                "FROM (\n" +
                "    SELECT generate_series::date AS month_start\n" +
                "    FROM generate_series('%s'::timestamp, '%s', '1 month')\n" +
                ") AS d\n" +
                "LEFT JOIN t_warning_management t\n" +
                "    ON t.createdon >= d.month_start\n" +
                "    AND t.createdon < d.month_start + INTERVAL '1 month'\n" +
                "\t\t   AND t.isdeleted = 0\n" +
                "GROUP BY d.month_start\n" +
                "ORDER BY d.month_start;\n",startDate,endDate);
    }

    /**
     * 预警趋势统计sql
     * @return
     */
    private String queryWarningTrendSql(String startDate,String endDate) {
        return String.format("SELECT \n" +
                "    TO_CHAR(d.month_start, 'YYYY-MM') AS month,\n" +
                "    COALESCE(COUNT(t.warning_managementid), 0) AS count  -- 改成 COUNT(t.id)\n" +
                "FROM (\n" +
                "    SELECT generate_series::date AS month_start\n" +
                "    FROM generate_series('%s'::timestamp, '%s', '1 month')\n" +
                ") AS d\n" +
                "LEFT JOIN t_warning_management t\n" +
                "    ON t.createdon >= d.month_start\n" +
                "    AND t.createdon < d.month_start + INTERVAL '1 month'\n" +
                "    AND t.isdeleted = 0\n" +
                "GROUP BY d.month_start\n" +
                "ORDER BY d.month_start;",startDate,endDate);
    }

    /**
     * 预警分类占比sql
     * @param timeRangeCode
     * @return
     */
    private String queryEarlyWarningClassificationProportionSql(Integer timeRangeCode) {
        // 获取时间范围
        Map<String, LocalDateTime> timeRange = getTimeRange(timeRangeCode);
        LocalDateTime start = timeRange.get("start");
        LocalDateTime end = timeRange.get("end");

        // 格式化时间为 SQL 可识别的格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String startStr = start.format(formatter);
        String endStr = end.format(formatter);

        // 时间条件（用于 WHERE 子句）
        String timeCondition = String.format("createdon BETWEEN '%s' AND '%s'", startStr, endStr);

        // 主 SQL 模板
        String baseSql =
                "SELECT \n" +
                        "    c_early_warning_module,\n" +
                        "    COUNT(*) AS module_count,\n" +
                        "    ROUND(\n" +
                        "        COUNT(*) * 1.0 / (\n" +
                        "            SELECT COUNT(*) FROM t_warning_management t2\n" +
                        "            WHERE t2.isdeleted = 0 AND %s\n" + // 时间条件
                        "        ) * 100, 2\n" +
                        "    ) AS ratio\n" +
                        "FROM t_warning_management t\n" +
                        "WHERE t.isdeleted = 0 AND %s\n" + // 时间条件
                        "GROUP BY c_early_warning_module\n" +
                        "ORDER BY module_count DESC;";

        // 拼接完整 SQL
        String fullSql = String.format(baseSql, timeCondition, timeCondition);
        return fullSql;
    }
    /**
     * 预警分布sql
     * @return
     */
    private String queryEarlyWarningDistributionSql(String startDate, String endDate) {
        return String.format(
                "SELECT \n" +
                        "    SUM(CASE WHEN c_warning_level = 1 THEN 1 ELSE 0 END) AS level_one,\n" +
                        "    SUM(CASE WHEN c_warning_level = 2 THEN 1 ELSE 0 END) AS level_two,\n" +
                        "    SUM(CASE WHEN c_warning_level = 3 THEN 1 ELSE 0 END) AS level_three,\n" +
                        "    SUM(CASE WHEN c_warning_level = 4 THEN 1 ELSE 0 END) AS level_four\n" +
                        "FROM t_warning_management\n" +
                        "WHERE isdeleted = 0\n" +
                        "  AND createdon BETWEEN '%s' AND '%s';",
                startDate, endDate
        );
    }

    /**
     * 按预警状态查询数量sql
     * @return
     */
    private String queryNumberOfAlertStatusSql(String startDate, String endDate) {
        return String.format(
                "SELECT \n" +
                        "    SUM(CASE WHEN c_early_warning_status = 1 THEN 1 ELSE 0 END) AS dealt_with,\n" +
                        "    SUM(CASE WHEN c_early_warning_status = 2 THEN 1 ELSE 0 END) AS unprocessed\n" +
                        "FROM t_warning_management\n" +
                        "WHERE isdeleted = 0\n" +
                        "  AND createdon BETWEEN '%s' AND '%s';",
                startDate, endDate
        );
    }
    /**
     * 查询预警数量sql
     * @return
     */
    private String queryTotalNumberOfWarningsSql(String startDate,String endDate) {

        return String.format("SELECT COUNT(*) FROM t_warning_management WHERE isdeleted = 0 and createdon BETWEEN '%s' AND '%s'", startDate, endDate);
    }

    /**
     * 资产分类占比
     * @return
     */
    public List<Map<String, Object>> queryProportionOfAssetClassification() {
        //装备总资产
        Map<String, Object> equipmentAssetsMap = crudService.queryMapBySql(queryEquipmentAssetsSql());
        //房产总资产
        Map<String, Object> realEstateAssetsMap = crudService.queryMapBySql(queryRealEstateAssetsSql());
        //车辆总资产
        Map<String, Object> vehicleAssetsMap = crudService.queryMapBySql(queryVehicleAssetsSql());

        // 获取三类资产总额
        BigDecimal equipSum = equipmentAssetsMap.get("equip_sum") == null
                ? BigDecimal.ZERO : new BigDecimal(equipmentAssetsMap.get("equip_sum").toString());
        BigDecimal realEstateSum = realEstateAssetsMap.get("warrant_sum") == null
                ? BigDecimal.ZERO : new BigDecimal(realEstateAssetsMap.get("warrant_sum").toString());
        BigDecimal vehicleSum = vehicleAssetsMap.get("vehicle_sum") == null
                ? BigDecimal.ZERO : new BigDecimal(vehicleAssetsMap.get("vehicle_sum").toString());

        // 计算总资产
        BigDecimal total = equipSum.add(realEstateSum).add(vehicleSum);

        // 计算占比（保留两位小数）
        BigDecimal equipPercent = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : equipSum.divide(total, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal realEstatePercent = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : realEstateSum.divide(total, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal vehiclePercent = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : vehicleSum.divide(total, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);

        // 构建结果列表
        List<Map<String, Object>> resultList = new ArrayList<>();

        // 装备资产
        Map<String, Object> equipMap = new HashMap<>();
        equipMap.put("value", equipPercent.doubleValue());  // 转换为double类型
        equipMap.put("name", "装备资产");
        Map<String, String> equipStyle = new HashMap<>();
        equipStyle.put("color", "#00BFFF");  // 蓝色
        equipMap.put("itemStyle", equipStyle);
        resultList.add(equipMap);

        // 房产资产
        Map<String, Object> realEstateMap = new HashMap<>();
        realEstateMap.put("value", realEstatePercent.doubleValue());
        realEstateMap.put("name", "房产资产");
        Map<String, String> realEstateStyle = new HashMap<>();
        realEstateStyle.put("color", "#FFA500");  // 橙色
        realEstateMap.put("itemStyle", realEstateStyle);
        resultList.add(realEstateMap);

        // 车辆资产
        Map<String, Object> vehicleMap = new HashMap<>();
        vehicleMap.put("value", vehiclePercent.doubleValue());
        vehicleMap.put("name", "车辆资产");
        Map<String, String> vehicleStyle = new HashMap<>();
        vehicleStyle.put("color", "#3CB371");  // 绿色
        vehicleMap.put("itemStyle", vehicleStyle);
        resultList.add(vehicleMap);

        return resultList;



    }

    /**
     * 装备总资产Sql
     * @return
     */
    private String queryEquipmentAssetsSql(){
        return "SELECT ROUND(SUM(c_quantity * c_purchase_price),2) AS equip_sum FROM t_equip_assets WHERE isdeleted = 0 ";
    }

    /**
     * 房产总资产Sql
     * @return
     */
    private String queryRealEstateAssetsSql(){
        return "SELECT ROUND(SUM(c_original_value_of_assets),2) AS warrant_sum FROM t_real_warrant_management WHERE isdeleted = 0 ";
    }

    /**
     * 车辆总资产Sql
     * @return
     */
    private String queryVehicleAssetsSql(){
        return "SELECT ROUND(SUM(c_purchase_price),2) AS vehicle_sum FROM t_vehicle WHERE isdeleted = 0 ";
    }

}
