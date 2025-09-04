package cn.granitech.web.controller;

import cn.granitech.business.service.RealEstateService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.UnitStaffingDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: hxf
 * @Date: 2025/4/7 10:52
 * @Version: 1.0
 */

@RestController
@RequestMapping("/real_estate")
public class RealEstateController extends BaseController {

    @Autowired
    RealEstateService realEstateService;

    /**
     * 房间标识
     * @param roomId
     * @param roomTypeId
     * @return
     */
    @RequestMapping("/markRoomType")
    public ResponseBean<Boolean> markRoomType(@RequestParam("roomId") String roomId, @RequestParam("roomTypeId") String roomTypeId) {
        Boolean flag = realEstateService.markRoomType(roomId, roomTypeId);
        return ResponseHelper.ok(flag);
    }

    /**
     * 房间分配
     * @param roomId
     * @param deptId
     * @return
     */
    @RequestMapping("/distributeRoomDept")
    public ResponseBean<Boolean> distributeRoomDept(@RequestParam("roomId") String roomId, @RequestParam("deptId") String deptId) {
        Boolean flag = realEstateService.distributeRoomDept(roomId, deptId);
        return ResponseHelper.ok(flag);
    }

    /**
     * 房间腾退
     * @param roomId
     * @return
     */
    @RequestMapping("/vacateRoomPeople")
    public ResponseBean<Boolean> vacateRoomPeople(@RequestParam("roomId") String roomId) {
        return ResponseHelper.ok(realEstateService.vacateRoomPeople(roomId));
    }

    /**
     * 验证房间人员面积限制
     * @param dataMap
     * @return
     */
    @RequestMapping("/validateRoomPeopleArea")
    public ResponseBean<Map<String, Object>> validateRoomPeopleArea(@RequestBody Map<String, Object> dataMap) {
        Map<String, Object> map = realEstateService.validateRoomPeopleArea(dataMap);
        return ResponseHelper.ok(map);
    }

    /**
     * 机构用房超标
     * @return
     */
    @RequestMapping("/getUnitRoomExceedStandard")
    public ResponseBean<Map<String, Object>> getUnitRoomExceedStandard(@RequestBody Map<String, Object> map) {
        Map<String, Object> result = realEstateService.getUnitRoomExceed(map);
        return new ResponseBean<>(200, null, "success", result);
    }

    /**
     * 获取单位树
     * @return
     */
    @RequestMapping("/getUnitTreeData")
    public ResponseBean<List<Map<String, Object>>> getUnitTreeData() {
        List<Map<String, Object>> resultList = realEstateService.getUnitTreeData();
        return new ResponseBean<>(200, null, "success", resultList);
    }

    /**
     * 查询单位编制数量
     * @return
     */
    @RequestMapping("/getUnitStaffingData")
    public ResponseBean getUnitStaffingData(@RequestParam("unitId") ID unitId) {
        Map<String, Object> resultMap = realEstateService.getUnitStaffingData(unitId);
        return new ResponseBean<>(200, null, "success", resultMap);
    }

    /**
     * 保存单位编制
     * @return
     */
    @RequestMapping("/saveUnitStaffing")
    public ResponseBean<Boolean> saveUnitStaffing(@RequestBody UnitStaffingDto unitStaffingDto) {
        return ResponseHelper.ok(realEstateService.saveUnitStaffing(unitStaffingDto));
    }

    /**
     * 单位核定
     * @return
     */
    @RequestMapping("/getUnitApprovalData")
    public ResponseBean<Map<String, Object>> getUnitApprovalData(@RequestBody Map<String, Object> map) {
        Map<String, Object> result = realEstateService.getUnitApprovalData(map);
        return new ResponseBean<>(200, null, "success", result);
    }

    /**
     * 保存单位核定
     * @return
     */
    @RequestMapping("/saveUnitApprove")
    public ResponseBean<Boolean> saveUnitApprove(@RequestBody Map<String, Object> dataMap) {
        return ResponseHelper.ok(realEstateService.saveUnitApprove(dataMap));
    }

    /**
     * 编辑添加房间人员
     * @param userDetailsId
     * @param dataMap
     * @return
     */
    @RequestMapping("/addToRoomPeople")
    public ResponseBean<Map<String, Object>> addToRoomPeople(@RequestParam ID userDetailsId, @RequestBody Map<String, Object> dataMap) {
        Map<String, Object> map = realEstateService.addToRoomPeople(userDetailsId, dataMap);
        return ResponseHelper.ok(map, "success");
    }

