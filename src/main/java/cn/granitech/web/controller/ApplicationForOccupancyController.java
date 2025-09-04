package cn.granitech.web.controller;

import cn.granitech.business.service.ApplicationForOccupancyService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.ResponseBean;
import org.nutz.mvc.annotation.POST;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 房产管理
 */
@RestController
@RequestMapping("/applicationForOccupancy")
public class ApplicationForOccupancyController {
    @Resource
    private ApplicationForOccupancyService applicationForOccupancyService;
    //延期用房
    @PostMapping("/occupancyExtension")
    public ResponseBean occupancyExtension(@RequestParam(name = "recordId") ID recordId
            ,@RequestParam(name = "endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate) {
        return applicationForOccupancyService.occupancyExtension(recordId,endDate);
    }
    //结束用房
    @PostMapping("/endOccupancy")
    public ResponseBean endOccupancy(@RequestParam(name = "recordId") ID recordId) {
        return ResponseHelper.ok(applicationForOccupancyService.endOccupancy(recordId));
    }
    /*------------------------------------单位卡片----------------------------------------*/
    //单位基本信息
    @GetMapping("/queryUnitInformation")
    public ResponseBean queryUnitInformation(@RequestParam(name = "departmentId") String departmentId) {
        return ResponseHelper.ok(applicationForOccupancyService.queryUnitInformation(departmentId));

    }
    //查询单位使用台账
    @GetMapping("/querySubordinateUnitLedger")
    public ResponseBean querySubordinateUnitLedger(@RequestParam(name = "departmentId") String departmentId,
                                             @RequestParam(name = "pageSize") Integer pageSize,
                                             @RequestParam(name = "pageNo") Integer pageNo) {
       // departmentId="0001035-0800773d5f454a17b85070520d1b9168";
        return ResponseHelper.ok(applicationForOccupancyService.querySubordinateUnitLedger(departmentId,pageSize,pageNo));

    }
    //查询各房间使用状态
    @GetMapping("/queryRoomUsageStatus")
    public ResponseBean queryRoomUsageStatus(@RequestParam(name = "departmentId") String departmentId) {
        return ResponseHelper.ok(applicationForOccupancyService.queryRoomUsageStatus(departmentId));
    }
    //查询下级单位权证信息
    @GetMapping("/queryOwnershipInformation")
    public ResponseBean queryOwnershipInformation(@RequestParam(name = "departmentId") String departmentId,
                                             @RequestParam(name = "pageSize") Integer pageSize,
                                             @RequestParam(name = "pageNo") Integer pageNo) {
        return ResponseHelper.ok(applicationForOccupancyService.queryOwnershipInformation(departmentId,pageNo,pageSize));
    }
    //   /*下级单位出租出借信息*/
    @GetMapping("/queryRentalAndLendingInformation")
    public ResponseBean queryRentalAndLendingInformation(@RequestParam(name = "departmentId") String departmentId,
                                             @RequestParam(name = "pageSize") Integer pageSize,
                                             @RequestParam(name = "pageNo") Integer pageNo) {
       // departmentId="0001035-0800773d5f454a17b85070520d1b9168";
        return ResponseHelper.ok(applicationForOccupancyService.queryRentalAndLendingInformation(departmentId,pageNo,pageSize));
    }
    //    /*下级租用借用信息*/
    @GetMapping("/queryRentalAndBorrowingInformation")
    public ResponseBean queryRentalAndBorrowingInformation(@RequestParam(name = "departmentId") String departmentId,
                                             @RequestParam(name = "pageSize") Integer pageSize,
                                             @RequestParam(name = "pageNo") Integer pageNo) {
        return ResponseHelper.ok(applicationForOccupancyService.queryRentalAndBorrowingInformation(departmentId,pageNo,pageSize));
    }
    @GetMapping("/queryUnitId")
    public ResponseBean queryUnitId(@RequestParam(name = "departmentId") String departmentId) {
        return ResponseHelper.ok(applicationForOccupancyService.queryUnitId(departmentId));
    }
    /*单位所属情况*/
    @GetMapping("/queryAffiliationOfTheUnit")
    public ResponseBean queryAffiliationOfTheUnit(@RequestParam(name = "departmentId") String departmentId,
                                                  @RequestParam(name = "pageSize") Integer pageSize,
                                                  @RequestParam(name = "pageNo") Integer pageNo) {
        return ResponseHelper.ok(applicationForOccupancyService.queryAffiliationOfTheUnit(departmentId,pageNo,pageSize));
    }
    /*-------------------------------------------------------------------------------*/
    /*查询指定单位基本信息*/
    @GetMapping("/queryDesignatedUnitBasicInformation")
    public ResponseBean queryDesignatedUnitBasicInformation(@RequestParam(name = "departmentId") String departmentId) {
        return ResponseHelper.ok(applicationForOccupancyService.queryDesignatedUnitBasicInformation(departmentId));
    }
    /* 查询指定单位房间使用状态*/
    @GetMapping("/querySpecifyUnitDesignatedRoom")
    public ResponseBean querySpecifyUnitDesignatedRoom(@RequestParam(name = "departmentId") String departmentId) {
        return ResponseHelper.ok(applicationForOccupancyService.querySpecifyUnitDesignatedRoom(departmentId));
    }
    //查询指定单位的权属信息
    @GetMapping("/querySpecifyUnitOwnershipInformation")
    public ResponseBean querySpecifyUnitOwnershipInformation(@RequestParam(name = "departmentId") String departmentId,
                                                             @RequestParam(name = "pageSize") Integer pageSize,
                                                             @RequestParam(name = "pageNo") Integer pageNo
                                                             ) {
        return ResponseHelper.ok(applicationForOccupancyService.querySpecifyUnitOwnershipInformation(departmentId,pageSize,pageNo));
    }

    //查询指定单位各类用房统计
    @GetMapping("/querySpecifyUnitAllKindsOfRooms")
    public ResponseBean querySpecifyUnitAllKindsOfRooms(@RequestParam(name = "departmentId") String departmentId){
        return ResponseHelper.ok(applicationForOccupancyService.querySpecifyUnitAllKindsOfRooms(departmentId));
    }
    //查询对应选项
    @GetMapping("/queryOptionItem")
    public ResponseBean queryOptionItem(@RequestParam(name = "entityNames") String entityNames,
                                        @RequestParam(name = "fieldNames") String fieldNames){
        return ResponseHelper.ok(applicationForOccupancyService.queryOptionItem(entityNames,fieldNames));
    }
}
