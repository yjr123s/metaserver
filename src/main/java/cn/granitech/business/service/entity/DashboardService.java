package cn.granitech.business.service.entity;

import cn.granitech.business.service.*;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 仪表盘自定义查询
 * @Author: Xing ShenDa
 * @Date: 2025/04/24
 * @Version: 1.0.1
 * TODO: 1.系统数据为PostgreSQL,在写SQL时记得更换语法
 * TODO: 2.各种负责的功能需要添加注释信息,方法注释请添加 @Description @Author @Date @lastModifiedDate 等信息
 */
@Service
public class DashboardService extends BaseService {

    /**
     * 持久层管理器，可以从中获取元数据信息和数据存取接口
     */
    @Autowired
    PersistenceManager pm;

    /**
     * 数据操作service,用于操作实体数据
     */
    @Autowired
    CrudService crudService;

    /**
     * 用户服务
     */
    @Resource
    UserService userService;

    /**
     * 部门服务
     */
    @Resource
    DepartmentService departmentService;

    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Autowired
    CallerContext callerContext;

    /**
     * 获取系统配置
     */
    @Autowired
    SystemSetting systemSetting;

    /**
     * 用于发送消息
     */
    @Autowired
    NotificationService notificationService;



    // 日期格式化
    private final static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");




    /**
     * @Description: 食堂顶部统计[本月采购金额、本月采购需求、本月采购数量、供应商总数、本月消费金额]
     * @Author: Xing ShenDa
     * @Date: 2025/04/24
     * @lastModifiedDate: 2025/04/24
     * @Version: 1.0.1
     * @return List<Map<String, Object>>
     */
    public List<Map<String, Object>> getCanteenTopStatistics() {
        // 定义返回数据
        List<Map<String, Object>> ret_list = new ArrayList<>();
        // 以下为本月采购金额统计相关内容
        // 定义查询采购金额的基础SQL语句
        String purchaseSumSql = "SELECT sum(c_total_price) as total_price\n" +
                "FROM t_Canteen_purchase_order_head\n" +
                "WHERE isdeleted = 0  AND approvalstatus = 3 ";
        // 拼接查询条件(本月)
        String thisMonthPurchaseSumSql = purchaseSumSql + "\n" +
                "AND EXTRACT(YEAR FROM c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "AND EXTRACT(MONTH FROM c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询本月采购金额
        Map<String, Object> thisMonthPurchaseSumMap = super.queryMapBySql(thisMonthPurchaseSumSql);
        // 获取本月采购金额 (如果为空则默认为0)
        BigDecimal thisMonthPurchaseSum = ObjectUtil.isEmpty(thisMonthPurchaseSumMap.get("total_price")) ? BigDecimal.ZERO : new BigDecimal(thisMonthPurchaseSumMap.get("total_price").toString());
        // 拼接查询条件(去年当前月份)
        String lastYearThisMonthPurchaseSumSql =  purchaseSumSql + "\n" +
                "AND EXTRACT(YEAR FROM c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE) - 1 \n" +
                "AND EXTRACT(MONTH FROM c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询去年当前月份采购金额
        Map<String, Object> lastYearThisMonthPurchaseSumMap = super.queryMapBySql(lastYearThisMonthPurchaseSumSql);
        // 获取本月采购金额 (如果为空则默认为0)
        BigDecimal lastYearThisMonthPurchaseSum = ObjectUtil.isEmpty(lastYearThisMonthPurchaseSumMap.get("total_price")) ? BigDecimal.ZERO : new BigDecimal(lastYearThisMonthPurchaseSumMap.get("total_price").toString());
        // 定义比去年当前月份采购金额是否增长 true:增长 false:未增长(下降,持平)
        boolean isIncrease = thisMonthPurchaseSum.compareTo(lastYearThisMonthPurchaseSum) > 0;
        // 定义采购金额差值,初始化为0
        BigDecimal trendValue = BigDecimal.ZERO;
        // 计算比去年当前月份采购金额差值
        if (isIncrease) {
            trendValue = thisMonthPurchaseSum.subtract(lastYearThisMonthPurchaseSum); // 增长
        } else {
            trendValue = lastYearThisMonthPurchaseSum.subtract(thisMonthPurchaseSum); // 下降,持平
        }
        // 添加本月采购金额相关数据
        Map<String, Object> thisMonthPurchaseSumMapRet = new HashMap<>();
        thisMonthPurchaseSumMapRet.put("title", "本月采购金额");
        thisMonthPurchaseSumMapRet.put("value", thisMonthPurchaseSum); // 本月采购金额
        thisMonthPurchaseSumMapRet.put("trendValue", trendValue); // 比去年当前月份采购金额差值
        thisMonthPurchaseSumMapRet.put("isIncrease", isIncrease); // true:增长 false:未增长(下降,持平)
        ret_list.add(thisMonthPurchaseSumMapRet);

        // 以下为本月采购需求统计相关内容
        // 定义查询采购需求的基础SQL语句
        String purchaseDemandSql = "SELECT count(*) as countNum \n" +
                "FROM t_Canteen_purchase_requi_head\n" +
                "WHERE isdeleted = 0  AND approvalstatus = 3 ";
        // 拼接查询条件(本月)
        String thisMonthPurchaseDemandSql = purchaseDemandSql + "\n" +
                "AND EXTRACT(YEAR FROM c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "AND EXTRACT(MONTH FROM c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询本月采购需求
        Map<String, Object> thisMonthPurchaseDemandMap = super.queryMapBySql(thisMonthPurchaseDemandSql);
        // 获取本月采购需求 (如果为空则默认为0)
        Integer thisMonthPurchaseDemand = ObjectUtil.isEmpty(thisMonthPurchaseDemandMap.get("countNum"))? 0 : Integer.valueOf(thisMonthPurchaseDemandMap.get("countNum").toString());
        // 拼接查询条件(去年当前月份)
        String lastYearThisMonthPurchaseDemandSql =  purchaseDemandSql + "\n" +
                "AND EXTRACT(YEAR FROM c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE) - 1 \n" +
                "AND EXTRACT(MONTH FROM c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询去年当前月份采购需求
        Map<String, Object> lastYearThisMonthPurchaseDemandMap = super.queryMapBySql(lastYearThisMonthPurchaseDemandSql);
        // 获取本月采购需求 (如果为空则默认为0)
        Integer lastYearThisMonthPurchaseDemand = ObjectUtil.isEmpty(lastYearThisMonthPurchaseDemandMap.get("countNum"))?  0 : Integer.valueOf(lastYearThisMonthPurchaseDemandMap.get("countNum").toString());
        // 定义比去年当前月份采购需求是否增长 true:增长 false:未增长(下降,持平)
        boolean isIncreasePurchaseDemand = thisMonthPurchaseDemand.compareTo(lastYearThisMonthPurchaseDemand) > 0;
        // 定义采购需求差值,初始化为0
        Integer trendValuePurchaseDemand = 0;
        // 计算比去年当前月份采购需求差值
        if (isIncreasePurchaseDemand) {
            trendValuePurchaseDemand = thisMonthPurchaseDemand - lastYearThisMonthPurchaseDemand; // 增长
        } else {
            trendValuePurchaseDemand = lastYearThisMonthPurchaseDemand - thisMonthPurchaseDemand; // 下降,持平
        }
        // 添加本月采购需求相关数据
        Map<String, Object> thisMonthPurchaseDemandMapRet = new HashMap<>();
        thisMonthPurchaseDemandMapRet.put("title", "本月采购需求");
        thisMonthPurchaseDemandMapRet.put("value", thisMonthPurchaseDemand); // 本月采购需求
        thisMonthPurchaseDemandMapRet.put("trendValue", trendValuePurchaseDemand); // 比去年当前月份采购需求差值
        thisMonthPurchaseDemandMapRet.put("isIncrease", isIncreasePurchaseDemand); // true:增长 false:未增长(下降,持平)
        ret_list.add(thisMonthPurchaseDemandMapRet);

        // 以下为本月采购数量统计相关内容
        // 定义查询采购数量的基础SQL语句
        String purchaseNumSql = "SELECT sum(i.c_oper_number) as oper_number\n" +
                "FROM t_Canteen_purchase_order_head as h\n" +
                "left join t_canteen_purchase_order_item as i on h.canteen_purchase_order_headid = i.mdcanteen_purchase_order_headid  \n" +
                "WHERE h.isdeleted = 0 AND i.isdeleted = 0 AND h.approvalstatus = 3 ";
        // 拼接查询条件(本月)
        String thisMonthPurchaseNumSql = purchaseNumSql + "\n" +
                "AND EXTRACT(YEAR FROM h.c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "AND EXTRACT(MONTH FROM h.c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询本月采购数量
        Map<String, Object> thisMonthPurchaseNumMap = super.queryMapBySql(thisMonthPurchaseNumSql);
        // 获取本月采购数量 (如果为空则默认为0)
        BigDecimal thisMonthPurchaseNum = ObjectUtil.isEmpty(thisMonthPurchaseNumMap.get("oper_number"))? BigDecimal.ZERO : new BigDecimal(thisMonthPurchaseNumMap.get("oper_number").toString());
        // 拼接查询条件(去年当前月份)
        String lastYearThisMonthPurchaseNumSql =  purchaseNumSql + "\n" +
                "AND EXTRACT(YEAR FROM h.c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE) - 1 \n" +
                "AND EXTRACT(MONTH FROM h.c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询去年当前月份采购数量
        Map<String, Object> lastYearThisMonthPurchaseNumMap = super.queryMapBySql(lastYearThisMonthPurchaseNumSql);
        // 获取本月采购数量 (如果为空则默认为0)
        BigDecimal lastYearThisMonthPurchaseNum = ObjectUtil.isEmpty(lastYearThisMonthPurchaseNumMap.get("oper_number"))? BigDecimal.ZERO : new BigDecimal(lastYearThisMonthPurchaseNumMap.get("oper_number").toString());
        // 定义比去年当前月份采购数量是否增长 true:增长 false:未增长(下降,持平)
        boolean isIncreasePurchaseNum = thisMonthPurchaseNum.compareTo(lastYearThisMonthPurchaseNum) > 0;
        // 定义采购数量差值,初始化为0
        BigDecimal trendValuePurchaseNum = BigDecimal.ZERO;
        // 计算比去年当前月份采购数量差值
        if (isIncreasePurchaseNum) {
            trendValuePurchaseNum = thisMonthPurchaseNum.subtract(lastYearThisMonthPurchaseNum); // 增长
        } else {
            trendValuePurchaseNum = lastYearThisMonthPurchaseNum.subtract(thisMonthPurchaseNum); // 下降,持平
        }
        // 添加本月采购数量相关数据
        Map<String, Object> thisMonthPurchaseNumMapRet = new HashMap<>();
        thisMonthPurchaseNumMapRet.put("title", "本月采购数量");
        thisMonthPurchaseNumMapRet.put("value", thisMonthPurchaseNum); // 本月采购数量
        thisMonthPurchaseNumMapRet.put("trendValue", trendValuePurchaseNum); // 比去年当前月份采购数量差值
        thisMonthPurchaseNumMapRet.put("isIncrease", isIncreasePurchaseNum); // true:增长 false:未增长(下降,持平)
        ret_list.add(thisMonthPurchaseNumMapRet);

        // 以下为供应商总数统计相关内容
        // 定义查询供应商总数的基础SQL语句
        String supplierNumSql = "SELECT count(*) as countNum \n" +
                "FROM t_Canteen_supplier \n" +
                "WHERE isdeleted = 0 ";
        // 查询供应商总数
        Map<String, Object> supplierNumMap = super.queryMapBySql(supplierNumSql);
        // 获取供应商总数 (如果为空则默认为0)
        Integer supplierNum = ObjectUtil.isEmpty(supplierNumMap.get("countNum"))? 0 : Integer.valueOf(supplierNumMap.get("countNum").toString());
        // 定义去年供应商总数条件
        String lastYearSupplierNumSql = supplierNumSql + "\n" +
                "AND EXTRACT(YEAR FROM createdon) = EXTRACT(YEAR FROM CURRENT_DATE) - 1 \n" +
                "AND EXTRACT(MONTH FROM createdon) = EXTRACT(MONTH FROM CURRENT_DATE)";
        // 查询去年供应商总数
        Map<String, Object> lastYearSupplierNumMap = super.queryMapBySql(lastYearSupplierNumSql);
        // 获取去年供应商总数 (如果为空则默认为0)
        Integer lastYearSupplierNum = ObjectUtil.isEmpty(lastYearSupplierNumMap.get("countNum"))? 0 : Integer.valueOf(lastYearSupplierNumMap.get("countNum").toString());
        // 定义比去年供应商总数是否增长 true:增长 false:未增长(下降,持平)
        boolean isIncreaseSupplierNum = supplierNum.compareTo(lastYearSupplierNum) > 0;
        // 定义供应商总数差值,初始化为0
        Integer trendValueSupplierNum = 0;
        // 计算比去年供应商总数差值
        if (isIncreaseSupplierNum) {
            trendValueSupplierNum = supplierNum - lastYearSupplierNum; // 增长
        } else {
            trendValueSupplierNum = lastYearSupplierNum - supplierNum; // 下降,持平
        }
        // 添加供应商总数相关数据
        Map<String, Object> supplierNumMapRet = new HashMap<>();
        supplierNumMapRet.put("title", "供应商总数");
        supplierNumMapRet.put("value", supplierNum); // 供应商总数
        supplierNumMapRet.put("trendValue", trendValueSupplierNum); // 比去年供应商总数差值
        supplierNumMapRet.put("isIncrease", isIncreaseSupplierNum); // true:增长 false:未增长(下降,持平)
        ret_list.add(supplierNumMapRet);

        return ret_list;
    }


    /**
     * @Description: 食堂顶部统计[本月食材采购数量排名统计]
     * @Author: Xing ShenDa
     * @Date: 2025/04/24
     * @lastModifiedDate: 2025/04/24
     * @Version: 1.0.1
     * @return Map<String, Object>
     */
    public Map<String, Object> getCanteenPurchaseQuantityRanking() {
        // 定义查询SQL
        String sql = "SELECT \n" +
                "\tm.c_material_name as materialName, \n" +
                "\tsum(i.c_oper_number) as operNumber\n" +
                "FROM t_Canteen_purchase_order_head as h\n" +
                "left join t_canteen_purchase_order_item as i on h.canteen_purchase_order_headid = i.mdcanteen_purchase_order_headid \n" +
                "left join t_canteen_material as m on i.c_select_material = m.canteen_materialid \n" +
                "WHERE h.isdeleted = 0 AND i.isdeleted = 0 AND m.isdeleted = 0 AND h.approvalstatus = 3 \n" +
                "AND EXTRACT(YEAR FROM h.c_oper_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "AND EXTRACT(MONTH FROM h.c_oper_time) = EXTRACT(MONTH FROM CURRENT_DATE) \n" +
                "GROUP BY\n" +
                "  m.c_material_name \n" +
                "ORDER BY\n" +
                "  operNumber ASC \n" +
                "LIMIT 20";
        // 查询本月食材采购数量排名统计
        List<Map<String, Object>> ret_list = super.queryListBySql(sql);
        // 定义返回结果
        Map<String, Object> resultMap =  new HashMap<>();
        // 定义X轴数据
        List<String> xAxis = ret_list.stream().map(it -> String.valueOf(it.get("materialName"))).collect(Collectors.toList());
        resultMap.put("xAxis", xAxis);
        // 定义Y轴数据
        List<String> yAxis = new ArrayList<>();
        yAxis.add("采购数量");
        resultMap.put("yAxis", yAxis);
        // 定义Y轴数据
        List<BigDecimal> operNumberList = ret_list.stream().map(it -> BigDecimal.valueOf(Double.valueOf(String.valueOf(it.get("operNumber"))))).collect(Collectors.toList());
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "采购数量");
        seriesMap.put("data", operNumberList);
        series.add(seriesMap);
        resultMap.put("series", series);
        return resultMap;
    }


    /**
     * @Description: 食堂顶部统计[采购额月增长趋势]
     * @Author: Xing ShenDa
     * @Date: 2025/04/24
     * @lastModifiedDate: 2025/04/24
     * @Version: 1.0.1
     * @return Map<String, Object>
     */
    public Map<String, Object> getCanteenPurchaseAmountTrend() {
        // 定义查询SQL
        String sql = "SELECT \n" +
                "\th.c_oper_time::date as operTime, \n" +
                "\tsum(h.c_total_price) as totalPrice\n" +
                "FROM t_Canteen_purchase_order_head as h\n" +
                "WHERE h.isdeleted = 0  AND h.approvalstatus = 3  \n" +
                "AND h.c_oper_time >= '%s'::date\n" +
                "AND h.c_oper_time <= ('%s'::date + INTERVAL '1 month - 1 day')\n" +
                "GROUP BY\n" +
                "  h.c_oper_time::date";
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 格式化当前日期为"yyyy-MM"格式
        String currentMonth = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // 获取12个月区间中的最早月份
        String lastMonth = getLastMonthOfRange();
        // 查询本月食材采购数量排名统计
        List<Map<String, Object>> ret_list = super.queryListBySql(String.format(sql, lastMonth + "-01" , currentMonth + "-01"));
        // 定义返回结果
        Map<String, Object> resultMap =  new HashMap<>();
        // 获取当前及过去11个月的月份集合（共12个月）
        List<String> months = getLast12Months();
        // 定义X轴数据
        resultMap.put("xAxis", months);
        // 定义Y轴数据
        List<String> yAxis = new ArrayList<>();
        yAxis.add("采购数量");
        resultMap.put("yAxis", yAxis);
        // 定义Y轴数据
        List<BigDecimal> data = new ArrayList<>();
        for (String month : months) {
            BigDecimal operNumber = BigDecimal.ZERO; // 默认值为0
            for (Map<String, Object> item : ret_list) {
                String operTime = dateFormat.format(item.get("operTime"));
                if (month.equals(operTime)) {
                    operNumber = BigDecimal.valueOf(Double.valueOf(String.valueOf(item.get("totalPrice"))));
                    break;
                }
            }
            data.add(operNumber);
        }
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "采购数量");
        seriesMap.put("data", data);
        series.add(seriesMap);
        resultMap.put("series", series);
        return resultMap;
    }


    /**
     * 获取当前及过去11个月的月份集合（共12个月）
     * @return 格式示例：['2024-05','2024-06'...'2025-04']
     */
    private List<String> getLast12Months() {
        List<String> months = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();
        for (int i = 0; i < 12; i++) {
            LocalDate date = currentDate.minusMonths(i);
            months.add(date.format(DateTimeFormatter.ofPattern("yyyy-MM")));
        }
        Collections.reverse(months); // 反转顺序
        return months;
    }

    /**
     * 获取12个月区间中的最早月份
     * @return 示例：'2024-05'（当当前月为2025-04时）
     */
    private String getLastMonthOfRange() {
        // 修改为获取第一个元素（原逻辑获取的是反转前的最后元素）
        List<String> months = getLast12Months();
        return months.isEmpty() ? null : months.get(0);
    }




    /**
     * @return List<Map < String, Object>>
     * @Description: 装备顶部统计[本月采购金额、本月采购需求、本月采购数量、供应商总数、本月消费金额]
     * @Author: liding
     * @Date: 2025/04/27
     * @lastModifiedDate: 2025/04/27
     * @Version: 1.0.1
     */
    public List<Map<String, Object>> getEquipStatistics() {
        List<Map<String, Object>> list = new ArrayList<>();

        //装备配置申请
        String thisMonthCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_procurement_request \n" +
                "WHERE\n" +
                "  c_request_date >= DATE_TRUNC('month', CURRENT_DATE)\n" +
                "  AND c_request_date < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_request_status = 3";
        //本月采购单数
        Map<String, Object> thisMonthMap = crudService.queryMapBySql(thisMonthCountSql);
        String lastYearThisMonth = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_procurement_request \n" +
                "WHERE\n" +
                "  c_request_date >= DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 year'\n" +
                "  AND c_request_date < DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_request_status = 3";
        //去年本月采购单数
        Map<String, Object> lastYearThisMonthMap = crudService.queryMapBySql(lastYearThisMonth);
        Integer thisMonthCount = ObjectUtil.isNotEmpty(thisMonthMap.get("count")) ? Integer.parseInt(thisMonthMap.get("count").toString()) : 0;
        Integer lastYearThisMonthCount = ObjectUtil.isNotEmpty(lastYearThisMonthMap.get("count")) ? Integer.parseInt(lastYearThisMonthMap.get("count").toString()) : 0;
        boolean requestIsIncrease = thisMonthCount > lastYearThisMonthCount;
        Integer requestTrendValue;
        if (requestIsIncrease) {
            requestTrendValue = thisMonthCount - lastYearThisMonthCount;
        } else {
            requestTrendValue = lastYearThisMonthCount - thisMonthCount;
        }
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("title", "装备配置申请");
        requestMap.put("value", thisMonthCount);//本月数量
        requestMap.put("trendValue", requestTrendValue);//较去年本月
        requestMap.put("isIncrease", requestIsIncrease);//是否增长 b
        list.add(requestMap);

        //装配配置申请金额
        String thisMonthPriceSql = "SELECT\n" +
                "  SUM(c_total_amount)\n" +
                "FROM\n" +
                "  t_equip_procurement_request \n" +
                "WHERE\n" +
                "  c_request_date >= DATE_TRUNC('month', CURRENT_DATE)\n" +
                "  AND c_request_date < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month '\n" +
                "  AND c_request_status = 3";
        Map<String, Object> thisMonthPriceMap = crudService.queryMapBySql(thisMonthPriceSql);
        BigDecimal thisMonthPrice =
                ObjectUtil.isEmpty(thisMonthPriceMap.get("sum")) ? BigDecimal.ZERO : new BigDecimal(thisMonthPriceMap.get("sum").toString());
        String lastYearThisMonthPriceSql = "\n" +
                "SELECT\n" +
                "  SUM(c_total_amount)\n" +
                "FROM\n" +
                "  t_equip_procurement_request \n" +
                "WHERE\n" +
                "  c_request_date >= DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 year'\n" +
                "  AND c_request_date < DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_request_status = 3";
        Map<String, Object> lastYearThisMonthPriceMap = crudService.queryMapBySql(lastYearThisMonthPriceSql);
        BigDecimal lastYearThisMonthPrice =
                ObjectUtil.isEmpty(lastYearThisMonthPriceMap.get("sum")) ? BigDecimal.ZERO : new BigDecimal(lastYearThisMonthPriceMap.get("sum").toString());
        boolean priceIsIncrease = thisMonthPrice.compareTo(lastYearThisMonthPrice) > 0;
        BigDecimal priceTrendValue = BigDecimal.ZERO;
        if (priceIsIncrease) {
            priceTrendValue = thisMonthPrice.subtract(lastYearThisMonthPrice);
        } else {
            priceTrendValue = lastYearThisMonthPrice.subtract(thisMonthPrice);
        }
        Map<String, Object> priceMap = new HashMap<>();
        priceMap.put("title", "本月采购金额");
        priceMap.put("value", thisMonthPrice);//本月数量
        priceMap.put("trendValue", priceTrendValue);//较去年本月
        priceMap.put("isIncrease", priceIsIncrease);//是否增长 b
        list.add(priceMap);

        //本月供应商数量
        String thisMonthSupplierCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_supplier \n" +
                "WHERE\n" +
                "  createdOn >= DATE_TRUNC('month', CURRENT_DATE)\n" +
                "  AND createdOn < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> thisMonthSupplierCountMap = crudService.queryMapBySql(thisMonthSupplierCountSql);
        Integer thisMonthSupplierCount = ObjectUtil.isNotEmpty(thisMonthSupplierCountMap.get("count")) ? Integer.parseInt(thisMonthSupplierCountMap.get("count").toString()) : 0;
        String lastYearThisMonthSupplierCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_supplier \n" +
                "WHERE\n" +
                "  createdOn >= DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 year'\n" +
                "  AND createdOn < DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> lastYearThisMonthSupplierCountMap = crudService.queryMapBySql(lastYearThisMonthSupplierCountSql);
        Integer lastYearThisMonthSupplierCount =
                ObjectUtil.isNotEmpty(lastYearThisMonthSupplierCountMap.get("count")) ? Integer.parseInt(lastYearThisMonthSupplierCountMap.get("count").toString()) : 0;
        boolean supplierIsIncrease = thisMonthSupplierCount > lastYearThisMonthSupplierCount;
        Integer supplierTrendValue;
        if (supplierIsIncrease) {
            supplierTrendValue = thisMonthSupplierCount - lastYearThisMonthSupplierCount;
        } else {
            supplierTrendValue = lastYearThisMonthSupplierCount - thisMonthSupplierCount;
        }
        Map<String ,Object> supplierMap = new HashMap<>();
        supplierMap.put("title", "供应商数量");
        supplierMap.put("value", thisMonthSupplierCount);//本月数量
        supplierMap.put("trendValue", supplierTrendValue);//较去年本月
        supplierMap.put("isIncrease", supplierIsIncrease);//是否增长 b
        list.add(supplierMap);


        //本月装备处置数量
        String thisMonthDisposalCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_disposal \n" +
                "WHERE\n" +
                "  c_disposal_date >= DATE_TRUNC('month', CURRENT_DATE)\n" +
                "  AND c_disposal_date < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_state = 2";
        Map<String, Object> thisMonthDisposalCountMap = crudService.queryMapBySql(thisMonthDisposalCountSql);
        Integer thisMonthDisposalCount = ObjectUtil.isNotEmpty(thisMonthDisposalCountMap.get("count")) ? Integer.parseInt(thisMonthDisposalCountMap.get("count").toString()) : 0;
        String lastYearThisMonthDisposalCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_disposal \n" +
                "WHERE\n" +
                "  c_disposal_date >= DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 year'\n" +
                "  AND c_disposal_date < DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_state = 2\n";
        Map<String, Object> lastYearThisMonthDisposalCountMap = crudService.queryMapBySql(lastYearThisMonthDisposalCountSql);
        Integer lastYearThisMonthDisposalCount =
                ObjectUtil.isNotEmpty(lastYearThisMonthDisposalCountMap.get("count")) ? Integer.parseInt(lastYearThisMonthDisposalCountMap.get("count").toString()) : 0;
        boolean disposalIsIncrease = thisMonthDisposalCount > lastYearThisMonthDisposalCount;
        Integer disposalTrendValue;
        if (disposalIsIncrease) {
            disposalTrendValue = thisMonthDisposalCount - lastYearThisMonthDisposalCount;
        } else {
            disposalTrendValue = lastYearThisMonthDisposalCount - thisMonthDisposalCount;
        }
        Map<String ,Object> disposalrMap = new HashMap<>();
        disposalrMap.put("title", "装备处置");
        disposalrMap.put("value", thisMonthDisposalCount);//本月数量
        disposalrMap.put("trendValue", disposalTrendValue);//较去年本月
        disposalrMap.put("isIncrease", disposalIsIncrease);//是否增长 b
        list.add(disposalrMap);



        //本月装备维修/维护数量
        String thisMonthRecordsCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_mr_records \n" +
                "WHERE\n" +
                "  lastapprovedon >= DATE_TRUNC('month', CURRENT_DATE)\n" +
                "  AND lastapprovedon < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_state = 3";
        Map<String, Object> thisMonthRecordsCountMap = crudService.queryMapBySql(thisMonthRecordsCountSql);
        Integer thisMonthRecordsCount = ObjectUtil.isNotEmpty(thisMonthRecordsCountMap.get("count")) ? Integer.parseInt(thisMonthRecordsCountMap.get("count").toString()) : 0;
        String lastYearThisMonthRecordsCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_mr_records \n" +
                "WHERE\n" +
                "  lastapprovedon >= DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 year'\n" +
                "  AND lastapprovedon < DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 month'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_state = 3\n";
        Map<String, Object> lastYearThisMonthRecordsCountMap = crudService.queryMapBySql(lastYearThisMonthRecordsCountSql);
        Integer lastYearThisMonthRecordsCount =
                ObjectUtil.isNotEmpty(lastYearThisMonthRecordsCountMap.get("count")) ? Integer.parseInt(lastYearThisMonthRecordsCountMap.get("count").toString()) : 0;
        boolean recordsIsIncrease = thisMonthRecordsCount > lastYearThisMonthRecordsCount;
        Integer recordsTrendValue;
        if (recordsIsIncrease) {
            recordsTrendValue = thisMonthRecordsCount - lastYearThisMonthRecordsCount;
        } else {
            recordsTrendValue = lastYearThisMonthRecordsCount - thisMonthRecordsCount;
        }
        Map<String ,Object> recordsrMap = new HashMap<>();
        recordsrMap.put("title", "装备维修/维护");
        recordsrMap.put("value", thisMonthRecordsCount);//本月数量
        recordsrMap.put("trendValue", recordsTrendValue);//较去年本月
        recordsrMap.put("isIncrease", recordsIsIncrease);//是否增长
        list.add(recordsrMap);
        return list;

    }




    /**
     * @Description: 项目管理采购金额统计
     * @Author: jqp
     * @Date: 2025年4月27日17:11:26
     * @lastModifiedDate: 2025年4月27日17:11:29
     * @Version: 1.0.1
     * @return Map<String, Object>
     */
    public Map<String, Object> getProcProjectDateTotlePrice(){
        String querySQL = "select DATE_TRUNC('month', createdon)::date AS month,SUM(c_total_price) AS total_amount " +
                "FROM t_proc_project " +
                "WHERE createdon >= '%s'::date "+
                "AND createdon <= ('%s'::date + INTERVAL '1 month - 1 day') "+
                "AND isdeleted = 0 "+
                "GROUP BY DATE_TRUNC('month', createdon)";

        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 格式化当前日期为"yyyy-MM"格式
        String currentMonth = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // 获取12个月区间中的最早月份
        String lastMonth = getLastMonthOfRange();

        List<Map<String, Object>> ret_list = super.queryListBySql(String.format(querySQL, lastMonth + "-01" , currentMonth + "-01"));

        Map<String, Object> resultMap = new HashMap<>();

        // 获取当前及过去11个月的月份集合（共12个月）
        List<String> months = getLast12Months();
        // 定义X轴数据
        resultMap.put("xAxis", months);
        // 定义Y轴数据
        List<String> yAxis = new ArrayList<>();
        yAxis.add("采购金额");
        resultMap.put("yAxis", yAxis);

        // 定义Y轴数据
        List<BigDecimal> data = new ArrayList<>();
        for (String month : months) {
            BigDecimal operNumber = BigDecimal.ZERO; // 默认值为0
            for (Map<String, Object> item : ret_list) {
                String operTime = dateFormat.format(item.get("month"));
                if (month.equals(operTime)) {
                    operNumber = BigDecimal.valueOf(Double.valueOf(String.valueOf(item.get("total_amount"))));
                    break;
                }
            }
            data.add(operNumber);
        }

        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "采购金额");
        seriesMap.put("data", data);
        series.add(seriesMap);
        resultMap.put("series", series);
        return resultMap;
    }



