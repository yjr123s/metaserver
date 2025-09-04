package cn.granitech.web.controller;


import cn.granitech.business.service.entity.BigDataScreenService;
import cn.granitech.business.service.entity.WarningDataDashboardService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.json.JSONObject;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Author:jqp
 * @Date:2025年5月28日16:03:04
 * @Description:数据大屏接口
 */
@RestController()
@RequestMapping("/bigDataScreen")
public class BigDataScreenController {

    @Autowired
    BigDataScreenService bigDataScreenService;
    @Autowired
    private WarningDataDashboardService warningDataDashboardService;

    /**
     * @Description:获取最近六个月食堂采购数量
     * @Author:jqp
     * @Date:2025年5月28日17:30:39
     * @return
     */
    @GetMapping("/getCanteenPurchaseTotalByMounth")
    public ResponseBean<JSONObject> getCanteenPurchaseTotalByMounth(){
        JSONObject result = bigDataScreenService.getCanteenPurchaseTotalByMounth();
        return ResponseHelper.ok(result);
    }
    /**
     * @Description:获取最近六个月食堂采购金额
     * @Author:jqp
     * @Date:2025年5月28日18:03:29
     * @return
     */
    @GetMapping("/getCanteenPurchasePriceByMounth")
    public ResponseBean<JSONObject> getCanteenPurchasePriceByMounth(){
        JSONObject result = bigDataScreenService.getCanteenPurchasePriceByMounth();
        return ResponseHelper.ok(result);
    }
    /**
     * @Description:获取消耗品统计七个月份
     * @Author:jqp
     * @Date:2025年5月28日18:03:29
     * @return
     */
    @GetMapping("/getConsumableOutCountByMounth")
    public ResponseBean<JSONObject> getConsumableOutCountByMounth(){
        JSONObject result = bigDataScreenService.getConsumableOutCountByMounth();
        return ResponseHelper.ok(result);
    }

    /**
     * @Description:获取用房超标排名
     * @Author:jqp
     * @Date:2025年6月12日14:03:49
     * @return
     */
    @GetMapping("/getExcessiveUseHouseTop")
    public ResponseBean<JSONObject> getExcessiveUseHouseTop(String unitId){
        JSONObject result = bigDataScreenService.getExcessiveUseHouseTop(unitId);
        return ResponseHelper.ok(result);
    }
    /**
     * @Description:获取用房增长趋势
     * @Author:jqp
     * @Date:2025年6月12日17:53:07
     * @return
     */
    @GetMapping("/getUseHouseTrend")
    public ResponseBean<JSONObject> getUseHouseTrend(String unitId){
        JSONObject result = bigDataScreenService.getUseHouseTrend(unitId);
        return ResponseHelper.ok(result);
    }


    /**
     * @Description:获取子级单位
     * @Author:jqp
     * @Date:2025年6月12日18:30:21
     * @return
     */
    @GetMapping("/getChildUnit")
    public ResponseBean<List<Map<String, Object>>> getChildUnit(String parentUnitId, String administrativeCode){
        List<Map<String, Object>> childUnit = bigDataScreenService.getChildUnit(parentUnitId, administrativeCode);
        return ResponseHelper.ok(childUnit);
    }

    /**
     * 获取单位信息
     * @param unitId 单位id
     * @Author:jqp
     * @Date:2025年6月15日16:25:02
     * @return
     */
    @GetMapping("/getUnitInfo")
    public ResponseBean<Map<String, Object>> getUnitInfo(String unitId){
        Map<String, Object> unitInfo = bigDataScreenService.getUnitInfo(unitId);
        return ResponseHelper.ok(unitInfo);
    }

