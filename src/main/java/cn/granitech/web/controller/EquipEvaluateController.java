package cn.granitech.web.controller;

import cn.granitech.business.service.ClothingEvaluateService;
import cn.granitech.business.service.EquipEvaluateService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/equipevaluate")
@Service
public class EquipEvaluateController {

    @Autowired
    EquipEvaluateService equipEvaluateService;

    @RequestMapping(value = "/queryCategoryEvaluateScore", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryCategoryEvaluateScore(@RequestParam(value ="catalogId") String catalogId){
        List<Map<String, Object>> mapList = equipEvaluateService.queryCategoryEvaluateScore(catalogId);
        return ResponseHelper.ok(mapList,"success");
    }


    @RequestMapping(value = "/queryEvaluateScoredetail", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEvaluateScoredetail(@RequestParam(value ="equipcatalogid") String equipcatalogid){
        List<Map<String, Object>> queryenterprise = equipEvaluateService.queryEvaluateScoredetail(equipcatalogid);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    @RequestMapping(value = "/updateCategoryStatus", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> updateCategoryStatus(@RequestParam(value="catalogId") String catalogId,
                                                                        @RequestParam(value="assetsid") String assetsid){
        List<Map<String, Object>> queryenterprise = equipEvaluateService.updateCategoryStatus(catalogId,assetsid);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    @RequestMapping(value = "/queryEvaluateScore", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryCategoryEvaluateScore(@RequestBody Map<String, Object> params){
        Map<String, Object> map = equipEvaluateService.queryEvaluateScore(params);
        return ResponseHelper.ok(map,"success");
    }



    @RequestMapping(value = "/queryEquipcatalog", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryEquipcatalog(@RequestParam(value ="equipcatalogid") String equipcatalogid){
        List<Map<String, Object>> queryequipcatalog = equipEvaluateService.queryEquipcatalog(equipcatalogid);
        return ResponseHelper.ok(queryequipcatalog,"success");
    }

    @RequestMapping(value = "/queryModel", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryModel(@RequestParam(value ="equipcatalogid") String equipcatalogid){
        List<Map<String, Object>> queryenterprise = equipEvaluateService.queryModel(equipcatalogid);
        return ResponseHelper.ok(queryenterprise,"success");
    }

    @RequestMapping(value = "/createEvaluateScore", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> createEvaluateScore(@RequestBody Map<String, Object> scoreparams) throws ParseException {
        List<Map<String, Object>> map = equipEvaluateService.createEvaluateScore(scoreparams);
        return ResponseHelper.ok(map,"success");
    }
}
