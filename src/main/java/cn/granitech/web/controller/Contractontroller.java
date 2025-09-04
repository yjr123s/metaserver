package cn.granitech.web.controller;


import cn.granitech.business.service.SearcherService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ContractItem;
import cn.granitech.web.pojo.ContractQuery;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/contract")
public class Contractontroller  {
    @Autowired
    private SearcherService searcherService;
    @PostMapping("/statistics")
    public ResponseEntity<?> searcher(@RequestBody  ContractQuery condition){
        List<ContractItem> result = searcherService.search(condition);
        System.out.println(result);
        return ResponseEntity.ok().build();
    }
    //统计所有的企业
    @GetMapping("/coson")
    public ResponseBean<List<Map<String, Object>>> getDepartmentTree() {
        List<Map<String, Object>> resultList = searcherService.getDepartmentTree();
        return new ResponseBean<>(200, null, "success", resultList);
    }
//统计所有的品类名称
    @GetMapping("/getProductName")
    public ResponseBean<List<Map<String, Object>>> getProductName() {
        List<Map<String, Object>> resultList = searcherService.getProductName();
        return new ResponseBean<>(200, null, "success", resultList);
    }
    //统计签订时间到到期时间
    @GetMapping("/getContractDate")
    public ResponseBean<List<Map<String, Object>>> getContractDate() {
        List<Map<String, Object>> resultList = searcherService.getContractDate();
        return new ResponseBean<>(200, null, "success", resultList);
    }

    /**
     * 根据批次id查询发放明细筛选品类
     * @param planBatchId 批次id
     * @Author:jqp
     * @Date:2025年6月15日18:19:50
     * @return
     */
    @GetMapping("/getCategoryByPlanBatchId")
    public ResponseBean<List<String>> getCategoryByPlanBatchId(String planBatchId) {
        List<String> categoryByPlanBatchId = searcherService.getCategoryByPlanBatchId(planBatchId);
        return ResponseHelper.ok(categoryByPlanBatchId);
    }

    /**
     * 根据批次id和品类id筛选单位
     * @param planBatchId 批次id
     * @param categoryId 品类id
     * @Author:jqp
     * @Date:2025年6月15日18:19:45
     * @return
     */
    @GetMapping("/getUnitByCategoryIdAndPlanBatchId")
    public ResponseBean<JSONObject> getUnitByCategoryIdAndPlanBatchId(String planBatchId, String categoryId){
        JSONObject unitByCategoryIdAndPlanBatchId = searcherService.getUnitByCategoryIdAndPlanBatchId(planBatchId, categoryId);
        return ResponseHelper.ok(unitByCategoryIdAndPlanBatchId);
    }

    /**
     * 自定义创建被装合同登记 被装合同登记明细 被装号型明细
     * @param entity 住实体名字
     * @param requestBody 表单Data
     * @Author:jqp
     * @Date:2025年6月20日15:34:56
     * @return
     */
    @PostMapping("/createContractRegistration")
    public ResponseBean createContractRegistration(@RequestParam String entity,@RequestBody Map<String,Object> requestBody){
        String result = searcherService.createContractRegistration(entity, requestBody);
        return ResponseHelper.ok(result);
    }



}