    /**
     * @Description: 民警健康顶部统计[已体检人数、体检指标异常人数、本次体检完成率、基本健康指标异常人数、疾病患病情况统计]
     * @Author: gsq
     * @Date: 2025/05/08
     * @lastModifiedDate: 2025/05/08
     * @Version: 1.0.1
     * @return List<Map<String, Object>>
     */
    public List<Map<String, Object>> getHealthExaminationPerson() {
        // 定义返回数据
        List<Map<String, Object>> ret_list = new ArrayList<>();
        //已体检人数
        // --- 1. 基础SQL：统计已体检人数（关联批次、人员、结果表） ---
        String baseSql =
                "SELECT COUNT(DISTINCT r.c_user_id) AS exam_count " +
                        "FROM t_health_examination_batch b " +
                        "JOIN t_health_examination_batch_user bp ON b.health_examination_batchid = bp.mdhealth_examination_batchid " +
                        "JOIN t_health_examination_result r ON bp.mdhealth_examination_batchid = r.c_batch_id AND bp.c_user_id = r.c_user_id ";

        // --- 2. 查询本年度已体检人数（动态年份） ---
        String currentYearSql = baseSql +
                "WHERE " +
                "b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE) " +
                "AND r.c_user_id IS NOT NULL";  // 动态当前年
        Map<String, Object> currentYearData = super.queryMapBySql(currentYearSql);
        int currentYearCount = ObjectUtil.isEmpty(currentYearData.get("exam_count")) ? 0
                : Integer.parseInt(currentYearData.get("exam_count").toString());

        // --- 3. 查询上年度已体检人数（动态年份-1） ---
        String lastYearSql = baseSql +
                "WHERE " +
                "b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)-1 " +
                "AND r.c_user_id IS NOT NULL";  // 动态去年
        Map<String, Object> lastYearData = super.queryMapBySql(lastYearSql);
        int lastYearCount = ObjectUtil.isEmpty(lastYearData.get("exam_count")) ? 0
                : Integer.parseInt(lastYearData.get("exam_count").toString());
        // --- 4. 计算增长状态及差值 ---
        boolean isIncrease = currentYearCount > lastYearCount;
        int trendValue = isIncrease ? (currentYearCount - lastYearCount) : (lastYearCount - currentYearCount);
        // --- 5. 构建返回结构 ---
        Map<String, Object> result = new HashMap<>();
        result.put("title", "已体检人数");
        result.put("currentYear", currentYearCount);//今年体检人数
        result.put("lastYear", lastYearCount);//去年体检人数
        result.put("trendValue", trendValue);//差值
        result.put("isIncrease", isIncrease);//是否增长减少
        ret_list.add(result);


        // 体检指标异常人数
        String healthCheckSql="SELECT COUNT(*) AS countNum " +
                "FROM t_health_examination_result_info as h " +
                "JOIN t_health_examination_result r ON h.mdhealth_examination_resultid = r.health_examination_resultid " +
                "JOIN t_health_examination_batch b ON r.c_batch_id = b.health_examination_batchid " +
                "WHERE h.c_if_warn =1 ";
        // 构建今年统计SQL
        String currentYearSql1 = healthCheckSql +
                "AND b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)";
        Map<String, Object> currentYearMap = super.queryMapBySql(currentYearSql1);
        Integer currentYearCount1 = ObjectUtil.isEmpty(currentYearMap.get("countNum")) ? 0
                : Integer.valueOf(currentYearMap.get("countNum").toString());
        // 构建去年统计SQL
        String lastYearSql1 = healthCheckSql +
                "AND b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)-1";
        Map<String, Object> lastYearMap = super.queryMapBySql(lastYearSql1);
        Integer lastYearCount1 = ObjectUtil.isEmpty(lastYearMap.get("countNum")) ? 0
                : Integer.valueOf(lastYearMap.get("countNum").toString());
        // 构建差值及增长状态
        boolean isIncrease1 = currentYearCount1 > lastYearCount1;
        int trendValue1 = isIncrease1 ? (currentYearCount1 - lastYearCount1) : (lastYearCount1 - currentYearCount1);
        // 构建返回结构
        Map<String, Object> result1 = new HashMap<>();
        result1.put("title", "体检指标异常人数");
        result1.put("currentYear", currentYearCount1);//今年体检指标异常人数
        result1.put("lastYear", lastYearCount1);//去年体检指标异常人数
        result1.put("trendValue", trendValue1);//差值
        result1.put("isIncrease", isIncrease1);//是否增长减少
        ret_list.add(result1);


        //本次体检完成率
       // 计算今年参与体检的总人数
        String currentYearTotalUserSql = "SELECT COUNT(DISTINCT bu.c_user_id) AS total_users " +
                "FROM t_health_examination_batch_user bu " +
                "JOIN t_health_examination_batch b ON bu.mdhealth_examination_batchid = b.health_examination_batchid " +
                "WHERE b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)";
        Map<String, Object> currentYearTotalUserMap = queryMapBySql(currentYearTotalUserSql);
        Integer currentYearTotalUsers = ObjectUtil.isEmpty(currentYearTotalUserMap.get("total_users")) ? 0
                : Integer.valueOf(currentYearTotalUserMap.get("total_users").toString());
        // 计算今年有体检结果（即完成体检）的人数
        String currentYearCompletedUserSql = "SELECT COUNT(DISTINCT r.c_user_id) AS completed_users " +
                "FROM t_health_examination_result r " +
                "JOIN t_health_examination_batch b ON r.c_batch_id = b.health_examination_batchid " +
                "WHERE b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)";
        Map<String, Object> currentYearCompletedUserMap = queryMapBySql(currentYearCompletedUserSql);
        Integer currentYearCompletedUsers = ObjectUtil.isEmpty(currentYearCompletedUserMap.get("completed_users")) ? 0
                : Integer.valueOf(currentYearCompletedUserMap.get("completed_users").toString());
        // 计算今年体检完成率
        Integer currentYearCompletionRate = currentYearTotalUsers == 0 ? 0 : (Integer) Math.round(100 * currentYearCompletedUsers / currentYearTotalUsers);
        // 计算去年参与体检的总人数
        String lastYearTotalUserSql = "SELECT COUNT(DISTINCT bu.c_user_id) AS total_users " +
                "FROM t_health_examination_batch_user bu " +
                "JOIN t_health_examination_batch b ON bu.mdhealth_examination_batchid = b.health_examination_batchid " +
                "WHERE b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE) - 1";
        Map<String, Object> lastYearTotalUserMap = queryMapBySql(lastYearTotalUserSql);
        Integer lastYearTotalUsers = ObjectUtil.isEmpty(lastYearTotalUserMap.get("total_users")) ? 0
                : Integer.valueOf(lastYearTotalUserMap.get("total_users").toString());
        // 计算去年有体检结果（即完成体检）的人数
        String lastYearCompletedUserSql = "SELECT COUNT(DISTINCT r.c_user_id) AS completed_users " +
                "FROM t_health_examination_result r " +
                "JOIN t_health_examination_batch b ON r.c_batch_id = b.health_examination_batchid " +
                "WHERE b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE) - 1";
        Map<String, Object> lastYearCompletedUserMap = queryMapBySql(lastYearCompletedUserSql);
        Integer lastYearCompletedUsers = ObjectUtil.isEmpty(lastYearCompletedUserMap.get("completed_users")) ? 0
                : Integer.valueOf(lastYearCompletedUserMap.get("completed_users").toString());
        // 计算去年体检完成率
        Integer lastYearCompletionRate = lastYearTotalUsers == 0 ? 0 : (Integer) Math.round(100 * lastYearCompletedUsers / lastYearTotalUsers);
        // 判断是否增长
        boolean isIncrease2 = currentYearCompletionRate > lastYearCompletionRate;
        // 计算完成率差值
        double trendValue2 = Math.abs(currentYearCompletionRate - lastYearCompletionRate);
        // 构建返回结构
        Map<String, Object> result2 = new HashMap<>();
        result2.put("title", "本次体检完成率");
        result2.put("currentYear", currentYearCompletionRate);
        result2.put("lastYear", lastYearCompletionRate);
        result2.put("trendValue", trendValue2);
        result2.put("isIncrease", isIncrease2);
        ret_list.add(result2);

        // 基本健康指标异常人数
        // 基准SQL（排除重点人员，无需批次ID关联）
        String basicHealthSql = "SELECT COUNT(DISTINCT r.c_user_id) AS countNum " +
                "FROM t_health_examination_result_info h " +
                "JOIN t_health_examination_result r ON h.mdhealth_examination_resultid = r.health_examination_resultid " +
                "JOIN t_health_examination_batch b ON r.c_batch_id = b.health_examination_batchid " +
                "LEFT JOIN t_health_key_target_data k ON r.c_user_id = k.c_user_id  " +
                "WHERE h.c_if_warn = 1 " +
                "AND k.c_user_id IS NULL";  // 排除重点人员
        // 动态拼接年份条件
        String currentYearSql2 = basicHealthSql +
                " AND b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)";
        String lastYearSql2 = basicHealthSql +
                " AND b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)-1";
        // 执行查询（示例）
        Map<String, Object> currentYearMap1 = super.queryMapBySql(currentYearSql2);
        Integer currentYearCount2 = ObjectUtil.isEmpty(currentYearMap1.get("countNum")) ? 0
                : Integer.valueOf(currentYearMap1.get("countNum").toString());

        Map<String, Object> lastYearMap1 = super.queryMapBySql(lastYearSql2);
        Integer lastYearCount2 = ObjectUtil.isEmpty(lastYearMap1.get("countNum")) ? 0
                : Integer.valueOf(lastYearMap1.get("countNum").toString());
        // 计算增长状态
        boolean isIncrease3 = currentYearCount2 > lastYearCount2;
        int trendValue3 = Math.abs(currentYearCount2 - lastYearCount2);  // 差值取绝对值
        // 构建返回结果
        Map<String, Object> result3 = new HashMap<>();
        result3.put("title", "基本健康指标异常人数");
        result3.put("currentYear", currentYearCount2);
        result3.put("lastYear", lastYearCount2);
        result3.put("trendValue", trendValue3);
        result3.put("isIncrease", isIncrease3);
        ret_list.add(result3);


        //疾病患病情况统计
        String diseaseSql = "SELECT COUNT(DISTINCT k.c_user_id) AS countNum " +
                "FROM t_health_key_target_data k " +
                "JOIN t_health_examination_result r ON k.c_user_id = r.c_user_id " +
                "JOIN t_health_examination_batch b ON r.c_batch_id = b.health_examination_batchid ";

        // 动态拼接年份条件
        String currentYearSql4 = diseaseSql +
                "AND b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)";  // 今年
        String lastYearSql4 = diseaseSql +
                "AND b.c_batch_year = EXTRACT(YEAR FROM CURRENT_DATE)-1";  // 去年

        // 执行查询
        Map<String, Object> currentYearMap4 = super.queryMapBySql(currentYearSql4);
        Integer currentYearCount4 = ObjectUtil.isEmpty(currentYearMap4.get("countNum")) ? 0
                : Integer.valueOf(currentYearMap4.get("countNum").toString());

        Map<String, Object> lastYearMap4 = super.queryMapBySql(lastYearSql4);
        Integer lastYearCount4 = ObjectUtil.isEmpty(lastYearMap4.get("countNum")) ? 0
                : Integer.valueOf(lastYearMap4.get("countNum").toString());

// 计算增长状态
        boolean isIncrease4 = currentYearCount4 > lastYearCount4;
        int trendValue4 = Math.abs(currentYearCount4 - lastYearCount4);

// 构建返回结果
        Map<String, Object> result4 = new HashMap<>();
        result4.put("title", "疾病患病人数（重点指标人员）");
        result4.put("currentYear", currentYearCount4);
        result4.put("lastYear", lastYearCount4);
        result4.put("trendValue", trendValue4);
        result4.put("isIncrease", isIncrease4);
        ret_list.add(result4);
        return ret_list;
    }




