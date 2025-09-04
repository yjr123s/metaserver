package cn.granitech.business.service;

import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description:
 * @Author: hxf
 * @Date: 2025/2/19 19:29
 * @Version: 1.0
 */

@Service
public class SalaryService extends BaseService {

    @Autowired
    CrudService crudService;

    @Resource
    PersistenceManager pm;

    @Transactional
    public Map<String, Object> getSalaryPassword(ID salaryUserId) {
        Map<String, Object> valuesMap = new HashMap<>();
        EntityRecord entityRecord = crudService.queryById(salaryUserId);
        if (entityRecord != null) {
            valuesMap = entityRecord.getValuesMap();
        }
        return valuesMap;
    }

    @Transactional
    public Map<String, Object> getPwdByUserId(ID userId) {
        Map<String, Object> valuesMap = new HashMap<>();
        String flowFilter = String.format(" user_id = '%s' ", userId);
        EntityRecord entityRecord = crudService.queryOneRecord("Salary_user", flowFilter, null, null);
        if (entityRecord != null) {
            valuesMap = entityRecord.getValuesMap();
        }
        return valuesMap;
    }

    @Transactional
    public Map<String, Object> resetQueryPassword(ID userDetailsId, Map<String, Object> dataMap) {
        Map<String, Object> map = new HashMap<>();
        boolean flag = false;
        EntityRecord entityRecord = crudService.queryRecordById(userDetailsId);
        entityRecord.setFieldValue("query_password",dataMap.get("query_password"));
        crudService.updateRecord(entityRecord);
        String flowFilter = String.format(" user_details_id = '%s' ", userDetailsId);
        EntityRecord salaryUserRecord = crudService.queryOneRecord("Salary_user", flowFilter, null, null);
        salaryUserRecord.setFieldValue("query_password",dataMap.get("query_password"));
        flag = crudService.updateRecord(salaryUserRecord);
        if (flag) {
            map.put("count", 0);
        }else {
            map.put("count", 1);
        }
        return map;
    }

    @Transactional
    public Map<String, Object> associationUser(ID userDetailsId, Map<String, Object> dataMap) {
        Map<String, Object> map = new HashMap<>();
        // 查询用户是否已关联
        String userId = dataMap.get("user_id").toString();
        String userName = dataMap.get("user_name").toString();
        String flowFilter = String.format(" user_id = '%s' ", userId);
        EntityRecord entityRecord = crudService.queryOneRecord("User_details", flowFilter, null, null);
        if (entityRecord != null) {
            map.put("count", 1);
        }else {
            EntityRecord record = crudService.queryRecordById(userDetailsId);
            record.setFieldValue("user_id",userId);
            record.setFieldValue("user_name",userName);
            // 更新用户详情
            crudService.updateRecord(record);
            EntityRecord salaryUserRecord = crudService.queryOneRecord("Salary_user", String.format(" user_details_id = '%s' ", userDetailsId), null, null);
            if (salaryUserRecord != null) {
                salaryUserRecord.setFieldValue("user_id",userId);
                salaryUserRecord.setFieldValue("user_name",userName);
                EntityRecord userRecord = crudService.queryById(ID.valueOf(userId));
                String userDept = userRecord.getFieldLabel("ownerDepartment").toString();
                salaryUserRecord.setFieldValue("user_dept",userDept);
                // 更新工资人员
                crudService.updateRecord(salaryUserRecord);
            }
            map.put("count", 0);
        }
        return map;
    }

