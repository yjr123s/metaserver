package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/budget")
public class BudgetStatisticsController {
    @Autowired
    private CrudService crudService;
    @Autowired
    OptionManagerService optionManagerService;

    //分单位收入汇总表
    @PostMapping("/Summarytable")
    public ResponseBean<Map<String, Object>> Summarytable(@RequestBody Map<String, Object> dataMap) {
        String date = ObjectUtil.isNotEmpty(dataMap.get("date")) ? dataMap.get("date").toString() : null;
        String option = ObjectUtil.isNotEmpty(dataMap.get("option")) ? dataMap.get("option").toString() : null;
        String filter = "";
        if (ObjectUtil.isNotEmpty(date)) {
            filter = String.format(" AND EXTRACT(YEAR FROM tcfm.c_fund_date) = %s ", date);
        }
        if (ObjectUtil.isNotEmpty(option)) {
            filter = String.format(" and tcfm.c_category_name = '%s' ", option);
        }
        String sql = "SELECT SUM(tcfm.c_amount) AS c_amount, tcfm.c_unit_id, tu.c_unit_name " +
                "FROM t_clothing_funds_management tcfm " +
                "LEFT JOIN t_unit tu ON tcfm.c_unit_id = tu.unitId " +
                "WHERE tcfm.isdeleted = 0 AND tcfm.c_fund_type = 1 ";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter + " GROUP BY tcfm.c_unit_id,tu.c_unit_name");
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql + filter + " GROUP BY tcfm.c_unit_id,tu.c_unit_name" + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }


    //价拨经费对照表 todo
    @PostMapping("/PriceAllocation")
    public ResponseBean<Map<String, Object>> PriceAllocation(@RequestBody Map<String, Object> dataMap) {
        String date = ObjectUtil.isNotEmpty(dataMap.get("date")) ? dataMap.get("date").toString() : null;
        String filter = "";
        if (ObjectUtil.isNotEmpty(date)) {
            filter = String.format(" and cfd.c_fund_year = '%s' ", date);
        }

        String sql = "SELECT \n" +
                "    cfd.c_unit_id,\n" +
                "    cfd.c_fund_year,\n" +
                "    u.c_unit_name,\n" +
                "    cfd.c_start_amount,\n" +
                "    cfd.c_amount AS cfd_amount,\n" +
                "    COALESCE(SUM(CASE WHEN cfm.c_fund_type = 1 THEN cfm.c_amount ELSE 0 END), 0) AS go_amount,\n" +
                "    COALESCE(SUM(CASE WHEN cfm.c_fund_type = 2 THEN cfm.c_amount ELSE 0 END), 0) AS out_amount\n" +
                "FROM \n" +
                "    t_clothing_funds_dept cfd\n" +
                "LEFT JOIN \n" +
                "    t_clothing_funds_management cfm ON cfd.clothing_funds_deptId = cfm.c_fund_year\n" +
                "LEFT JOIN \n" +
                "    t_unit u ON cfd.c_unit_id = u.unitId\n" +
                "WHERE \n" +
                "    cfd.isdeleted = 0\n";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter + " GROUP BY  cfd.c_fund_year,cfd.c_unit_id,u.c_unit_name,cfd.c_start_amount,cfd.c_amount ");
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql + filter + " GROUP BY  cfd.c_fund_year,cfd.c_unit_id,u.c_unit_name,cfd.c_start_amount,cfd.c_amount " + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }

    @PostMapping("/ExpenditureDistribution")
    public ResponseBean<Map<String, Object>> ExpenditureDistribution(@RequestBody Map<String, Object> dataMap) {
        String startDate = ObjectUtil.isNotEmpty(dataMap.get("startDate")) ? dataMap.get("startDate").toString() : null;
        String endDate = ObjectUtil.isNotEmpty(dataMap.get("endDate")) ? dataMap.get("endDate").toString() : null;
        String filter = "";
        if (ObjectUtil.isNotEmpty(startDate) && ObjectUtil.isNotEmpty(endDate)) {
            filter = String.format(" AND c_manage_year BETWEEN '%s' AND '%s' ", startDate, endDate);
        } else {
            int year = LocalDate.now().getYear(); // 获取当前年份
            filter = String.format(" AND c_manage_year = '%s' ", year);
        }
        List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_funds_management", "expenditure_classification");
        Map<Integer, String> classificationMap = optionList.stream()
                .collect(Collectors.toMap(
                        OptionModel::getValue,  // key: 分类编码
                        OptionModel::getLabel   // value: 分类名称
                ));

        String sql = "SELECT \n" +
                "    c_manage_year,\n" +
                "    c_expenditure_classification,\n" +
                "    SUM(c_amount) AS total_amount,\n" +
                "    ROUND(\n" +
                "        (SUM(c_amount) * 100.0 / SUM(SUM(c_amount)) OVER (PARTITION BY c_manage_year)),\n" +
                "        2\n" +
                "    ) AS ratio_percentage\n" +
                "FROM t_clothing_funds_management\n" +
                "WHERE isdeleted = 0 AND c_fund_type = 2\n";

        // 获取完整数据用于统计总数
        List<Map<String, Object>> allData = crudService.queryListBySql(sql + filter +
                " GROUP BY c_manage_year, c_expenditure_classification ");

        // 获取分页参数
        String limitClause = generateLimitClause(dataMap);

        // 获取当前页数据
        List<Map<String, Object>> pageData = crudService.queryListBySql(sql + filter +
                " GROUP BY c_manage_year, c_expenditure_classification " + limitClause);

        // 转换结构为扁平结构
        List<Map<String, Object>> groupedResult = pageData.stream()
                .collect(Collectors.groupingBy(
                        m -> m.get("c_manage_year").toString(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> yearGroup = new HashMap<>();
                    yearGroup.put("c_manage_year", entry.getKey());

                    for (Map<String, Object> item : entry.getValue()) {
                        Integer type = Integer.parseInt(item.get("c_expenditure_classification").toString());

                        yearGroup.put(type+"_total_amount", item.get("total_amount"));
                        yearGroup.put(type+"_ratio_percentage", item.get("ratio_percentage"));
                    }

                    return yearGroup;
                })
                .collect(Collectors.toList());
        // 构建响应数据
        Map<String, Object> result = new HashMap<>();
        result.put("dataList", groupedResult);
        result.put("total", allData.size());

        // 可选：添加分页参数
        int pageNo = ObjectUtil.isNotEmpty(dataMap.get("pageNo")) ? Integer.parseInt(dataMap.get("pageNo").toString()) : 1;
        int pageSize = ObjectUtil.isNotEmpty(dataMap.get("pageSize")) ? Integer.parseInt(dataMap.get("pageSize").toString()) : 10;
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);

        return ResponseHelper.ok(result);
    }

    //合同经费支付表  todo
    @PostMapping("/ContractPayment")
    public ResponseBean<Map<String, Object>> ContractPayment(@RequestBody Map<String, Object> dataMap) {
        String startDate = ObjectUtil.isNotEmpty(dataMap.get("startDate")) ? dataMap.get("startDate").toString() : null;
        String endDate = ObjectUtil.isNotEmpty(dataMap.get("endDate")) ? dataMap.get("endDate").toString() : null;
        String enterprise = ObjectUtil.isNotEmpty(dataMap.get("enterprise")) ? dataMap.get("enterprise").toString() : null;
        String filter = "";

        if (ObjectUtil.isNotEmpty(enterprise)) {
            filter += String.format(" AND ed.clothing_enterprise_directoryId = '%s' ", enterprise);
        }
        if (ObjectUtil.isNotEmpty(startDate) && ObjectUtil.isNotEmpty(endDate)) {
            filter += String.format(" AND fm.c_manage_year BETWEEN '%s' AND '%s' ", startDate, endDate);
        }

        String sql = "SELECT \n" +
                "    ed.c_clothing_name,\n" +
                "    COALESCE(SUM(ci.c_contract_amount), 0) AS contract_amount,\n" +
                "    COALESCE(SUM(fm.c_amount), 0) AS output_amount,\n" +
                "    (COALESCE(SUM(ci.c_contract_amount), 0) - COALESCE(SUM(fm.c_amount), 0)) AS difference\n" +
                "FROM \n" +
                "    t_clothing_funds_management fm\n" +
                "LEFT JOIN \n" +
                "    t_clothing_contract_info ci ON fm.c_contract_code = ci.clothing_contract_infoId\n" +
                "LEFT JOIN \n" +
                "    t_clothing_enterprise_directory ed ON ci.c_enterprise_id = ed.clothing_enterprise_directoryId\n" +
                "WHERE \n" +
                "    fm.isdeleted = 0 and fm.c_fund_type=2 ";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter + " GROUP BY ed.c_clothing_name");
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql + filter + " GROUP BY ed.c_clothing_name " + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }


    //合同付款情况
    @PostMapping("/ContractPaymentSituation")
    public ResponseBean<Map<String, Object>> ContractPaymentSituation(@RequestBody Map<String, Object> dataMap) {
        String startDate = ObjectUtil.isNotEmpty(dataMap.get("startDate")) ? dataMap.get("startDate").toString() : null;
        String endDate = ObjectUtil.isNotEmpty(dataMap.get("endDate")) ? dataMap.get("endDate").toString() : null;
        String enterprise = ObjectUtil.isNotEmpty(dataMap.get("enterprise")) ? dataMap.get("enterprise").toString() : null;
        String type = ObjectUtil.isNotEmpty(dataMap.get("type")) ? dataMap.get("type").toString() : null;
        String filter = "";

        if (ObjectUtil.isNotEmpty(enterprise)) {
            filter += String.format(" AND ed.clothing_enterprise_directoryId = '%s' ", enterprise);
        }
        if (ObjectUtil.isNotEmpty(startDate) && ObjectUtil.isNotEmpty(endDate)) {
            filter += String.format(" AND fm.c_manage_year BETWEEN '%s' AND '%s' ", startDate, endDate);
        }

        String sql = "SELECT \n" +
                "    ci.c_contract_code,\n" +
                "    ci.c_signing_date,\n" +
                "    ed.c_clothing_name AS enterprise_name,\n" +
                "    COALESCE(SUM(ci.c_contract_amount), 0) AS contract_amount,\n" +
                "    COALESCE(SUM(fm.c_amount), 0) AS paid_amount,\n" +
                "    (COALESCE(SUM(ci.c_contract_amount), 0) - COALESCE(SUM(fm.c_amount), 0)) AS unpaid_amount,\n" +
                "    ci.c_remark,\n" +
                "    fm.c_remarks\n" +
                "FROM \n" +
                "    t_clothing_contract_info ci\n" +
                "LEFT JOIN \n" +
                "    t_clothing_funds_management fm ON ci.clothing_contract_infoId = fm.c_contract_code AND fm.isdeleted = 0 AND fm.c_fund_type = 2\n" +
                "LEFT JOIN \n" +
                "    t_clothing_enterprise_directory ed ON ci.c_enterprise_id = ed.clothing_enterprise_directoryId\n" +
                "WHERE ci.isdeleted = 0 \n";
        sql += filter;
        sql += " GROUP BY ci.c_contract_code, ci.c_signing_date, ed.c_clothing_name, ci.c_remark, fm.c_remarks ";
        // 根据 type 参数动态添加查询条件
        if ("1".equals(type)) {
            // 已付金额 = 合同金额
            sql += " HAVING COALESCE(SUM(ci.c_contract_amount), 0) = COALESCE(SUM(fm.c_amount), 0)";
        } else if ("2".equals(type)) {
            // 已付金额 < 合同金额 且 > 0
            sql += " HAVING COALESCE(SUM(ci.c_contract_amount), 0) > COALESCE(SUM(fm.c_amount), 0) " +
                    " AND COALESCE(SUM(fm.c_amount), 0) > 0";
        } else if ("3".equals(type)) {
            // 已付金额 = 0
            sql += " HAVING COALESCE(SUM(fm.c_amount), 0) = 0";
        }

        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }

    //出库经费查询
    @PostMapping("/OutboundFunds")
    public ResponseBean<Map<String, Object>> OutboundFunds(@RequestBody Map<String, Object> dataMap) {
        String startDate = ObjectUtil.isNotEmpty(dataMap.get("startDate")) ? dataMap.get("startDate").toString() : null;
        String endDate = ObjectUtil.isNotEmpty(dataMap.get("endDate")) ? dataMap.get("endDate").toString() : null;
        String type1 = ObjectUtil.isNotEmpty(dataMap.get("type1")) ? dataMap.get("type1").toString() : null;
        String type2 = ObjectUtil.isNotEmpty(dataMap.get("type2")) ? dataMap.get("type2").toString() : null;

        StringBuilder filter = new StringBuilder(" WHERE h.isdeleted = 0 AND d.isdeleted = 0 ");

        if (ObjectUtil.isNotEmpty(startDate) && ObjectUtil.isNotEmpty(endDate)) {
            filter.append(String.format(" AND h.c_oper_time BETWEEN '%s' AND '%s'", startDate, endDate));
        }
        if (ObjectUtil.isNotEmpty(type1)) {
            filter.append(String.format(" AND h.c_out_type = '%s'", type1));
        }

        // 动态选择单位来源表和字段
        String unitTable = "t_unit u";
        String unitJoin = "h.c_consignee_unit = u.unitId";
        String unitNameField = "u.c_unit_name";
        if (ObjectUtil.isEmpty(type2) || !"1".equals(type2)) {
            unitTable = "t_clothing_category_directory u";
            unitJoin = "d.c_category_id = u.clothing_category_directoryId";
            unitNameField = "u.c_directory_name";
        }

        String sql = String.format(
                "SELECT \n" +
                        "    %s AS unit_name,\n" +
                        "    SUM(d.c_all_price) AS total_amount\n" +
                        "FROM \n" +
                        "    t_clothing_in_out h\n" +
                        "INNER JOIN \n" +
                        "    t_clothing_in_out_details d ON h.Clothing_in_outId = d.mdClothing_in_outId\n" +
                        "INNER JOIN \n" +
                        "    %s ON %s\n" +
                        "%s\n" +
                        "GROUP BY \n" +
                        "    %s  \n",
                unitNameField, unitTable, unitJoin, filter, unitNameField
        );

        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }

    //预算经费支付情况表todo
    @PostMapping("/BudgetPayment")
    public ResponseBean<Map<String, Object>> BudgetPayment(@RequestBody Map<String, Object> dataMap) {
        String startDate = ObjectUtil.isNotEmpty(dataMap.get("startDate")) ? dataMap.get("startDate").toString() : null;
        String endDate = ObjectUtil.isNotEmpty(dataMap.get("endDate")) ? dataMap.get("endDate").toString() : null;
        String filter = "";
        if (ObjectUtil.isNotEmpty(startDate) && ObjectUtil.isNotEmpty(endDate)) {
            filter = String.format(" and tcfm.c_manage_year between '%s' and '%s' ", startDate, endDate);
        } else {
            int year = LocalDate.now().getYear(); // 获取当前年份
            filter = String.format(" and tcfm.c_manage_year = '%s' ", year);
        }

        String sql = "SELECT \n" +
                "\t\ttbr.c_batch_name,\n" +
                "\t\ttbr.c_rove_amount,\n" +
                "    SUM(tcfm.c_amount) AS total_amount,\n" +
                "(c_rove_amount-(COALESCE(SUM(tcfm.c_amount),0))) notal_amount \n" +
                "FROM \n" +
                "    t_clothing_funds_management tcfm\n" +
                "INNER JOIN \n" +
                "    t_budget_reporting tbr ON tcfm.c_budget_id = tbr.budget_reportingId\n" +
                "WHERE \n" +
                "    tcfm.isdeleted = 0 \n" +
                "    AND tcfm.c_fund_type = 2\n";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql + filter +
                " GROUP BY \n" +
                "   \t\ttbr.c_rove_amount,\n" +
                " tbr.c_batch_name; ");
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql + filter +
                " GROUP BY \n" +
                "   \t\ttbr.c_rove_amount,\n" +
                " tbr.c_batch_name " + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }

    //厂家付款明细表todo
    @PostMapping("/FactoryPayment")
    public ResponseBean<Map<String, Object>> FactoryPayment(@RequestBody Map<String, Object> dataMap) {
        String startDate = ObjectUtil.isNotEmpty(dataMap.get("startDate")) ? dataMap.get("startDate").toString() : null;
        String endDate = ObjectUtil.isNotEmpty(dataMap.get("endDate")) ? dataMap.get("endDate").toString() : null;
        String enterprise = ObjectUtil.isNotEmpty(dataMap.get("enterprise")) ? dataMap.get("enterprise").toString() : null;
        String filter = "";

        if (ObjectUtil.isNotEmpty(enterprise)) {
            filter += String.format(" AND ed.clothing_enterprise_directoryId = '%s' ", enterprise);
        }
        if (ObjectUtil.isNotEmpty(startDate) && ObjectUtil.isNotEmpty(endDate)) {
            filter += String.format(" AND fm.c_manage_year BETWEEN '%s' AND '%s' ", startDate, endDate);
        }

        String sql = "SELECT \n" +
                "    ed.c_clothing_name AS enterprise_name,\n" +
                "    COALESCE(SUM(ci.c_contract_amount), 0) AS contract_amount,\n" +
                "    COALESCE(SUM(fm.c_amount), 0) AS paid_amount,\n" +
                "    (COALESCE(SUM(ci.c_contract_amount), 0) - COALESCE(SUM(fm.c_amount), 0)) AS unpaid_amount,\n" +
                "    COUNT(ci.clothing_contract_infoId) AS contract_count \n" +
                "FROM \n" +
                "    t_clothing_contract_info ci\n" +
                "LEFT JOIN \n" +
                "    t_clothing_funds_management fm \n" +
                "    ON ci.clothing_contract_infoId = fm.c_contract_code \n" +
                "    AND fm.isdeleted = 0 \n" +
                "    AND fm.c_fund_type = 2\n" +
                "LEFT JOIN \n" +
                "    t_clothing_enterprise_directory ed \n" +
                "    ON ci.c_enterprise_id = ed.clothing_enterprise_directoryId\n" +
                "WHERE \n" +
                "    ci.isdeleted = 0\n";
        sql += filter;


        List<Map<String, Object>> maps = crudService.queryListBySql(sql +
                "GROUP BY \n" +
                "    ed.c_clothing_name;\n");
        String limitClause = generateLimitClause(dataMap);
        List<Map<String, Object>> mapsList = crudService.queryListBySql(sql +
                "GROUP BY \n" +
                "    ed.c_clothing_name \n" + limitClause);
        return buildSuccessResponse(mapsList, maps.size());
    }


    //分页
    private String generateLimitClause(Map<String, Object> dataMap) {
        int pageSize = ObjectUtil.isNotEmpty(dataMap.get("pageSize")) ? Integer.parseInt(dataMap.get("pageSize").toString()) : 10;
        int pageNo = ObjectUtil.isNotEmpty(dataMap.get("pageNo")) ? Integer.parseInt(dataMap.get("pageNo").toString()) : 1;

        pageSize = Math.max(1, pageSize);
        pageNo = Math.max(1, pageNo);

        int offset = (pageNo - 1) * pageSize;

        // 使用 PostgreSQL 支持的语法
        return String.format(" LIMIT %d OFFSET %d ", pageSize, offset);
    }

    private <T> ResponseBean<Map<String, Object>> buildSuccessResponse(List<T> dataList, Integer total) {
        Map<String, Object> result = new HashMap<>();
        result.put("dataList", dataList);
        result.put("total", total);
        return ResponseHelper.ok(result);
    }


}
