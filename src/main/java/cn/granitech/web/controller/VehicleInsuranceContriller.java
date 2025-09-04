package cn.granitech.web.controller;


import cn.granitech.business.service.entity.VehicleInsuranceService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.ResponseBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Description:车辆保险管理
 * @Author: 马鑫琼
 * @Date: 2025/03/23
 * @Version: 1.0
 */
@RestController
@RequestMapping("/vehicle-insurance")
public class VehicleInsuranceContriller {
    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    VehicleInsuranceService vehicleInsuranceService;

    /**
     * 获取保险详情
     * @return
     */
    @RequestMapping(value = "/getInsuranceDetail", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getInsuranceDetail(@RequestParam(value = "id") ID recordId) {
        Map<String, Object> formQueryResult = vehicleInsuranceService.getInsuranceDetail(recordId);
        return ResponseHelper.ok(formQueryResult, "success");
    }

    /**
     * 保存保险记录
     * @return
     */
    @RequestMapping(value = "/saveInsurancePolicy", method = RequestMethod.POST)
    public ResponseBean<Boolean> saveInsurancePolicy(@RequestBody Map<String,Object> data,ID recordId) {
        vehicleInsuranceService.saveInsurancePolicy(data,recordId);
        return ResponseHelper.ok();
    }


}