    @Transactional
    public Map<String, Object> addToSalaryUser(ID userDetailsId, Map<String, Object> dataMap) {
        Map<String, Object> map = new HashMap<>();
        Boolean flag = false;
        EntityRecord record = crudService.queryRecordById(userDetailsId);
        String sql = "select * from t_user tu left join t_user_details tud on tu.userid = tud.c_user_id where tu.isdeleted = 0 and tud.isdeleted = 0 \n" +
                "and tud.user_detailsid = '"+userDetailsId+"'";
        Map<String, Object> userMap = crudService.queryMapBySql(sql);
        // 查询是否已有工资人员信息
        EntityRecord salaryUserRecord = crudService.queryOneRecord("Salary_user", String.format(" user_details_id = '%s' ", userDetailsId), null, null);
        if (salaryUserRecord != null) {
            salaryUserRecord.setFieldValue("salary_card_bank",dataMap.get("salary_card_bank"));
            salaryUserRecord.setFieldValue("salary_card_number",dataMap.get("salary_card_number"));
            salaryUserRecord.setFieldValue("query_password",dataMap.get("query_password"));
            // 更新工资人员
            crudService.updateRecord(salaryUserRecord);
        }else {
            // 添加工资人员信息
            EntityRecord triggerRecord = crudService.newRecord("Salary_user");
            //根据字段映射关系赋值
            triggerRecord.setFieldValue("user_details_id",dataMap.get("user_details_id"));
            triggerRecord.setFieldValue("user_id",dataMap.get("user_id"));
            triggerRecord.setFieldValue("user_name",dataMap.get("user_name"));
            triggerRecord.setFieldValue("user_dept",userMap!=null?userMap.get("ownerDepartment"):null);
            triggerRecord.setFieldValue("salary_card_bank",dataMap.get("salary_card_bank"));
            triggerRecord.setFieldValue("salary_card_number",dataMap.get("salary_card_number"));
            triggerRecord.setFieldValue("query_password",dataMap.get("query_password"));
            //保存目标数据
            ID triggerRecordId = crudService.createRecord(triggerRecord);

            // 更新用户详情salary_user字段
            record.setFieldValue("salary_user",triggerRecordId);
        }
        record.setFieldValue("bank_card_name",dataMap.get("salary_card_bank"));
        record.setFieldValue("bank_card_number",dataMap.get("salary_card_number"));
        record.setFieldValue("query_password",dataMap.get("query_password"));
        flag = crudService.updateRecord(record);
        if (flag) {
            map.put("count", 1);
        }else {
            map.put("count", 0);
        }
        return map;
    }

    @Transactional
    public Boolean updateReadStatus(ID noticeInfoId) {
        String callerID = callerContext.getCallerId();
        EntityRecord record = crudService.queryRecordById(noticeInfoId);
        String status = record.getFieldValue("status").toString();
        String userId = record.getFieldValue("user_id").toString();
        if ("1".equals(status) && userId.equals(callerID)) {
            record.setFieldValue("status",2);
            record.setFieldValue("read_time",new Date());
            crudService.update(record);
            // 更新已读未读数
            EntityRecord entityRecord = crudService.queryById(record.getFieldValue("mdSalary_noticeId"));
            entityRecord.setFieldValue("have_read",Integer.parseInt(entityRecord.getFieldValue("have_read").toString())+1);
            entityRecord.setFieldValue("un_read",Integer.parseInt(entityRecord.getFieldValue("un_read").toString())-1);
            crudService.update(entityRecord);
//            crudService.updateRecord(record);
        }
        //手动触发触发器
//        PluginService pluginService = ContextAwareHolder.loadContextAware().getBean(PluginService.class);
//        TriggerService triggerService = pluginService.getTriggerService();
//        if (triggerService != null) {
//            triggerService.executeTrigger(TriggerWhenEnum.UPDATE, noticeInfoId, triggerService.getTriggerLock());
//        }
        return true;
    }

