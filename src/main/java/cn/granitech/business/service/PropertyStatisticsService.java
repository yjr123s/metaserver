package cn.granitech.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PropertyStatisticsService {
    @Autowired
    private CrudService crudService;

    /**
     * @Description 查询服务期内单位个类型合同人数信息
     * @Author liding
     * @return List<Map < String, Object>>
     */
    @Transactional
    public Map<String,Object> getContractTypeNum() {
        List<String> resultList = new ArrayList<>();
        String sql = "WITH RECURSIVE months AS (\n" +
                "    -- 生成最近一年每个月的最后一天\n" +
                "    SELECT \n" +
                "        (date_trunc('month', generate_series) + interval '1 month - 1 day')::date AS month_end\n" +
                "    FROM \n" +
                "        generate_series(\n" +
                "            date_trunc('month', now()) - interval '1 year',\n" +
                "            date_trunc('month', now()),\n" +
                "            '1 month'\n" +
                "        )\n" +
                "),\n" +
                "-- 获取所有员工及其入职时间\n" +
                "employee_entry_dates AS (\n" +
                "    SELECT \n" +
                "        us.property_user_serviceid,\n" +
                "        MIN(p.c_operation_time) AS entry_date\n" +
                "    FROM t_property_user_service us\n" +
                "    JOIN t_property_personnel_change p ON us.property_user_serviceid = p.c_personnel\n" +
                "    WHERE p.c_abnormal_type = 1\n" +
                "    AND us.isdeleted = 0\n" +
                "    AND p.isdeleted = 0\n" +
                "    GROUP BY us.property_user_serviceid\n" +
                "),\n" +
                "-- 构建每个人员的变更日志（+1 入职，-1 离职）\n" +
                "personnel_changes AS (\n" +
                "    SELECT \n" +
                "        p.c_operation_time AS change_date,\n" +
                "        p.c_personnel,\n" +
                "        CASE \n" +
                "            WHEN p.c_abnormal_type = 1 THEN 1\n" +
                "            WHEN p.c_abnormal_type = 2 THEN -1\n" +
                "            ELSE 0\n" +
                "        END AS change_count\n" +
                "    FROM t_property_personnel_change p\n" +
                "),\n" +
                "-- 计算每个员工到某个月底为止的状态\n" +
                "cumulative_per_person AS (\n" +
                "    SELECT \n" +
                "        e.property_user_serviceid,\n" +
                "        m.month_end,\n" +
                "        SUM(COALESCE(pc.change_count, 0)) OVER (\n" +
                "            PARTITION BY e.property_user_serviceid \n" +
                "            ORDER BY m.month_end \n" +
                "            ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW\n" +
                "        ) AS running_total\n" +
                "    FROM employee_entry_dates e\n" +
                "    CROSS JOIN months m\n" +
                "    LEFT JOIN personnel_changes pc \n" +
                "        ON e.property_user_serviceid = pc.c_personnel \n" +
                "        AND pc.change_date <= m.month_end\n" +
                "),\n" +
                "-- 统计每月月底仍在职的总人数\n" +
                "monthly_active_count AS (\n" +
                "    SELECT \n" +
                "        month_end,\n" +
                "        COUNT(*) AS active_count\n" +
                "    FROM cumulative_per_person\n" +
                "    WHERE running_total > 0\n" +
                "    GROUP BY month_end\n" +
                ")\n" +
                "\n" +
                "-- 最终结果，包括没有记录的月份也显示为0\n" +
                "SELECT \n" +
                "    m.month_end AS month,\n" +
                "    COALESCE(mac.active_count, 0) AS active_count\n" +
                "FROM \n" +
                "    months m\n" +
                "LEFT JOIN \n" +
                "    monthly_active_count mac ON m.month_end = mac.month_end\n" +
                "ORDER BY \n" +
                "    m.month_end;";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String,Object> resultMap = new HashMap<>();
        List<String> list = new ArrayList<>();
        for (Map<String, Object> data : dataList) {
            list.add(data.get("month").toString());
            resultList.add(data.get("active_count").toString());
        }
        resultMap.put("xList",list);
        resultMap.put("result",resultList);
        return resultMap;
    }

    /**
     * @Description 查询服务期内单位个合同类型的离职人数
     * @Author liding
     * @return Map < String, Object>
     */
    @Transactional
    public Map<String,Object> getResignNum() {
        String sql = "WITH months AS (\n" +
                "    -- 生成最近一年每个月的最后一天\n" +
                "    SELECT \n" +
                "        (date_trunc('month', generate_series) + interval '1 month - 1 day')::date AS month_end\n" +
                "    FROM \n" +
                "        generate_series(\n" +
                "            date_trunc('month', now()) - interval '1 year',\n" +
                "            date_trunc('month', now()),\n" +
                "            '1 month'\n" +
                "        )\n" +
                "),\n" +
                "-- 按月份和人员变动类型进行分组统计（这里假设你需要的是当月内发生的变动）\n" +
                "monthly_stats AS (\n" +
                "    SELECT \n" +
                "        date_trunc('month', c_operation_time) AS month,\n" +
                "        SUM(CASE WHEN c_abnormal_type = 1 THEN 1 ELSE 0 END) AS active_count,   -- 入职人数\n" +
                "        SUM(CASE WHEN c_abnormal_type = 2 THEN 1 ELSE 0 END) AS inactive_count  -- 离职人数\n" +
                "    FROM \n" +
                "        t_property_personnel_change\n" +
                "    WHERE \n" +
                "        c_operation_time >= date_trunc('month', now()) - interval '1 year'\n" +
                "        AND isdeleted = 0\n" +
                "    GROUP BY \n" +
                "        date_trunc('month', c_operation_time)\n" +
                ")\n" +
                "-- 左连接生成的月份序列，确保没有数据的月份也显示为 0\n" +
                "SELECT \n" +
                "    to_char(m.month_end, 'YYYY-MM-DD') AS month_end,  -- 输出为月份的最后一天\n" +
                "    COALESCE(ms.active_count, 0) AS active_count,\n" +
                "    COALESCE(ms.inactive_count, 0) AS inactive_count\n" +
                "FROM \n" +
                "    months m\n" +
                "LEFT JOIN \n" +
                "    monthly_stats ms ON date_trunc('month', m.month_end) = ms.month\n" +
                "ORDER BY \n" +
                "    m.month_end;";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String,Object> resultMap = new HashMap<>();
        List<String> list = new ArrayList<>();
        List<String> activeList = new ArrayList<>();
        List<String> inactiveList = new ArrayList<>();
        for (Map<String, Object> data : dataList) {
            list.add(data.get("month_end").toString());
            activeList.add(data.get("active_count").toString());
            inactiveList.add(data.get("inactive_count").toString());
        }
        resultMap.put("xList",list);
        resultMap.put("activeList",activeList);
        resultMap.put("inactiveList",inactiveList);
        return resultMap;
    }

}
