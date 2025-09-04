package cn.granitech.web.controller;


import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.entity.VehicleStatisticsService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Description:车辆顶部上图下表统计

 */
@RestController
@RequestMapping("/vehicle")
public class VehicleStatisticsController {
    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    CrudService crudService;


    @Autowired
    VehicleStatisticsService vehicleStatisticsService;


    /**
     * 出车登记页面
     * @return
     */
    @RequestMapping(value = "/getDispatchRollout", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDispatchRollout() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDispatchRollout();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 派车单页面(派车分类)
     * @return
     */
    @RequestMapping(value = "/getDispatchform", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDispatchform() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDispatchform();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 派车单页面(近六年派车单数量)
     * @return
     */
    @RequestMapping(value = "/getDispatchformCount", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDispatchformCount() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDispatchformCount();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 车辆编制页面(满编分析)
     * @return
     */
    @RequestMapping(value = "/getDispatchunitrank", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDispatchunitrank() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDispatchunitrank();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 车辆编制页面(涉密车辆占比分析)
     * @return
     */
    @RequestMapping(value = "/getDispatchType", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDispatchType() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDispatchType();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 车辆信息页面(北斗安装情况、标识化、车辆使用情况)
     * @return
     */
    @RequestMapping(value = "/getDispatchInfo", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDispatchInfo() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDispatchInfo();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 车辆信息页面(行驶里程情况、新能源车辆)
     * @return
     */
    @RequestMapping(value = "/getCarInfo", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getCarInfo() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getCarInfo();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 驾驶员页面(政治面貌)
     * @return
     */
    @RequestMapping(value = "/getDriverPoliticalstatus", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDriverPoliticalstatus() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDriverPoliticalstatus();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 驾驶员页面(驾驶员驾龄)
     * @return
     */
    @RequestMapping(value = "/getDriverPage", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDriverPage() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDriverPage();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 驾驶员页面(驾驶类型)
     * @return
     */
    @RequestMapping(value = "/getDriverType", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getDriverType() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getDriverType();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 加油页面
     * @return
     */
    @RequestMapping(value = "/getCarFuel", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getCarFuel() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getCarFuel();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 加油站点
     * @return
     */
    @RequestMapping(value = "/getCarFuelStation", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getCarFuelStation() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getCarFuelStation();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 保险
     * @return
     */
    @RequestMapping(value = "/getInsurance", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getInsurance() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getInsurance();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 维保
     * @return
     */
    @RequestMapping(value = "/getVehiclemaintenance", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getVehiclemaintenance() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getVehiclemaintenance();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 维保站点
     * @return
     */
    @RequestMapping(value = "/getVehiclemaintenanceStatuion", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getVehiclemaintenanceStatuion() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getVehiclemaintenanceStatuion();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 保险公司
     * @return
     */
    @RequestMapping(value = "/getVehicleInuranceStatuion", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getVehicleInuranceStatuion() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.getVehicleInuranceStatuion();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 充电费
     * @return
     */
    @RequestMapping(value = "/charing", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> charing() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.charing();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 高速费
     * @return
     */
    @RequestMapping(value = "/high", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> high() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.high();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 违章
     * @return
     */
    @RequestMapping(value = "/regulations", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> regulations() {
        List<Map<String, Object>> dispatchRollout = vehicleStatisticsService.regulations();
        return ResponseHelper.ok(dispatchRollout);
    }

    /**
     * 车辆详情数据
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getVehicleDetailedData")
    public ResponseBean<Map<String, Object>> getVehicleDetailedData (Integer pageNo , Integer pageSize,
                                                                     String carNumber, Integer brand,
                                                                      Integer carType
                                                                     ){
        return ResponseHelper.ok(vehicleStatisticsService.getVehicleDetailedData(pageNo,pageSize,carNumber,brand,carType));
    }

    /**
     * 导出车辆详情数据
     * @return
     */
    @GetMapping("/deriveVehicleDetailedData")
    public  ResponseEntity<byte[]> deriveVehicleDetailedData (){
        Map<String, Object> exportResult  = vehicleStatisticsService.deriveVehicleDetailedData();
        // 获取文件名和字节流
        String fileName = (String) exportResult.get("fileName");
        byte[] excelBytes = (byte[]) exportResult.get("excelBytes");

        // 设置响应头（支持中文文件名）
        HttpHeaders headers = new HttpHeaders();
        try {
            // 处理中文文件名编码（避免乱码）
            String encodedFileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
            headers.setContentDispositionFormData("attachment", encodedFileName);
        } catch (Exception e) {
            headers.setContentDispositionFormData("attachment", fileName);
        }
        // 设置响应类型为Excel
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        // 返回响应（字节流+状态码200）
        return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
    }
}