    @Transactional
    public Boolean saveReply(ID noticeInfoId,String replyContent) {
        String callerID = callerContext.getCallerId();
        EntityRecord record = crudService.queryRecordById(noticeInfoId);
        String status = record.getFieldValue("reply_status").toString();
        String userId = record.getFieldValue("user_id").toString();
        if ("1".equals(status) && userId.equals(callerID)) {
            record.setFieldValue("reply_status",2);
            record.setFieldValue("reply_time",new Date());
            record.setFieldValue("reply_content",replyContent);
            crudService.update(record);
            // 更新已回复未回复数
            EntityRecord entityRecord = crudService.queryById(record.getFieldValue("mdSalary_noticeId"));
            entityRecord.setFieldValue("have_reply",Integer.parseInt(entityRecord.getFieldValue("have_reply").toString())+1);
            entityRecord.setFieldValue("un_reply",Integer.parseInt(entityRecord.getFieldValue("un_reply").toString())-1);
            crudService.update(entityRecord);
        }
        return true;
    }

    @Transactional
    public Boolean deleteSalaryUser(ID userDetailsId) {
        String flowFilter = String.format(" user_details_id = '%s' ", userDetailsId);
        EntityRecord entityRecord = crudService.queryOneRecord("Salary_user", flowFilter, null, null);
        if (entityRecord != null) {
            String salaryUserid = entityRecord.getFieldValue("salary_userId").toString();
            crudService.deleteRecord(ID.valueOf(salaryUserid));
            // 清空用户详情对应值
            EntityRecord userDetailsRecord = crudService.queryRecordById(userDetailsId);
            userDetailsRecord.setFieldValue("bank_card_name",null);
            userDetailsRecord.setFieldValue("bank_card_number",null);
            userDetailsRecord.setFieldValue("query_password",null);
            crudService.updateRecord(userDetailsRecord);
        }
        return true;
    }
    /*--------------------------------------工资党费--统计每人每年预估应纳税费用---------------------------------*/
    public Map<String,Object> calculateTheTaxableExpenses(String year, String employeeId, String unitId,
                                                          Integer pageNo, Integer pageSize){
        List<Map<String, Object>> mapList = crudService.queryListBySql(calculateTheTaxableExpensesSql(year, employeeId, unitId, pageNo, pageSize));
        Map<String, Object> map = crudService.queryMapBySql(calculateTheTaxableExpensesCountSql(year, employeeId, unitId));
        //查询
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("dataList", mapList);
        resultMap.put("total", map.get("total_count"));
        return resultMap;
    }

    /**
     * 统计每人每年预估应纳税费用sql
     * @param year
     * @param employeeId
     * @param unitId
     * @param pageNo
     * @param pageSize
     * @return
     */
    private String calculateTheTaxableExpensesSql(String year, String employeeId, String unitId, Integer pageNo, Integer pageSize) {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT \n" +
                "    salary.c_user_name,\n" +
                "    unit.c_unit_name,\n" +
                "    COALESCE(SUM(details.c_labor_declare_tax), 0) AS sum_labor_declare_tax,   -- 劳务已申报税额\n" +
                "    COALESCE(SUM(details.c_royalties_declare_tax), 0) AS sum_royalties_declare_tax, -- 稿酬已申报税额\n" +
                "    COALESCE(SUM(details.c_franchise_declare_tax), 0) AS sum_franchise_declare_tax, -- 特许权使用费已申报税额\n" +
                "    COALESCE(SUM(details.c_operate_declare_tax), 0) AS sum_operate_declare_tax,     -- 经营所得已申报税额\n" +
                "    COALESCE(SUM(details.c_interest_declare_tax), 0) AS sum_interest_declare_tax,   -- 利息股息红利已申报税额\n" +
                "    COALESCE(SUM(details.c_lease_declare_tax), 0) AS sum_lease_declare_tax,         -- 财产租赁已申报税额\n" +
                "    COALESCE(SUM(details.c_transfer_declare_tax), 0) AS sum_transfer_declare_tax,   -- 财产转让已申报税额\n" +
                "    COALESCE(SUM(details.c_chance_declare_tax), 0) AS sum_chance_declare_tax,       -- 偶然所得已申报税额\n" +
                "\n" +
                "    (\n" +
                "        COALESCE(SUM(details.c_labor_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_royalties_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_franchise_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_operate_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_interest_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_lease_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_transfer_declare_tax), 0) +\n" +
                "        COALESCE(SUM(details.c_chance_declare_tax), 0)\n" +
                "    ) AS total_tax_sum\n" +
                "\n" +
                "FROM t_salary_details AS details\n" +
                "INNER JOIN t_salary_user AS salary ON salary.salary_userid = details.c_employee_id AND salary.isdeleted = 0\n" +
                "INNER JOIN t_user_details AS user_details ON salary.c_user_details_id = user_details.user_detailsid AND user_details.isdeleted = 0\n" +
                "INNER JOIN t_unit AS unit ON unit.unitid = user_details.c_unit_id AND unit.isdeleted = 0\n" +
                "WHERE details.isdeleted = 0\n");

