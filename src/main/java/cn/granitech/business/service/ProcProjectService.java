package cn.granitech.business.service;


import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProcProjectService {

    @Autowired
    CrudService crudService;

    /**
     * 查询各部门采购项目节点审批状态统计
     */
    public Map<String, Object> queryProjectNodeApprovalStatus(String unitName, Integer pageNo, Integer pageSize) {
        // 1. 执行分页数据查询
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(
                buildProjectStatusSql(unitName, pageNo, pageSize)); // 直接拼接SQL

        // 2. 执行总数查询
        Map<String, Object> totalMap = crudService.queryMapBySql(
                buildTotalCountSql(unitName)); // 直接拼接SQL

        // 3. 组装返回结果
        Map<String, Object> resultMap = new LinkedHashMap<>();
        resultMap.put("total", totalMap.get("total"));
        resultMap.put("data", resultListMap);

        Map<String, Object> paginationMap = new HashMap<>();
        paginationMap.put("current", pageNo);
        paginationMap.put("pageSize", pageSize);
        resultMap.put("pagination", paginationMap);

        return resultMap;
    }

    /**
     * 安全的分页查询SQL构建
     */
    private String buildProjectStatusSql(String unitName, int pageNo, int pageSize) {
        int offset = (pageNo - 1) * pageSize;
        String whereClause = StringUtils.isNotBlank(unitName) ?
                String.format(" AND u.c_unit_name LIKE CONCAT('%%', '%s', '%%') ", unitName.replace("'", "''")) : "";

        return "SELECT " +
                "    u.c_unit_name AS department_name, " +
                "    u.unitid AS department_id, " +
                "    COUNT(DISTINCT ppu.c_project_name) AS total_projects, " +
                // 意向阶段
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 2 THEN 1 ELSE 0 END) AS intent_submitted, " +
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 3 THEN 1 ELSE 0 END) AS intent_approved, " +
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 4 THEN 1 ELSE 0 END) AS intent_rejected, " +
                // 资料阶段
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 5 THEN 1 ELSE 0 END) AS material_uploaded, " +
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 6 THEN 1 ELSE 0 END) AS material_approved, " +
                // 采购程序
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 10 THEN 1 ELSE 0 END) AS plan_filing_uploaded, " +
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 22 THEN 1 ELSE 0 END) AS procurement_started, " +
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 13 THEN 1 ELSE 0 END) AS procurement_approved, " +
                // 中标公告
                "    SUM(CASE WHEN pp.c_node_approval_flow_status = 19 THEN 1 ELSE 0 END) AS bid_notice_uploaded " +
                "FROM t_unit u " +
                "LEFT JOIN t_proc_plan_unit ppu ON u.unitid = ppu.c_unit_id " +
                "LEFT JOIN t_proc_project pp ON ppu.c_project_name = pp.c_caigouxiangmumingcheng " +
                "WHERE u.isdeleted = 0 " +
                "AND (pp.isdeleted = 0 OR pp.isdeleted IS NULL) " +
                whereClause +
                "GROUP BY u.unitid, u.c_unit_name " +
                "ORDER BY u.c_unit_name " +
                "LIMIT " + pageSize + " OFFSET " + offset;
    }

    /**
     * 安全的总数统计SQL构建
     */
    private String buildTotalCountSql(String unitName) {
        String whereClause = "";

        if (StringUtils.isNotBlank(unitName)) {
            whereClause = String.format(
                    " AND u.c_unit_name LIKE CONCAT('%%', '%s', '%%') ",
                    unitName.replace("'", "''")
            );
        }

        return "SELECT COUNT(DISTINCT u.unitid) AS total " +
                "FROM t_unit u " +
                "LEFT JOIN t_proc_plan_unit ppu ON u.unitid = ppu.c_unit_id " +
                "LEFT JOIN t_proc_project pp ON ppu.c_project_name = pp.c_caigouxiangmumingcheng " +
                "WHERE u.isdeleted = 0 " +
                "AND (pp.isdeleted = 0 OR pp.isdeleted IS NULL) " +
                whereClause;
    }
}
