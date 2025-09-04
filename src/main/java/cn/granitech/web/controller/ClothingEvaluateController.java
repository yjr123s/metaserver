package cn.granitech.web.controller;

import cn.granitech.business.service.ClothingEvaluateService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/evaluate")
@Service
public class ClothingEvaluateController {

    @Autowired
    ClothingEvaluateService clothingEvaluateService;

    /**
     * 查询被装评价模板数据
     * @return
     */
    @RequestMapping(value = "/EvaluateModelList", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> EvaluateModelList(){
        List<Map<String, Object>> map = clothingEvaluateService.EvaluateModelList();
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 名称过滤被装评价模板数据
     * @param modelname
     * @return
     */
    @RequestMapping(value = "/EvaluateModelListByName", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> EvaluateModelListByName(String modelname){
        List<Map<String, Object>> map = clothingEvaluateService.EvaluateModelListByName(modelname);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 添加模板
     * @param params
     * @return
     */
    @RequestMapping(value = "/createEvaluateModel", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> createEvaluateModel(@RequestBody Map<String, Object> params){
        Map<String, Object> evaluateModel = clothingEvaluateService.createEvaluateModel(params);
        return ResponseHelper.ok(evaluateModel,"success");
    }

    /**
     * 查询评价等级
     * @return
     */
    @RequestMapping(value = "/queryEvaluateLevel", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluateLevel(String modelid){
        List<Map<String, Object>> map = clothingEvaluateService.queryEvaluateLevel(modelid);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 添加评价等级
     * @param levelparams
     * @return
     */
    @RequestMapping(value = "/createEvaluateLevel", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> createEvaluateLevel(@RequestBody Map<String, Object> levelparams){
        Map<String, Object> evaluateModel = clothingEvaluateService.createEvaluateLevel(levelparams);
        return ResponseHelper.ok(evaluateModel,"success");
    }

    /**
     * 添加指标
     * @param taregetparams
     * @return
     */
    @RequestMapping(value = "/createEvaluateTarget", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> createEvaluateTarget(@RequestBody Map<String, Object> taregetparams){
        Map<String, Object> evaluateModel = clothingEvaluateService.createEvaluateTarget(taregetparams);
        return ResponseHelper.ok(evaluateModel,"success");
    }

    /**
     * 查询标签列表
     */
    @RequestMapping(value = "/queryEvaluatetags", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluatetags(@RequestBody Map<String,Object> params){
        List<Map<String, Object>> map = clothingEvaluateService.queryEvaluatetags(params);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 查询指标列表
     * @return
     */
    @RequestMapping(value = "/queryEvaluatetarget", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluatetarget(@RequestBody Map<String,Object> params){
        List<Map<String, Object>> map = clothingEvaluateService.queryEvaluatetarget(params);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 查询指标
     * @param modelid
     * @return
     */
    @RequestMapping(value = "/queryEvaluateTarget", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluateTarget(String modelid){
        List<Map<String, Object>> map = clothingEvaluateService.queryEvaluateTarget(modelid);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 删除评价等级
     * @param gradeId
     * @return
     */
    @RequestMapping(value = "/deleteGrade", method = RequestMethod.POST)
    public ResponseBean<Boolean> deleteGrade(@RequestParam(value ="gradeId") String gradeId){
        System.err.println("gradeId======" + gradeId);
        boolean b = clothingEvaluateService.deleteGrade(gradeId);
        return ResponseHelper.ok(b,"success");
    }

    /**
     * 更新指标信息
     * @param updatedTargets
     * @return
     */
    @RequestMapping(value = "/updateEvaluateTargets", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> updateEvaluateTargets(@RequestBody List<Map<String, Object>> updatedTargets){
        List<Map<String, Object>> map = clothingEvaluateService.updateEvaluateTargets(updatedTargets);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 添加适用厂家
     * @return
     */
    @RequestMapping(value = "/updateEvaluatescope", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> updateEvaluatescope(@RequestBody List<Map<String, Object>> params){
        List<Map<String, Object>> map = clothingEvaluateService.updateEvaluatescope(params);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 添加适用品类
     * @param modelId
     * @param categoryId
     * @return
     */
  /*  @RequestMapping(value = "/updatecategory", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> updatecategory(@RequestParam(value ="modelId") String modelId, @RequestParam(value ="categoryId") String categoryId){
        List<Map<String, Object>> map = clothingEvaluateService.updatecategory(modelId,categoryId);
        return ResponseHelper.ok(map,"success");
    }*/

    /**
     * 选中厂家回显
     * @param modelId
     * @return
     */
    @RequestMapping(value = "/queryenterprise", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryenterprise(@RequestParam(value ="modelId") String modelId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.queryenterprise(modelId);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    /**
     * 选中品类回显
     * @param modelId
     * @return
     */
    @RequestMapping(value = "/querycategory", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> querycategory(@RequestParam(value ="modelId") String modelId){
        List<Map<String, Object>> querycategory = clothingEvaluateService.querycategory(modelId);
        return ResponseHelper.ok(querycategory,"success");
    }

    /**
     * 选中品类回显
     * @param modelId
     * @return
     */
    @RequestMapping(value = "/queryEquipCategory", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEquipCategory(@RequestParam(value ="modelId") String modelId){
        List<Map<String, Object>> queryEquipCategory = clothingEvaluateService.queryEquipCategory(modelId);
        return ResponseHelper.ok(queryEquipCategory,"success");
    }


    @RequestMapping(value = "/queryModel", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryModel(@RequestParam(value ="enterpriseId") String enterpriseId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.queryModel(enterpriseId);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    @RequestMapping(value = "/queryModelBycategory", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryModelBycategory(@RequestParam(value ="categoryId") String categoryId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.queryModelBycategory(categoryId);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    /**
     * 删除指标信息
     * @param targetId
     * @return
     */
    @RequestMapping(value = "/deleteTarget", method = RequestMethod.POST)
    public ResponseBean<Boolean> deleteTarget(@RequestParam(value ="targetId") String targetId){
        System.err.println("targetId======" + targetId);
        boolean b = clothingEvaluateService.deleteTarget(targetId);
        return ResponseHelper.ok(b,"success");
    }

    /**
     * 查询企业列表
     * @return
     */
    @RequestMapping(value = "/queryEvaluateenterprise", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluateenterprise(){
        List<Map<String, Object>> map = clothingEvaluateService.queryEvaluateenterprise();
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 查询号型分类列表
     * @return
     */
    @RequestMapping(value = "/queryEvaluatecategory", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluatecategory(){
        List<Map<String, Object>> map = clothingEvaluateService.queryEvaluatecategory();
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 添加数据被装评价分数表与被装评价分数明细表
     * @param scoreparams
     * @return
     */
    @RequestMapping(value = "/createEvaluateScore", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> createEvaluateScore(@RequestBody Map<String, Object> scoreparams) throws ParseException {
        List<Map<String, Object>> map = clothingEvaluateService.createEvaluateScore(scoreparams);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 评价详情
     */
    @RequestMapping(value = "/queryEvaluateScoredetail", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluateScoredetail(@RequestParam(value ="detailsId") String detailsId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.queryEvaluateScoredetail(detailsId);
        return ResponseHelper.ok(queryenterprise,"success");
    }


    /**
     * 厂家评价审核
     */
    @RequestMapping(value = "/queryEvaluateScore", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryEvaluateScore(@RequestBody Map<String, Object> params){
        Map<String, Object> map = clothingEvaluateService.queryEvaluateScore(params);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 产品评价审核
     */
    @RequestMapping(value = "/queryCategoryEvaluateScore", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryCategoryEvaluateScore(@RequestBody Map<String, Object> params){
        Map<String, Object> map = clothingEvaluateService.queryCategoryEvaluateScore(params);
        return ResponseHelper.ok(map,"success");
    }
    /**
     * 评价统计
     */
    @RequestMapping(value = "/queryEvaluateTotal", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluateTotal(@RequestParam(value ="plannedBatchId") String plannedBatchId, @RequestParam(value ="enterpriseId") String enterpriseId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.queryEvaluateTotal(plannedBatchId,enterpriseId);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    /**
     * 产品评价统计
     * @param plannedBatchId
     * @param categoryId
     * @return
     */
    @RequestMapping(value = "/queryEvaluatecategoryTotal", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluatecategoryTotal(@RequestParam(value ="plannedBatchId") String plannedBatchId, @RequestParam(value ="categoryId") String categoryId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.queryEvaluatecategoryTotal(plannedBatchId,categoryId);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    @RequestMapping(value = "/updateStatus", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> updateStatus(@RequestParam(value ="detailsid") String detailsid, @RequestParam(value ="enterpriseId") String enterpriseId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.updateStatus(detailsid,enterpriseId);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    @RequestMapping(value = "/updateCategoryStatus", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> updateCategoryStatus(@RequestParam(value ="detailsid") String detailsid, @RequestParam(value ="categoryId") String categoryId){
        List<Map<String, Object>> queryenterprise = clothingEvaluateService.updateCategoryStatus(detailsid,categoryId);
        return ResponseHelper.ok(queryenterprise,"success");
    }
}
