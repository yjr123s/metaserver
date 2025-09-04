package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/funds/management")
public class FundsController {

    //导包
    @Autowired
    private CrudService crudService;

    //接口一查询年度剩余金额

    /**
     *
     * @param date 日期
     * @return  实体类
     */
    @GetMapping("/select")
    public ResponseBean<List<Map<String, Object>>> select(String date) {
        String filter = String.format("fund_year = '%s' and fund_status=1 ",date);
        List<EntityRecord> clothingFunds = crudService.queryListRecord(
                "Clothing_funds_dept",
                filter,
                null, null, null, null
        );
        List<Map<String, Object>> clothingFundsDepts = new ArrayList<>();
        for (EntityRecord clothingFund : clothingFunds){
            Map<String, Object> map = new HashMap<>();
            map.put("unit_id",clothingFund.getFieldValue("unit_id"));
            EntityRecord entityRecord = crudService.queryById(clothingFund.getFieldValue("unit_id"));
            map.put("unit_name", ObjectUtil.isNotEmpty(entityRecord.getFieldValue("unit_name"))?entityRecord.getFieldValue("unit_name"):"");
            map.put("amount",clothingFund.getFieldValue("amount"));
            clothingFundsDepts.add(map);
        }
        return ResponseHelper.ok(clothingFundsDepts);
    }


    //接口二接收传入的id将其转入选中年度，，清零，转入装出


    @GetMapping("/clear")
    public ResponseBean<Boolean> clear(String dateOut, String dateIn) {
        // 设置过滤条件 起始年份
        String filter = String.format("fund_year = '%s'", dateOut);
        // 查询数据 起始年份
        List<EntityRecord> clothingFunds = crudService.queryListRecord(
                "Clothing_funds_dept",
                filter,
                null, null, null, null
        );
        // 处理数据
        for (EntityRecord clothingFund : clothingFunds) {
            // 起始年份 金额
            BigDecimal amount = clothingFund.getFieldValue("amount");
            if (amount.compareTo(BigDecimal.ZERO) <= 0){
                continue;
            }
            // 单位
            ID unit_id = clothingFund.getFieldValue("unit_id");
            // 结束年份 单位
            String filter1 = String.format("fund_year = '%s' and unit_id = '%s'", dateIn, unit_id);
            List<EntityRecord> clothingFunds1 = crudService.queryListRecord(
                    "Clothing_funds_dept",
                    filter1,
                    null, null, null, null
            );
            ID id=new ID();
            if (ObjectUtil.isNotEmpty(clothingFunds1)) {
                EntityRecord clothingFundsDept = clothingFunds1.get(0);
                BigDecimal amount1 = clothingFundsDept.getFieldValue("amount");
                clothingFundsDept.setFieldValue("amount", amount1.add(amount));
                EntityRecord update = crudService.update(clothingFundsDept);
                id=update.id();
            } else {
                EntityRecord record = crudService.newRecord("Clothing_funds_dept");
                record.setFieldValue("fund_year", dateIn);
                record.setFieldValue("unit_id", unit_id);
                record.setFieldValue("start_amount", amount);
                record.setFieldValue("amount", amount);
                record.setFieldValue("fund_status", 1);
                id = crudService.create(record);
            }
            clothingFund.setFieldValue("amount", BigDecimal.ZERO);
            clothingFund.setFieldValue("fund_status", 2);
            crudService.update(clothingFund);

            moums(4, unit_id, amount, id);
            moums(3, unit_id, amount, id);
        }
        return ResponseHelper.ok();
    }
    /***
     * 记录
     */

    public void moums(int type, ID unit_id, BigDecimal amount, ID  id) {
        EntityRecord entityRecord = crudService.newRecord("Clothing_funds_management");
        entityRecord.setFieldValue("fund_type", type);
        entityRecord.setFieldValue("fund_date", new Date());
        entityRecord.setFieldValue("fund_year", id.getId());
        entityRecord.setFieldValue("fund_status", 1);
        entityRecord.setFieldValue("unit_id", unit_id);
        entityRecord.setFieldValue("amount", amount);
        crudService.create(entityRecord);
    }

