package cn.granitech.web.controller;

import cn.granitech.business.service.TabularStatisticsService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
/**
 * 列表上方统计
 */
@RestController
@RequestMapping("/tabularStatistics")
public class TabularStatisticsController {
    @Autowired
    private TabularStatisticsService tabularStatisticsService;

    /**
     * 工资明细统计
     * @param listQueryRequestBody
     * @return
     */
    @PostMapping("/queryDetailedWageStatistics")
    public ResponseBean queryDetailedWageStatistics(@RequestBody ListQueryRequestBody listQueryRequestBody) {
        return ResponseHelper.ok(tabularStatisticsService.queryDetailedWageStatistics(listQueryRequestBody));
    }
    /**
     * 工资明细统计 连表查询
     * @param listQueryRequestBody
     * @return
     */
    @PostMapping("/queryDetailedWageStatisticsLinkedList")
    public ResponseBean queryDetailedWageStatisticsLinkedList(@RequestBody ListQueryRequestBody listQueryRequestBody) {
        return ResponseHelper.ok(tabularStatisticsService.queryDetailedWageStatisticsLinkedList(listQueryRequestBody));
    }


    /**
     * 人员异动统计
     * @return
     */
    @GetMapping("/queryPersonnelChangesStatistics")
    public ResponseBean queryPersonnelChangesStatistics() {
        return ResponseHelper.ok(tabularStatisticsService.queryPersonnelChangesStatistics());
    }
    /**
     * 房产坐落管理统计
     * @param listQueryRequestBody
     * @return
     */
    @PostMapping("/queryLocationStatistics")
    public ResponseBean queryLocationStatistics(@RequestBody ListQueryRequestBody listQueryRequestBody) {
        return ResponseHelper.ok(tabularStatisticsService.queryLocationStatistics(listQueryRequestBody));
    }
    /**
     * 楼栋用途统计
     * @param listQueryRequestBody
     * @return
     */
    @PostMapping("/queryBuildingUseStatistics")
    public ResponseBean queryBuildingUseStatistics(@RequestBody ListQueryRequestBody listQueryRequestBody) {
        return ResponseHelper.ok(tabularStatisticsService.queryBuildingUseStatistics(listQueryRequestBody));
    }
    /**
     * 房间管理统计
     * @param listQueryRequestBody
     * @return
     */
    @PostMapping("/queryRoomManagementStatistics")
    public ResponseBean queryRoomManagementStatistics(@RequestBody ListQueryRequestBody listQueryRequestBody) {
        return ResponseHelper.ok(tabularStatisticsService.queryRoomManagementStatistics(listQueryRequestBody));
    }
    /**
     * 用房申请统计
     * @param listQueryRequestBody
     * @return
     */
    @PostMapping("/queryHousingApplicationStatistics")
    public ResponseBean queryHousingApplicationStatistics(@RequestBody ListQueryRequestBody listQueryRequestBody) {
        return ResponseHelper.ok(tabularStatisticsService.queryHousingApplicationStatistics(listQueryRequestBody));
    }
    /*--------------------------------------------------门户首页统计-------------------------------------------------------------*/


    /**
     * 查询已经处理的预警信息数量
     * @param inRecentDays
     * @return
     */
    @GetMapping("/queryAlertsProcessedCount")
    public ResponseBean queryAlertsProcessedCount(@RequestParam(defaultValue = "1") Integer inRecentDays) {
        return ResponseHelper.ok(tabularStatisticsService.queryAlertsProcessedCount(inRecentDays));
    }

    /**
     * 查询预警信息
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/queryEarlyWarningInformation")
    public ResponseBean queryEarlyWarningInformation(@RequestParam(defaultValue = "1") Integer pageNo,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseHelper.ok(tabularStatisticsService.queryEarlyWarningInformation(pageNo,pageSize));
    }

    /**
     * 查询通知公告
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/queryImportantNoticeAnnouncement")
    public ResponseBean queryImportantNoticeAnnouncement(@RequestParam(defaultValue = "1") Integer pageNo,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseHelper.ok(tabularStatisticsService.queryImportantNoticeAnnouncement(pageNo,pageSize));
    }

    /**
     * 按时间范围查询已办事项
     * @param inRecentDays
     * @return
     */
    @GetMapping("/queryThingsDone")
    public ResponseBean queryThingsDone(@RequestParam(defaultValue = "1") Integer inRecentDays) {
        return ResponseHelper.ok(tabularStatisticsService.queryThingsDone(inRecentDays));
    }

    /**
     * 查询待办事项数量
     * @return
     */
    @GetMapping("/queryToDoList")
    public ResponseBean queryToDoList() {
        return ResponseHelper.ok(tabularStatisticsService.queryToDoList());
    }




}
