package cn.granitech.web.controller;

import cn.granitech.business.service.entity.HealthExaminationResultService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * @Description:体检结果管理
 * @Author: 马鑫琼
 * @Date: 2025/03/06
 * @Version: 1.0
 */
@RestController
@RequestMapping("/health-examination-result")
public class HealthExaminationResultController {

    @Autowired
    HealthExaminationResultService healthExaminationResultService;

    /**
     * 查询所有指标
     *
     * @return
     */
    @RequestMapping(value = "/getByRecordId", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getByRecordId(@RequestParam(value = "id") ID recordId) {
        Map<String, Object> record = healthExaminationResultService.getByRecordId(ID.valueOf(recordId));
        return ResponseHelper.ok(record);
    }

    /**
     * 根据批次和指标查询所有指标
     *
     * @return
     */
    @RequestMapping(value = "/getByTargetList", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getByTargetList(@RequestParam(value = "id") ID recordId) {
        List<Map<String, Object>> record = healthExaminationResultService.getByTargetList(ID.valueOf(recordId));
        return ResponseHelper.ok(record);
    }

    /**
     * 提交检查
     *
     * @return
     */
    @RequestMapping(value = "/saveResultInfoTargetList", method = RequestMethod.POST)
    public ResponseBean<Void> saveResultInfoTargetList(@RequestBody Map<String, Object> info_data) {
        healthExaminationResultService.saveResultInfoTargetList(info_data);
        return ResponseHelper.ok();
    }



    /**
     *
     *
     * @return
     */
    @RequestMapping(value = "/getByTarget", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getByTarget(@RequestParam(value = "id") ID recordId) {
        List<Map<String, Object>> record = healthExaminationResultService.getByTarget(ID.valueOf(recordId));
        return ResponseHelper.ok(record);
    }


    @RequestMapping(value = "/saveResultInfoList", method = RequestMethod.POST)
    public ResponseBean<Void> saveResultInfoList(@RequestBody Map<String, Object> info_data){
        healthExaminationResultService.saveResultInfoList(info_data);
        return ResponseHelper.ok();
    }

    /**
     * 单位人员年度体检统计表
     * @return
     */
    @RequestMapping(value = "/getStatistics", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getStatistics(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = healthExaminationResultService.getStatistics(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 重点人员
     */
    @RequestMapping(value = "/getImportantPeople", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getImportantPeople(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = healthExaminationResultService.getImportantPeople(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 重点人员体检结果统计
     */
    @RequestMapping(value = "/getImportantPeopleResult", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getImportantPeopleResult(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = healthExaminationResultService.getImportantPeopleResult(params);
        return ResponseHelper.ok(record);
    }

    /**
     * 查询体检批次
     * @return
     */
    @RequestMapping(value = "/getExaminationBatch", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getExaminationBatch() {
        List<Map<String, Object>> record = healthExaminationResultService.getExaminationBatch();
        return ResponseHelper.ok(record);
    }

    /**
     * 查询人员
     * @return
     */
    @RequestMapping(value = "/getPerson", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getPerson() {
        List<Map<String, Object>> record = healthExaminationResultService.getPerson();
        return ResponseHelper.ok(record);
    }

    /**
     * 上图下表统计
     * @return
     */
    @RequestMapping(value = "/getTotalCount", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getTotalCount() {
        List<Map<String, Object>> record = healthExaminationResultService.getTotalCount();
        return ResponseHelper.ok(record);
    }

    /**
     * 重点指标统计上图下表
     * @return
     */
    @RequestMapping(value = "/getImportkrytarget", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getImportkrytarget() {
        List<Map<String, Object>> record = healthExaminationResultService.getImportkrytarget();
        return ResponseHelper.ok(record);
    }

    @RequestMapping(value = "/getImportTargets", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getImportTargets() {
        List<Map<String, Object>> record = healthExaminationResultService.getImportTargets();
        return ResponseHelper.ok(record);
    }

    @RequestMapping(value = "/getWarncolor", method = RequestMethod.GET)
    public ResponseBean<List<Map<String, Object>>> getWarncolor() {
        List<Map<String, Object>> record = healthExaminationResultService.getWarncolor();
        return ResponseHelper.ok(record);
    }

    @RequestMapping(value = "/getTargetresultList", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getTargetresultList(@RequestBody Map<String, Object> params) {
        Map<String, Object> record = healthExaminationResultService.getTargetresultList(params);
        return ResponseHelper.ok(record);
    }
}






