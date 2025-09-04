package cn.granitech.web.controller;

import cn.granitech.business.service.PropertyStatisticsService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/property")
public class PropertyStatisticsController {
    @Autowired
    private PropertyStatisticsService propertyStatisticsService;

    @RequestMapping(value = "/getContractTypeNum", method = RequestMethod.GET)
    public ResponseBean<Map<String,Object>> getBudgetChange() {
        return ResponseHelper.ok(propertyStatisticsService.getContractTypeNum());
    }
    @RequestMapping(value = "/getResignNum", method = RequestMethod.GET)
    public ResponseBean<Map<String,Object>> getResignNum() {
        return ResponseHelper.ok(propertyStatisticsService.getResignNum());
    }
}
