package cn.granitech.business.service.entity;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.web.pojo.approval.vo.VehicleDetailedExcelVO;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.EasyExcel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:车辆顶部上图下表统计
 */
@Service
public class VehicleStatisticsService extends BaseService {

    @Autowired
    CrudService crudService;

    /**
     * 出车登记页面
     * @return
     */
    public List<Map<String,Object>> getDispatchRollout(){
        String sql="SELECT \n" +
                " rollout.派车数,\n" +
                " rollout.在线运行,\n" +
                " rollout.未出行,\n" +
                " rollout.已完成,\n" +
                "  online.在线运行车辆数,\n" +
                "  dispatch.有派车单车辆数,\n" +
                "  law.执法执勤车辆数,\n" +
                "  other.其他车辆数\n" +
                "FROM (\n" +
                "  SELECT \n" +
                "      COALESCE(SUM(CASE WHEN v.c_status = 8 THEN 1 ELSE 0 END), 0) AS \"派车数\",\n" +
                "      COALESCE(SUM(CASE WHEN v.c_status = 7 THEN 1 ELSE 0 END), 0) AS \"在线运行\",\n" +
                "      COALESCE(SUM(CASE WHEN v.c_status NOT IN (2,7,8) THEN 1 ELSE 0 END), 0) AS \"未出行\",\n" +
                "      COALESCE(SUM(CASE WHEN o.c_status = 2 THEN 1 ELSE 0 END), 0) AS \"已完成\"\n" +
                "  FROM t_vehicle_dispatch_roll_out AS o\n" +
                "  LEFT JOIN t_vehicle AS v ON o.c_vehicle_id = v.vehicleid\n" +
                "  WHERE o.isdeleted = 0 AND o.c_departure_time = CURRENT_DATE\n" +
                ") AS rollout\n" +
                "JOIN (\n" +
                "  SELECT COALESCE(COUNT(DISTINCT o.c_vehicle_id), 0) AS \"在线运行车辆数\"\n" +
                "  FROM t_vehicle_dispatch_roll_out AS o\n" +
                "  LEFT JOIN t_vehicle AS v ON o.c_vehicle_id = v.vehicleid\n" +
                "  WHERE o.isdeleted = 0 AND v.c_status = 7\n" +
                ") AS online ON 1=1\n" +
                "JOIN (\n" +
                "  SELECT COALESCE(COUNT(DISTINCT c_vehicle_id), 0) AS \"有派车单车辆数\"\n" +
                "  FROM t_vehicle_dispatch_roll_out\n" +
                "  WHERE isdeleted = 0 AND c_form IS NOT NULL\n" +
                ") AS dispatch ON 1=1\n" +
                "JOIN (\n" +
                "  SELECT COALESCE(COUNT(DISTINCT o.c_vehicle_id), 0) AS \"执法执勤车辆数\"\n" +
                "  FROM t_vehicle_dispatch_roll_out AS o\n" +
                "  LEFT JOIN t_vehicle AS v ON o.c_vehicle_id = v.vehicleid\n" +
                "  WHERE o.isdeleted = 0 AND v.c_rank_type = 7\n" +
                ") AS law ON 1=1\n" +
                "JOIN (\n" +
                "  SELECT COALESCE(COUNT(DISTINCT o.c_vehicle_id), 0) AS \"其他车辆数\"\n" +
                "  FROM t_vehicle_dispatch_roll_out AS o\n" +
                "  LEFT JOIN t_vehicle AS v ON o.c_vehicle_id = v.vehicleid\n" +
                "  WHERE o.isdeleted = 0 AND v.c_rank_type != 7\n" +
                ") AS other ON 1=1";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 派车单页面(派车分类)
     * @return
     */
    public List<Map<String,Object>> getDispatchform(){
        String sql="SELECT \n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_reason = 1 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"取送紧急或机要文件\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_reason = 2 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"参加大型或半日内紧急会议\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_reason = 4 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"督导检查、调研、考察活动\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_reason = 10 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"为老干部服务及相关活动用车\",\n" +
                "   COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_reason = 9 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"执法巡查\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_reason NOT IN (1,2,4,9,10) THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"其他占比\"\n" +
                "FROM \n" +
                "  t_vehicle_dispatch_form\n" +
                "WHERE \n" +
                "  isdeleted = 0";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 派车单页面(近六年派车单数量)
     * @return
     */
    public List<Map<String,Object>> getDispatchformCount(){
        String sql="SELECT \n" +
                "  y.year,\n" +
                "  COALESCE(COUNT(DISTINCT f.vehicle_dispatch_formid), 0) AS dispatch_count\n" +
                "FROM (\n" +
                "  SELECT EXTRACT(YEAR FROM CURRENT_DATE) - 5 AS year UNION ALL\n" +
                "  SELECT EXTRACT(YEAR FROM CURRENT_DATE) - 4 UNION ALL\n" +
                "  SELECT EXTRACT(YEAR FROM CURRENT_DATE) - 3 UNION ALL\n" +
                "  SELECT EXTRACT(YEAR FROM CURRENT_DATE) - 2 UNION ALL\n" +
                "  SELECT EXTRACT(YEAR FROM CURRENT_DATE) - 1 UNION ALL\n" +
                "  SELECT EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                ") y\n" +
                "LEFT JOIN t_vehicle_dispatch_form f \n" +
                "  ON y.year = EXTRACT(YEAR FROM f.createdon)\n" +
                "  AND f.isdeleted = 0\n" +
                "GROUP BY y.year\n" +
                "ORDER BY y.year";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 车辆编制页面(满编分析)
     * @return
     */
    public List<Map<String,Object>> getDispatchunitrank(){
        String sql="  SELECT \n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN c_num = c_actual_num THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)  ), 2), '%') AS \"满编占比\",\n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN c_actual_num < c_num THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2 ),  '%') AS \"空编占比\",\n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN c_actual_num > c_num THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2), '%') AS \"超编占比\",\n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN c_num = 0 OR c_num IS NULL THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2), '%') AS \"未核编占比\"\n" +
                "FROM t_vehicle_unit_rank_info \n" +
                "WHERE isdeleted = 0";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 车辆编制页面(涉密车辆占比分析)
     * @return
     */
    public List<Map<String,Object>> getDispatchType(){
        String sql="SELECT \n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_classified_type = 1 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"国家安全车辆占比\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_classified_type = 2 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"涉密车辆占比\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_classified_type = 3 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"办案车辆占比\"\n" +
                "FROM \n" +
                "  t_vehicle\n" +
                "WHERE \n" +
                "  isdeleted = 0";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 车辆信息页面(北斗安装情况、标识化、车辆使用情况)
     * @return
     */
    public List<Map<String,Object>> getDispatchInfo(){
        String sql="SELECT \n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_single_install_status = 1 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"按规定不装\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_single_install_status = 2 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"已安装\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_single_install_status = 3 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"未安装\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_single_install_status = 4 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"按规定关闭\",\n" +
                "    COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_issign = 1 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"已标识\",\n" +
                "      COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_issign = 2 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"未标识\",\n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, c_first_registration_date)) <\n" +
                "  8 THEN 1 END)* 100.0 / GREATEST(COUNT(*), 1)), 2), '%') AS \"8年内占比\",\n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, c_first_registration_date))\n" +
                "  BETWEEN 8 AND 20 THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2), '%') AS \"8-20年占比\",\n" +
                "  CONCAT(ROUND((COUNT(CASE WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, c_first_registration_date)) > 20 \n" +
                "  THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2), '%') AS \"20年以上占比\"\n" +
                "FROM \n" +
                "  t_vehicle\n" +
                "WHERE \n" +
                "  isdeleted = 0";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 车辆信息页面(行驶里程情况、新能源车辆)
     * @return
     */
    public List<Map<String,Object>> getCarInfo(){
        String sql="SELECT \n" +
                "  (ROUND((SUM(CASE WHEN (o.c_end_mileage - o.c_start_mileage) < 100000 THEN 1 ELSE 0 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%') AS \"10万内占比\",\n" +
                "  (ROUND((SUM(CASE WHEN (o.c_end_mileage - o.c_start_mileage) BETWEEN 100000 AND 200000 THEN 1 ELSE 0 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%') AS \"10-20万占比\",\n" +
                "  (ROUND((SUM(CASE WHEN (o.c_end_mileage - o.c_start_mileage) BETWEEN 200000 AND 300000 THEN 1 ELSE 0 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%') AS \"20-30万占比\",\n" +
                "  (ROUND((SUM(CASE WHEN (o.c_end_mileage - o.c_start_mileage) > 300000 THEN 1 ELSE 0 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%') AS \"30万以上占比\",\n" +
                "   COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_fuel_type in (1,2) THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"非新能源\",\n" +
                "  COALESCE(\n" +
                "    (ROUND((COUNT(CASE WHEN c_fuel_type not in (1,2) THEN 1 END) * 100.0 / GREATEST(COUNT(*), 1)), 2)::TEXT || '%'), \n" +
                "    '0.00%'\n" +
                "  ) AS \"新能源\"\n" +
                "FROM \n" +
                "  t_vehicle AS v\n" +
                "  LEFT JOIN t_vehicle_dispatch_roll_out AS o ON o.c_vehicle_id = v.vehicleid and o.c_end_mileage > o.c_start_mileage\n" +
                "WHERE \n" +
                "  v.isdeleted = 0";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 驾驶员页面(政治面貌)
     * @return
     */
    public List<Map<String,Object>> getDriverPoliticalstatus(){
        String sql="SELECT \n" +
                "  SUM(CASE WHEN c_political_status = 1 THEN 1 ELSE 0 END) AS \"中国共产党党员\",\n" +
                "  SUM(CASE WHEN c_political_status = 14 THEN 1 ELSE 0 END) AS \"群众\",\n" +
                "  SUM(CASE WHEN c_political_status = 2 THEN 1 ELSE 0 END) AS \"中国共产党预备党员\",\n" +
                "  SUM(case when c_political_status=3 then 1 else 0 end) as \"中国共产主义青年团团员\",\n" +
                "  SUM(case when c_political_status=4 then 1 else 0 end) as \"中国国民党革命委员会会员\",\n" +
                "  SUM(case when c_political_status=5 then 1 else 0 end) as \"中国民主同盟盟员\",\n" +
                "  SUM(case when c_political_status=6 then 1 else 0 end) as \"中国民主建国会会员\"\n" +
                "FROM \n" +
                "  t_vehicle_driver \n" +
                "WHERE \n" +
                "  isdeleted =0";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 驾驶员页面(驾驶员驾龄)
     * @return
     */
    public List<Map<String,Object>> getDriverPage(){
        String sql="SELECT \n" +
                "  驾龄区间,\n" +
                "  COUNT(*) AS 人数,\n" +
                "  ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER(), 2) || '%' AS 占比\n" +
                "FROM (\n" +
                "  SELECT \n" +
                "    CASE \n" +
                "      WHEN c_driving_experience BETWEEN 5 AND 9 THEN '5-10年'\n" +
                "      WHEN c_driving_experience BETWEEN 10 AND 14 THEN '10-15年'\n" +
                "      WHEN c_driving_experience >= 15 THEN '15年以上'\n" +
                "      ELSE NULL  " +
                "    END AS 驾龄区间\n" +
                "  FROM t_vehicle_driver\n" +
                "  WHERE isdeleted = 0\n" +
                "    AND c_driving_experience IS NOT NULL\n" +
                ") t\n" +
                "WHERE 驾龄区间 IS NOT NULL  \n" +
                "GROUP BY 驾龄区间\n" +
                "ORDER BY \n" +
                "  CASE 驾龄区间\n" +
                "    WHEN '5-10年' THEN 1\n" +
                "    WHEN '10-15年' THEN 2\n" +
                "    WHEN '15年以上' THEN 3\n" +
                "  end";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 驾驶员页面(驾驶类型)
     * @return
     */
    public List<Map<String,Object>> getDriverType(){
        String sql="SELECT \n" +
                "    i.label AS \"驾驶证类型\",\n" +
                "    COUNT(*) AS \"人数\",\n" +
                "    -- 计算占比，保留两位小数并拼接百分号\n" +
                "    CONCAT(ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER (), 2), '%') AS \"占比\"\n" +
                "FROM \n" +
                "    t_vehicle_driver as d\n" +
                "    left join t_option_item as i\n" +
                "    on d.c_driver_license_type=i.value and i.entityname='Vehicle_driver' and fieldname='driver_license_type'\n" +
                "WHERE \n" +
                "    d.isdeleted = 0\n" +
                "    AND d.c_driver_license_type IS NOT NULL  -- 过滤无驾驶证类型的数据\n" +
                "GROUP BY \n" +
                "    d.c_driver_license_type,i.label\n" +
                "ORDER BY \n" +
                "    COUNT(*) desc";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 加油页面
     * @return
     */
    public List<Map<String,Object>> getCarFuel(){
        String sql="SELECT\n" +
                "    COUNT(*) FILTER (WHERE EXTRACT(YEAR FROM c_refueling_time) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "    AND EXTRACT(MONTH FROM c_refueling_time) = EXTRACT(MONTH FROM CURRENT_DATE)) AS \"本月加油记录数\",\n" +
                "    ROUND(\n" +
                "        COUNT(*) * 100.0 / SUM(COUNT(*)) OVER(), \n" +
                "        2\n" +
                "    ) || '%' AS \"环比\",\n" +
                "    SUM(CASE WHEN c_refueling_time::DATE = CURRENT_DATE THEN 1 ELSE 0 END) AS \"本日加油记录数\",\n" +
                "    ROUND(\n" +
                "        SUM(CASE WHEN c_refueling_time::DATE = CURRENT_DATE THEN 1 ELSE 0 END) * 100.0 \n" +
                "        / COUNT(*), \n" +
                "        2\n" +
                "    ) || '%' AS \"本日加油记录占比\",\n" +
                "    COALESCE(SUM(c_refuel_liters) FILTER (WHERE c_refueling_time::DATE = CURRENT_DATE), 0) AS \"本日加油量\",\n" +
                "    COALESCE(SUM(c_cost) FILTER (WHERE c_refueling_time::DATE = CURRENT_DATE), 0) AS \"本日加油费用\"\n" +
                "FROM t_vehicle_refuel_record\n" +
                "WHERE isdeleted = 0 AND c_refueling_time IS NOT null";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 加油站点
     * @return
     */
    public List<Map<String,Object>> getCarFuelStation(){
        String sql="SELECT\n" +
                "  (SELECT count(*) FROM t_vehicle_station WHERE isdeleted = 0) AS \"数量\",\n" +
                "  COALESCE(ROUND(AVG(c_rating), 2), 0) AS \"平均评分\"\n" +
                "FROM t_vehicle_station\n" +
                "WHERE isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }
    /**
     * 保险
     * @return
     */
    public List<Map<String,Object>> getInsurance(){
        String sql="SELECT\n" +
                "  (SELECT count(*) FROM t_insurance_company WHERE isdeleted = 0) AS \"定点保险公司数量\",\n" +
                "  (SELECT count(*) FROM t_vehicle WHERE c_insurance_expiry_date >= CURRENT_DATE) AS \"在保车辆数量\",\n" +
                "  (SELECT count(*) FROM t_vehicle_insurance_record WHERE isdeleted = 0) AS \"出险情况数量\",\n" +
                "  TO_CHAR(\n" +
                "    COALESCE(\n" +
                "      (\n" +
                "        (SUM(CASE WHEN c_insurance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) THEN 1 ELSE 0 END) \n" +
                "         - SUM(CASE WHEN c_insurance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) - INTERVAL '1 month' \n" +
                "                   AND c_insurance_date < DATE_TRUNC('MONTH', CURRENT_DATE) THEN 1 ELSE 0 END)\n" +
                "        )::numeric \n" +
                "        / NULLIF(SUM(CASE WHEN c_insurance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) - INTERVAL '1 month' \n" +
                "                          AND c_insurance_date < DATE_TRUNC('MONTH', CURRENT_DATE) THEN 1 ELSE 0 END), 0)\n" +
                "      ) * 100, \n" +
                "      0  \n" +
                "    ),\n" +
                "    'FM0.00'  \n" +
                "  ) || '%' AS \"环比\",  \n" +
                "  TO_CHAR(\n" +
                "    COALESCE(\n" +
                "      (\n" +
                "        (SUM(CASE WHEN c_insurance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) THEN 1 ELSE 0 END) \n" +
                "         - SUM(CASE WHEN c_insurance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) - INTERVAL '1 year' \n" +
                "                   AND c_insurance_date < DATE_TRUNC('MONTH', CURRENT_DATE - INTERVAL '1 year') + INTERVAL '1 month' \n" +
                "                   THEN 1 ELSE 0 END)\n" +
                "        )::numeric \n" +
                "        / NULLIF(SUM(CASE WHEN c_insurance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) - INTERVAL '1 year' \n" +
                "                          AND c_insurance_date < DATE_TRUNC('MONTH', CURRENT_DATE - INTERVAL '1 year') + INTERVAL '1 month' \n" +
                "                          THEN 1 ELSE 0 END), 0)\n" +
                "      ) * 100, \n" +
                "      0\n" +
                "    ),\n" +
                "    'FM0.00'\n" +
                "  ) || '%' AS \"月同比\"\n" +
                "FROM t_vehicle_insurance_record\n" +
                "WHERE isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 维保
     * @return
     */
    public List<Map<String,Object>> getVehiclemaintenance(){
        String sql="SELECT\n" +
                "  -- 本月维保记录数\n" +
                "  (SELECT COUNT(*) \n" +
                "   FROM t_vehicle_maintenance_records \n" +
                "   WHERE EXTRACT(YEAR FROM c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "     AND EXTRACT(MONTH FROM c_maintenance_date) = EXTRACT(MONTH FROM CURRENT_DATE)) AS \"本月维保记录数\",\n" +
                "  \n" +
                "  -- 维保记录数环比\n" +
                "  TO_CHAR(\n" +
                "    COALESCE(\n" +
                "      ((\n" +
                "        (SELECT COUNT(*) \n" +
                "         FROM t_vehicle_maintenance_records \n" +
                "         WHERE c_maintenance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) \n" +
                "           AND c_maintenance_date < DATE_TRUNC('MONTH', CURRENT_DATE) + INTERVAL '1 month')\n" +
                "        -\n" +
                "        (SELECT COUNT(*) \n" +
                "         FROM t_vehicle_maintenance_records \n" +
                "         WHERE c_maintenance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) - INTERVAL '1 month' \n" +
                "           AND c_maintenance_date < DATE_TRUNC('MONTH', CURRENT_DATE))\n" +
                "      )::numeric / \n" +
                "      NULLIF(\n" +
                "        (SELECT COUNT(*) \n" +
                "         FROM t_vehicle_maintenance_records \n" +
                "         WHERE c_maintenance_date >= DATE_TRUNC('MONTH', CURRENT_DATE) - INTERVAL '1 month' \n" +
                "           AND c_maintenance_date < DATE_TRUNC('MONTH', CURRENT_DATE)), \n" +
                "        0\n" +
                "      )) * 100,\n" +
                "      0\n" +
                "    ),\n" +
                "    'FM999999999.00'\n" +
                "  ) || '%' AS \"维保记录数环比\",\n" +
                "  \n" +
                "  -- 本月维保金额\n" +
                "  (SELECT COALESCE(SUM(c_cost), 0) \n" +
                "   FROM t_vehicle_maintenance_records \n" +
                "   WHERE EXTRACT(YEAR FROM c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "     AND EXTRACT(MONTH FROM c_maintenance_date) = EXTRACT(MONTH FROM CURRENT_DATE)) AS \"本月维保金额\",\n" +
                "  \n" +
                "  -- 维保金额环比\n" +
                "  TO_CHAR(\n" +
                "    COALESCE(\n" +
                "      ((\n" +
                "        (SELECT COALESCE(SUM(c_cost), 0) \n" +
                "         FROM t_vehicle_maintenance_records \n" +
                "         WHERE EXTRACT(YEAR FROM c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "           AND EXTRACT(MONTH FROM c_maintenance_date) = EXTRACT(MONTH FROM CURRENT_DATE))\n" +
                "        -\n" +
                "        (SELECT COALESCE(SUM(c_cost), 0) \n" +
                "         FROM t_vehicle_maintenance_records \n" +
                "         WHERE EXTRACT(YEAR FROM c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 month') \n" +
                "           AND EXTRACT(MONTH FROM c_maintenance_date) = EXTRACT(MONTH FROM CURRENT_DATE - INTERVAL '1 month'))\n" +
                "      )::numeric / \n" +
                "      NULLIF(\n" +
                "        (SELECT COALESCE(SUM(c_cost), 0) \n" +
                "         FROM t_vehicle_maintenance_records \n" +
                "         WHERE EXTRACT(YEAR FROM c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 month') \n" +
                "           AND EXTRACT(MONTH FROM c_maintenance_date) = EXTRACT(MONTH FROM CURRENT_DATE - INTERVAL '1 month')), \n" +
                "        0\n" +
                "      )) * 100,\n" +
                "      0\n" +
                "    ),\n" +
                "    'FM999999999.00'\n" +
                "  ) || '%' AS \"维保金额环比\"\n" +
                "FROM t_vehicle_maintenance_records\n" +
                "LIMIT 1 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 维保站点
     * @return
     */
    public List<Map<String,Object>> getVehiclemaintenanceStatuion(){
        String sql="SELECT\n" +
                "  COALESCE(ROUND(AVG(c_rating), 2), 0) AS \"平均分\",\n" +
                "  (SELECT COUNT(*) FROM t_vehicle_station WHERE isdeleted = 0 AND c_isblacklist = 1) AS \"黑名单数量\"\n" +
                "FROM t_vehicle_station\n" +
                "WHERE isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 保险公司
     * @return
     */
    public List<Map<String,Object>> getVehicleInuranceStatuion(){
        String sql="SELECT\n" +
                "                 count(*) AS \"定点保险公司\",\n" +
                "                 (SELECT COUNT(*) FROM t_insurance_company WHERE isdeleted = 0 AND c_isblacklist = 1) AS \"黑名单数量\"\n" +
                "                FROM t_insurance_company\n" +
                "                WHERE isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 充电费顶部统计
     * @return
     */
    public List<Map<String,Object>> charing(){
        String sql="SELECT\n" +
                "    COALESCE(SUM(CASE WHEN isdeleted = 0 AND c_record_type = 3 THEN c_cost ELSE 0 END), 0) AS total_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 3 \n" +
                "                    AND EXTRACT(YEAR FROM c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "                    AND EXTRACT(MONTH FROM c_operator_time) = EXTRACT(MONTH FROM CURRENT_DATE)\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS month_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 3 \n" +
                "                    AND c_operator_time >= CURRENT_DATE - INTERVAL '6 months'\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS six_month_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 3 \n" +
                "                    AND c_operator_time >= CURRENT_DATE - INTERVAL '12 months'\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS year_cost\n" +
                "FROM \n" +
                "    t_vehicle_other_record \n" +
                "WHERE \n" +
                "    isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 高速费顶部统计
     * @return
     */
    public List<Map<String,Object>> high(){
        String sql="SELECT\n" +
                "    COALESCE(SUM(CASE WHEN isdeleted = 0 AND c_record_type = 1 THEN c_cost ELSE 0 END), 0) AS total_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 1 \n" +
                "                    AND EXTRACT(YEAR FROM c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "                    AND EXTRACT(MONTH FROM c_operator_time) = EXTRACT(MONTH FROM CURRENT_DATE)\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS month_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 1 \n" +
                "                    AND c_operator_time >= CURRENT_DATE - INTERVAL '6 months'\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS six_month_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 1 \n" +
                "                    AND c_operator_time >= CURRENT_DATE - INTERVAL '12 months'\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS year_cost\n" +
                "FROM \n" +
                "    t_vehicle_other_record \n" +
                "WHERE \n" +
                "    isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 违章顶部统计
     * @return
     */
    public List<Map<String,Object>> regulations(){
        String sql="     SELECT\n" +
                "    COALESCE(SUM(CASE WHEN isdeleted = 0 AND c_record_type = 5 THEN c_cost ELSE 0 END), 0) AS total_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 5 \n" +
                "                    AND EXTRACT(YEAR FROM c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "                    AND EXTRACT(MONTH FROM c_operator_time) = EXTRACT(MONTH FROM CURRENT_DATE)\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS month_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 5 \n" +
                "                    AND c_operator_time >= CURRENT_DATE - INTERVAL '6 months'\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS six_month_cost,\n" +
                "    COALESCE(SUM(CASE \n" +
                "                    WHEN isdeleted = 0 \n" +
                "                    AND c_record_type = 5 \n" +
                "                    AND c_operator_time >= CURRENT_DATE - INTERVAL '12 months'\n" +
                "                    THEN c_cost \n" +
                "                    ELSE 0 \n" +
                "                 END), 0) AS year_cost\n" +
                "FROM \n" +
                "    t_vehicle_other_record \n" +
                "WHERE \n" +
                "    isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 车辆明细数据
     * @return
     */
    public Map<String, Object> getVehicleDetailedData(Integer pageNo , Integer pageSize,
                                                      String carNumber, Integer brand,
                                                      Integer carType
                                                      ) {
        // 1. 构建主查询SQL
        StringBuilder vehicleSqlBuilder = new StringBuilder();
        vehicleSqlBuilder.append("select\n")
                .append("    tv.c_car_number as car_number,\n")
                .append("    tv.c_brand as brand,\n")
                .append("    tv.c_car_type as car_type,\n")
                .append("    tv.c_fuel_type as fuel_type,\n")
                .append("    tv.vehicleid as vehicleid,\n")
                .append("    coalesce(tvdro.dispatch_count, 0) as dispatch_count,\n")
                .append("    coalesce(tvmr.maintenance_count, 0) as maintenance_count,\n")
                .append("    coalesce(tvir.insurance_count, 0) as insurance_count,\n")
                .append("    coalesce(tvrr.refuel_count, 0) as refuel_count,\n")
                .append("    coalesce(tvor.other_count, 0) as other_count\n")
                .append("from t_vehicle tv\n")
                .append("         left join (\n")
                .append("    select c_vehicle_id, count(*) as dispatch_count\n")
                .append("    from t_vehicle_dispatch_roll_out\n")
                .append("    where isdeleted = 0\n")
                .append("    group by c_vehicle_id\n")
                .append(") tvdro on tvdro.c_vehicle_id = tv.vehicleid\n")
                .append("         left join (\n")
                .append("    select c_vehicle_id, count(*) as maintenance_count\n")
                .append("    from t_vehicle_maintenance_records\n")
                .append("    where isdeleted = 0\n")
                .append("    group by c_vehicle_id\n")
                .append(") tvmr on tvmr.c_vehicle_id = tv.vehicleid\n")
                .append("         left join (\n")
                .append("    select c_vehicle_id, count(*) as insurance_count\n")
                .append("    from t_vehicle_insurance_record\n")
                .append("    where isdeleted = 0\n")
                .append("    group by c_vehicle_id\n")
                .append(") tvir on tvir.c_vehicle_id = tv.vehicleid\n")
                .append("         left join (\n")
                .append("    select c_vehicle_id, count(*) as refuel_count\n")
                .append("    from t_vehicle_refuel_record\n")
                .append("    where isdeleted = 0\n")
                .append("    group by c_vehicle_id\n")
                .append(") tvrr on tvrr.c_vehicle_id = tv.vehicleid\n")
                .append("         left join (\n")
                .append("    select c_vehicle_id, count(*) as other_count\n")
                .append("    from t_vehicle_other_record\n")
                .append("    where isdeleted = 0\n")
                .append("    group by c_vehicle_id\n")
                .append(") tvor on tvor.c_vehicle_id = tv.vehicleid\n")
                .append("where tv.isdeleted = 0 and tv.c_status != 4");

        // 2. 构建动态条件（单引号用两个单引号转义）
        List<String> conditions = new ArrayList<>();
        if (carNumber != null && !carNumber.isEmpty()) {
            // 关键修正：SQL中用''表示单引号，避免String.format解析错误
            conditions.add("tv.c_car_number like '%" + carNumber + "%'");
        }
        if (brand != null) {
            conditions.add("tv.c_brand = " + brand);
        }
        if (carType != null) {
            conditions.add("tv.c_car_type = " + carType);
        }

        // 3. 添加动态条件
        if (!conditions.isEmpty()) {
            vehicleSqlBuilder.append(" and ").append(String.join(" and ", conditions));
        }
        // 分页参数用占位符，最后格式化
        vehicleSqlBuilder.append(" limit "+pageSize+" offset "+(pageNo - 1) * pageSize); // 用%d更合适（整数类型）

        // 4. 构建总数查询SQL
        StringBuilder countSqlBuilder = new StringBuilder();
        countSqlBuilder.append("select count(*)\n")
                .append("from t_vehicle tv\n")
                .append("where tv.isdeleted = 0 and tv.c_status != 4");
        if (!conditions.isEmpty()) {
            countSqlBuilder.append(" and ").append(String.join(" and ", conditions));
        }

        // 5. 格式化SQL（先拼接完所有条件，最后替换分页参数）
        String countSql = countSqlBuilder.toString();

        // 6. 执行查询
        List<Map<String, Object>> vehicleList = crudService.queryListBySql(vehicleSqlBuilder.toString());
        Map<String, Object> countMap = crudService.queryMapBySql(countSql);

        if (CollUtil.isEmpty(vehicleList)) return null;


        //遍历获取明细数据
        List<Map<String, Object>> resultList = getData(vehicleList,1);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")!= null?countMap.get("count"):0);
        resultMap.put("data", resultList);

        return resultMap;
    }

    /**
     * 获取明细数据
     * @param vehicleList 车辆基本数据集合
     */
    private List<Map<String, Object>> getData(List<Map<String, Object>> vehicleList,Integer type) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> vehicleMap : vehicleList) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("car_number", vehicleMap.get("car_number")); //车牌号
            resultMap.put("brand", vehicleMap.get("brand")); // 品牌
            resultMap.put("car_type", vehicleMap.get("car_type")); // 车辆类型
            resultMap.put("fuel_type", vehicleMap.get("fuel_type")); // 燃料类型
            resultMap.put("vehicleid", vehicleMap.get("vehicleid")); // 车辆id
            resultMap.put("dispatch_count", vehicleMap.get("dispatch_count"));  // 出车次数
            if (type == 2){
                resultMap.put("model", vehicleMap.get("model"));//型号
                resultMap.put("vin_number", vehicleMap.get("vin_number")); //车架号
                resultMap.put("displacement", vehicleMap.get("displacement")); // 排量
                resultMap.put("purchase_price", vehicleMap.get("purchase_price")); // 购买价格
                resultMap.put("car_value", vehicleMap.get("car_value")); // 账面净值
                resultMap.put("access", vehicleMap.get("access")); //取得方式
                resultMap.put("first_registration_date", vehicleMap.get("first_registration_date")); //注册日期
                resultMap.put("operatingnature", vehicleMap.get("operatingnature"));//使用性质
                resultMap.put("rank_status", vehicleMap.get("rank_status"));//编制状态
                resultMap.put("status", vehicleMap.get("status"));//使用状态
                resultMap.put("if_domestic", vehicleMap.get("if_domestic"));//是否国产自主品牌
                resultMap.put("remark", vehicleMap.get("remark"));//备注
            }
            resultMap.put("accumulated_mileage", 0); // 累计里程
            resultMap.put("this_year_accumulated_mileage", 0); // 本年累计里程
            resultMap.put("fuel_surcharge", 0); // 燃油费
            resultMap.put("electricity_bill", 0); // 充电费
            resultMap.put("insurance_expenses", 0); // 保险费用
            resultMap.put("maintenance_premium", 0); // 维保保费
            resultMap.put("travelling_expenses", 0); //路费
            resultMap.put("other_charges", 0); // 其他费用
            resultMap.put("total_cost", 0); // 合计

            String vehicleid = vehicleMap.get("vehicleid").toString();
            //获取里程数据
            if (Integer.valueOf(vehicleMap.get("dispatch_count").toString())!=0){
                String mileageSql = "select tvdro.c_start_mileage as start_mileage,\n" +
                        "       tvdro.c_end_mileage as end_mileage\n" +
                        "from t_vehicle_dispatch_roll_out tvdro\n" +
                        "where tvdro.isdeleted = 0\n" +
                        "  and tvdro.c_status = 2\n" +
                        "  and tvdro.c_start_mileage is not null\n" +
                        "  and tvdro.c_end_mileage is not null\n" +
                        "  and tvdro.c_start_mileage <= tvdro.c_end_mileage\n" +
                        "  and tvdro.c_vehicle_id = '"+vehicleid+"'\n" +
                        "  and tvdro.c_departure_time >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                        "  and tvdro.c_departure_time < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                        "order by tvdro.c_departure_time";

                List<Map<String, Object>> mileageList = crudService.queryListBySql(mileageSql);
                if (CollUtil.isNotEmpty(mileageList)) {
                    Map<String, Object> oldMap = mileageList.get(0);
                    double start_mileage = oldMap.get("start_mileage") == null ? 0 : Double.parseDouble(oldMap.get("start_mileage").toString());
                    Map<String, Object> newMap = mileageList.get(mileageList.size() - 1);
                    double end_mileage = newMap.get("end_mileage") == null ? 0 : Double.parseDouble(newMap.get("end_mileage").toString());

                    if (end_mileage > start_mileage){
                        resultMap.put("this_year_accumulated_mileage", end_mileage - start_mileage);
                        resultMap.put("accumulated_mileage", end_mileage);
                    }
                }
            }

            BigDecimal total = new BigDecimal(0);
            //获取维保数据
            if (Integer.valueOf(vehicleMap.get("maintenance_count").toString())!=0){
                String maintenanceSql = "select sum(c_cost) as cost\n" +
                        "from t_vehicle_maintenance_records\n" +
                        "where isdeleted = 0\n" +
                        "  and c_vehicle_id = '"+vehicleid+"'\n" +
                        "  and c_maintenance_date >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                        "  and c_maintenance_date < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'";
                Map<String, Object> maintenanceMap = crudService.queryMapBySql(maintenanceSql);
                if (CollUtil.isNotEmpty(maintenanceMap) && maintenanceMap.get("cost") != null) {
                    resultMap.put("maintenance_premium", maintenanceMap.get("cost"));
                    total = total.add(new BigDecimal(maintenanceMap.get("cost").toString()));
                }

            }

            //获取保险数据
            if (Integer.valueOf(vehicleMap.get("insurance_count").toString())!=0){
                String insuranceSql = "select sum(c_cost) as cost\n" +
                        "from t_vehicle_insurance_record\n" +
                        "where isdeleted = 0\n" +
                        "  and c_vehicle_id = '"+vehicleid+"'\n" +
                        "  and c_insurance_date >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                        "  and c_insurance_date < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'";
                Map<String, Object> insuranceMap = crudService.queryMapBySql(insuranceSql);
                if (CollUtil.isNotEmpty(insuranceMap) && insuranceMap.get("cost") != null) {
                    resultMap.put("insurance_expenses", insuranceMap.get("cost"));
                    total = total.add(new BigDecimal(insuranceMap.get("cost").toString()));
                }

            }

            //获取加油数据
            if (Integer.valueOf(vehicleMap.get("refuel_count").toString())!=0){
                String refuelSql ="select sum(c_cost) as cost\n" +
                        "from t_vehicle_refuel_record\n" +
                        "where isdeleted = 0\n" +
                        "  and c_vehicle_id = '"+vehicleid+"'\n" +
                        "  and c_refueling_time >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                        "  and c_refueling_time < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'";
                Map<String, Object> refuelMap = crudService.queryMapBySql(refuelSql);
                if (CollUtil.isNotEmpty(refuelMap) && refuelMap.get("cost") != null) {
                    resultMap.put("fuel_surcharge", refuelMap.get("cost"));
                    total = total.add(new BigDecimal(refuelMap.get("cost").toString()));
                }

            }

            //获取其他数据
            if (Integer.valueOf(vehicleMap.get("other_count").toString())!=0){
                String otherSql = "select sum(c_cost) as cost,\n" +
                        "       c_record_type as record_type\n" +
                        "from t_vehicle_other_record\n" +
                        "where isdeleted = 0\n" +
                        "  and c_vehicle_id = '"+vehicleid+"'\n" +
                        "  and c_operator_time >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                        "  and c_operator_time < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                        "  and c_record_type is not null\n" +
                        "group by c_record_type\n" +
                        "order by c_record_type";
                List<Map<String, Object>> otherList = crudService.queryListBySql(otherSql);
                if (CollUtil.isNotEmpty(otherList)) {
                    for (Map<String, Object> map : otherList) {

                        if (map.get("cost")!= null) {
                            if (map.get("record_type").equals("1")){
                                //1.高速费
                                resultMap.put("travelling_expenses", map.get("cost"));

                            }else if (map.get("record_type").equals("3")){
                                //3.充电费
                                resultMap.put("charging_expenses", map.get("cost"));

                            }else {
                                //其他
                                resultMap.put("other_expenses", map.get("cost"));

                            }
                            total = total.add(new BigDecimal(map.get("cost").toString()));
                        }
                    }
                }

            }
            resultMap.put("total_cost", total);
            resultList.add(resultMap);
        }
        return resultList;
    }

    /**
     * 导出车辆详细数据
     * @return
     */
    public Map<String, Object> deriveVehicleDetailedData() {
        //1.获取车辆基础数据
        StringBuilder sql = new StringBuilder();
        sql.append("select ")
                .append("tv.c_car_number as car_number, ")
                .append("tv.c_brand as brand, ")
                .append("tv.c_model as model, ")
                .append("tv.c_car_type as car_type, ")
                .append("tv.c_fuel_type as fuel_type, ")
                .append("tv.vehicleid as vehicleid, ")
                .append("tv.c_vin_number as vin_number, ")
                .append("tv.c_displacement as displacement, ")
                .append("tv.c_purchase_price as purchase_price, ")
                .append("tv.c_car_value as car_value, ")
                .append("tv.c_access as access, ")
                .append("tv.c_first_registration_date as first_registration_date, ")
                .append("tv.c_operatingnature as operatingnature, ")
                .append("tv.c_rank_status as rank_status, ")
                .append("tv.c_status as status, ")
                .append("tv.c_if_domestic as if_domestic, ")
                .append("tv.c_remark as remark, ")
                // 统计字段
                .append("coalesce(tvdro.dispatch_count, 0) as dispatch_count, ")
                .append("coalesce(tvmr.maintenance_count, 0) as maintenance_count, ")
                .append("coalesce(tvir.insurance_count, 0) as insurance_count, ")
                .append("coalesce(tvrr.refuel_count, 0) as refuel_count, ")
                .append("coalesce(tvor.other_count, 0) as other_count ")
                // 主表
                .append("from t_vehicle tv ")
                // 调度表左连接
                .append("left join ( ")
                .append("select c_vehicle_id, count(*) as dispatch_count ")
                .append("from t_vehicle_dispatch_roll_out ")
                .append("where isdeleted = 0 ")
                .append("group by c_vehicle_id ")
                .append(") tvdro on tvdro.c_vehicle_id = tv.vehicleid ")
                // 维修表左连接
                .append("left join ( ")
                .append("select c_vehicle_id, count(*) as maintenance_count ")
                .append("from t_vehicle_maintenance_records ")
                .append("where isdeleted = 0 ")
                .append("group by c_vehicle_id ")
                .append(") tvmr on tvmr.c_vehicle_id = tv.vehicleid ")
                // 保险表左连接
                .append("left join ( ")
                .append("select c_vehicle_id, count(*) as insurance_count ")
                .append("from t_vehicle_insurance_record ")
                .append("where isdeleted = 0 ")
                .append("group by c_vehicle_id ")
                .append(") tvir on tvir.c_vehicle_id = tv.vehicleid ")
                // 加油表左连接
                .append("left join ( ")
                .append("select c_vehicle_id, count(*) as refuel_count ")
                .append("from t_vehicle_refuel_record ")
                .append("where isdeleted = 0 ")
                .append("group by c_vehicle_id ")
                .append(") tvrr on tvrr.c_vehicle_id = tv.vehicleid ")
                // 其他记录表左连接
                .append("left join ( ")
                .append("select c_vehicle_id, count(*) as other_count ")
                .append("from t_vehicle_other_record ")
                .append("where isdeleted = 0 ")
                .append("group by c_vehicle_id ")
                .append(") tvor on tvor.c_vehicle_id = tv.vehicleid ")
                // 过滤条件
                .append("where tv.isdeleted = 0 and tv.c_status != 4");
        List<Map<String, Object>> list = crudService.queryListBySql(sql.toString());
        if (CollUtil.isEmpty(list)){
            throw new RuntimeException("车辆数据为空,无法导出");
        }

        List<Map<String, Object>> dataMapList = getData(list, 2);


        // 2. 获取完整的车辆明细数据（不分页，查全部）
        if (CollectionUtils.isEmpty(dataMapList)) {
            throw new RuntimeException("车辆明细数据为空");
        }

        // 3. 将 Map 列表转换为 ExcelVO 列表（关键：类型匹配+空值处理）
        List<VehicleDetailedExcelVO> excelVOList = new ArrayList<>();
        for (Map<String, Object> dataMap : dataMapList) {
            VehicleDetailedExcelVO excelVO = new VehicleDetailedExcelVO();
            // 1. 品牌（编码→名称）
            Object brandObj = dataMap.get("brand");
            Integer brandCode = brandObj != null ? (Integer) brandObj : 0;
            excelVO.setBrand(VehicleDetailedExcelVO.getBrandName(brandCode));

            // 2. 型号
            Object modelObj = dataMap.get("model");
            String model = modelObj != null ? (String) modelObj : "";
            excelVO.setModel(model);

            // 3. 车辆类型（编码→名称）
            Object vehicleTypeObj = dataMap.get("car_type");
            Integer vehicleTypeCode = vehicleTypeObj != null ? (Integer) vehicleTypeObj : 0;
            excelVO.setVehicleType(VehicleDetailedExcelVO.getVehicleTypeName(vehicleTypeCode));

            // 4. 车牌号
            Object carNumberObj = dataMap.get("car_number");
            String carNumber = carNumberObj != null ? (String) carNumberObj : "";
            excelVO.setCarNumber(carNumber);

            // 5. 车架号（原 vin_number）
            Object vinNumberObj = dataMap.get("vin_number");
            String vinNumber = vinNumberObj != null ? (String) vinNumberObj : "";
            excelVO.setFrameNumber(vinNumber);

            // 6. 动力类型（编码→名称）
            Object fuelTypeObj = dataMap.get("fuel_type");
            Integer powerTypeCode = fuelTypeObj != null ? (Integer) fuelTypeObj : 0;
            excelVO.setPowerType(VehicleDetailedExcelVO.getPowerTypeName(powerTypeCode));

            // 7. 排气量（安全转换 Double）
            Object displacementObj = dataMap.get("displacement");
            Double displacement = displacementObj != null
                    ?  Double.valueOf(displacementObj.toString())/1000.0
                    : 0.00;
            excelVO.setDisplacement(displacement);

            // 8. 购车价格（安全转换 BigDecimal）
            Object purchasePriceObj = dataMap.get("purchase_price");
            BigDecimal purchasePrice;
            if (purchasePriceObj != null) {
                purchasePrice = (purchasePriceObj instanceof BigDecimal)
                        ? (BigDecimal) purchasePriceObj
                        : new BigDecimal(purchasePriceObj.toString());
            } else {
                purchasePrice = BigDecimal.ZERO;
            }
            excelVO.setPurchasePrice(purchasePrice);

            // 9. 账面净值（安全转换 BigDecimal）
            Object carValueObj = dataMap.get("car_value");
            BigDecimal carValue;
            if (carValueObj != null) {
                carValue = (carValueObj instanceof BigDecimal)
                        ? (BigDecimal) carValueObj
                        : new BigDecimal(carValueObj.toString());
            } else {
                carValue = BigDecimal.ZERO;
            }
            excelVO.setNetBookValue(carValue);

            // 10. 取得方式（编码→名称）
            Object accessObj = dataMap.get("access");
            Integer acquisitionMethodCode = accessObj != null ? (Integer) accessObj : 0;
            excelVO.setAcquisitionMethod(VehicleDetailedExcelVO.getAcquisitionMethodName(acquisitionMethodCode));

            // 11. 注册日期
            Object regDateObj = dataMap.get("first_registration_date");
            String regDate = regDateObj != null ? regDateObj.toString() : "";
            excelVO.setRegistrationDate(regDate);

            // 12. 使用性质
            Object usageNatureObj = dataMap.get("operatingnature");
            String usageNature = usageNatureObj != null ? (String) usageNatureObj : "";
            excelVO.setUsageNature(usageNature);

            // 13. 编制状态（编码→名称）
            Object rankStatusObj = dataMap.get("rank_status");
            Integer organizationStatusCode = rankStatusObj != null ? (Integer) rankStatusObj : 0;
            excelVO.setOrganizationStatus(VehicleDetailedExcelVO.getOrganizationStatusName(organizationStatusCode));

            // 14. 使用状态（编码→名称）
            Object statusObj = dataMap.get("status");
            Integer usageStatusCode = statusObj != null ? (Integer) statusObj : 0;
            excelVO.setUsageStatus(VehicleDetailedExcelVO.getUsageStatusName(usageStatusCode));

            // 15. 是否国产自主品牌（0→否，1→是）
            Object isDomesticObj = dataMap.get("if_domestic");
            Integer isDomestic = isDomesticObj != null ? (Integer) isDomesticObj : 0;
            excelVO.setIsDomesticBrand(isDomestic == 1 ? "是" : "否");

            // 16. 当年出车次数（安全转换 Integer）
            Object dispatchCountObj = dataMap.get("dispatch_count");
            int dispatchCount = dispatchCountObj != null
                    ? (dispatchCountObj instanceof Number ? ((Number) dispatchCountObj).intValue() : 0)
                    : 0;
            excelVO.setAnnualDispatchCount(dispatchCount);

            // 17. 累计行驶里程（安全转换 Double）
            Object cumulativeMileageObj = dataMap.get("accumulated_mileage");
            double cumulativeMileage = cumulativeMileageObj != null
                    ? (cumulativeMileageObj instanceof Number ? ((Number) cumulativeMileageObj).doubleValue() : 0.0)
                    : 0.0;
            excelVO.setCumulativeMileage(cumulativeMileage);

            // 18. 当年行驶里程（安全转换 Double）
            Object annualMileageObj = dataMap.get("this_year_accumulated_mileage");
            double annualMileage = annualMileageObj != null
                    ? (annualMileageObj instanceof Number ? ((Number) annualMileageObj).doubleValue() : 0.0)
                    : 0.0;
            excelVO.setAnnualMileage(annualMileage);

            // 19. 当年运行费用-合计（安全转换 BigDecimal）
            Object totalCostObj = dataMap.get("total_cost");
            BigDecimal totalCost;
            if (totalCostObj != null) {
                totalCost = (totalCostObj instanceof BigDecimal)
                        ? (BigDecimal) totalCostObj
                        : new BigDecimal(totalCostObj.toString());
            } else {
                totalCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostTotal(totalCost);

            // 20. 当年运行费用-燃油费（安全转换 BigDecimal）
            Object fuelCostObj = dataMap.get("fuel_surcharge");
            BigDecimal fuelCost;
            if (fuelCostObj != null) {
                fuelCost = (fuelCostObj instanceof BigDecimal)
                        ? (BigDecimal) fuelCostObj
                        : new BigDecimal(fuelCostObj.toString());
            } else {
                fuelCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostFuel(fuelCost);

            // 21. 当年运行费用-充电费（安全转换 BigDecimal）
            Object electricityCostObj = dataMap.get("electricity_bill");
            BigDecimal electricityCost;
            if (electricityCostObj != null) {
                electricityCost = (electricityCostObj instanceof BigDecimal)
                        ? (BigDecimal) electricityCostObj
                        : new BigDecimal(electricityCostObj.toString());
            } else {
                electricityCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostElectricity(electricityCost);

            // 22. 当年运行费用-保险费（安全转换 BigDecimal）
            Object insuranceCostObj = dataMap.get("insurance_expenses");
            BigDecimal insuranceCost;
            if (insuranceCostObj != null) {
                insuranceCost = (insuranceCostObj instanceof BigDecimal)
                        ? (BigDecimal) insuranceCostObj
                        : new BigDecimal(insuranceCostObj.toString());
            } else {
                insuranceCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostInsurance(insuranceCost);

            // 23. 当年运行费用-维修保养费（安全转换 BigDecimal）
            Object maintenanceCostObj = dataMap.get("maintenance_premium");
            BigDecimal maintenanceCost;
            if (maintenanceCostObj != null) {
                maintenanceCost = (maintenanceCostObj instanceof BigDecimal)
                        ? (BigDecimal) maintenanceCostObj
                        : new BigDecimal(maintenanceCostObj.toString());
            } else {
                maintenanceCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostMaintenance(maintenanceCost);

            // 24. 当年运行费用-过路过桥费（安全转换 BigDecimal）
            Object tollCostObj = dataMap.get("travelling_expenses");
            BigDecimal tollCost;
            if (tollCostObj != null) {
                tollCost = (tollCostObj instanceof BigDecimal)
                        ? (BigDecimal) tollCostObj
                        : new BigDecimal(tollCostObj.toString());
            } else {
                tollCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostToll(tollCost);

            // 25. 当年运行费用-其他（安全转换 BigDecimal）
            Object otherCostObj = dataMap.get("other_charges");
            BigDecimal otherCost;
            if (otherCostObj != null) {
                otherCost = (otherCostObj instanceof BigDecimal)
                        ? (BigDecimal) otherCostObj
                        : new BigDecimal(otherCostObj.toString());
            } else {
                otherCost = BigDecimal.ZERO;
            }
            excelVO.setAnnualCostOther(otherCost);

            // 26. 备注
            Object remarksObj = dataMap.get("remarks");
            String remarks = remarksObj != null ? (String) remarksObj : "";
            excelVO.setRemarks(remarks);

            // 27. 问题
            Object issuesObj = dataMap.get("issues");
            String issues = issuesObj != null ? (String) issuesObj : "";
            excelVO.setIssues(issues);

            excelVOList.add(excelVO);
        }

        // 4. 用 EasyExcel 导出到字节流（支持 Web 下载，无需本地文件）
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            // 4.1 初始化 EasyExcel 写入器（指定输出流和VO类）
            EasyExcel.write(outputStream, VehicleDetailedExcelVO.class)
                    // 4.2 创建工作表（指定工作表名称）
                    .sheet("车辆明细数据")
                    // 4.3 写入数据（自动关闭流，EasyExcel 3.x 已优化）
                    .doWrite(excelVOList);

            // 5. 组装返回结果（文件名+字节流，用于前端下载）
            Map<String, Object> result = new HashMap<>();
            // 文件名：建议包含时间戳，避免重复
            String fileName = "车辆明细数据_" + System.currentTimeMillis() + ".xlsx";
            result.put("fileName", fileName);
            // Excel 字节流（前端可直接下载）
            result.put("excelBytes", outputStream.toByteArray());

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Excel 导出失败：" + e.getMessage(), e);
        } finally {
            // 关闭字节流（避免资源泄漏）
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}


