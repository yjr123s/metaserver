package cn.granitech.web.controller;

import cn.granitech.business.service.ClothingPlanService;
import cn.granitech.business.service.TransferredToTheBudgetService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.checkerframework.checker.units.qual.A;
import org.nutz.lang.random.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 *被装计划模块
 */
@RestController
@RequestMapping("/clothingPlan")
public class ClothingPlanController {
    @Autowired
    private ClothingPlanService clothingPlanService;
    @Autowired
    private TransferredToTheBudgetService transferredToTheBudgetService;
    //通过计划批次查询设置过一般标准的单位
    @GetMapping("/queryGeneralStandardUnitsHaveBeenSet")
    public ResponseBean queryGeneralStandardUnitsHaveBeenSet(@RequestParam(name="plannedBatch",required = false) String plannedBatch) {
        return  ResponseHelper.ok(clothingPlanService.queryGeneralStandardUnitsHaveBeenSet(plannedBatch));
    }
    //复制一般标准
    @PostMapping("/copyTheGeneralStandard")
    public ResponseBean copyTheGeneralStandard(@RequestBody Map<String,Object> condition) {
        return  ResponseHelper.ok(clothingPlanService.copyTheGeneralStandard(condition));
    }
    //删除指定单位计划批次下所有的一般标准
    @PostMapping("/removeGeneralStandard")
    public ResponseBean removeGeneralStandard(@RequestBody Map<String,Object> condition) {
        return  ResponseHelper.ok(clothingPlanService.removeGeneralStandard(condition));
    }
    //查询预算标准
    @GetMapping("/queryBudgetStandards")
    public ResponseBean queryBudgetStandards(@RequestParam Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryBudgetStandards(condition));
    }
    //预算表中计划年度服装件数
    @PostMapping("/queryBudgetBasicStandardBudget")
    public ResponseBean queryBudgetBasicStandardBudget(@RequestBody Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryBudgetBasicStandardBudget(condition));
    }
    //计划计算
    @PostMapping("/planCalculations")
    public ResponseBean planCalculations(@RequestBody Map<String,Object> condition) throws Exception {
        return  ResponseHelper.ok(clothingPlanService.clothingPlanService(condition));
    }
    //单位分品种计划
    @PostMapping("/getUnitVarietyPlan")
    public ResponseBean getUnitVarietyPlan(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getUnitVarietyPlan(map));
    }
    //单位分号型计划
    @PostMapping("/getUnitSizePlan")
    public ResponseBean getUnitSizePlan(@RequestBody Map<String,Object> map){
        if (map.get("unitId") == ""){
            return ResponseHelper.fail("请选择单位!");
        }
        return  ResponseHelper.ok(clothingPlanService.getUnitSizePlan(map));
    }

    //单位分品种分单位计划
    @PostMapping("/getVarietyUnitPlan")
    public ResponseBean getVarietyUnitPlan(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getVarietyUnitPlan(map));
    }

    @PostMapping("/getSizeUnitPlan")
    public ResponseBean getSizeUnitPlan(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getSizeUnitPlan(map));
    }

    @PostMapping("/getSignForReceipt")
    public ResponseBean getSignForReceipt(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getSignForReceipt(map));
    }


    @PostMapping("/getMaterials")
    public ResponseBean getMaterials(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getMaterials(map));
    }

    @PostMapping("/getFundsPlan")
    public ResponseBean getFundsPlan(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getFundsPlan(map));
    }

    @PostMapping("/getUnitAnnual")
    public ResponseBean getUnitAnnual(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getUnitAnnual(map));
    }
    @PostMapping("/getUserReduce")
    public ResponseBean getUserReduce(@RequestBody Map<String,Object> map){
        return  ResponseHelper.ok(clothingPlanService.getUserReduce(map));
    }
    @GetMapping("/queryUserDetailsExclusionClothing")
    public ResponseBean queryUserDetailsExclusionClothing(){
        return  ResponseHelper.ok(clothingPlanService.queryUserDetailsExclusionClothing());
    }

    /**
     * 查询个人订单
     * @param batchId
     * @param pageNo
     * @param status
     * @param pageSize
     * @return
     */
    @GetMapping("/queryIndividualOrders")
    public ResponseBean queryIndividualOrders(@RequestParam(name = "batchId",required = false) String batchId,
                                              @RequestParam(name = "status",required = false) Integer status,
                                              @RequestParam(name = "pageNo") Integer pageNo,
                                              @RequestParam(name = "pageSize") Integer pageSize){
        return ResponseHelper.ok(clothingPlanService.queryIndividualOrders(batchId,status, pageNo, pageSize));
    }



}