        // 动态添加年份条件
        if (StringUtils.isNotBlank(year)) {
            sql.append("  AND details.c_distribution_month LIKE '").append(year).append("%'\n");
        }

        // 动态添加员工ID条件
        if (StringUtils.isNotBlank(employeeId)) {
            sql.append("  AND details.c_employee_id = '").append(employeeId).append("'\n");
        }

        // 动态添加单位ID条件
        if (StringUtils.isNotBlank(unitId)) {
            sql.append("  AND unit.unitid = '").append(unitId).append("'\n");
        }

        sql.append("GROUP BY salary.c_user_name, unit.c_unit_name\n");

        int limit = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        int offset = (pageNo == null || pageNo <= 0) ? 0 : (pageNo - 1) * limit;

        sql.append("LIMIT ").append(limit).append(" OFFSET ").append(offset).append(";");

        return sql.toString();
    }

    /**
     * 统计每人每年预估应纳税费用总记录数sql
     * @param year
     * @param employeeId
     * @param unitId
     * @return
     */
    private String calculateTheTaxableExpensesCountSql(String year, String employeeId, String unitId) {
        StringBuilder countSql = new StringBuilder();

        countSql.append("SELECT \n" +
                "    COUNT(DISTINCT CONCAT(salary.c_user_name, '|', unit.c_unit_name)) AS total_count\n" +
                "FROM t_salary_details AS details\n" +
                "INNER JOIN t_salary_user AS salary ON salary.salary_userid = details.c_employee_id AND salary.isdeleted = 0\n" +
                "INNER JOIN t_user_details AS user_details ON salary.c_user_details_id = user_details.user_detailsid AND user_details.isdeleted = 0\n" +
                "INNER JOIN t_unit AS unit ON unit.unitid = user_details.c_unit_id AND unit.isdeleted = 0\n" +
                "WHERE details.isdeleted = 0");

        // 动态添加年份条件
        if (StringUtils.isNotBlank(year)) {
            countSql.append("  AND details.c_distribution_month LIKE '").append(year).append("%'\n");
        }

        // 动态添加员工ID条件
        if (StringUtils.isNotBlank(employeeId)) {
            countSql.append("  AND details.c_employee_id = '").append(employeeId).append("'\n");
        }

        // 动态添加单位ID条件
        if (StringUtils.isNotBlank(unitId)) {
            countSql.append("  AND unit.unitid = '").append(unitId).append("'\n");
        }

        countSql.append(";");

        return countSql.toString();
    }
    @Transactional
    public Boolean saveSalaryDetails(List<Map<String,Object>> dataListMap){
        for (Map<String,Object> dataMap : dataListMap) {
            crudService.saveRecord("Salary_details", null, dataMap);
        }
        return true;
    }

    /**
     * 人事信息调整统计
     * @param unitId
     * @param abnormalMovementType
     * @param startDate
     * @param endDate
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String,Object> personnelAdjustmentStats(String unitId,Integer abnormalMovementType,Date startDate,
                                                             Date endDate,Integer pageNo,Integer pageSize){
        String authorityUnitId="0001035-55fdfcd22e8843eeb2bbcaa6bceee7ef";//只能查询你省厅各机关及以下单位
        Map<String,Object> resultMap=new HashMap<>();
        if (abnormalMovementType!=null && abnormalMovementType==999) {//单位调入
            //人员调入表数据
            List<Map<String, Object>> personnelChangesListMap = crudService.queryListBySql(personnelChangesSql(authorityUnitId, unitId, startDate, endDate, pageNo, pageSize));
            Map<String, Object> personnelChangesCountSql = crudService.queryMapBySql(personnelChangesCountSql(authorityUnitId, unitId, startDate, endDate));
            resultMap.put("resultListMap",personnelChangesListMap);
            resultMap.put("totalCount",  DataProcessingUtil.parseInteger(personnelChangesCountSql.get("total_count")));
            return resultMap;
        }
        //人员变动记录表数据
        List<Map<String, Object>> personnelTransferOutListMap = crudService.queryListBySql(personnelTransferOutSql(authorityUnitId, unitId, abnormalMovementType, startDate, endDate, pageNo, pageSize));
        //人员变动记录表数据总条数
        Map<String, Object> personnelTransferOutCountMap = crudService.queryMapBySql(personnelTransferOutCountSql(authorityUnitId, unitId, abnormalMovementType, startDate, endDate));
        resultMap.put("resultListMap",personnelTransferOutListMap);
        resultMap.put("totalCount", DataProcessingUtil.parseInteger(personnelTransferOutCountMap.get("total_count")));
        return resultMap;
    }

    /**
     * 统计人员变动数据
     * @param authorityUnitId
     * @param selectUnitId
     * @param callUpType
     * @param startDate
     * @param endDate
     * @param pageNo
     * @param pageSize
     * @return
     */
    private String personnelTransferOutSql(String authorityUnitId, String selectUnitId, Integer callUpType, Date startDate,
                                           Date endDate, Integer pageNo, Integer pageSize) {
        // 分页参数校验
        if (pageNo == null || pageNo < 1) pageNo = 1;
        if (pageSize == null || pageSize < 1) pageSize = 20;

        // 构建单位筛选条件
        String selectUnitIdFilterSql = "";
        String authorityUnitIdCTEFilterSql = "";
        String authorityUnitIdilterSql = "";

        if (StringUtils.isNotBlank(selectUnitId)) {
            selectUnitIdFilterSql = String.format(" and transferout.c_transfer_unit = '%s' ", selectUnitId);
        } else {
            authorityUnitIdilterSql = " AND transferout.c_transfer_unit IN (SELECT unitid FROM unit_hierarchy) ";
            authorityUnitIdCTEFilterSql = String.format(
                    " WITH RECURSIVE unit_hierarchy AS (\n" +
                            "    SELECT \n" +
                            "        unitid,\n" +
                            "        c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit\n" +
                            "    WHERE \n" +
                            "        unitid = '%s'\n" +
                            "        AND isdeleted = 0\n" +
                            "\n" +
                            "    UNION ALL\n" +
                            "\n" +
                            "    -- 递归查询子级单位\n" +
                            "    SELECT \n" +
                            "        u.unitid,\n" +
                            "        u.c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit u\n" +
                            "    INNER JOIN \n" +
                            "        unit_hierarchy h \n" +
                            "        ON u.c_parent_id = h.unitid  \n" +
                            "    WHERE \n" +
                            "        u.isdeleted = 0\n" +
                            ")\n" +
                            "\n", authorityUnitId);
        }

        // 构建调动类型筛选条件
        String callUpTypeFilterSql = "";
        if (callUpType != null && callUpType != 0) {
            callUpTypeFilterSql = String.format(" and transferout.c_call_up_type = %d ", callUpType);
        }

        // 构建时间筛选条件
        String timeFilterSql = "";
        if (startDate != null && endDate != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            timeFilterSql = String.format(" and transferout.createdon BETWEEN '%s' and '%s' ", sdf.format(startDate), sdf.format(endDate));
        }

        // 计算分页偏移量
        int offset = (pageNo - 1) * pageSize;

        // 构建完整的 SQL 查询（已添加分页）
        return String.format(
                " %s \n" +
                        "-- 主查询：统计当前单位及其子级单位的人员调动记录\n" +
                        "SELECT \n" +
                        "    unit.c_unit_name,\n" +
                        "    transferout.c_call_up_type,\n" +
                        "    COUNT(*) AS total,\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 5 THEN 1 ELSE 0 END) AS draft, -- 草稿\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 1 THEN 1 ELSE 0 END) AS pending_review, -- 待审核\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 2 THEN 1 ELSE 0 END) AS reviewed, -- 已审核\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 3 THEN 1 ELSE 0 END) AS rejected, -- 已驳回\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 4 THEN 1 ELSE 0 END) AS cancelled -- 已取消\n" +
                        "FROM \n" +
                        "    t_personnel_transferout AS transferout\n" +
                        "INNER JOIN \n" +
                        "    t_unit AS unit \n" +
                        "    ON unit.unitid = transferout.c_transfer_unit\n" +
                        "    AND unit.isdeleted = 0\n" +
                        "WHERE \n" +
                        "    transferout.isdeleted = 0\n" +
                        "%s" + // authorityUnitIdilterSql
                        "%s" + // selectUnitIdFilterSql
                        "%s" + // callUpTypeFilterSql
                        "%s" + // timeFilterSql
                        "GROUP BY \n" +
                        "    transferout.c_call_up_type, unit.c_unit_name\n" +
                        "LIMIT %d OFFSET %d;\n",
                authorityUnitIdCTEFilterSql,
                authorityUnitIdilterSql,
                selectUnitIdFilterSql,
                callUpTypeFilterSql,
                timeFilterSql,
                pageSize,
                offset
        );
    }

    /**
     * 统计人员变动总条数
     * @param authorityUnitId
     * @param selectUnitId
     * @param callUpType
     * @param startDate
     * @param endDate
     * @return
     */
    private String personnelTransferOutCountSql(String authorityUnitId, String selectUnitId, Integer callUpType, Date startDate, Date endDate) {
        String selectUnitIdFilterSql = "";
        String authorityUnitIdCTEFilterSql = "";
        String authorityUnitIdilterSql = "";

        if (StringUtils.isNotBlank(selectUnitId)) {
            selectUnitIdFilterSql = String.format(" and transferout.c_transfer_unit = '%s' ", selectUnitId);
        } else {
            authorityUnitIdilterSql = " AND transferout.c_transfer_unit IN (SELECT unitid FROM unit_hierarchy) ";
            authorityUnitIdCTEFilterSql = String.format(
                    " WITH RECURSIVE unit_hierarchy AS (\n" +
                            "    SELECT \n" +
                            "        unitid,\n" +
                            "        c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit\n" +
                            "    WHERE \n" +
                            "        unitid = '%s'\n" +
                            "        AND isdeleted = 0\n" +
                            "\n" +
                            "    UNION ALL\n" +
                            "\n" +
                            "    -- 递归查询子级单位\n" +
                            "    SELECT \n" +
                            "        u.unitid,\n" +
                            "        u.c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit u\n" +
                            "    INNER JOIN \n" +
                            "        unit_hierarchy h \n" +
                            "        ON u.c_parent_id = h.unitid  \n" +
                            "    WHERE \n" +
                            "        u.isdeleted = 0\n" +
                            ")\n" +
                            "\n", authorityUnitId);
        }

        // 构建调动类型筛选条件
        String callUpTypeFilterSql = "";
        if (callUpType != null && callUpType != 0) {
            callUpTypeFilterSql = String.format(" and transferout.c_call_up_type = %d ", callUpType);
        }

        // 构建时间筛选条件
        String timeFilterSql = "";
        if (startDate != null && endDate != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            timeFilterSql = String.format(" and transferout.createdon BETWEEN '%s' and '%s' ", sdf.format(startDate), sdf.format(endDate));
        }

        // 返回统计总数的 SQL
        return String.format(
                " %s \n" +
                        "SELECT COUNT(*) AS total_count FROM (\n" +
                        "    SELECT 1\n" +
                        "    FROM t_personnel_transferout AS transferout\n" +
                        "    INNER JOIN t_unit AS unit ON unit.unitid = transferout.c_transfer_unit AND unit.isdeleted = 0\n" +
                        "    WHERE transferout.isdeleted = 0\n" +
                        "    %s%s%s%s\n" +
                        "    GROUP BY transferout.c_call_up_type, unit.c_unit_name\n" +
                        ") AS subquery;\n",
                authorityUnitIdCTEFilterSql,
                authorityUnitIdilterSql,
                selectUnitIdFilterSql,
                callUpTypeFilterSql,
                timeFilterSql
        );
    }

    /**
     * 统计调入单位表数据sql
     * @param authorityUnitId
     * @param selectUnitId
     * @param startDate
     * @param endDate
     * @param pageNo
     * @param pageSize
     * @return
     */
    private String personnelChangesSql(String authorityUnitId, String selectUnitId, Date startDate, Date endDate, Integer pageNo, Integer pageSize) {
        // 分页参数校验
        if (pageNo == null || pageNo < 1) pageNo = 1;
        if (pageSize == null || pageSize < 1) pageSize = 20;

        int offset = (pageNo - 1) * pageSize;

        // 构建单位筛选条件
        String selectUnitIdFilterSql = "";
        String authorityUnitIdCTEFilterSql = "";
        String authorityUnitIdilterSql = "";
        if (StringUtils.isNotBlank(selectUnitId)) {
            selectUnitIdFilterSql = String.format(" AND transferout.c_the_unit_of_transfer = '%s' ", selectUnitId);
        } else {
            authorityUnitIdilterSql= " AND transferout.c_the_unit_of_transfer IN (SELECT unitid FROM unit_hierarchy) ";
            authorityUnitIdCTEFilterSql = String.format(
                    " WITH RECURSIVE unit_hierarchy AS (\n" +
                            "    SELECT \n" +
                            "        unitid,\n" +
                            "        c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit\n" +
                            "    WHERE \n" +
                            "        unitid = '%s'\n" +
                            "        AND isdeleted = 0\n" +
                            "\n" +
                            "    UNION ALL\n" +
                            "\n" +
                            "    -- 递归查询子级单位\n" +
                            "    SELECT \n" +
                            "        u.unitid,\n" +
                            "        u.c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit u\n" +
                            "    INNER JOIN \n" +
                            "        unit_hierarchy h \n" +
                            "        ON u.c_parent_id = h.unitid  \n" +
                            "    WHERE \n" +
                            "        u.isdeleted = 0\n" +
                            ")\n", authorityUnitId);
        }

        // 构建时间筛选条件
        String timeFilterSql = "";
        if (startDate != null && endDate != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            timeFilterSql = String.format(" AND transferout.createdon BETWEEN '%s' and '%s' ", sdf.format(startDate), sdf.format(endDate));
        }

        return String.format(
                "%s\n" +
                        "-- 主查询：统计当前单位及其子级单位的人员调动记录\n" +
                        "SELECT \n" +
                        "    unit.c_unit_name,\n" +
                        "  999 AS c_call_up_type\n,"+
                        "    COUNT(*) AS total,\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 5 THEN 1 ELSE 0 END) AS draft, -- 草稿\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 1 THEN 1 ELSE 0 END) AS pending_review, -- 待审核\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 2 THEN 1 ELSE 0 END) AS reviewed, -- 已审核\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 3 THEN 1 ELSE 0 END) AS rejected, -- 已驳回\n" +
                        "    SUM(CASE WHEN transferout.c_audit_status = 4 THEN 1 ELSE 0 END) AS cancelled -- 已取消\n" +
                        "FROM \n" +
                        "    t_personnel_changes AS transferout\n" +
                        "INNER JOIN \n" +
                        "    t_unit AS unit \n" +
                        "    ON unit.unitid = transferout.c_the_unit_of_transfer\n" +
                        "    AND unit.isdeleted = 0\n" +
                        "WHERE \n" +
                        "    transferout.isdeleted = 0\n" +
                        "%s\n"+
                        "%s\n" + //selectUnitIdFilterSql
                        "%s\n" + // timeFilterSql
                        "GROUP BY \n" +
                        "    unit.c_unit_name\n" +
                        "LIMIT %d OFFSET %d;",
                authorityUnitIdCTEFilterSql,
                selectUnitIdFilterSql,
                authorityUnitIdilterSql,
                timeFilterSql,
                pageSize,
                offset
        );
    }

    /**
     * 统计调入单位总条数
     * @param authorityUnitId
     * @param selectUnitId
     * @param startDate
     * @param endDate
     * @return
     */
    private String personnelChangesCountSql(String authorityUnitId, String selectUnitId, Date startDate, Date endDate) {
        // 构建单位筛选条件
        String selectUnitIdFilterSql = "";
        String authorityUnitIdCTEFilterSql = "";
        String authorityUnitIdilterSql="";
        if (StringUtils.isNotBlank(selectUnitId)) {
            selectUnitIdFilterSql = String.format(" AND transferout.c_the_unit_of_transfer = '%s' ", selectUnitId);
        } else {
            authorityUnitIdilterSql= " AND transferout.c_the_unit_of_transfer IN (SELECT unitid FROM unit_hierarchy) ";
            authorityUnitIdCTEFilterSql = String.format(
                    " WITH RECURSIVE unit_hierarchy AS (\n" +
                            "    SELECT \n" +
                            "        unitid,\n" +
                            "        c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit\n" +
                            "    WHERE \n" +
                            "        unitid = '%s'\n" +
                            "        AND isdeleted = 0\n" +
                            "\n" +
                            "    UNION ALL\n" +
                            "\n" +
                            "    -- 递归查询子级单位\n" +
                            "    SELECT \n" +
                            "        u.unitid,\n" +
                            "        u.c_parent_id\n" +
                            "    FROM \n" +
                            "        t_unit u\n" +
                            "    INNER JOIN \n" +
                            "        unit_hierarchy h \n" +
                            "        ON u.c_parent_id = h.unitid  \n" +
                            "    WHERE \n" +
                            "        u.isdeleted = 0\n" +
                            ")\n", authorityUnitId);
        }

        // 构建时间筛选条件
        String timeFilterSql = "";
        if (startDate != null && endDate != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            timeFilterSql = String.format(" AND transferout.createdon BETWEEN '%s' and '%s' ", sdf.format(startDate), sdf.format(endDate));
        }

        return String.format(
                "%s\n" +
                        "SELECT COUNT(*) AS total_count FROM (\n" +
                        "    SELECT 1\n" +
                        "    FROM t_personnel_changes AS transferout\n" +
                        "    INNER JOIN t_unit AS unit ON unit.unitid = transferout.c_the_unit_of_transfer AND unit.isdeleted = 0\n" +
                        "    WHERE transferout.isdeleted = 0\n" +
                        "    %s %s\n" + // authorityUnitIdilterSql 和 selectUnitIdFilterSql
                        "%s\n" + // timeFilterSql
                        "    GROUP BY unit.c_unit_name\n" +
                        ") AS subquery;",
                authorityUnitIdCTEFilterSql,
                authorityUnitIdilterSql,
                selectUnitIdFilterSql,
                timeFilterSql
        );
    }

}
