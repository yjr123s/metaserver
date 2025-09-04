package cn.granitech.web.controller;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.DistributionPersonnelService;
import cn.granitech.business.service.LastdistributionService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/distribution")
@Service
public class DistributionPersonnelController {
    @Autowired
    DistributionPersonnelService distributionPersonnelService;

    @RequestMapping(value = "/queryDetails", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryDetails(@RequestBody Map<String, Object> params) throws ParseException {
        List<Map<String, Object>> map = distributionPersonnelService.queryDetails(params);
        return ResponseHelper.ok(map);
    }

    @RequestMapping(value = "/updatePerson", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> updatePerson(@RequestBody Map<String,Object> params){
        Map<String, Object> map = distributionPersonnelService.updatePerson(params);
        return ResponseHelper.ok(map);
    }

    @RequestMapping(value = "/getTreeList", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getTreeList(@RequestParam("batchId") String batchId) throws ParseException {
        List<Map<String, Object>> map = distributionPersonnelService.getTreeList(batchId);
        return ResponseHelper.ok(map);
    }

    @RequestMapping(value = "/updatePersonStatus", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> updateDetails(@RequestBody Map<String,Object> params){
        Map<String, Object> map = distributionPersonnelService.updatePersonStatus(params);
        return ResponseHelper.ok(map);
    }
}
