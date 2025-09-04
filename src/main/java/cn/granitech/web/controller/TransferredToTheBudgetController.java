package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.TransferredToTheBudgetService;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *被装管理预算模块
 */
@RestController
@RequestMapping("/clothing")
public class TransferredToTheBudgetController {
    @Autowired
    private TransferredToTheBudgetService transferredToTheBudgetService;
    //查询所有批次
    @GetMapping("/queryBudgetBatch")
    public ResponseBean queryBudgetBatch(@RequestParam(name="isStartDateBetweenEndDate",defaultValue="false") Boolean isStartDateBetweenEndDate) {
        return  ResponseHelper.ok(transferredToTheBudgetService.queryBudgetBatch(isStartDateBetweenEndDate));
    }
    //查询指定单位下的着装和气候 首发年份
    @GetMapping("/queryDressAndClimateAndDate")
    public ResponseBean queryDressAndClimateAndDate(@RequestParam(name = "unitId") String unitId) {
        return  ResponseHelper.ok(transferredToTheBudgetService.queryDressAndClimateAndDate(unitId));
    }
    //查询所有 被装号型分类
    @GetMapping("/queryAllClothingSize")
    public ResponseBean queryAllClothingSize(){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryAllClothingSize());
    }
    //通过被装好型分类id查询品类
    @GetMapping("/queryCategoryBySizeTypeById")
    public ResponseBean queryCategoryBySizeTypeById(@RequestParam(name = "sizeTypeId") String sizeTypeId){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryCategoryBySizeTypeById(sizeTypeId));
    }
    //根据条件查询预算标准并计算年度服装件数
    @GetMapping("/queryAnnualBudget")
    public ResponseBean queryBudgetStandardYear(@RequestParam Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryAnnualBudget(condition));
    }
    //查询供应标准
    @GetMapping("/querySupplyStandard")
    public ResponseBean querySupplyStandard(@RequestParam Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.querySupplyStandard(condition));
    }
    //基本表中预算年度服装件数
    @PostMapping("/queryBasicStandardBudget")
    public ResponseBean queryBasicStandardBudget(@RequestBody Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryBasicStandardBudget(condition));
    }
    //批量保存首发年度标准
    @PostMapping("/batchSaveAnnualStandard")
    public ResponseBean batchSaveAnnualStandard(@RequestBody Map<String,Object> annualStandardData){
        return  ResponseHelper.ok(transferredToTheBudgetService.batchSaveAnnualStandard(annualStandardData));
    }
    //查询年度中指定单位的着装品类是否已经设置过
    @GetMapping("/queryAnnualIsSettings")
    public ResponseBean queryAnnualIsSettings(@RequestParam Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryAnnualIsSettings(condition));
    }
    //查询所有单位
    @GetMapping("/queryAllUnits")
    public ResponseBean queryAllUnits(){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryAllUnits());
    }
    //预算计算
    @PostMapping("/budgetCalculation")
    public ResponseBean budgetCalculation(@RequestBody Map<String,Object> condition){
        return  ResponseHelper.ok(transferredToTheBudgetService.budgetCalculation(condition));
    }
    /**
     * 批量添加一般发放标准
     * @param data
     * @return
     */
    @PostMapping("/batchSaveGeneralStandard")
    public ResponseBean batchSaveGeneralStandard(@RequestBody Map<String,Object> data){
        return  ResponseHelper.ok(transferredToTheBudgetService.batchSaveGeneralStandard(data));
    }



    /**
     * 批量添加预算标准
     * @param data
     * @return
     */
    @PostMapping("/saveBudgetStandard")
    public ResponseBean saveBudgetStandard(@RequestBody Map<String,Object> data){
        return  ResponseHelper.ok(transferredToTheBudgetService.saveBudgetStandard(data));
    }

    /**
     * 通过id删除对应记录
     * @param
     * @return
     */
    @PostMapping("/removeBudgetStandardById")
    public ResponseBean removeBudgetStandardById(@RequestBody ID budgetStandardId){
        return  ResponseHelper.ok(transferredToTheBudgetService.removeBudgetStandardById(budgetStandardId));
    }

    /**
     * 修改预算标准
     * @param
     * @return
     */
    @PostMapping("/updateBudgetStandard")
    public ResponseBean updateBudgetStandard(@RequestBody Map<String,Object> data){
        return  ResponseHelper.ok(transferredToTheBudgetService.updateBudgetStandard(data));
    }

    /**
     * 修改一般标准
     * @param
     * @return
     */
    @PostMapping("/updateGeneralStandard")
    public ResponseBean updateGeneralStandard(@RequestBody Map<String,Object> data){
        return  ResponseHelper.ok(transferredToTheBudgetService.updateGeneralStandard(data));
    }

    /**
     * 通过批次删除它下面所有的标准
     * @param
     * @return
     */
    @PostMapping("/removeBudgetStandardByBatchId")
    public ResponseBean removeBudgetStandardByBatchId(@RequestBody ID batchId){
        return  ResponseHelper.ok(transferredToTheBudgetService.removeBudgetStandardByBatchId(batchId));
    }

    /**
     * 批量保存修改供应标准
     * @param
     * @return
     */
    @PostMapping("/batchSaveAndUpdateSupplyStandard")
    public ResponseBean batchSaveAndUpdateSupplyStandard(@RequestBody Map<String,Object> supplyStandard){
        return  ResponseHelper.ok(transferredToTheBudgetService.batchSaveAndUpdateSupplyStandard(supplyStandard));
    }

    //查询指定单位的年度预算
    @GetMapping("/queryAnnualBudgetStandard")
    public ResponseBean queryAnnualBudgetStandard(@RequestParam("unitId") String unitId,
                                                  @RequestParam(name="batchId",required=false) String batchId,
                                                  @RequestParam(name="categoryId",required=false) String categoryId,
                                                  @RequestParam("type") Integer type){
        return  ResponseHelper.ok(transferredToTheBudgetService.queryAnnualBudgetStandard(unitId, batchId, categoryId, type));
    }

    /**
     * 批量删除年度标准
     * @param data
     * @return
     */
    @PostMapping("/removeAnnualBudgetStandard")
    public ResponseBean queryAnnualBudgetStandard(@RequestBody Map<String,Object> data){
        return  ResponseHelper.ok(transferredToTheBudgetService.removeAnnualBudgetStandard(data));
    }




}
