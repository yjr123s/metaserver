package cn.granitech.web.controller;


import cn.granitech.business.service.ClothingSummaryService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;




@RestController
@RequestMapping("/clothingSummary")
public class ClothingSummaryController {


    @Autowired
    private ClothingSummaryService packageSummaryService;

    /**
     * @Description 处理被装收发存汇总统计接口
     * @param year 查询年度
     * @param warehouseId 仓库id
     * @param isApprove 是否含未提交
     * @Author jqp
     * @Date 2025年5月14日14:04:48
     * @lastModifiedDate 2025年5月14日14:04:53
     * @return 品类列表数据（包含收发存数量）
     */
    @GetMapping("/getSendReciveStoreSummary")
    public ResponseBean getSendReciveStoreSummary(@RequestParam String year,@RequestParam String warehouseId,@RequestParam Boolean isApprove){
        List<Map<String, Object>> sendReciveStoreSummary = packageSummaryService.getSendReciveStoreSummary(year,warehouseId,isApprove);
        return ResponseHelper.ok(sendReciveStoreSummary);
    }



    /**
     * 根据计划批次和品类查询生产任务以及关联出入库数量
     * @param planBatchId 计划批次id
     * @param categoryId 品类id
     * @param pageNum 分页号
     * @param pageSize 分页大小
     * @Author jqp
     * @Date 2025年7月17日13:54:03
     * @return
     */
    @GetMapping("/getBatchInventory")
    public ResponseBean getBatchInventory(@RequestParam String planBatchId,@RequestParam String categoryId,@RequestParam Integer pageNum,@RequestParam Integer pageSize){
        JSONObject batchInventory = packageSummaryService.getBatchInventory(planBatchId, categoryId, pageNum, pageSize);
        return ResponseHelper.ok(batchInventory);
    }
}