    /**
     * 查询预警数量
     * @param timeRangeCode 时间范围代码 (1=今日, 2=近30天, 3=本年)
     * @return 预警总数
     */
    @GetMapping("/queryTotalNumberOfWarnings")
    public ResponseBean queryTotalNumberOfWarnings(@RequestParam("timeRangeCode") Integer timeRangeCode) {
        Map<String, Object> result = warningDataDashboardService.queryTotalNumberOfWarnings(timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 按预警状态查询数量
     * @param timeRangeCode 时间范围代码
     * @return 按状态统计的数量
     */
    @GetMapping("/queryNumberOfAlertStatus")
    public ResponseBean queryNumberOfAlertStatus(@RequestParam("timeRangeCode") Integer timeRangeCode) {
        Map<String, Object> result = warningDataDashboardService.queryNumberOfAlertStatus(timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 预警分布
     * @param timeRangeCode 时间范围代码
     * @return 按级别分布的预警数量
     */
    @GetMapping("/queryEarlyWarningDistribution")
    public ResponseBean queryEarlyWarningDistribution(@RequestParam("timeRangeCode") Integer timeRangeCode) {
        Map<String, Object> result = warningDataDashboardService.queryEarlyWarningDistribution(timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 预警分类占比
     * @param timeRangeCode 时间范围代码
     * @return 按模块分类的占比
     */
    @GetMapping("/queryEarlyWarningClassificationProportion")
    public ResponseBean queryEarlyWarningClassificationProportion(@RequestParam("timeRangeCode") Integer timeRangeCode) {
        List<Map<String, Object>> result = warningDataDashboardService.queryEarlyWarningClassificationProportion(timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 预警趋势统计
     * @param timeRangeCode 时间范围代码
     * @return 按时间统计的趋势数据
     */
    @GetMapping("/queryWarningTrend")
    public ResponseBean queryWarningTrend(@RequestParam("timeRangeCode") Integer timeRangeCode) {
        List<Map<String, Object>> result = warningDataDashboardService.queryWarningTrend(timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 预警动态
     * @param timeRangeCode 时间范围代码
     * @param pageNo 页码
     * @param pageSize 每页数量
     * @return 预警动态列表
     */
    @GetMapping("/queryEarlyWarningUpdates")
    public ResponseBean queryEarlyWarningUpdates(
            @RequestParam("timeRangeCode") Integer timeRangeCode,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        List<Map<String, Object>> result = warningDataDashboardService.queryEarlyWarningUpdates(timeRangeCode, pageNo, pageSize);
        return ResponseHelper.ok(result);
    }

    /**
     * 单位预警排名统计
     * @param timeRangeCode 时间范围代码
     * @return 单位预警处理排名
     */
    @GetMapping("/queryEarlyWarningHandling")
    public ResponseBean queryEarlyWarningHandling(@RequestParam("timeRangeCode") Integer timeRangeCode) {
        List<Map<String, Object>> result = warningDataDashboardService.queryEarlyWarningHandling(timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 预警处理统计
     * @param timeRangeCode 时间范围代码
     * @param pageNo 页码
     * @param pageSize 每页数量
     * @return 单位预警排名
     */
    @GetMapping("/queryUnitEarlyWarningRanking")
    public ResponseBean queryUnitEarlyWarningRanking(
            @RequestParam("timeRangeCode") Integer timeRangeCode,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        List<Map<String, Object>> result = warningDataDashboardService.queryUnitEarlyWarningRanking(timeRangeCode, pageNo, pageSize);
        return ResponseHelper.ok(result);
    }

    /**
     * 预警处理率
     * @param timeRangeCode 时间范围代码
     * @return 各预警级别的处理率
     */
    @GetMapping("/queryEarlyWarningProcessingRate")
    public ResponseBean queryEarlyWarningProcessingRate(@RequestParam("warningLevel") Integer warningLevel,
                                                        @RequestParam("timeRangeCode") Integer timeRangeCode) {
        List<Map<String, Object>> result = warningDataDashboardService.queryEarlyWarningProcessingRate(warningLevel,timeRangeCode);
        return ResponseHelper.ok(result);
    }

    /**
     * 资产分类占比
     * @return
     */
    @GetMapping("/queryProportionOfAssetClassification")
    public ResponseBean queryProportionOfAssetClassification() {
        return ResponseHelper.ok(warningDataDashboardService.queryProportionOfAssetClassification());
    }

}