    public List<Map<String, Object>> getNotificationStatistics() {
        List<Map<String, Object>> list = new ArrayList<>();
        String purchaseSumSql = "SELECT count(*) as num\n" +
                "FROM t_approval_task\n" +
                "WHERE  approvalstatus = 3 ";
        // 拼接查询条件(本月)
        String thisMonthPurchaseSumSql = purchaseSumSql + "\n" +
                "AND EXTRACT(YEAR FROM approvalon) = EXTRACT(YEAR FROM CURRENT_DATE) \n" +
                "AND EXTRACT(MONTH FROM approvalon) = EXTRACT(MONTH FROM CURRENT_DATE)";
//        查询本月审批数量
        Map<String, Object> thisMonthPurchaseSumMap = super.queryMapBySql(thisMonthPurchaseSumSql);
//        为空则默认为0
        int thisMonthSum = ObjectUtil.isEmpty(thisMonthPurchaseSumMap.get("num")) ? 0 : Integer.valueOf(thisMonthPurchaseSumMap.get("num").toString());
        Map<String, Object> thisMonthSumMap = new HashMap<>();//

        thisMonthSumMap.put("label", "本月已批");
        thisMonthSumMap.put("value", thisMonthSum);//审批数量

        list.add(thisMonthSumMap);

        String NotificationSql = "SELECT count(*) as num\n" +
                "FROM t_approval_task\n" +
                "WHERE  approvalstatus = 1 ";
        Map<String, Object> SumMap = super.queryMapBySql(NotificationSql);
        int thisSum = ObjectUtil.isEmpty(SumMap.get("num")) ? 0 : Integer.valueOf(SumMap.get("num").toString());
        Map<String, Object> thisSumMap = new HashMap<>();

        thisSumMap.put("label", "审核待批");
        thisSumMap.put("value", thisSum);

        list.add(thisSumMap);
        String NotificationNoSql = "SELECT count(*) as num\n" +
                "FROM t_approval_task\n" +
                "WHERE  approvalstatus = 2 ";
        Map<String, Object> SumNoMap = super.queryMapBySql(NotificationNoSql);
        int thisNoSum = ObjectUtil.isEmpty(SumMap.get("num")) ? 0 : Integer.valueOf(String.valueOf(SumNoMap.get("num")));
        Map<String, Object> thisNoSumMap = new HashMap<>();
        thisNoSumMap.put("label", "审核驳回");
        thisNoSumMap.put("value", thisNoSum);

        list.add(thisNoSumMap);
        return list;
    }

    public Map<String, Object>getApprovalStatistics() {
        String querySQL = "select DATE_TRUNC('month', createdon)::date AS month,count(*) AS total_num " +
                "FROM t_approval_task " +
                "WHERE createdon >= '%s'::date "+
                "AND createdon <= ('%s'::date + INTERVAL '1 month - 1 day') "+
                "AND approvalstatus='%s'"+
                "GROUP BY DATE_TRUNC('month', createdon)";

        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 格式化当前日期为"yyyy-MM"格式
        String currentMonth = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // 获取12个月区间中的最早月份
        String lastMonth = getLastMonthOfRange();

        List<Map<String, Object>> ret_list = super.queryListBySql(String.format(querySQL, lastMonth + "-01" , currentMonth + "-01","1"));
        List<Map<String, Object>> ret_list2 = super.queryListBySql(String.format(querySQL, lastMonth + "-01" , currentMonth + "-01","2"));
        List<Map<String, Object>> ret_list3 = super.queryListBySql(String.format(querySQL, lastMonth + "-01" , currentMonth + "-01","3"));

        // 定义返回结果
        Map<String, Object> resultMap =  new HashMap<>();
        // 获取当前及过去11个月的月份集合（共12个月）
        List<String> months = getLast12Months();
        // 定义X轴数据
        resultMap.put("xAxis", months);
        // 定义Y轴数据
        List<String> yAxis = new ArrayList<>();
        yAxis.add("审批数量");
        resultMap.put("yAxis", yAxis);
        // 定义Y轴数据
        List<Integer> data = new ArrayList<>();
        List<Integer> data2 = new ArrayList<>();
        List<Integer> data3 = new ArrayList<>();
        for (String month : months) {
            int operNumber = 0; // 默认值为0
            int operNumber2 = 0; // 默认值为0
            int operNumber3 = 0; // 默认值为0
            for (Map<String, Object> item : ret_list) {
                String operTime = dateFormat.format(item.get("month"));
                if (month.equals(operTime)) {
                    operNumber = Integer.valueOf(String.valueOf(item.get("total_num")));
                    break;
                }
            }
            data.add(operNumber);
            for (Map<String, Object> item : ret_list2) {
                String operTime = dateFormat.format(item.get("month"));
                if (month.equals(operTime)) {
                    operNumber2 = Integer.valueOf(String.valueOf(item.get("total_num")));
                    break;
                }
            }
            data2.add(operNumber2);
            for (Map<String, Object> item : ret_list3) {
                String operTime = dateFormat.format(item.get("month"));
                if (month.equals(operTime)) {
                    operNumber3 = Integer.valueOf(String.valueOf(item.get("total_num")));
                    break;
                }
            }
            data3.add(operNumber3);
        }

        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "未审批");
        seriesMap.put("data", data);
        series.add(seriesMap);
        Map<String, Object> seriesMap2 = new HashMap<>();
        seriesMap2.put("name", "已驳回");
        seriesMap2.put("data", data2);
        series.add(seriesMap2);
        Map<String, Object> seriesMap3 = new HashMap<>();
        seriesMap3.put("name", "已审批");
        seriesMap3.put("data", data3);
        series.add(seriesMap3);
        resultMap.put("series", series);
        String sql = "SELECT stepname,approvalstatus,modifiedon,createdby FROM t_approval_task " +
                "WHERE approvalstatus = '1' " +
                "ORDER BY createdon DESC LIMIT 4";
        List<Map<String, Object>> tableData = super.queryListBySql(String.format(sql));
        tableData.forEach(item -> {
            ID createdBy = new ID(String.valueOf(item.get("createdby")));
            EntityRecord user = userService.getUserById(createdBy);
            item.put("createdby",  ObjectUtil.isNotEmpty(user)?user.getName():"");
        });
        resultMap.put("tableData", tableData);


