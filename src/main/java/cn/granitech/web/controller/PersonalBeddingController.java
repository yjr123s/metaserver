package cn.granitech.web.controller;

import cn.granitech.business.service.PersonalBeddingService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/personalBedding")
public class PersonalBeddingController {
    @Autowired
    private PersonalBeddingService personalBeddingService;

//todo 待完善 新增传参 userID
    @GetMapping("/queryCategoryAndType")
    public ResponseBean<List<Map<String, Object>>> queryCategoryAndType(@RequestParam(value = "planId") String planId,@RequestParam(value = "userId") String userId){
        List<Map<String, Object>> stringObjectMap = personalBeddingService.queryPlanBatch(planId,userId);
        return ResponseHelper.ok(stringObjectMap);
    }

    /**
     * 查询全部个人申领类型的计划批次
     * @return
     */
    @GetMapping("/queryAllBatch")
    public ResponseBean<List<Map<String, Object>>> queryAllBatch(){
        List<Map<String, Object>> entityRecords = personalBeddingService.queryAllBatch();
        return ResponseHelper.ok(entityRecords);
    }

    /**
     *品类目录和号型分类
     */

    @GetMapping("/selectCateory")
    public ResponseBean<List<Map<String, Object>>> selectCateory(){
        List<Map<String, Object>> stringObjectMap = personalBeddingService.selectCateory();
        return ResponseHelper.ok(stringObjectMap);
    }
    @PostMapping("/selectCateoryOne")
    public ResponseBean<List<Map<String, Object>>> selectCateoryOne(@RequestBody Map<String, Object>dataMap){
        List<Map<String, Object>> stringObjectMap = personalBeddingService.selectCateoryone(dataMap);
        return ResponseHelper.ok(stringObjectMap);
    }
    @GetMapping("/queryWord")
    public ResponseBean<List<Map<String, Object>>> queryWord(String planBatchId){
        List<Map<String, Object>> stringObjectMap = personalBeddingService.queryWord(planBatchId);
        return ResponseHelper.ok(stringObjectMap);
    }
    @GetMapping("/cateorySize")
    public ResponseBean<Map<String, Object>> cateoryID(String cateoryId){
      Map<String, Object> stringObjectMap = personalBeddingService.cateoryID(cateoryId);
        return ResponseHelper.ok(stringObjectMap);
    }

    //todo 待完善 新增传参 userID
    @GetMapping("/queryCart")
    public ResponseBean<List<Map<String, Object>>> queryCart(String planBachId,String type,String userId){
        List<Map<String, Object>> maps = personalBeddingService.queryCart(planBachId, type, userId);
        return ResponseHelper.ok(maps);
    }
    //todo 待完善 新增传参 userID
    @PostMapping("/SaveCart")
    public ResponseBean<Boolean> SaveCart(@RequestBody List<Map<String, Object>>  dataList){
        boolean b = personalBeddingService.SaveCart(dataList);
        return ResponseHelper.ok(b);
    }
    @GetMapping("/Convent")
    public ResponseBean<EntityRecord> queryConvention(){
        EntityRecord entityRecord = personalBeddingService.queryConvention();
        return ResponseHelper.ok(entityRecord);
    }
    //todo 待完善 新增传参 userID
    @PostMapping("/SaveToCart")
    public ResponseBean<Integer> SaveToCart(@RequestBody Map<String, Object> dataList){
        int b = personalBeddingService.SaveToCart(dataList);
        return ResponseHelper.ok(b);
    }

    /**
     * 验证订单是否有数据
     * @param dataMap
     * @return
     */

    //todo 待完善 新增传参 userID
    @PostMapping("/verify")
    public ResponseBean<Boolean> verify(@RequestBody Map<String, Object> dataMap){
        boolean b = personalBeddingService.verify(dataMap);
        return ResponseHelper.ok(b);
    }

    /**
     * 验证是否属于禁止申领人员
     * @param dataMap
     * @return
     */

    //todo 待完善 新增传参 userID
    @PostMapping("/validation")
    public ResponseBean<Boolean> validation(@RequestBody Map<String, Object> dataMap){
        boolean b = personalBeddingService.validation(dataMap);
        return ResponseHelper.ok(b);
    }

    /**
     * 验证必配占比
     * @param dataList
     * @return
     */
    @PostMapping("/verifyPlanItemRadio")
    public ResponseBean<List<Map<String, Object>>> verifyPlanItemRadio(@RequestBody List<Map<String, Object>> dataList){
        List<Map<String, Object>> result = personalBeddingService.verifyPlanItemRadio(dataList);
        return ResponseHelper.ok(result);
    }

    /**
     * 验证最大结余金额，允许透支金额限制
     * @param dataList
     * @return
     */
    @PostMapping("/verifyBalanceOverdrawAmount")
    public ResponseBean<Map<String, Object>> verifyBalanceOverdrawAmount(@RequestBody List<Map<String, Object>> dataList){
        return ResponseHelper.ok(personalBeddingService.verifyBalanceOverdrawAmount(dataList));
    }

    /**
     * 验证禁止个人申报号型
     * @param planBachId
     * @return
     */
    @GetMapping("/verifyForbidDeclareSize")
    public ResponseBean<Map<String, Object>> verifyForbidDeclareSize(@RequestParam("planBachId") String planBachId, @RequestParam("userId") String userId){
        return ResponseHelper.ok(personalBeddingService.verifyForbidDeclareSize(planBachId, userId));
    }

    /**
     * 验证品种限购数量和限购年限
     * @param dataList
     * @return
     */
    @PostMapping("/verifyLimitNumberYear")
    public ResponseBean<List<Map<String, Object>>> verifyLimitNumberYear(@RequestBody List<Map<String, Object>> dataList){
        List<Map<String, Object>> result = personalBeddingService.verifyLimitNumberYear(dataList);
        return ResponseHelper.ok(result);
    }
}
