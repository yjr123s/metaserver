package cn.granitech.web.controller;



import cn.granitech.aop.annotation.EquipInsuranceDetailAnnotation;
import cn.granitech.business.service.entity.DashboardService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Description: 仪表盘自定义查询
 * @Author: Xing ShenDa
 * @Date: 2025/04/23
 * @Version: 1.0.1
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardContriller {

    @Autowired
    DashboardService dashboardService;


    /**
     * @Description: 食堂顶部统计[本月采购金额、本月采购需求、本月采购数量、供应商总数、本月消费金额]
     * @Author: Xing ShenDa
     * @Date: 2025/04/24
     * @lastModifiedDate: 2025/04/24
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @RequestMapping(value = "/getCanteenTopStatistics", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getInsuranceDetail() {
        List<Map<String, Object>> ret_list = dashboardService.getCanteenTopStatistics();
        return ResponseHelper.ok(ret_list, "success");
    }

    /**
     * @Description: 食堂顶部统计[本月食材采购数量排名统计]
     * @Author: Xing ShenDa
     * @Date: 2025/04/24
     * @lastModifiedDate: 2025/04/24
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @RequestMapping(value = "/getCanteenPurchaseQuantityRanking", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getCanteenPurchaseQuantityRanking() {
        Map<String, Object> ret_list = dashboardService.getCanteenPurchaseQuantityRanking();
        return ResponseHelper.ok(ret_list, "success");
    }


    /**
     * @Description: 食堂顶部统计[采购额月增长趋势]
     * @Author: Xing ShenDa
     * @Date: 2025/04/24
     * @lastModifiedDate: 2025/04/24
     * @Version: 1.0.1
     * @return ResponseBean<Map<String, Object>>
     */
    @RequestMapping(value = "/getCanteenPurchaseAmountTrend", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getCanteenPurchaseAmountTrend() {
        Map<String, Object> ret_list = dashboardService.getCanteenPurchaseAmountTrend();
        return ResponseHelper.ok(ret_list, "success");
    }

    /**
     * @Description: 装备统计[配置申请,采购金额,供应商数量,装备处置,装备维修]
     * @Author: liding
     * @Date: 2025/04/27
     * @lastModifiedDate: 2025/04/27
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @EquipInsuranceDetailAnnotation({0, 1, 2, 3, 4})
    @RequestMapping(value = "/getEquipInsuranceDetail", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getEquipInsuranceDetail() {
        List<Map<String, Object>> ret_list = dashboardService.getEquipStatistics();
        return ResponseHelper.ok(ret_list, "success");
    }
    /**
     * @Description: 装备资产类型统计[配置申请,采购金额,供应商数量,装备处置,装备维修]
     * @Author: liding
     * @Date: 2025/04/27
     * @lastModifiedDate: 2025/04/27
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    // @RequestMapping(value = "/getEquipType", method = RequestMethod.GET)
    // public ResponseBean<List<Map<String, Object>>> getEquipType() {
    //     List<Map<String, Object>> ret_list = dashboardService.getEquipType();
    //     return ResponseHelper.ok(ret_list, "success");
    // }



    /**
     * @Description: 项目管理采购金额统计
     * @Author: jqp
     * @Date: 2025年4月27日17:11:39
     * @lastModifiedDate: 2025年4月27日17:11:45
     * @Version: 1.0.1
     * @return ResponseBean<Map<String, Object>>
     */
    @GetMapping("/getProcProjectDateTotlePrice")
    public ResponseBean<Map<String, Object>> getProcProjectDateTotlePrice(){
        Map<String, Object> procProjectDateTotlePrice = dashboardService.getProcProjectDateTotlePrice();
        return ResponseHelper.ok(procProjectDateTotlePrice, "success");
    }


    /**
     * @Description:审批统计[本月已批,审核待批,审核驳回,当前预警]
     * @Author: songxinshi
     * @Date: 2025/05/05
     * @lastModifiedDate: 2025/05/05
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @GetMapping("/getNotificationStatistics")
    public ResponseBean<List<Map<String, Object>>> getNotification() {
        List<Map<String, Object>> ret_list = dashboardService.getNotificationStatistics();
        return ResponseHelper.ok(ret_list, "success");
    }
    /**
     * @Description:审批事项统计
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @GetMapping("/getApprovalStatistics")
    public ResponseBean<Map<String, Object>> getApprovalStatistics() {
        Map<String, Object> ret_list = dashboardService.getApprovalStatistics();
        return ResponseHelper.ok(ret_list, "success");
    }
    /**
     * @Description: 获取的待办事项
     * @return ResponseBean<Map<String, Object>>
     */
    @GetMapping("/getTodoList")
    public ResponseBean<Map<String, Object>> getTodoList() {
        Map<String, Object> ret_list = dashboardService.getTodoList();
        return ResponseHelper.ok(ret_list, "success");
    }

    /**
     * @Description: 物业顶部统计[人员总数、持证到期人员、工单待处理、工单处理中、工单已完成]
     * @Author: wzl
     * @Date: 2025/05/05
     * @lastModifiedDate: 2025/05/05
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @GetMapping("/getPropertyStatistics")
    public ResponseBean<List<Map<String, Object>>> getPropertyStatistics(){
        List<Map<String, Object>> propertyStatistics = dashboardService.getPropertyStatistics();
        return ResponseHelper.ok(propertyStatistics, "success");
    }

    /**
     * @Description: 工资党费顶部统计[发放工资金额、发放员工数、平均工资数、异常盘点]
     * @Author: wzl
     * @Date: 2025/05/05
     * @lastModifiedDate: 2025/05/05
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @GetMapping("/getSalaryStatistics")
    public ResponseBean<List<Map<String, Object>>> getSalaryStatistics(){
        List<Map<String, Object>> salaryStatistics = dashboardService.getSalaryStatistics();
        return ResponseHelper.ok(salaryStatistics, "success");
    }

    /**
     * @return List<Map < String, Object>>
     * @Description: 人员工资构成占比
     * @Author: wzl
     * @Date: 2025/05/06
     * @lastModifiedDate: 2025/05/06
     * @Version: 1.0.1
     */
    @GetMapping("/getCompositionRatioOfPersonnelWages")
    public ResponseBean<List<Map<String, Object>>> getCompositionRatioOfPersonnelWages(){
        List<Map<String, Object>> compositionRatioOfPersonnelWages = dashboardService.getCompositionRatioOfPersonnelWages();
        return ResponseHelper.ok(compositionRatioOfPersonnelWages, "success");
    }

    /**
     * @Description: 员工工资区间分布统计
     * @Author: wzl
     * @Date: 2025/05/06
     * @lastModifiedDate: 2025/05/06
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @GetMapping("/getSalaryRangeDistributionStatistics")
    public ResponseBean<List<Map<String, Object>>> getSalaryRangeDistributionStatistics(){
        List<Map<String, Object>> salaryRangeDistributionStatistics = dashboardService.getSalaryRangeDistributionStatistics();
        return ResponseHelper.ok(salaryRangeDistributionStatistics, "success");
    }
    /***
     * 消耗品管理顶部统计
     */

    @GetMapping("/getConsumeStatistics")
    public ResponseBean<List<Map<String, Object>>> getConsumeStatistics() {
        List<Map<String, Object>>  ret_list = dashboardService.getConsumeStatistics();
        return ResponseHelper.ok(ret_list, "success");
    }

    @GetMapping("/getConsumeStatisticsSum")
    public ResponseBean<Map<String, Object>> getConsumeStatisticsSum() {
        Map<String, Object> ret_list = dashboardService.getConsumeStatisticsSum();
        return ResponseHelper.ok(ret_list, "success");
    }

    //消耗品逐月对各供应商、分类的采购成本进行核算
    @PostMapping("/getSupplierrocurementCosts")
    public ResponseBean<Map<String, List<BigDecimal>>>getSupplierrocurementCosts() {
        Map<String, List<BigDecimal>> ret_list = dashboardService.getSupplierrocurementCosts();
        return ResponseHelper.ok(ret_list, "success");
    }

    //消耗品逐月对按品名、规格对采购平均价趋势进行分析
    @PostMapping("/getConsumeAndSpecification")
    public ResponseBean<Map<String, List<BigDecimal>>> getConsumeAndSpecification() {
        Map<String, List<BigDecimal>>ret_list = dashboardService.getConsumeAndSpecification();
        return ResponseHelper.ok(ret_list, "success");
    }

    @GetMapping("/getCostMonth")
    public ResponseBean<Map<String, Object>> getCostMonth() {
        Map<String, Object> ret_list = dashboardService.getCostMonth();
        return ResponseHelper.ok(ret_list, "success");
    }

    //车辆顶部统计[需求申请总数]
    @GetMapping("/getVehicleStatistics")
    public ResponseBean<List<Map<String, Object>>> getVehicleStatistics(){
        List<Map<String, Object>> vehicleStatistics = dashboardService.getVehicleStatistics();
        return ResponseHelper.ok(vehicleStatistics, "success");
    }

    //车辆统计[维修次数]
    @GetMapping("/getVehicles")
    public ResponseBean<List<Map<String, Object>>> getVehicles(){
        List<Map<String, Object>> vehiclestatistics = dashboardService.getVehicles();
        return ResponseHelper.ok(vehiclestatistics, "success");
    }
    //车辆统计[燃油加注]
    @GetMapping("/getVehiclePurchaseAmount")
    public ResponseBean<List<Map<String, Object>>> getVehiclePurchaseAmount(){
        List<Map<String, Object>> vehiclestatistics = dashboardService.getVehiclePurchaseAmount();
        return ResponseHelper.ok(vehiclestatistics, "success");
    }
    //车辆统计[出险次数]
    @GetMapping("/getVehicleRepairAmount")
    public ResponseBean<List<Map<String, Object>>> getVehicleRepairAmount(){
        List<Map<String, Object>> vehiclestatistics = dashboardService.getVehicleRepairAmount();
        return ResponseHelper.ok(vehiclestatistics, "success");
    }

    /**
     * @Description: 房产顶部统计
     * @Author: hxf
     * @Date: 2025/05/07
     * @lastModifiedDate: 2025/05/07
     * @Version: 1.0.1
     * @return List<Map<String, Object>>
     */
    @GetMapping("/getRealEstateTopStatistics")
    public ResponseBean<List<Map<String, Object>>> getRealEstateTopStatistics() {
        List<Map<String, Object>>  resultList = dashboardService.getRealEstateTopStatistics();
        return ResponseHelper.ok(resultList, "success");
    }


    /**
     * @Description: 民警健康顶部统计[已体检人数、体检指标异常人数、本次体检完成率、基本健康指标异常人数、疾病患病情况统计]
     * @Author: gsq
     * @Date: 2025/05/08
     * @lastModifiedDate: 2025/05/08
     * @Version: 1.0.1
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @RequestMapping(value = "/getHealthExaminationPerson", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getHealthExaminationPerson() {
        List<Map<String, Object>> ret_list = dashboardService.getHealthExaminationPerson();
        return ResponseHelper.ok(ret_list, "success");
    }
    /**
     * @Description: 采购发放数量年度统计
     * @Author: jqp
     * @Date: 2025年5月16日10:28:45
     * @lastModifiedDate: 2025年5月16日10:28:49
     * @Version: 1.0.1
     * @return ResponseBean<JSONObject>
     */
    @GetMapping("/getPurchaseAndGrant")
    public ResponseBean<JSONObject> getPurchaseAndGrant(){
        JSONObject purchaseAndGrant = dashboardService.getPurchaseAndGrant();
        return ResponseHelper.ok(purchaseAndGrant, "success");
    }

    /**
     * @Description: 获取被装仪表盘顶部统计（没预算金额）
     * @Author: jqp
     * @Date: 2025年5月16日15:23:23
     * @lastModifiedDate: 2025年5月16日15:23:27
     * @Version: 1.0.1
     * @return ResponseBean<JSONObject>
     */
    @GetMapping("/getLoadedTopStatistics")
    public ResponseBean<JSONObject> getLoadedTopStatistics(){
        JSONObject loadedTopStatistics = dashboardService.getLoadedTopStatistics();
        return ResponseHelper.ok(loadedTopStatistics, "success");
    }
}
