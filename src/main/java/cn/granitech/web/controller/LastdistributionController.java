package cn.granitech.web.controller;


import cn.granitech.business.service.LastdistributionService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/last_distribution")
public class LastdistributionController {

    @Autowired
    LastdistributionService lastdistributionService;

    @RequestMapping(value = "/saveLastperson", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> saveLastperson(@RequestBody Map<String, Object> info_data) throws ParseException {
        List<Map<String, Object>> mapList = lastdistributionService.saveLastDistributionList(info_data);
        return ResponseHelper.ok(mapList);
    }

    @RequestMapping(value = "/queryTreeList", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryTreeList(){
        List<Map<String, Object>> mapList = lastdistributionService.queryTreeList();
        return ResponseHelper.ok(mapList);
    }

    /**
     * 末次发放多年人数统计
     * @param params
     * @return
     */
    @RequestMapping(value = "/getYearlyDistributionSummary", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getYearlyDistributionSummary(@RequestBody Map<String, Object> params){
        Map<String, Object> mapList = lastdistributionService.getYearlyDistributionSummary(params);
        return ResponseHelper.ok(mapList);
    }
}
