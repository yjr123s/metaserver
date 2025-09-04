package cn.granitech.web.controller;

import cn.granitech.business.service.ClothingBudgetService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/budget")
public class ClothingBudgetController {
    @Autowired
    private ClothingBudgetService clothingBudgetService;

    /**
     * @Description 预算换发统计
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getBudgetChange", method = RequestMethod.POST)
    public ResponseBean getBudgetChange(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getBudgetChange(map));
    }

    /**
     * @Description 预算品种统计
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getBudgetVariety", method = RequestMethod.POST)
    public ResponseBean getBudgetVariety(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getBudgetVariety(map));
    }

    /**
     * @Description 年度换发
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getChangeAnnual", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getChangeAnnual(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getChangeAnnual(map));
    }
    /**
     * @Description 新警老警换发统计
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getChangeStatistics", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getChangeStatistics(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getChangeStatistics(map));
    }
    /**
     * @Description 晋升经费统计
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getPromotionFund", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getPromotionFund(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getPromotionFund(map));
    }





    /**
     * @Description 被装预算库存核对
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getInventoryCheck", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getInventoryCheck(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getInventoryCheck(map));
    }

    /**
     * @Description 增发汇总
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getAddSummary", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getAddSummary(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getAddSummary(map));
    }
    /**
     * @Description 财政汇总
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getBudgetFinance", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getBudgetFinance(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getBudgetFinance(map));
    }
    /**
     * @Description 品种面料
     * @Author liding
     * @param map
     * @return
     */
    @RequestMapping(value = "/getMaterials", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getMaterials(@RequestBody Map<String, Object> map) {
        return ResponseHelper.ok(clothingBudgetService.getMaterials(map));
    }


    /**
     * 根据单位和预算批次查询民警用户详情
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param pageSize 分页大小
     * @param pageNum 页码
     * @Author:jqp
     * @Date:2025年8月5日11:37:06
     * @return
     */
    @GetMapping("/getPersonCategoryMinJing")
    public ResponseBean<JSONObject> getPersonCategoryMinJing(String unitId, String batchId, Integer pageSize, Integer pageNum) {
        JSONObject personCategoryMinJing = clothingBudgetService.getPersonCategoryMinJing(unitId, batchId, pageSize, pageNum);
        return ResponseHelper.ok(personCategoryMinJing);
    }
    /**
     * 根据单位和预算批次查询辅警用户详情
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param pageSize 分页大小
     * @param pageNum 页码
     * @Author:jqp
     * @Date:2025年8月5日11:52:23
     * @return JSONObject {total:总条数,data:查询数据}
     */
    @GetMapping("/getPersonCategoryFuJing")
    public ResponseBean<JSONObject> getPersonCategoryFuJing(String unitId,String batchId,Integer pageSize,Integer pageNum) {
        JSONObject personCategoryFuJing = clothingBudgetService.getPersonCategoryFuJing(unitId, batchId, pageSize, pageNum);
        return ResponseHelper.ok(personCategoryFuJing);
    }
    /**
     * 根据回传回来的用户详情id查询该民警发放明细中的品类和数量
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param userDetailId 用户详情id
     * @return 该用户的发放明细的品类和数量
     * @Author:jqp
     * @Date:2025年8月5日14:56:03
     */
    @GetMapping("/getCategoryByMinJing")
    public ResponseBean<List<Map<String, Object>>> getCategoryByMinJing(String unitId,String batchId,String userDetailId) {
        List<Map<String, Object>> categoryByMinJing = clothingBudgetService.getCategoryByMinJing(unitId, batchId, userDetailId);
        return ResponseHelper.ok(categoryByMinJing);
    }
    /**
     * 根据回传回来的用户详情id查询该辅警发放明细中的品类和数量
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param userDetailId 用户详情id
     * @return 该用户的发放明细的品类和数量
     * @Author:jqp
     * @Date:2025年8月5日14:56:50
     */
    @GetMapping("/getCategoryByFuJing")
    public ResponseBean<List<Map<String, Object>>> getCategoryByFuJing(String unitId,String batchId,String userDetailId) {
        List<Map<String, Object>> categoryByFuJing = clothingBudgetService.getCategoryByFuJing(unitId, batchId, userDetailId);
        return ResponseHelper.ok(categoryByFuJing);
    }

    /**
     * 根据单位和预算批次获取发放明细的品类列表
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param pageSize 分页大小
     * @param pageNum 分页页码
     * @return {total:总条数,data:查询数据}
     * @Author:jqp
     * @Date:2025年8月5日17:37:29
     */
    @GetMapping("/getCategoryPerson")
    public ResponseBean<JSONObject> getCategoryPerson(String unitId,String batchId,Integer pageSize,Integer pageNum) {
        JSONObject categoryPerson = clothingBudgetService.getCategoryPerson(unitId, batchId, pageSize, pageNum);
        return ResponseHelper.ok(categoryPerson);
    }
    /**
     * 根据单位和预算批次以及品类获取发放明细的民警信息
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param categoryId 品类id
     * @return
     * @Author:jqp
     * @Date:2025年8月5日17:39:02
     */
    @GetMapping("/getMinJingByCategory")
    public ResponseBean<JSONObject> getMinJingByCategory(String unitId,String batchId,String categoryId,Integer pageSize,Integer pageNum) {
        JSONObject minJingByCategory = clothingBudgetService.getMinJingByCategory(unitId, batchId, categoryId, pageSize, pageNum);
        return ResponseHelper.ok(minJingByCategory);
    }
    /**
     * 根据单位和预算批次以及品类获取发放明细的辅警信息
     * @param unitId 单位id
     * @param batchId 预算批次id
     * @param categoryId 品类id
     * @return
     * @Author:jqp
     * @Date:2025年8月5日17:39:02
     */
    @GetMapping("/getFuJingByCategory")
    public ResponseBean<JSONObject> getFuJingByCategory(String unitId,String batchId,String categoryId,Integer pageSize,Integer pageNum) {
        JSONObject fuJingByCategory = clothingBudgetService.getFuJingByCategory(unitId, batchId, categoryId, pageSize, pageNum);
        return ResponseHelper.ok(fuJingByCategory);
    }
    /**
     * 预算比较表民警查询
     * @param batchId1 预算批次id1
     * @param batchId2 预算批次id2
     * @param type 着装分类
     * @return
     * @Author:jqp
     * @Date:2025年8月7日11:20:45
     */
    @GetMapping("/getBudgetComparisonMinJing")
    public ResponseBean getBudgetComparisonMinJing(String batchId1,String batchId2,Integer type) {
        JSONObject budgetComparison = clothingBudgetService.getBudgetComparisonMinJing(batchId1, batchId2,type);
        return ResponseHelper.ok(budgetComparison.values());
    }

    /**
     * 预算比较表辅警查询
     * @param batchId1 预算批次id1
     * @param batchId2 预算批次id2
     * @param type 着装分类
     * @return
     * @Author:jqp
     * @Date:2025年8月7日11:20:59
     */
    @GetMapping("/getBudgetComparisonFuJing")
    public ResponseBean getBudgetComparisonFuJing(String batchId1,String batchId2,Integer type) {
        JSONObject budgetComparison = clothingBudgetService.getBudgetComparisonFuJing(batchId1, batchId2,type);
        return ResponseHelper.ok(budgetComparison.values());
    }

    /**
     * 获取增发经费统计
     * @param beginDate 查询开始时间
     * @param endDate 查询结束时间
     * @param categoryId 品类id
     * @return
     * @Author:jqp
     * @Date:2025年8月8日11:44:02
     */
    @GetMapping("/getIncreaseFundsStatistics")
    public ResponseBean getIncreaseFundsStatistics(String beginDate,String endDate,String categoryId) {
        List<Map<String, Object>> increaseFundsStatistics = clothingBudgetService.getIncreaseFundsStatistics(beginDate, endDate, categoryId);
        return ResponseHelper.ok(increaseFundsStatistics);
    }
}