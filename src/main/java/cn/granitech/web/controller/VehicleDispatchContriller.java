package cn.granitech.web.controller;


import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.entity.VehicleDispatchService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:派车申请管理
 * @Author: 马鑫琼
 * @Date: 2025/03/03
 * @Version: 1.0
 */
@RestController
@RequestMapping("/vehicle-dispatch")
public class VehicleDispatchContriller {
    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    CrudService crudService;


    @Autowired
    VehicleDispatchService vehicleDispatchService;

    /**
     * 取车和归还功能实现
     * @return
     */
    @RequestMapping(value = "/pickUpOrDropOff", method = RequestMethod.POST)
    public ResponseBean<FormQueryResult> pickUpOrDropOff(@RequestParam("operator_type") Integer operator_type,
                                                        @RequestParam(value = "id") ID recordId) {
        FormQueryResult formQueryResult = vehicleDispatchService.pickUpOrDropOff(operator_type, recordId);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    /**
     * 出车和还车功能实现
     * @return
     */
    @RequestMapping(value = "/rollOutSubmit", method = RequestMethod.POST)
    public ResponseBean<Boolean> rollOutSubmit(@RequestBody Map<String,Object> data,String recordId) {
        vehicleDispatchService.rollOutSubmit(data,recordId);
        return ResponseHelper.ok();
    }
    /**
     * 出车和还车功能实现
     * @return
     */
    @RequestMapping(value = "/getRollOutRecord", method = RequestMethod.GET)
    public ResponseBean<EntityRecord> getRollOutRecord(@RequestParam(value = "id") ID recordId) {
        EntityRecord record = vehicleDispatchService.getRollOutRecord(recordId);
        return ResponseHelper.ok(record);
    }

    /**
     * 车辆费用统计
     */
    @RequestMapping(value = "/getCarCost", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getCarCost(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getCarCost(params);
        return ResponseHelper.ok(record);
    }
    /**
     * 查询单位
     */
     @RequestMapping(value = "/getUnit",method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getUnit(){
        List<Map<String, Object>> maps = vehicleDispatchService.getUnit();
        return ResponseHelper.ok(maps);
    }

    /**
     * 查询车辆
     */
    @RequestMapping(value = "/getCar",method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getCar(){
        List<Map<String, Object>> maps = vehicleDispatchService.getCar();
        return ResponseHelper.ok(maps);
    }


    /**
     * 车辆材料消耗统计
     */
    @RequestMapping(value = "/getVehicleMaterial", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getVehicleMaterial(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getVehicleMaterial(params);
        return ResponseHelper.ok(record);
    }

    @RequestMapping(value = "/getUnitList",method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getUnitList(@RequestBody Map<String,Object> params){
        Map<String, Object> hashMap1 = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        String sql="select * from t_unit ";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";

        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        hashMap1.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        hashMap1.put("mapList", mapList);
        return ResponseHelper.ok(hashMap1);
    }

    /**
     *党政机关公务用车情况分类汇总
     */
    @RequestMapping(value = "/getTypeList", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getTypeList(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getTypeList(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 党政机关公务用车变动汇总
     */
    @RequestMapping(value = "/getChangeList", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getChangeList(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getChangeList(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 党政机关公务用车划分级汇总
     */
    @RequestMapping(value = "/listGovCarSummary", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> listGovCarSummary(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.listGovCarSummary(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 超出规定标准配备车辆情况统计
     * @param params
     * @return
     */
    @RequestMapping(value = "/getOverVehicle", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getOverVehicle(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getOverVehicle(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 监督检查工作情况
     * @param params
     * @return
     */
    @RequestMapping(value = "/getCheckWork", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getCheckWork(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getCheckWork(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 统计司机某时间段内的工作时长、公里数、违章、维修情况
     * @param params
     * @return
     */
    @RequestMapping(value = "/getDriverCheck", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getDriverCheck(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getDriverCheck(params);
        return ResponseHelper.ok(record);
    }

    @RequestMapping(value = "/getDriverList",method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getDriverList(@RequestBody Map<String,Object> params){
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        String sql="select * from t_vehicle_driver where isdeleted=0 ";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";

        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return ResponseHelper.ok(result);
    }

    /**
     * 查询车辆最后一次出车登记
     * @param
     * @return
     */
    @RequestMapping(value = "/getRollForm", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getRollForm(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.getRollForm(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 油耗统计
     * @param params
     * @return
     */
    @RequestMapping(value = "/refuelstatic", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> refuelstatic(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.refuelstatic(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 车辆列表
     * @return
     */
    @RequestMapping(value = "/getVehicleList",method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getVehicleList(@RequestBody Map<String,Object> params){
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        String sql="select * from t_vehicle where isdeleted=0 ";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";

        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);

        return ResponseHelper.ok(result);
    }

    /**
     * 保险统计
     * @param params
     * @return
     */
    @RequestMapping(value = "/insurancestatic", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> insurancestatic(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.insurancestatic(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 维保黑名单修改状态
     * @param params
     * @return
     */
    @RequestMapping(value = "/updateVehicleBlacklist", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> updateVehicleBlacklist(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.updateVehicleBlacklist(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 保险公司黑名单修改状态
     * @param params
     * @return
     */
    @RequestMapping(value = "/updateInsuranceBlacklist", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> updateInsuranceBlacklist(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = vehicleDispatchService.updateInsuranceBlacklist(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 根据车辆获取卡号和站点
     * @param vehicleId 车辆id
     * @return
     */
    @RequestMapping(value = "/getVehicleCardAndSite", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getVehicleCardAndSite(String vehicleId) {
        List<Map<String, Object>> record = vehicleDispatchService.getVehicleCardAndSite(vehicleId);
        return ResponseHelper.ok(record);
    }

}