    /**
     *
     * 查询年度资金明细
     * @param date
     * @return
     */
    @GetMapping("/yearFundDetailedStatistics")
    public ResponseBean<List<Map<String, Object>>> yearFundDetailedStatistics(String date){
        String fundsDeptSql = "select c_start_amount as amount,\n" +
                "       c_fund_year as fund_year,\n" +
                "       clothing_funds_deptid as id\n" +
                "from t_clothing_funds_dept\n" +
                "where isdeleted = 0 and c_fund_year = '"+date+"'";

        List<Map<String, Object>> fundsDeptResult = crudService.queryListBySql(fundsDeptSql);

        if (CollUtil.isEmpty(fundsDeptResult)) {
            return ResponseHelper.ok();
        }

        // 计算初始总金额（修复BigDecimal累加问题）
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<String> idList = new ArrayList<>();
        for (Map<String, Object> map : fundsDeptResult) {
            if (map.get("id") == null || map.get("amount") == null) continue;
            String id = map.get("id").toString();
            BigDecimal amount = new BigDecimal(map.get("amount").toString());
            totalAmount = totalAmount.add(amount); // 注意：BigDecimal是不可变的，需要重新赋值
            idList.add(id);
        }

        String ids = String.join("','", idList);

        String fundsManagementSql = "select\n" +
                "    to_char(c_fund_date, 'YYYY-MM') as fund_month,  -- 转换为“年-月”格式\n" +
                "    sum(c_amount) as total_amount                   -- 当月总金额\n" +
                "from t_clothing_funds_management\n" +
                "where isdeleted = 0\n" +
                "  and c_fund_type = %s\n" +
                "  and c_fund_year in ('"+ids+"')\n" +
                "group by fund_month  -- 按“年-月”分组\n" +
                "order by fund_month  -- 按月份排序";

        // 查询一年内每个月的支出 (c_fund_type=2)
        List<Map<String, Object>> expensesList = crudService.queryListBySql(String.format(fundsManagementSql, 2));
        // 查询一年内每个月的收入 (c_fund_type=1)
        List<Map<String, Object>> incomeList = crudService.queryListBySql(String.format(fundsManagementSql, 1));

        // 将支出和收入数据转换为Map便于处理 (月份 -> 金额)
        Map<String, BigDecimal> expenseMap = new HashMap<>();
        for (Map<String, Object> map : expensesList) {
            String month = map.get("fund_month").toString();
            BigDecimal amount = new BigDecimal(map.get("total_amount").toString());
            expenseMap.put(month, amount);
        }

        Map<String, BigDecimal> incomeMap = new HashMap<>();
        for (Map<String, Object> map : incomeList) {
            String month = map.get("fund_month").toString();
            BigDecimal amount = new BigDecimal(map.get("total_amount").toString());
            incomeMap.put(month, amount);
        }

        // 获取所有涉及的月份并排序
        Set<String> allMonths = new TreeSet<>(expenseMap.keySet());
        allMonths.addAll(incomeMap.keySet());

        List<Map<String, Object>> resultList = new ArrayList<>();
        BigDecimal carryOver = totalAmount; // 初始金额作为第一个月的月初金额

        for (String month : allMonths) {
            Map<String, Object> resultMap = new HashMap<>();

            // 月份
            resultMap.put("month", month);

            // 月初金额（上月结余）
            resultMap.put("monthStartAmount", carryOver);

            // 月支出
            BigDecimal expense = expenseMap.getOrDefault(month, BigDecimal.ZERO);
            resultMap.put("monthExpense", expense);

            // 月收入
            BigDecimal income = incomeMap.getOrDefault(month, BigDecimal.ZERO);
            resultMap.put("monthIncome", income);

            // 计算当月结余 = 月初金额 + 月收入 - 月支出
            BigDecimal balance = carryOver.add(income).subtract(expense);
            resultMap.put("balance", balance);

            // 下月月初金额为当月结余
            carryOver = balance;

            resultList.add(resultMap);
        }

        return ResponseHelper.ok(resultList);
    }

}