        return resultMap;
    }


    public Map<String, Object> getTodoList() {

        Map<String, Object> resultMap = new HashMap<>();
        String sql = "SELECT stepname,modifiedon FROM t_approval_task " +
                "WHERE approvalstatus = '1' " +
                "ORDER BY createdon DESC LIMIT 4";
        List<Map<String, Object>> ret_list = super.queryListBySql(String.format(sql));
        resultMap.put("data", ret_list);
        ID departmentID = callerContext.getDepartmentID();
        Map<String, Object> department = departmentService.getDepartmentById(departmentID.toString());
        resultMap.put("departmentName", department.get("label"));
        EntityRecord user = userService.getUserById(callerContext.getCallerID());
        resultMap.put(UserService.USER_ID, user.getFieldValue(UserService.USER_ID));
        resultMap.put(UserService.USER_NAME, user.getFieldValue(UserService.USER_NAME));
        return resultMap;

    }

    /**
     * @return List<Map < String, Object>>
     * @Description: 物业顶部统计[人员总数、持证到期人员、工单待处理、工单处理中、工单已完成]
     * @Author: wzl
     * @Date: 2025/05/05
     * @lastModifiedDate: 2025/05/05
     * @Version: 1.0.1
     */
    public List<Map<String, Object>> getPropertyStatistics() {
        Map<String, Object> map = new HashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();

        // 人员总数统计
        String thisYearUserCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_property_user_service \n" +
                "WHERE\n" +
                "  createdon >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                "  AND createdon < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> thisYearUserCountMap = crudService.queryMapBySql(thisYearUserCountSql);
        Integer thisYearUserCount = ObjectUtil.isNotEmpty(thisYearUserCountMap.get("count")) ? Integer.parseInt(thisYearUserCountMap.get("count").toString()) : 0;

        String lastYearUserCountSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_property_user_service \n" +
                "WHERE\n" +
                "  createdon >= DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year'\n" +
                "  AND createdon < DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> lastYearUserCountMap = crudService.queryMapBySql(lastYearUserCountSql);
        Integer lastYearUserCount = ObjectUtil.isNotEmpty(lastYearUserCountMap.get("count")) ? Integer.parseInt(lastYearUserCountMap.get("count").toString()) : 0;

        boolean userIsIncrease = thisYearUserCount > lastYearUserCount;
        Integer userTrendValue = userIsIncrease ? (thisYearUserCount - lastYearUserCount) : (lastYearUserCount - thisYearUserCount);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("title", "人员总数");
        userMap.put("value", thisYearUserCount);
        userMap.put("trendValue", userTrendValue);
        userMap.put("isIncrease", userIsIncrease);
        list.add(userMap); // 将人员总数统计结果添加到返回列表中

        // 持证到期人员统计
// 今年持证到期人员数量（合同结束时间小于等于当前日期且结束时间在本年度）
        String thisYearExpiredContractSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_property_user_contract \n" +
                "WHERE\n" +
                "  c_end_date <= CURRENT_DATE\n" +
                "  AND DATE_TRUNC('year', c_end_date) = DATE_TRUNC('year', CURRENT_DATE)\n" +
                "  AND isdeleted = 0";
        Map<String, Object> thisYearExpiredContractMap = crudService.queryMapBySql(thisYearExpiredContractSql);
        Integer thisYearExpiredContractCount = ObjectUtil.isNotEmpty(thisYearExpiredContractMap.get("count")) ? Integer.parseInt(thisYearExpiredContractMap.get("count").toString()) : 0;

        // 去年持证到期人员数量（合同结束时间小于等于去年最后一天且结束时间在去年）
        String lastYearExpiredContractSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_property_user_contract \n" +
                "WHERE\n" +
                "  c_end_date <= DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 day'\n" +
                "  AND DATE_TRUNC('year', c_end_date) = DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> lastYearExpiredContractMap = crudService.queryMapBySql(lastYearExpiredContractSql);
        Integer lastYearExpiredContractCount = ObjectUtil.isNotEmpty(lastYearExpiredContractMap.get("count")) ? Integer.parseInt(lastYearExpiredContractMap.get("count").toString()) : 0;

        // 计算持证到期人员增减趋势
        boolean expiredContractIsIncrease = thisYearExpiredContractCount > lastYearExpiredContractCount;
        Integer expiredContractTrendValue = expiredContractIsIncrease ? (thisYearExpiredContractCount - lastYearExpiredContractCount) : (lastYearExpiredContractCount - thisYearExpiredContractCount);
        Map<String, Object> expiredContractMap = new HashMap<>();
        expiredContractMap.put("title", "持证到期人员");
        expiredContractMap.put("value", thisYearExpiredContractCount);
        expiredContractMap.put("trendValue", expiredContractTrendValue);
        expiredContractMap.put("isIncrease", expiredContractIsIncrease);
        list.add(expiredContractMap); // 将持证到期人员统计结果添加到返回列表中


        // 工单状态统计
        // 查询今年工单状态数量
        String thisYearTicketsSql = "SELECT\n" +
                "  SUM(CASE WHEN c_status IN (1, 2, 3, 6, 7, 8, 10) THEN 1 ELSE 0 END) AS pending,\n" +
                "  SUM(CASE WHEN c_status IN (4, 5) THEN 1 ELSE 0 END) AS in_progress,\n" +
                "  SUM(CASE WHEN c_status = 9 THEN 1 ELSE 0 END) AS completed\n" +
                "FROM\n" +
                "  t_property_repair_apply \n" +
                "WHERE\n" +
                "  createdon >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                "  AND createdon < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> thisYearTicketsMap = crudService.queryMapBySql(thisYearTicketsSql);
        Integer thisYearPending = ObjectUtil.isNotEmpty(thisYearTicketsMap.get("pending")) ? Integer.parseInt(thisYearTicketsMap.get("pending").toString()) : 0;
        Integer thisYearInProgress = ObjectUtil.isNotEmpty(thisYearTicketsMap.get("in_progress")) ? Integer.parseInt(thisYearTicketsMap.get("in_progress").toString()) : 0;
        Integer thisYearCompleted = ObjectUtil.isNotEmpty(thisYearTicketsMap.get("completed")) ? Integer.parseInt(thisYearTicketsMap.get("completed").toString()) : 0;

        // 查询去年工单状态数量
        String lastYearTicketsSql = "SELECT\n" +
                "  SUM(CASE WHEN c_status IN (1, 2, 3, 6, 7, 8, 10) THEN 1 ELSE 0 END) AS pending,\n" +
                "  SUM(CASE WHEN c_status IN (4, 5) THEN 1 ELSE 0 END) AS in_progress,\n" +
                "  SUM(CASE WHEN c_status = 9 THEN 1 ELSE 0 END) AS completed\n" +
                "FROM\n" +
                "  t_property_repair_apply \n" +
                "WHERE\n" +
                "  createdon >= DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year'\n" +
                "  AND createdon < DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> lastYearTicketsMap = crudService.queryMapBySql(lastYearTicketsSql);
        Integer lastYearPending = ObjectUtil.isNotEmpty(lastYearTicketsMap.get("pending")) ? Integer.parseInt(lastYearTicketsMap.get("pending").toString()) : 0;
        Integer lastYearInProgress = ObjectUtil.isNotEmpty(lastYearTicketsMap.get("in_progress")) ? Integer.parseInt(lastYearTicketsMap.get("in_progress").toString()) : 0;
        Integer lastYearCompleted = ObjectUtil.isNotEmpty(lastYearTicketsMap.get("completed")) ? Integer.parseInt(lastYearTicketsMap.get("completed").toString()) : 0;

        // 计算工单待处理的增减趋势
        boolean pendingIsIncrease = thisYearPending > lastYearPending;
        Integer pendingTrendValue = pendingIsIncrease ? (thisYearPending - lastYearPending) : (lastYearPending - thisYearPending);
        Map<String, Object> pendingMap = new HashMap<>();
        pendingMap.put("title", "工单待处理");
        pendingMap.put("value", thisYearPending);
        pendingMap.put("trendValue", pendingTrendValue);
        pendingMap.put("isIncrease", pendingIsIncrease);
        list.add(pendingMap);

        // 计算工单处理中的增减趋势
        boolean inProgressIsIncrease = thisYearInProgress > lastYearInProgress;
        Integer inProgressTrendValue = inProgressIsIncrease ? (thisYearInProgress - lastYearInProgress) : (lastYearInProgress - thisYearInProgress);
        Map<String, Object> inProgressMap = new HashMap<>();
        inProgressMap.put("title", "工单处理中");
        inProgressMap.put("value", thisYearInProgress);
        inProgressMap.put("trendValue", inProgressTrendValue);
        inProgressMap.put("isIncrease", inProgressIsIncrease);
        list.add(inProgressMap);

        // 计算工单已完成的增减趋势
        boolean completedIsIncrease = thisYearCompleted > lastYearCompleted;
        Integer completedTrendValue = completedIsIncrease ? (thisYearCompleted - lastYearCompleted) : (lastYearCompleted - thisYearCompleted);
        Map<String, Object> completedMap = new HashMap<>();
        completedMap.put("title", "工单已完成");
        completedMap.put("value", thisYearCompleted);
        completedMap.put("trendValue", completedTrendValue);
        completedMap.put("isIncrease", completedIsIncrease);
        list.add(completedMap);
        return list;

    }


    /**
     * @return List<Map < String, Object>>
     * @Description: 工资党费顶部统计[发放工资金额、发放员工数、平均工资数、异常盘点]
     * @Author: wzl
     * @Date: 2025/05/05
     * @lastModifiedDate: 2025/05/05
     * @Version: 1.0.1
     */
    public List<Map<String, Object>> getSalaryStatistics() {
        Map<String, Object> map = new HashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();

        // 发放工资金额统计
        // 查询今年发放工资金额总和
        String thisYearSalarySql = "SELECT\n" +
                "  SUM(c_actual_amount) AS total_salary\n" +
                "FROM\n" +
                "  t_salary_details \n" +
                "WHERE\n" +
                "  c_payment_date >= DATE_TRUNC('year', CURRENT_DATE)\n" +
                "  AND c_payment_date < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> thisYearSalaryMap = crudService.queryMapBySql(thisYearSalarySql);
        BigDecimal thisYearTotalSalary = ObjectUtil.isNotEmpty(thisYearSalaryMap.get("total_salary")) ?
                new BigDecimal(thisYearSalaryMap.get("total_salary").toString()) : BigDecimal.ZERO;

        // 查询去年发放工资金额总和
        String lastYearSalarySql = "SELECT\n" +
                "  SUM(c_actual_amount) AS total_salary\n" +
                "FROM\n" +
                "  t_salary_details \n" +
                "WHERE\n" +
                "  c_payment_date >= DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year'\n" +
                "  AND c_payment_date < DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 year'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> lastYearSalaryMap = crudService.queryMapBySql(lastYearSalarySql);
        BigDecimal lastYearTotalSalary = ObjectUtil.isNotEmpty(lastYearSalaryMap.get("total_salary")) ?
                new BigDecimal(lastYearSalaryMap.get("total_salary").toString()) : BigDecimal.ZERO;

        // 计算发放工资金额增减趋势
        boolean salaryIsIncrease = thisYearTotalSalary.compareTo(lastYearTotalSalary) > 0;
        BigDecimal salaryTrendValue = salaryIsIncrease ?
                thisYearTotalSalary.subtract(lastYearTotalSalary) :
                lastYearTotalSalary.subtract(thisYearTotalSalary);

        Map<String, Object> salaryMap = new HashMap<>();
        salaryMap.put("title", "发放工资金额");
        salaryMap.put("value", thisYearTotalSalary); // 今年发放工资金额
        salaryMap.put("trendValue", salaryTrendValue); // 较去年变化金额
        salaryMap.put("isIncrease", salaryIsIncrease); // 是否增长
        list.add(salaryMap); // 将发放工资金额统计结果添加到返回列表中

        // 发放员工数量统计
        String thisYearEmployeeCountSql = "SELECT COUNT(DISTINCT c_employee_id) AS employee_count FROM t_salary_details WHERE c_payment_date >= DATE_TRUNC('year', CURRENT_DATE) AND c_payment_date < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year' AND isdeleted = 0";
        Map<String, Object> thisYearEmployeeCountMap = crudService.queryMapBySql(thisYearEmployeeCountSql);
        Integer thisYearEmployeeCount = ObjectUtil.isNotEmpty(thisYearEmployeeCountMap.get("employee_count")) ? Integer.parseInt(thisYearEmployeeCountMap.get("employee_count").toString()) : 0;

        String lastYearEmployeeCountSql = "SELECT COUNT(DISTINCT c_employee_id) AS employee_count FROM t_salary_details WHERE c_payment_date >= DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year' AND c_payment_date < DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year' + INTERVAL '1 year' AND isdeleted = 0";
        Map<String, Object> lastYearEmployeeCountMap = crudService.queryMapBySql(lastYearEmployeeCountSql);
        Integer lastYearEmployeeCount = ObjectUtil.isNotEmpty(lastYearEmployeeCountMap.get("employee_count")) ? Integer.parseInt(lastYearEmployeeCountMap.get("employee_count").toString()) : 0;

        boolean employeeIncrease = thisYearEmployeeCount > lastYearEmployeeCount;
        Integer employeeTrendValue = employeeIncrease ? thisYearEmployeeCount - lastYearEmployeeCount : lastYearEmployeeCount - thisYearEmployeeCount;

        Map<String, Object> employeeMap = new HashMap<>();
        employeeMap.put("title", "发放员工数量");
        employeeMap.put("value", thisYearEmployeeCount);
        employeeMap.put("trendValue", employeeTrendValue);
        employeeMap.put("isIncrease", employeeIncrease);
        list.add(employeeMap);

        // 平均工资数统计
        BigDecimal thisYearAverageSalary = thisYearEmployeeCount > 0 ? thisYearTotalSalary.divide(new BigDecimal(thisYearEmployeeCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal lastYearAverageSalary = lastYearEmployeeCount > 0 ? lastYearTotalSalary.divide(new BigDecimal(lastYearEmployeeCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        boolean averageSalaryIncrease = thisYearAverageSalary.compareTo(lastYearAverageSalary) > 0;
        BigDecimal averageSalaryTrendValue = averageSalaryIncrease ? thisYearAverageSalary.subtract(lastYearAverageSalary) : lastYearAverageSalary.subtract(thisYearAverageSalary);

        Map<String, Object> averageSalaryMap = new HashMap<>();
        averageSalaryMap.put("title", "平均工资数");
        averageSalaryMap.put("value", thisYearAverageSalary);
        averageSalaryMap.put("trendValue", averageSalaryTrendValue);
        averageSalaryMap.put("isIncrease", averageSalaryIncrease);
        list.add(averageSalaryMap);

        // 异常盘点
        Map<String, Object> exceptionMap = new HashMap<>();
        exceptionMap.put("title", "异常盘点");
        exceptionMap.put("value", 0);
        exceptionMap.put("trendValue", 0);
        exceptionMap.put("isIncrease", false);
        list.add(exceptionMap);
        return list;

    }

    /**
     * @return List<Map < String, Object>>
     * @Description: 人员工资构成占比
     * @Author: wzl
     * @Date: 2025/05/06
     * @lastModifiedDate: 2025/05/05
     * @Version: 1.0.1
     * getCompositionRatioOfPersonnelWages
     */
    public List<Map<String, Object>> getCompositionRatioOfPersonnelWages() {
        List<Map<String, Object>> list = new ArrayList<>();

        // 查询各工资项目的平均金额
        String salaryCompositionSql = "SELECT\n" +
                "  ROUND(AVG(c_post_wage)) AS post_wage_avg,\n" +
                "  ROUND(AVG(c_duty_allowance)) AS duty_allowance_avg,\n" +
                "  ROUND(AVG(c_living_allowance)) AS living_allowance_avg,\n" +
                "  ROUND(AVG(c_base_merit_pay)) AS base_merit_pay_avg,\n" +
                "  ROUND(AVG(c_remote_area_allowance)) AS remote_area_allowance_avg,\n" +
                "  ROUND(AVG(c_rank_allowance)) AS rank_allowance_avg,\n" +
                "  ROUND(AVG(c_case_subsidy)) AS case_subsidy_avg,\n" +
                "  ROUND(AVG(c_petition_allowance)) AS petition_allowance_avg,\n" +
                "  ROUND(AVG(c_personnel_position_allowance)) AS personnel_position_allowance_avg,\n" +
                "  ROUND(AVG(c_heating_subsidies)) AS heating_subsidies_avg,\n" +
                "  ROUND(AVG(c_halal_meat_subsidy)) AS halal_meat_subsidy_avg,\n" +
                "  ROUND(AVG(c_travel_expenses)) AS travel_expenses_avg,\n" +
                "  ROUND(AVG(c_only_child_allowance)) AS only_child_allowance_avg,\n" +
                "  ROUND(AVG(c_overtime_pay)) AS overtime_allowance_avg,\n" +
                "  ROUND(AVG(c_other_subsidy)) AS other_subsidy_avg,\n" +
                "  ROUND(AVG(c_year_end_bonus)) AS year_end_bonus_avg,\n" +
                "  ROUND(AVG(c_reissue_base_salary)) AS reissue_base_salary_avg,\n" +
                "  ROUND(AVG(c_reissue_subsidy)) AS reissue_subsidy_avg,\n" +
                "  ROUND(AVG(c_reissue_other_subsidy)) AS reissue_other_subsidy_avg,\n" +
                "  ROUND(AVG(c_reissue_pension)) AS reissue_pension_avg,\n" +
                "  ROUND(AVG(c_political_legal_allowance)) AS political_legal_allowance_avg,\n" +
                "  ROUND(AVG(c_base_merits_pay)) AS base_merits_pay_avg,\n" +
                "  ROUND(AVG(c_annual_assessment_award)) AS annual_assessment_award_avg,\n" +
                "  ROUND(AVG(c_reissue_performance_bonus)) AS reissue_performance_bonus_avg\n" +
                "FROM\n" +
                "  t_salary_details";

        Map<String, Object> salaryCompositionMap = crudService.queryMapBySql(salaryCompositionSql);

        // 工资项目映射
        Map<String, String> salaryItemMap = new HashMap<>();
        salaryItemMap.put("post_wage_avg", "岗位工资");
        salaryItemMap.put("duty_allowance_avg", "工作津贴");
        salaryItemMap.put("living_allowance_avg", "生活补贴");
        salaryItemMap.put("base_merit_pay_avg", "基础性绩效工资");
        salaryItemMap.put("remote_area_allowance_avg", "艰苦边远地区津贴");
        salaryItemMap.put("rank_allowance_avg", "人民警察警衔津贴");
        salaryItemMap.put("case_subsidy_avg", "纪检办案补贴");
        salaryItemMap.put("petition_allowance_avg", "信访津贴");
        salaryItemMap.put("personnel_position_allowance_avg", "保密人员岗位津贴");
        salaryItemMap.put("heating_subsidies_avg", "取暖补贴");
        salaryItemMap.put("halal_meat_subsidy_avg", "清真肉食补贴");
        salaryItemMap.put("travel_expenses_avg", "交通费");
        salaryItemMap.put("only_child_allowance_avg", "独生子女费");
        salaryItemMap.put("overtime_allowance_avg", "加班补贴");
        salaryItemMap.put("other_subsidy_avg", "其他补贴");
        salaryItemMap.put("year_end_bonus_avg", "在职人员年终一次性奖金");
        salaryItemMap.put("reissue_base_salary_avg", "补发基本工资");
        salaryItemMap.put("reissue_subsidy_avg", "补发津补贴");
        salaryItemMap.put("reissue_other_subsidy_avg", "补发其他津补贴");
        salaryItemMap.put("reissue_pension_avg", "补发抚恤金");
        salaryItemMap.put("political_legal_allowance_avg", "政法津贴");
        salaryItemMap.put("base_merits_pay_avg", "基础绩效奖");
        salaryItemMap.put("annual_assessment_award_avg", "年度考核奖");
        salaryItemMap.put("reissue_performance_bonus_avg", "补发绩效奖金");

        // 构造饼状图数据格式
        for (Map.Entry<String, String> entry : salaryItemMap.entrySet()) {
            String key = entry.getKey();
            String name = entry.getValue();
            BigDecimal avgValue = ObjectUtil.isNotEmpty(salaryCompositionMap.get(key)) ? new BigDecimal(salaryCompositionMap.get(key).toString()) : BigDecimal.ZERO;

            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("name", name);
            itemMap.put("value", avgValue.toString());
            itemMap.put("other", new HashMap<String, Object>() {{
                put("金额", avgValue.toString());
            }});
            list.add(itemMap);
        }

        return list;
    }

    /**
     * @return List<Map < String, Object>>
     * @Description: 员工工资区间分布统计
     * @Author: wzl
     * @Date: 2025/05/06
     * @lastModifiedDate: 2025/05/06
     * @Version: 1.0.1
     */
    public List<Map<String, Object>> getSalaryRangeDistributionStatistics() {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        boolean dataPresent = false;
        String sql = "SELECT\n" +
                "SUM(CASE WHEN c_actual_amount >= 0 AND c_actual_amount < 5000 THEN 1 ELSE 0 END) AS range0_5000,\n" +
                "SUM(CASE WHEN c_actual_amount >= 5000 AND c_actual_amount < 10000 THEN 1 ELSE 0 END) AS range5000_10000,\n" +
                "SUM(CASE WHEN c_actual_amount >= 10000 AND c_actual_amount < 15000 THEN 1 ELSE 0 END) AS range10000_15000,\n" +
                "SUM(CASE WHEN c_actual_amount >= 15000 AND c_actual_amount < 20000 THEN 1 ELSE 0 END) AS range15000_20000,\n" +
                "SUM(CASE WHEN c_actual_amount >= 20000 THEN 1 ELSE 0 END) AS range_above20000\n" +
                "FROM\n" +
                "t_salary_details\n" +
                "WHERE\n" +
                "c_payment_date >= DATE_TRUNC('month', CURRENT_DATE)\n" +
                "AND c_payment_date < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "AND isdeleted = 0";
        Map<String, Object> salaryRangeMap = crudService.queryMapBySql(sql);

        // 检查salaryRangeMap是否包含有效数据
        if (ObjectUtil.isNotEmpty(salaryRangeMap) && !salaryRangeMap.isEmpty()) {
            // 检查每个值是否至少有一个不为空
            for (Map.Entry<String, Object> entry : salaryRangeMap.entrySet()) {
                if (ObjectUtil.isNotEmpty(entry.getValue())) {
                    dataPresent = true;
                    break;
                }
            }
            if (dataPresent) {
                result = salaryRangeMap;
            }
        }

        // 如果没有本月数据，则查询上个月的数据
        if (!dataPresent) {
            sql = "SELECT\n" +
                    "SUM(CASE WHEN c_actual_amount >= 0 AND c_actual_amount < 5000 THEN 1 ELSE 0 END) AS range0_5000,\n" +
                    "SUM(CASE WHEN c_actual_amount >= 5000 AND c_actual_amount < 10000 THEN 1 ELSE 0 END) AS range5000_10000,\n" +
                    "SUM(CASE WHEN c_actual_amount >= 10000 AND c_actual_amount < 15000 THEN 1 ELSE 0 END) AS range10000_15000,\n" +
                    "SUM(CASE WHEN c_actual_amount >= 15000 AND c_actual_amount < 20000 THEN 1 ELSE 0 END) AS range15000_20000,\n" +
                    "SUM(CASE WHEN c_actual_amount >= 20000 THEN 1 ELSE 0 END) AS range_above20000\n" +
                    "FROM\n" +
                    "t_salary_details\n" +
                    "WHERE\n" +
                    "c_payment_date >= DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 month'\n" +
                    "AND c_payment_date < DATE_TRUNC('month', CURRENT_DATE)\n" +
                    "AND isdeleted = 0";
            result = crudService.queryMapBySql(sql);
        }

        // 获取各区间数量
        Integer range0_5000 = ObjectUtil.isNotEmpty(result.get("range0_5000")) ? Integer.parseInt(result.get("range0_5000").toString()) : 0;
        Integer range5000_10000 = ObjectUtil.isNotEmpty(result.get("range5000_10000")) ? Integer.parseInt(result.get("range5000_10000").toString()) : 0;
        Integer range10000_15000 = ObjectUtil.isNotEmpty(result.get("range10000_15000")) ? Integer.parseInt(result.get("range10000_15000").toString()) : 0;
        Integer range15000_20000 = ObjectUtil.isNotEmpty(result.get("range15000_20000")) ? Integer.parseInt(result.get("range15000_20000").toString()) : 0;
        Integer rangeAbove20000 = ObjectUtil.isNotEmpty(result.get("range_above20000")) ? Integer.parseInt(result.get("range_above20000").toString()) : 0;

        // 构造饼状图数据格式
        Map<String, Object> range0_5000Map = new HashMap<>();
        range0_5000Map.put("name", "0-5000元");
        range0_5000Map.put("value", range0_5000);
        range0_5000Map.put("other", new HashMap<String, Object>() {{
            put("区间人数", range0_5000);
        }});
        list.add(range0_5000Map);

        Map<String, Object> range5000_10000Map = new HashMap<>();
        range5000_10000Map.put("name", "5000-10000元");
        range5000_10000Map.put("value", range5000_10000);
        range5000_10000Map.put("other", new HashMap<String, Object>() {{
            put("区间人数", range5000_10000);
        }});
        list.add(range5000_10000Map);

        Map<String, Object> range10000_15000Map = new HashMap<>();
        range10000_15000Map.put("name", "10000-15000元");
        range10000_15000Map.put("value", range10000_15000);
        range10000_15000Map.put("other", new HashMap<String, Object>() {{
            put("区间人数", range10000_15000);
        }});
        list.add(range10000_15000Map);

        Map<String, Object> range15000_20000Map = new HashMap<>();
        range15000_20000Map.put("name", "15000-20000元");
        range15000_20000Map.put("value", range15000_20000);
        range15000_20000Map.put("other", new HashMap<String, Object>() {{
            put("区间人数", range15000_20000);
        }});
        list.add(range15000_20000Map);

        Map<String, Object> rangeAbove20000Map = new HashMap<>();
        rangeAbove20000Map.put("name", "20000元以上");
        rangeAbove20000Map.put("value", rangeAbove20000);
        rangeAbove20000Map.put("other", new HashMap<String, Object>() {{
            put("区间人数", rangeAbove20000);
        }});
        list.add(rangeAbove20000Map);

        return list;
    }


    public List<Map<String, Object>> getConsumeStatistics() {
        List<Map<String, Object>> ret_list = new ArrayList<>();

        // 定义去年总数条件
        String lastYearNumSql =  "\n" +
                "AND EXTRACT(YEAR FROM createdon) = EXTRACT(YEAR FROM CURRENT_DATE) - 1 \n" +
                "AND EXTRACT(MONTH FROM createdon) = EXTRACT(MONTH FROM CURRENT_DATE)";

        //以下为库存总数统计相关内容
// 定义查询库存总数的基础SQL语句
        String inventoryNumSql = "SELECT sum(c_total_inventory_quantity) as countNum \n" +
                "FROM t_Consumable_management \n" + // 假设库存表名为 t_consume_inventory
                "WHERE isdeleted = 0";

// 查询当前库存总数
        Map<String, Object> inventoryNumMap = super.queryMapBySql(inventoryNumSql);
        BigDecimal inventoryNum = BigDecimal.ZERO;
        if (inventoryNumMap.get("countNum") != null) {
            inventoryNum = new BigDecimal(inventoryNumMap.get("countNum").toString());
        }
// 查询去年当前月份库存总数
        String lastYearInventoryNumSql = inventoryNumSql + lastYearNumSql;
        Map<String, Object> lastYearInventoryNumMap = super.queryMapBySql(lastYearInventoryNumSql);
        BigDecimal lastYearInventoryNum = BigDecimal.ZERO;
        if (lastYearInventoryNumMap.get("countNum") != null) {
            lastYearInventoryNum = new BigDecimal(lastYearInventoryNumMap.get("countNum").toString());
        }

// 判断趋势
        boolean isIncreaseInventory = inventoryNum.compareTo(lastYearInventoryNum) > 0;
        BigDecimal trendValueInventory = isIncreaseInventory ?
                inventoryNum.subtract(lastYearInventoryNum) : lastYearInventoryNum.subtract(inventoryNum);
        String inventoryType = isIncreaseInventory ? "rise" : "decline";

// 添加库存总数相关数据
        Map<String, Object> inventoryNumMapRet = new HashMap<>();
        inventoryNumMapRet.put("label", "库存总数");
        inventoryNumMapRet.put("value", inventoryNum);
        inventoryNumMapRet.put("trendValue", trendValueInventory);
        inventoryNumMapRet.put("type", inventoryType);
        ret_list.add(inventoryNumMapRet);
        // 以下为供应商总数统计相关内容
        // 定义查询供应商总数的基础SQL语句
        String supplierNumSql = "SELECT count(*) as countNum \n" +
                "FROM t_Consumable_supplier \n" +
                "WHERE isdeleted = 0 ";
        // 查询供应商总数
        Map<String, Object> supplierNumMap = super.queryMapBySql(supplierNumSql);
        // 获取供应商总数 (如果为空则默认为0)
        Integer supplierNum = ObjectUtil.isEmpty(supplierNumMap.get("countNum"))? 0 : Integer.valueOf(supplierNumMap.get("countNum").toString());

        String lastYearSupplierNumSql = supplierNumSql + lastYearNumSql;
        // 查询去年供应商总数
        Map<String, Object> lastYearSupplierNumMap = super.queryMapBySql(lastYearSupplierNumSql);
        // 获取去年供应商总数 (如果为空则默认为0)
        Integer lastYearSupplierNum = ObjectUtil.isEmpty(lastYearSupplierNumMap.get("countNum"))? 0 : Integer.valueOf(lastYearSupplierNumMap.get("countNum").toString());
        // 定义比去年供应商总数是否增长 true:增长 false:未增长(下降,持平)
        boolean isIncreaseSupplierNum = supplierNum.compareTo(lastYearSupplierNum) > 0;
        // 定义供应商总数差值,初始化为0
        Integer trendValueSupplierNum = 0;
        // 计算比去年供应商总数差值
        String type= "";
        if (isIncreaseSupplierNum) {
            type = "rise";
            trendValueSupplierNum = supplierNum - lastYearSupplierNum; // 增长
        } else {
            type = "decline";
            trendValueSupplierNum = lastYearSupplierNum - supplierNum; // 下降,持平
        }
        // 添加供应商总数相关数据
        Map<String, Object> supplierNumMapRet = new HashMap<>();
        supplierNumMapRet.put("label", "供应商总数");
        supplierNumMapRet.put("value", supplierNum); // 供应商总数
        supplierNumMapRet.put("trendValue", trendValueSupplierNum); // 比去年供应商总数差值
        supplierNumMapRet.put("type", type); // true:增长 false:未增长(下降,持平)
        ret_list.add(supplierNumMapRet);

        //以下为订单总数相关内容
// 查询订单总数
        String orderTotalSql = "SELECT count(*) as countNum \n" +
                "FROM t_Consumable_request_head \n" +
                "WHERE isdeleted = 0";

        Map<String, Object> orderTotalMap = super.queryMapBySql(orderTotalSql);
        Integer orderTotal = ObjectUtil.isEmpty(orderTotalMap.get("countNum")) ? 0 : Integer.valueOf(orderTotalMap.get("countNum").toString());

// 查询去年同期订单数
        String lastYearOrderTotalSql = orderTotalSql + lastYearNumSql;
        Map<String, Object> lastYearOrderTotalMap = super.queryMapBySql(lastYearOrderTotalSql);
        Integer lastYearOrderTotal = ObjectUtil.isEmpty(lastYearOrderTotalMap.get("countNum")) ? 0 : Integer.valueOf(lastYearOrderTotalMap.get("countNum").toString());

// 判断趋势
        boolean isIncreaseOrder = orderTotal > lastYearOrderTotal;
        Integer trendValueOrder = isIncreaseOrder ? orderTotal - lastYearOrderTotal : lastYearOrderTotal - orderTotal;
        String orderType = isIncreaseOrder ? "rise" : "decline";

// 添加订单总数相关数据
        Map<String, Object> orderTotalMapRet = new HashMap<>();
        orderTotalMapRet.put("label", "订单总数");
        orderTotalMapRet.put("value", orderTotal);
        orderTotalMapRet.put("trendValue", trendValueOrder);
        orderTotalMapRet.put("type", orderType);
        ret_list.add(orderTotalMapRet);

        //以下为本月领用相关内容
        // 以下为本月领用相关内容
// 定义查询本月领用数量的基础SQL（关联明细表获取实际领用数量）
        String currentMonthUsedSql = "SELECT COALESCE(SUM(i.c_oper_number),0) AS total_used \n" +
                "FROM t_Consumable_request_head h \n" +
                "JOIN t_Consumable_request_item i ON h.consumable_request_headid = i.mdconsumable_request_headid \n" +
                "WHERE h.isdeleted = 0 AND i.isdeleted = 0 \n" +
                "AND h.c_status = 5 \n" +  // 假设5为已完成状态
                "AND h.createdon >= DATE_TRUNC('month', CURRENT_DATE) \n" +
                "AND h.createdon < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'";

// 查询本月领用总数
        Map<String, Object> currentMonthUsedMap = super.queryMapBySql(currentMonthUsedSql);
        BigDecimal currentMonthUsed = currentMonthUsedMap.get("total_used") != null ?
                new BigDecimal(currentMonthUsedMap.get("total_used").toString()) : BigDecimal.ZERO;

// 查询上月领用总数
        String lastMonthUsedSql = "SELECT COALESCE(SUM(i.c_oper_number),0) AS total_used \n" +
                "FROM t_Consumable_request_head h \n" +
                "JOIN t_Consumable_request_item i ON h.consumable_request_headid = i.mdconsumable_request_headid \n" +
                "WHERE h.isdeleted = 0 AND i.isdeleted = 0 \n" +
                "AND h.c_status = 5 \n" +
                "AND h.createdon >= DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 month' \n" +
                "AND h.createdon < DATE_TRUNC('month', CURRENT_DATE)";

        Map<String, Object> lastMonthUsedMap = super.queryMapBySql(lastMonthUsedSql);
        BigDecimal lastMonthUsed = lastMonthUsedMap.get("total_used") != null ?
                new BigDecimal(lastMonthUsedMap.get("total_used").toString()) : BigDecimal.ZERO;

// 计算趋势值
        BigDecimal trendValue = currentMonthUsed.subtract(lastMonthUsed);
        boolean isIncrease = trendValue.compareTo(BigDecimal.ZERO) > 0;
        String trendType = isIncrease ? "rise" : "decline";

// 添加领用统计（保留绝对值）
        Map<String, Object> usedMapRet = new HashMap<>();
        usedMapRet.put("label", "本月领用");
        usedMapRet.put("value", currentMonthUsed);
        usedMapRet.put("trendValue", trendValue.abs()); // 趋势绝对值
        usedMapRet.put("type", trendType);
        ret_list.add(usedMapRet);

        return ret_list;

    }

    /**
     * @Description: 库存与领用趋势统计(金额)
     * @Author: Unknow
     * @lastAuthor: jqp
     * @Date: Unknow
     * @lastModifiedDate: 2025年5月20日15:12:17
     * @Version: 1.0.2
     * @return Map<String, Object>
     */
    public Map<String, Object> getConsumeStatisticsSum() {
        String querySQL = "select DATE_TRUNC('month', createdon)::date AS month,sum(c_total_inventory_quantity * c_unit_price) AS total_price " +
                "FROM t_Consumable_management " +
                "WHERE createdon >= '%s'::date "+
                "AND createdon <= ('%s'::date + INTERVAL '1 month - 1 day') "+
                "AND isdeleted = 0 "+
                "GROUP BY DATE_TRUNC('month', createdon)";
        String querySQL2 = "select DATE_TRUNC('month', createdon)::date AS month,sum(c_all_price) AS total_price " +
                "FROM t_Consumable_request_item " +
                "WHERE createdon >= '%s'::date "+
                "AND createdon <= ('%s'::date + INTERVAL '1 month - 1 day') "+
                "AND isdeleted = 0 "+
                "GROUP BY DATE_TRUNC('month', createdon)";
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 格式化当前日期为"yyyy-MM"格式
        String currentMonth = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        // 获取12个月区间中的最早月份
        String lastMonth = getLastMonthOfRange();

        List<Map<String, Object>> ret_list = super.queryListBySql(String.format(querySQL, lastMonth + "-01" , currentMonth + "-01"));
        List<Map<String, Object>> ret_list2 = super.queryListBySql(String.format(querySQL2, lastMonth + "-01" , currentMonth + "-01"));

        // 定义返回结果
        Map<String, Object> resultMap =  new HashMap<>();
        // 获取当前及过去11个月的月份集合（共12个月）
        List<String> months = getLast12Months();
        // 定义X轴数据
        resultMap.put("xAxis", months);
        // 定义Y轴数据
        List<BigDecimal> data = new ArrayList<>();
        List<BigDecimal> data2 = new ArrayList<>();
        for (String month : months) {
            BigDecimal operNumber = BigDecimal.ZERO; // 默认值为0
            BigDecimal operNumber2 = BigDecimal.ZERO; // 默认值为0

            for (Map<String, Object> item : ret_list) {
                String operTime = dateFormat.format(item.get("month"));
                if (month.equals(operTime)) {
                    operNumber = (BigDecimal) item.get("total_price");
                    operNumber = operNumber.stripTrailingZeros();//去除科学计数法 防止结果为0.0000返回0E-12
                    break;
                }
            }

            for (Map<String, Object> item : ret_list2) {
                String operTime = dateFormat.format(item.get("month"));
                if (month.equals(operTime)) {
                    operNumber2 = (BigDecimal) item.get("total_price");
                    operNumber2 = operNumber2.stripTrailingZeros();//去除科学计数法 防止结果为0.0000返回0E-12
                    break;
                }
            }

            // 如果你确实需要 int 类型，可以使用 intValue()
            // data.add(operNumber.intValue());
            // data2.add(operNumber2.intValue());

            // 或者直接添加 BigDecimal
            data.add(operNumber);
            data2.add(operNumber2);
        }
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "库存");
        seriesMap.put("data", data);
        series.add(seriesMap);
        Map<String, Object> seriesMap2 = new HashMap<>();
        seriesMap2.put("name", "申领趋势");
        seriesMap2.put("data", data2);
        series.add(seriesMap2);
        resultMap.put("series", series);
        return resultMap;
    }


    public Map<String,Object> getCostMonth(){
        // 1. 定义SQL（按部门分组统计近30天金额）
        String deptSpendSQL = " SELECT \n" +
                "  d.departmentname AS dept_name,\n" +
                "  ROUND(SUM(r.c_total_material_cost), 2) AS total_spend\n" +
                "FROM \n" +
                "  t_consumable_request_head r\n" +
                "LEFT JOIN \n" +
                "  t_department d ON r.c_dept_id = d.departmentid\n" +
                "WHERE \n" +
                "  r.isdeleted = 0 \n" +
                "  AND r.c_status = 5 \n" +
                "  AND r.c_belong_to_month >= CURRENT_DATE - INTERVAL '30 days'\n" +
                "GROUP BY \n" +
                "  d.departmentname, r.c_dept_id\n" +
                "ORDER BY \n" +
                "  total_spend DESC";

        // 2. 执行查询
        List<Map<String, Object>> deptSpendList = super.queryListBySql(deptSpendSQL);

        // 3. 构建返回的标准格式数据
        Map<String, Object> result = new HashMap<>();
        List<String> xAxis = new ArrayList<>();
        List<Map<String, Object>> series = new ArrayList<>();

        // 初始化一个系列数据，比如“部门经费”系列
        List<BigDecimal> dataSeries = new ArrayList<>();

        if (!deptSpendList.isEmpty()) {
            for (Map<String, Object> item : deptSpendList) {
                // 部门名称（X 轴）
                String deptName = (String) item.get("dept_name");
                xAxis.add(deptName);

                // 总金额（系列数据，Y 轴相关）
                BigDecimal totalSpend = (BigDecimal) item.getOrDefault("total_spend", BigDecimal.ZERO);
                dataSeries.add(totalSpend);
            }
        }

        // 组装系列数据
        Map<String, Object> seriesItem = new HashMap<>();
        seriesItem.put("name", "部门经费"); // 系列名称，可自定义
        seriesItem.put("data", dataSeries);

        series.add(seriesItem);

        // 最终组装返回结果
        result.put("xAxis", xAxis);
        result.put("series", series);

        return result;
    }

    /**
     * 车辆顶部统计[需求申请总数]
     * @return
     */
    public List<Map<String, Object>> getVehicleStatistics() {
        List<Map<String, Object>> rs = new ArrayList<>();
        //查询车辆总数
        String querySql = "select count(*) as total from t_vehicle where isdeleted=0 ";
        Map<String, Object> map = crudService.queryMapBySql(querySql);
        int totalCount = ObjectUtil.isEmpty(map.get("total")) ? 0
                : Integer.parseInt(map.get("total").toString());
       //查询本年度车辆总数
        String thisYearsql=querySql +
                           "and c_car_year=EXTRACT(YEAR FROM CURRENT_DATE)::TEXT ";
        Map<String, Object> yaermap = super.queryMapBySql(thisYearsql);
        int currentCount= ObjectUtil.isEmpty(yaermap.get("total")) ? 0
                : Integer.parseInt(yaermap.get("total").toString());
        //查询去年车辆总数
        String lastYearSql=querySql +
                           "and c_car_year=EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 year')::TEXT ";
        Map<String, Object> lastyearmap = super.queryMapBySql(lastYearSql);
        int lastYearCount = ObjectUtil.isEmpty(lastyearmap.get("total")) ? 0
                : Integer.parseInt(lastyearmap.get("total").toString());
        //计算增长状态及差值
        boolean isIncrease = currentCount > lastYearCount;
        int trendValue = isIncrease ? (currentCount - lastYearCount) : (lastYearCount - currentCount);
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("title", "车辆总数");
        hashMap.put("curentyear", currentCount);
        hashMap.put("lastyear", lastYearCount);
        hashMap.put("trendValue", trendValue);
        hashMap.put("isIncrease", isIncrease);
        hashMap.put("total",totalCount);
        rs.add(hashMap);


        // 用车次数相关统计
        //查询用车次数
        String sql = "select count(*) as total from t_vehicle_dispatch_roll_out where isdeleted=0 ";
        Map<String, Object> map1 = crudService.queryMapBySql(sql);
        int totalCount1 = ObjectUtil.isEmpty(map1.get("total")) ? 0
                : Integer.parseInt(map1.get("total").toString());
        //查询本年度用车次数
        String thisYearsql1=sql +
                "and EXTRACT(YEAR FROM c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE) ";
        Map<String, Object> yaermap1 = super.queryMapBySql(thisYearsql1);
        int currentCount1= ObjectUtil.isEmpty(yaermap1.get("total")) ? 0
                : Integer.parseInt(yaermap1.get("total").toString());
        //查询去年车辆总数
        String lastYearSql1=sql +
                "and EXTRACT(YEAR FROM c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 year') ";
        Map<String, Object> lastyearmap1 = super.queryMapBySql(lastYearSql1);
        int lastYearCount1 = ObjectUtil.isEmpty(lastyearmap1.get("total")) ? 0
                : Integer.parseInt(lastyearmap1.get("total").toString());
        //计算增长状态及差值
        boolean isIncrease1 = currentCount1 > lastYearCount1;
        int trendValue1 = isIncrease1 ? (currentCount1 - lastYearCount1) : (lastYearCount1 - currentCount1);
        Map<String, Object> hashMap1 = new HashMap<>();
        hashMap1.put("title", "用车次数");
        hashMap1.put("curentyear", currentCount1);
        hashMap1.put("lastyear", lastYearCount1);
        hashMap1.put("trendValue", trendValue1);
        hashMap1.put("isIncrease", isIncrease1);
        hashMap1.put("total", totalCount1);
        rs.add(hashMap1);


        //维修次数统计
        String sql1 = "select count(*) as total from t_vehicle_maintenance_records where isdeleted=0  ";
        Map<String, Object> map2 = crudService.queryMapBySql(sql1);
        int totalCount2 = ObjectUtil.isEmpty(map2.get("total")) ? 0
                : Integer.parseInt(map2.get("total").toString());
        //查询本年度维修次数
        String thisYearsql2=sql1 +
                "and EXTRACT(YEAR from c_maintenance_date)=EXTRACT(YEAR FROM CURRENT_DATE) ";
        Map<String, Object> yaermap2 = super.queryMapBySql(thisYearsql2);
        int currentCount2= ObjectUtil.isEmpty(yaermap2.get("total")) ? 0
                : Integer.parseInt(yaermap2.get("total").toString());
        //查询去年车辆总数
        String lastYearSql2=sql1 +
                "and EXTRACT(YEAR from c_maintenance_date)=EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 year') ";
        Map<String, Object> lastyearmap2 = super.queryMapBySql(lastYearSql2);
        int lastYearCount2 = ObjectUtil.isEmpty(lastyearmap2.get("total")) ? 0
                : Integer.parseInt(lastyearmap2.get("total").toString());
        //计算增长状态及差值
        boolean isIncrease2 = currentCount2 > lastYearCount2;
        int trendValue2 = isIncrease2 ? (currentCount2 - lastYearCount2) : (lastYearCount2 - currentCount2);
        Map<String, Object> hashMap2 = new HashMap<>();
        hashMap2.put("title", "维修次数");
        hashMap2.put("curentyear", currentCount2);
        hashMap2.put("lastyear", lastYearCount2);
        hashMap2.put("trendValue", trendValue2);
        hashMap2.put("isIncrease", isIncrease2);
        hashMap2.put("total", totalCount2);
        rs.add(hashMap2);



        //获取车险次数
        String sql2 = "select count(*) as total from t_vehicle_insurance_record where isdeleted=0 ";
        Map<String, Object> map3 = crudService.queryMapBySql(sql2);
        int totalCount3 = ObjectUtil.isEmpty(map3.get("total")) ? 0
                : Integer.parseInt(map3.get("total").toString());
        //查询本年度出险次数
        String thisYearsql3=sql2 +
                "and c_insurance_year=EXTRACT(YEAR FROM CURRENT_DATE)::TEXT ";
        Map<String, Object> yaermap3 = super.queryMapBySql(thisYearsql3);
        int currentCount3= ObjectUtil.isEmpty(yaermap3.get("total")) ? 0
                : Integer.parseInt(yaermap3.get("total").toString());
        //查询去年出险次数
        String lastYearSql3=sql2 +
                "and c_insurance_year=EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 year')::TEXT ";
        Map<String, Object> lastyearmap3 = super.queryMapBySql(lastYearSql3);
        int lastYearCount3 = ObjectUtil.isEmpty(lastyearmap3.get("total")) ? 0
                : Integer.parseInt(lastyearmap3.get("total").toString());
        //计算增长状态及差值
        boolean isIncrease3 = currentCount3 > lastYearCount3;
        int trendValue3 = isIncrease3 ? (currentCount3 - lastYearCount3) : (lastYearCount3 - currentCount3);
        Map<String, Object> hashMap3 = new HashMap<>();
        hashMap3.put("title", "出险次数");
        hashMap3.put("curentyear", currentCount3);
        hashMap3.put("lastyear", lastYearCount3);
        hashMap3.put("trendValue", trendValue3);
        hashMap3.put("isIncrease", isIncrease3);
        hashMap3.put("total", totalCount3);
        rs.add(hashMap3);


        //获取燃油加注次数
        String sql3="select count(*) as total from t_vehicle_refuel_record where isdeleted=0 ";
        Map<String, Object> map4 = crudService.queryMapBySql(sql3);
        int totalCount4 = ObjectUtil.isEmpty(map4.get("total")) ? 0
                : Integer.parseInt(map4.get("total").toString());
        //查询本年度燃油加注次数
        String thisYearsql4=sql3 +
                "and EXTRACT(YEAR from c_refueling_time)=EXTRACT(YEAR FROM CURRENT_DATE) ";
        Map<String, Object> yaermap4 = super.queryMapBySql(thisYearsql4);
        int currentCount4= ObjectUtil.isEmpty(yaermap4.get("total")) ? 0
                : Integer.parseInt(yaermap4.get("total").toString());
        //查询去年燃油加注次数
        String lastYearSql4=sql3 +
                "and EXTRACT(YEAR from c_refueling_time)=EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 year') ";
        Map<String, Object> lastyearmap4 = super.queryMapBySql(lastYearSql4);
        int lastYearCount4 = ObjectUtil.isEmpty(lastyearmap4.get("total")) ? 0
                : Integer.parseInt(lastyearmap4.get("total").toString());
        //计算增长状态及差值
        boolean isIncrease4 = currentCount4 > lastYearCount4;
        int trendValue4 = isIncrease4 ? (currentCount4 - lastYearCount4) : (lastYearCount4 - currentCount4);
        Map<String, Object> hashMap4 = new HashMap<>();
        hashMap4.put("title", "燃油加注次数");
        hashMap4.put("curentyear", currentCount4);
        hashMap4.put("lastyear", lastYearCount4);
        hashMap4.put("trendValue", trendValue4);
        hashMap4.put("isIncrease", isIncrease4);
        hashMap4.put("total",totalCount4);
        rs.add(hashMap4);
        return rs;
    }

    /**
     * 车辆统计[维修次数]
     * @return
     */
    public List<Map<String, Object>> getVehicles() {
        // 获取当前年份
        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();
        //获取每天的维修次数
        String querySql = "select v.c_car_number AS plateNumber,count(*) as count from t_vehicle_maintenance_records as m  " +
                "join t_vehicle as v on m.c_vehicle_id=v.vehicleid " +
                "where " +
                "m.isdeleted = 0 " +
                "AND EXTRACT(YEAR FROM m.createdon) ='%s' " +
                "GROUP BY " +
                "v.c_car_number " +
                "ORDER BY " +
                "count desc ";
        List<Map<String, Object>>  nm = super.queryListBySql(String.format(querySql,currentYear));
        Map<String, Object> rustMap = new HashMap<>();
        // 提取所有车牌号作为y轴（纵坐标）
        List<String> plateNumbers = nm.stream()
                .map(item -> (String) item.get("plateNumber"))
                .collect(Collectors.toList());
        rustMap.put("yAxis", plateNumbers);
        // 定义x轴数据
        List<String> xAxis = Collections.singletonList("维修");
        rustMap.put("xAxis", xAxis);
        // 提取每个车牌号的加注次数作为数据
        List<Integer> data = nm.stream()
                .map(item -> Integer.parseInt(String.valueOf(item.get("count"))))
                .collect(Collectors.toList());
        rustMap.put("data", data);
        // 构建series数据
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "维修");
        seriesMap.put("data", data);
        List<Map<String, Object>> series = Collections.singletonList(seriesMap);
        // 返回结果
        return Arrays.asList(rustMap, new HashMap<String, Object>() {{
            put("series", series);
        }});
    }

    /**
     * 车辆统计[燃油加注]
     * @return
     */
    public List<Map<String, Object>> getVehiclePurchaseAmount() {
        // 获取当前年份
        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();

        String querySql2 = "SELECT " +
                "v.c_car_number AS plateNumber, " +
                "COUNT(*) AS count " +
                "FROM " +
                "t_vehicle_refuel_record vr " +
                "join t_vehicle as v on vr.c_vehicle_id=v.vehicleid " +
                "where " +
                "vr.isdeleted = 0 " +
                "AND EXTRACT(YEAR FROM vr.createdon) ='%s' " +
                "GROUP BY " +
                "v.c_car_number " +
                "ORDER BY " +
                "count DESC";
        List<Map<String, Object>>  nm = super.queryListBySql(String.format(querySql2,currentYear));
        Map<String, Object> rustMap = new HashMap<>();
        // 提取所有车牌号作为y轴（纵坐标）
        List<String> plateNumbers = nm.stream()
                .map(item -> (String) item.get("plateNumber"))
                .collect(Collectors.toList());
        rustMap.put("yAxis", plateNumbers);
        // 定义x轴数据
        List<String> xAxis = Collections.singletonList("燃油加注");
        rustMap.put("xAxis", xAxis);
        // 提取每个车牌号的加注次数作为数据
        List<Integer> data = nm.stream()
                .map(item -> Integer.parseInt(String.valueOf(item.get("count"))))
                .collect(Collectors.toList());
        rustMap.put("data", data);
        // 构建series数据
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "燃油加注");
        seriesMap.put("data", data);
        List<Map<String, Object>> series = Collections.singletonList(seriesMap);
        // 返回结果
        return Arrays.asList(rustMap, new HashMap<String, Object>() {{
            put("series", series);
        }});
    }

    /**
     * 车辆统计[出险次数]
     * @return
     */
    public List<Map<String, Object>> getVehicleRepairAmount() {
        // 获取当前年份
        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();
        String querySql3 = "select v.c_car_number AS plateNumber,count(*) as count from t_vehicle_insurance_record as r " +
                "join t_vehicle as v on r.c_vehicle_id=v.vehicleid " +
                "where " +
                "r.isdeleted = 0 " +
                "AND EXTRACT(YEAR FROM r.createdon) ='%s' " +
                "GROUP BY " +
                "v.c_car_number " +
                "ORDER BY " +
                "count desc";
        List<Map<String, Object>>  nm = super.queryListBySql(String.format(querySql3,currentYear));
        Map<String, Object> rustMap = new HashMap<>();
        // 提取所有车牌号作为y轴（纵坐标）
        List<String> plateNumbers = nm.stream()
                .map(item -> (String) item.get("plateNumber"))
                .collect(Collectors.toList());
        rustMap.put("yAxis", plateNumbers);
        // 定义x轴数据
        List<String> xAxis = Collections.singletonList("出险");
        rustMap.put("xAxis", xAxis);
        // 提取每个车牌号的加注次数作为数据
        List<Integer> data = nm.stream()
                .map(item -> Integer.parseInt(String.valueOf(item.get("count"))))
                .collect(Collectors.toList());
        rustMap.put("data", data);
        // 构建series数据
        Map<String, Object> seriesMap = new HashMap<>();
        seriesMap.put("name", "出险");
        seriesMap.put("data", data);
        List<Map<String, Object>> series = Collections.singletonList(seriesMap);
        // 返回结果
        return Arrays.asList(rustMap, new HashMap<String, Object>() {{
            put("series", series);
        }});
    }

    /**
     * 房产顶部统计
     * @return
     */
    public List<Map<String, Object>> getRealEstateTopStatistics() {
        List<Map<String, Object>> resultList = new ArrayList<>();
        // 单位及编制总数
        String unitSql = "select count(1) as total,(select count(1)  from t_unit tu where isdeleted = 0 and c_parent_id is null) as parent_num," +
                "(select count(1)  from t_unit tu where isdeleted = 0 and c_parent_id is not null) as child_num " +
                "from t_unit where isdeleted = 0";
        String rankSql = "select COALESCE(SUM(c_actual_number), 0) as rank_num from t_vehicle_unit_rank_realestate where isdeleted = 0 and c_rank_type = 1 ";
        Map<String, Object> unitMap = crudService.queryMapBySql(unitSql);
        Map<String, Object> rankMap = crudService.queryMapBySql(rankSql);
        Map<String, Object> map1 = new HashMap<>();
        map1.put("width","1.95cqw");
        map1.put("height","1.8cqw");
        map1.put("icon","/img/dashboard/icon-1.png");
        map1.put("label","本级"+unitMap.get("parent_num")+"家/所属单位"+unitMap.get("child_num"));
        map1.put("value",unitMap.get("total"));
        map1.put("trendValue","106");
        map1.put("type","rise");
        map1.put("unit","家");
        map1.put("remark", "编制总人数:"+rankMap.get("rank_num")+"人");
        resultList.add(map1);
        // 坐落数量/面积
        String locationSql = "select count(1) as location_num,SUM(COALESCE(c_jianzhu_area, 0)) as location_area from t_real_estate_located where isdeleted = 0";
        Map<String, Object> locationMap = crudService.queryMapBySql(locationSql);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("width","1.65cqw");
        map2.put("height","1.95cqw");
        map2.put("icon","/img/dashboard/icon-2.png");
        map2.put("label","坐落数量/面积");
        map2.put("value",locationMap.get("location_num"));
        map2.put("trendValue","106");
        map2.put("type","rise");
        map2.put("unit","处");
        map2.put("remark", locationMap.get("location_area")+"m²");
        resultList.add(map2);
        // 楼栋数量/面积
        String buildingSql = "select count(1) as building_num,SUM(COALESCE(c_ground_area, 0))+SUM(COALESCE(c_underground_area, 0))+SUM(COALESCE(c_civil_defense_area, 0)) as building_area from t_real_estate_building where isdeleted = 0";
        Map<String, Object> buildingMap = crudService.queryMapBySql(buildingSql);
        Map<String, Object> map3 = new HashMap<>();
        map3.put("width","1.65cqw");
        map3.put("height","1.65cqw");
        map3.put("icon","/img/dashboard/icon-3.png");
        map3.put("label","楼栋数量/面积");
        map3.put("value",buildingMap.get("building_num"));
        map3.put("trendValue","106");
        map3.put("type","rise");
        map3.put("unit","栋");
        map3.put("remark", buildingMap.get("building_area")+"m²");
        resultList.add(map3);
        // 出租房屋/土地面积
        String rentSql = "select case when SUM(COALESCE(c_building_area, 0)) is not null then SUM(COALESCE(c_building_area, 0)) else 0 end as rent_room_num," +
                "case when SUM(COALESCE(c_used_area, 0)) is not null then SUM(COALESCE(c_used_area, 0)) else 0 end as rent_land_num " +
                "from t_real_estate_room where isdeleted = 0 and c_use_status = 10";
        Map<String, Object> rentMap = crudService.queryMapBySql(rentSql);
        Map<String, Object> map4 = new HashMap<>();
        map4.put("width","1.95cqw");
        map4.put("height","1.75cqw");
        map4.put("icon","/img/dashboard/icon-4.png");
        map4.put("label","出租房屋/土地面积");
        map4.put("value",rentMap.get("rent_room_num"));
        map4.put("trendValue","106");
        map4.put("type","decline");
        map4.put("unit","m²");
        map4.put("remark", rentMap.get("rent_land_num")+"m²");
        resultList.add(map4);
        // 租用房屋/土地面积
        String hireSql = "select case when SUM(COALESCE(c_building_area, 0)) is not null then SUM(COALESCE(c_building_area, 0)) else 0 end as hire_room_num," +
                "case when SUM(COALESCE(c_used_area, 0)) is not null then SUM(COALESCE(c_used_area, 0)) else 0 end as hire_land_num " +
                "from t_real_estate_room where isdeleted = 0 and c_use_status = 10";
        Map<String, Object> hireMap = crudService.queryMapBySql(hireSql);
        Map<String, Object> map5 = new HashMap<>();
        map5.put("width","1.8cqw");
        map5.put("height","1.25cqw");
        map5.put("icon","/img/dashboard/icon-5.png");
        map5.put("label","租用房屋/土地面积");
        map5.put("value",hireMap.get("hire_room_num"));
        map5.put("trendValue","106");
        map5.put("type","decline");
        map5.put("unit","m²");
        map5.put("remark", hireMap.get("hire_land_num")+"m²");
        resultList.add(map5);
        return resultList;
    }

    /**
     * @Description: 采购发放数量年度统计
     * @Author: jqp
     * @Date: 2025年5月16日10:28:45
     * @lastModifiedDate: 2025年5月16日10:28:49
     * @Version: 1.0.1
     * @return ResponseBean<JSONObject>
     */
//获取统计采购和发放每个年度数量
    public JSONObject getPurchaseAndGrant(){
        //全量查询计划批次
        String getClothingPlanBatchSQL = "select clothing_plan_batchid,c_plan_year from t_clothing_plan_batch where isdeleted = 0";
        List<Map<String, Object>> clothingPlanBatchList = crudService.queryListBySql(getClothingPlanBatchSQL);
        Map<String, Map<String, Object>> clothingPlanBatchMapList = clothingPlanBatchList.stream().collect(Collectors.toMap(key -> (String) key.get("clothing_plan_batchid"), value -> value));
        //查询人员和明细表
        String getPersonAndDetailsSQL = "SELECT \n" +
                "    dp.clothing_distributionpersonnelid,\n" +
                "    dp.c_status_info,\n" +
                "    dp.c_planned_batch_id,\n" +
                "    dp.c_user_id,\n" +
                "    dd.clothing_distribution_detailsid,\n" +
                "    dd.c_apply_num,\n" +
                "    dd.c_add_num,\n" +
                "    dd.c_en_num,\n" +
                "    dd.c_re_num\n" +
                "FROM \n" +
                "    t_clothing_distributionpersonnel dp,\n" +
                "    t_clothing_distribution_details dd\n" +
                "WHERE \n" +
                "    dp.c_planned_batch_id = dd.c_planned_batch_id\n" +
                "    AND dp.c_user_id = dd.c_personal_id AND dp.isdeleted = 0 AND dd.isdeleted = 0 AND dp.c_status_info = 6";
        List<Map<String, Object>> personAndDetailsList = crudService.queryListBySql(getPersonAndDetailsSQL);
        //筛选人员中状态为已经发放的数据
        JSONObject yearCount = JSONUtil.createObj();//数据结构为{年份：{采购数量：0，发放数量：0,}}
        for (Map<String, Object> personAndDetails : personAndDetailsList) {
            String cPlannedBatchId = (String) personAndDetails.get("c_planned_batch_id");
            Map<String, Object> clothingPlanBatch = clothingPlanBatchMapList.get(cPlannedBatchId);
            Integer cApplyNum = (Integer) personAndDetails.get("c_apply_num");//发放数量
            Integer cAddNum = personAndDetails.get("c_add_num")==null?0:(Integer) personAndDetails.get("c_add_num");//增发数量
//            Integer cEnNum = personAndDetails.get("c_en_num") ==null?0:(Integer) personAndDetails.get("c_en_num");//强制数量
            Integer cReNum = personAndDetails.get("c_re_num")== null?0:(Integer) personAndDetails.get("c_re_num");//补发数量
            Integer grantSum = cApplyNum+cAddNum+cReNum;
            if(yearCount.containsKey((String)clothingPlanBatch.get("c_plan_year"))){//如果年份存在直接处理该年份的发放数量
                JSONObject count = yearCount.getJSONObject((String) clothingPlanBatch.get("c_plan_year"));
                count.set("发放数量",count.getInt("发放数量")+grantSum);
            }else{
                //创建采购数量发放数量的json
                JSONObject count = JSONUtil.createObj();
                count.set("采购数量",0);
                count.set("发放数量",grantSum);
                yearCount.set((String) clothingPlanBatch.get("c_plan_year"),count);
            }
        }

        //处理采购数量
        String getPurchaseSQL = "SELECT\n" +
                "  ci.clothing_contract_infoid,\n" + //被装登记主键id
                "  ci.c_year_contract_info,\n" + //被装登记年份
                "  cd.clothing_contract_detailsid,\n" + //被装合同明细主键id
                "  cd.c_num\n" + //采购数量
                "FROM\n" +
                "  t_clothing_contract_details cd,\n" +
                "  t_clothing_contract_info ci\n" +
                "WHERE\n" +
                "  ci.clothing_contract_infoid = mdclothing_contract_infoid AND ci.isdeleted = 0 AND cd.isdeleted = 0";
        List<Map<String, Object>> purchaseList = crudService.queryListBySql(getPurchaseSQL);
        for (Map<String, Object> purchase : purchaseList) {
            String cYearContractInfo = (String) purchase.get("c_year_contract_info");//年份
            Integer cNum = (Integer) purchase.get("c_num");//采购数量
            if(yearCount.containsKey(cYearContractInfo)){//如果年份存在直接处理该年份的发放数量
                JSONObject count = yearCount.getJSONObject(cYearContractInfo);
                count.set("采购数量",count.getInt("采购数量")+cNum);
            }else{
                //创建采购数量发放数量的json
                JSONObject count = JSONUtil.createObj();
                count.set("采购数量",cNum);
                count.set("发放数量",0);
                yearCount.set(cYearContractInfo,count);
            }
        }


        //构建返回json
        //{yAxis:["采购数量"，"发放数量"],xAxis:["2025","2026".......],series:[{data:[数量顺序和年份对应],name:"采购数量"},{data:[数量顺序和年份对应],name:"发放数量"}]}
        List<Integer> yearList = yearCount.keySet().stream().map(item -> Integer.valueOf(item)).sorted().collect(Collectors.toList());
        JSONArray yAxis = new JSONArray();
        yAxis.add("采购数量");
        yAxis.add("发放数量");

        JSONArray caigou = new JSONArray();
        JSONArray fafang = new JSONArray();

        for (Integer year : yearList) {
            JSONObject jsonObject = yearCount.getJSONObject(String.valueOf(year));
            caigou.add(jsonObject.getInt("采购数量"));
            fafang.add(jsonObject.getInt("发放数量"));
        }
        JSONArray series = new JSONArray();
        series.add(new JSONObject().set("data",caigou).set("name","采购数量"));
        series.add(new JSONObject().set("data",fafang).set("name","发放数量"));
        JSONArray xAxis = new JSONArray();
        xAxis.addAll(yearList);
        JSONObject result = new JSONObject()
                .set("yAxis", yAxis)
                .set("xAxis", xAxis)
                .set("series",series);

        return result;

    }
    /**
     * @Description: 获取被装仪表盘顶部统计（没预算金额）
     * @Author: jqp
     * @Date: 2025年5月16日15:23:23
     * @lastModifiedDate: 2025年5月16日15:23:27
     * @Version: 1.0.1
     * @return ResponseBean<JSONObject>
     */
    public JSONObject getLoadedTopStatistics(){
        JSONObject result = JSONUtil.createObj();
        //==================================处理总人数========================================================
        //统计总人数 查询被装人员总数
        String allPeopleCountSQL = "SELECT COUNt(*) FROM t_clothing_user where isdeleted = 0";

        Map<String, Object> allPeopleCountMap = crudService.queryMapBySql(allPeopleCountSQL);
        result.set("allPeopleCount",allPeopleCountMap.get("count"));
        //===================================处理当年和去年新警人数======================================================
        //查询新警人数 根据被装人员查询全向用户详情中的首发年度是否为当前年的数量
        String newPoliceCountSQL = "SELECT \n" +
                "    COUNT(*)\n" +
                "FROM \n" +
                "    t_clothing_user cs\n" +
                "JOIN \n" +
                "    t_user_details ud ON cs.c_user_detail = ud.user_detailsid\n" +
                "WHERE \n" +
                "    cs.isdeleted = 0 \n" +
                "    AND ud.isdeleted = 0\n" +
                "    AND EXTRACT(YEAR FROM ud.c_first_release_date) = EXTRACT(YEAR FROM CURRENT_DATE)";
        String lastYearNewPoliceCountSQL = newPoliceCountSQL + " - 1";
        Map<String, Object> newPoliceCountMap = crudService.queryMapBySql(newPoliceCountSQL);
        Map<String, Object> lastYearNewPoliceCountMap = crudService.queryMapBySql(lastYearNewPoliceCountSQL);
        result.set("newPoliceCount",newPoliceCountMap.get("count"));
        result.set("lastYearNewPoliceCount",lastYearNewPoliceCountMap.get("count"));

        //==================================库存明细统计===============================================
        //库存数量 查询库存明细中状态为使用中的项中素有当前余额数量之和
        String inventoryCountSQL = "SELECT SUM(c_current_quantity) FROM t_clothing_inventory where isdeleted = 0 AND c_state = 1";
        Map<String, Object> inventoryCountMap = crudService.queryMapBySql(inventoryCountSQL);
        result.set("inventoryCount",inventoryCountMap.get("sum"));
        //======================================处理预算金额===========================================
        //暂时还不知道咋算

        //========================================处理当年和去年的发放数量======================================================
        //查询计划批次 查詢当年和去年
        String getClothingPlanBatchSQL = "SELECT \n" +
                "    clothing_plan_batchid,\n" +
                "    c_plan_year \n" +
                "FROM \n" +
                "    t_clothing_plan_batch \n" +
                "WHERE \n" +
                "    isdeleted = 0\n" +
                "    AND c_plan_year::INTEGER BETWEEN \n" +
                "        EXTRACT(YEAR FROM CURRENT_DATE) - 1 \n" +
                "        AND EXTRACT(YEAR FROM CURRENT_DATE)";
        List<Map<String, Object>> clothingPlanBatchList = crudService.queryListBySql(getClothingPlanBatchSQL);
        Map<String, Map<String, Object>> clothingPlanBatchMapList = clothingPlanBatchList.stream().collect(Collectors.toMap(key -> (String) key.get("clothing_plan_batchid"), value -> value));


        //查询已发放的人员和明细表
        String getPersonAndDetailsSQL = "SELECT \n" +
                "    dp.clothing_distributionpersonnelid,\n" +
                "    dp.c_status_info,\n" +
                "    dp.c_planned_batch_id,\n" +
                "    dp.c_user_id,\n" +
                "    dd.clothing_distribution_detailsid,\n" +
                "    dd.c_apply_num,\n" +
                "    dd.c_add_num,\n" +
                "    dd.c_en_num,\n" +
                "    dd.c_re_num\n" +
                "FROM \n" +
                "    t_clothing_distributionpersonnel dp,\n" +
                "    t_clothing_distribution_details dd\n" +
                "WHERE \n" +
                "    dp.c_planned_batch_id = dd.c_planned_batch_id\n" +
                "    AND dp.c_user_id = dd.c_personal_id AND dp.isdeleted = 0 AND dd.isdeleted = 0 AND dp.c_status_info = 6";
        List<Map<String, Object>> personAndDetailsList = crudService.queryListBySql(getPersonAndDetailsSQL);
        personAndDetailsList = personAndDetailsList.stream().filter(item ->clothingPlanBatchMapList.containsKey((String)item.get("c_planned_batch_id"))).collect(Collectors.toList());

        JSONObject fafangJson = JSONUtil.createObj();
        int year = DateUtil.year(new Date());
        fafangJson.set(String.valueOf(year),0);
        fafangJson.set(String.valueOf(year-1),0);
        for (Map<String, Object> personAndDetails : personAndDetailsList) {
            String cPlannedBatchId = (String) personAndDetails.get("c_planned_batch_id");
            Map<String, Object> clothingPlanBatch = clothingPlanBatchMapList.get(cPlannedBatchId);
            String cPlanYear = (String) clothingPlanBatch.get("c_plan_year");
            Integer cApplyNum =  ObjectUtil.isNotEmpty(personAndDetails.get("c_apply_num"))?(Integer) personAndDetails.get("c_apply_num"):0;//发放数量
            Integer cAddNum =  ObjectUtil.isNotEmpty(personAndDetails.get("c_add_num"))?(Integer) personAndDetails.get("c_add_num"):0;//增发数量
            Integer cEnNum = ObjectUtil.isNotEmpty(personAndDetails.get("c_en_num"))?(Integer) personAndDetails.get("c_en_num"):0;//强制数量
            Integer cReNum = ObjectUtil.isNotEmpty( personAndDetails.get("c_re_num"))?(Integer) personAndDetails.get("c_re_num"):0;//补发数量
            Integer grantSum = cApplyNum+cAddNum+cReNum+cEnNum;
            fafangJson.set(cPlanYear,fafangJson.getInt(cPlanYear)+grantSum);
        }
        result.set("fafangCount",fafangJson.getInt(String.valueOf(year)));
        result.set("lastYearFafangCount",fafangJson.getInt(String.valueOf(year-1)));

        return result;
    }


    //逐月对各供应商、分类的采购成本进行核算
    public Map<String, List<BigDecimal>> getSupplierrocurementCosts() {
        //返回值以供应商id-供应商名字,采购成本的形式存储
        Map<String, List<BigDecimal>> result = new HashMap<>();

//        //map中存储供应商id列表数据(supplierId)
//        List<String> supplierIdList = map.get("supplierId");
////        List<String> categoryIdList = map.get("categoryId");
//        if (ObjectUtil.isEmpty(supplierIdList)) {
//            return result;
//        }
        StringBuilder sql = new StringBuilder("select t1.supplier_id,tcs.c_supplier_name,t1.oper_date,t1.total_all_price\n" +
                "from t_consumable_supplier tcs left join (\n" +
                "select  tcii.c_supplier_id supplier_id,to_char(tcid.c_oper_time, 'MM') oper_date,sum(tcii.c_all_price) total_all_price\n" +
                "from  t_consumable_in_head tcid left join t_consumable_in_item tcii \n" +
                "on tcid.consumable_in_headid=tcii.mdconsumable_in_headid\n" +
                "left join t_consumable_management tcm \n" +
                "on tcii.c_material_id=tcm.consumable_managementid\n" +
                "where tcid.c_oper_time>=DATE_TRUNC('year', CURRENT_DATE)\n" +
                "and tcid.c_oper_time< DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                "and (tcid.isdeleted=0 or tcid.isdeleted is null ) and tcii.isdeleted=0\n" +
                "group by tcii.c_supplier_id,oper_date\n" +
                "order by oper_date asc \n" +
                ") t1 \n" +
                "on tcs.consumable_supplierid=t1.supplier_id\n" +
                "where tcs.isdeleted=0 ");
//        for (int i = 0; i < supplierIdList.size(); i++) {
//            if (i == supplierIdList.size() - 1) {
//                sql.append("'%s')");
//                break;
//            }
//            sql.append("'%s',");
//        }
//        sql.append(" and tcm.c_category in(");
//        for (int i = 0; i < categoryIdList.size(); i++) {
//            if (i == categoryIdList.size() - 1) {
//                sql.append("'%s')");
//                break;
//            }
//            sql.append("'%s',");
//        }
//        sql.append(" and tcid.c_oper_time>=DATE_TRUNC('year', CURRENT_DATE)\n" +
//                "and tcid.c_oper_time< DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
//                "and tcid.isdeleted=0 and tcii.isdeleted=0\n" +
//                "group by tcii.c_supplier_id,oper_date\n" +
//                "order by oper_date asc");
//        supplierIdList.addAll(categoryIdList);
        //对数据进行遍历查询，查询每个供应商今年对应的商品的采购金额
//        String newSql = String.format(sql.toString(), supplierIdList.toArray());
        List<Map<String, Object>> list = crudService.queryListBySql(sql.toString());
        if (ObjectUtil.isEmpty(list)) {

            result.put("", getMonthListGenerator());
        }

//        t1.supplier_id,tcs.c_supplier_name,t1.oper_date,t1.total_all_price   Map<String, List<BigDecimal>> result = new HashMap<>();
        //封装要返回的数据
        encapData(list, result, "getSupplierrocurementCosts");

        return result;


    }

    //封装要返回的数据
    private void encapData(List<Map<String, Object>> list, Map<String, List<BigDecimal>> result, String methodName) {
        String[] keys = new String[2];
        if (methodName.equals("getSupplierrocurementCosts")) {
            keys[0] = "supplier_id";
            keys[1] = "c_supplier_name";
            resolveData(list, result, methodName, "-", keys);
        } else if (methodName.equals("getConsumeAndSpecification")) {
            keys[0] = "consumables_name";
            resolveData(list, result, methodName, null, keys);
        }


    }

    private void resolveData(List<Map<String, Object>> list, Map<String, List<BigDecimal>> result, String methodName, String joinKey, String... keys) {
        //获取供应商id-供应商名字
        List<String> supplierIdAndName = list.stream().
                map(l -> {
                    String s = null;
                    if (joinKey == null) {
                        s = l.get(keys[0]) + "";
                    } else {
                        s = l.get(keys[0]) + joinKey + (l.get(keys[1]));
                    }
                    return s;

                }).
                distinct().collect(Collectors.toList());

        //处理result数据
        for (String s : supplierIdAndName) {
            //是否填充key的标识
            boolean flag = false;
            for (Map<String, Object> l : list) {
                if (joinKey != null ? s.equals(l.get(keys[0]) + joinKey + (l.get(keys[1])))
                        : s.equals(l.get(keys[0]) + "")) {
                    if (!flag) {
                        result.put(s, getMonthListGenerator());
                        flag = true;
                    }
                    //进行result数据的处理
                    List<BigDecimal> monthList = result.get(s);
                    encaDate(l, monthList, methodName);
                }

            }
        }
    }

    private void encaDate(Map<String, Object> data, List<BigDecimal> monthList, String methodName) {
        //获取月份
        int monthIndex = 0;
        try {
            monthIndex = Integer.valueOf(data.get("oper_date").toString()) - 1;
            if (methodName.equals("getSupplierrocurementCosts")) {

                monthList.set(monthIndex, new BigDecimal(data.get("total_all_price") + ""));
            } else if (methodName.equals("getConsumeAndSpecification")) {
                monthList.set(monthIndex, new BigDecimal(data.get("avg_price") + ""));
            }


        } catch (NumberFormatException e) {
            System.out.println("monthIndex" + monthIndex);
        }
    }

    //获取01到当前月份的数据
    private List<BigDecimal> getMonthListGenerator() {
        // 获取当前月份（1-12）
        int currentMonth = LocalDate.now().getMonthValue();

        // 创建存储月份的List
        List<BigDecimal> months = new ArrayList<>();

        // 从1月添加到当前月份
        for (int i = 1; i <= currentMonth; i++) {

            months.add(new BigDecimal(0));
        }
        return months;

    }

    //消耗品逐月对按品名、规格对采购平均价趋势进行分析
    public Map<String, List<BigDecimal>> getConsumeAndSpecification() {
        Map<String, List<BigDecimal>> result = new HashMap<>();
//        List<Map<String, Object>> result = new ArrayList<>();
//        //list存储商品id和规格以（商品id/规格）的形式存储
//        if (ObjectUtil.isEmpty(list)) {
//            return result;
//        }

        StringBuilder sql = new StringBuilder("select material_specification.consumables_name consumables_name ,to_char(tcid.c_oper_time, 'MM') oper_date,\n" +
                "avg(tcii.c_all_price) avg_price\n" +
                "from t_consumable_in_head tcid left join t_consumable_in_item tcii \n" +
                "on tcid.consumable_in_headid=tcii.mdconsumable_in_headid\n" +
                "right join (select max(concat(consumable_managementid,'+',c_m_name, '/', c_specification)) consumables_name,consumable_managementid\n" +
                "from t_consumable_management\n" +
                "where isdeleted=0\n" +
                "group by consumable_managementid) material_specification\n" +
                "on tcii.c_material_id=material_specification.consumable_managementid\n" +
                "where (tcid.isdeleted=0  or tcid.isdeleted is null) and (tcii.isdeleted=0 or tcii.isdeleted is null) and tcid.c_oper_time>=DATE_TRUNC('year', CURRENT_DATE)\n" +
                "and tcid.c_oper_time< DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'\n" +
                "group by consumables_name,oper_date\n" +
                "order by oper_date asc");

//        for (int i = 0; i < list.size(); i++) {
//            if (i == list.size() - 1) {
//                sql.append("'%s')");
//                break;
//            }
//            sql.append("'%s',");
//        }
        //material_specification.consumables_name consumables_name ,to_char(tcid.c_oper_time, 'MM') oper_date,\n" +
        //                "avg(tcii.c_all_price) avg_price
        List<Map<String, Object>> list = crudService.queryListBySql(sql.toString());
        if (ObjectUtil.isEmpty(list)) {
            result.put("", getMonthListGenerator());
        }

        //封装要返回的数据
        encapData(list, result, "getConsumeAndSpecification");

        return result;
    }

}