    /**
     * 根据用户详情ID删除人员
     * @param userDetailsId
     * @return
     */
    @RequestMapping("/deleteRoomPeople")
    public ResponseBean<Boolean> deleteRoomPeople(@RequestParam ID userDetailsId) {
        Boolean flag = realEstateService.deleteRoomPeople(userDetailsId);
        return ResponseHelper.ok(flag, "success");
    }

    /**
     * 根据用户详情查询人员
     * @param userDetailsId
     * @return
     */
    @RequestMapping("/getPeopleIdByUserDetails")
    public ResponseBean<EntityRecord> getPeopleIdByUserDetails(@RequestParam ID userDetailsId) {
        return ResponseHelper.ok(realEstateService.getPeopleIdByUserDetails(userDetailsId));
    }

    /**
     * 个人超标统计
     * @return
     */
    @RequestMapping("/getPersonExceedStatistics")
    public ResponseBean<ListQueryResult> getPersonExceedStatistics(@RequestBody Map<String, Object> map) {
        ListQueryResult queryResult = realEstateService.getPersonExceedStatistics(map);
        return new ResponseBean<>(200, null, "success", queryResult);
    }

    /**
     * 一人多室统计
     * @return
     */
    @RequestMapping("/getPersonMultipleRoom")
    public ResponseBean<Map<String, Object>> getPersonMultipleRoom(@RequestBody Map<String, Object> map) {
        Map<String, Object> result = realEstateService.getPersonMultipleRoom(map);
        return new ResponseBean<>(200, null, "success", result);
    }

    /**
     * 查询所有下级单位id
     * @return
     */
    @GetMapping("/getAllSubordinateUnits")
    public ResponseBean<String> getAllSubordinateUnits(@RequestParam("deptId") String deptId) {
        String result = realEstateService.queryAllSubordinateUnits(deptId);
        return ResponseHelper.ok(result);
    }


    /**
     * 闲置房间统计
     * @return
     */
    @GetMapping("/statisticsOfIdleRooms")
    public ResponseBean<Map<String, Object>> statisticsOfIdleRooms(@RequestParam(value = "pageNo",defaultValue = "1")  Integer pageNo,
                                                                   @RequestParam(value = "pageSize",defaultValue = "10")  Integer pageSize,
                                                                   @RequestParam(value = "unitId",required = false)  String unitId,
                                                                   @RequestParam(value = "sortSql",required = false)  String sortSql

    ) {
        return ResponseHelper.ok(realEstateService.statisticsOfIdleRooms(pageNo,pageSize,unitId,sortSql));
    }

    /**
     * 查询当前单位下有坐落的单位列表（暂时不用）
     * @param unitId
     * @return
     */
    @RequestMapping("/getLocatedUnits")
    public ResponseBean<List<Map<String, Object>>> getLocatedUnits(@RequestParam("unitId") String unitId) {
        List<Map<String, Object>> resultList = realEstateService.getLocatedUnits(unitId);
        return new ResponseBean<>(200, null, "success", resultList);
    }

    /**
     * 查询单位下坐落列表
     * @param unitId
     * @return
     */
    @RequestMapping("/getUnitLocatedList")
    public ResponseBean<List<Map<String, Object>>> getUnitLocatedList(@RequestParam("unitId") String unitId) {
        List<Map<String, Object>> resultList = realEstateService.getUnitLocatedList(unitId);
        return new ResponseBean<>(200, null, "success", resultList);
    }

    /**
     * 查询坐落及权证信息
     * @param locatedId
     * @return
     */
    @RequestMapping("/getLocatedWarrants")
    public ResponseBean<Map<String, Object>> getLocatedWarrants(@RequestParam("locatedId") String locatedId) {
        Map<String, Object> result = realEstateService.getLocatedWarrants(locatedId);
        return new ResponseBean<>(200, null, "success", result);
    }

    /**
     * 获取区域目录
     * @return
     */
    @GetMapping("/getZoneCatalogue")
    public ResponseBean getZoneCatalogue(@RequestParam(name="id",required = false) String id,
                                         @RequestParam(name="type",required = false) String type,
                                         @RequestParam(name="queryValue",required = false) Object queryValue){

        return ResponseHelper.ok(realEstateService.getZoneCatalogue(id,type,queryValue));
    }

    /**
     * 更新房间审核状态
     * @return
     */
    @RequestMapping("/updateRoomStatus")
    public ResponseBean updateRoomStatus(@RequestParam String roomId){
        return ResponseHelper.ok(realEstateService.updateRoomStatus(roomId));
    }


}
