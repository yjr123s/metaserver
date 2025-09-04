package cn.granitech.web.controller;


import cn.granitech.business.service.IssueService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 发放统计
 */
@RestController
@RequestMapping("/issue")
public class IssueController {
    @Autowired
    private IssueService issueService;

    @GetMapping("/category")
    public ResponseBean<List<Map<String, Object>>> getCategory() {
        return ResponseHelper.ok(issueService.category());
    }
//    人员发放统计表
    @PostMapping("/queryList")
    public ResponseBean<Map<String, Object>> queryList(@RequestBody Map<String,Object> dataMap) {
        return ResponseHelper.ok(issueService.queryListByCondition(dataMap));
    }
//      已发被装统计表
    @PostMapping("/getStatistics")
    public ResponseBean<Map<String, Object>> getStatistics(@RequestBody Map<String,Object> dataMap) {
        return ResponseHelper.ok(issueService.getStatistics(dataMap));
    }
    //查询人员年度发放
        @PostMapping("/getSt")
    public ResponseBean<Map<String, Object>> getSt(@RequestBody Map<String,Object> dataMap) {
        return ResponseHelper.ok(issueService.getSt(dataMap));
    }
    //委托收货到货统计表
    @PostMapping("/getInfo")
    public ResponseBean<Map<String, Object>> getInfo(@RequestBody Map<String,Object> dataMap) {
        return ResponseHelper.ok(issueService.getInfo(dataMap));
    }@PostMapping("/otherInfo")
    public ResponseBean<List<Map<String, Object>>> otherInfo(@RequestBody Map<String,Object> dataMap) {
        return ResponseHelper.ok(issueService.otherInfo(dataMap));
    }
    //人员配发统计表
    @PostMapping("/getPerson")
    public ResponseBean<Map<String, Object>> getPerson(@RequestBody Map<String,Object> dataMap) {
        return ResponseHelper.ok(issueService.getPerson(dataMap));
    }

}
