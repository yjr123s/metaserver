package cn.granitech.web.controller;

import cn.granitech.business.service.SalaryService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.io.IoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:
 * @Author: hxf
 * @Date: 2025/2/19 19:29
 * @Version: 1.0
 */

@RestController
@RequestMapping("/salary")
public class SalaryController extends BaseController {

    @Autowired
    SalaryService salaryService;

    protected ClassLoader classLoader;

    @RequestMapping("/getSalaryPassword")
    public ResponseBean<Map<String, Object>> getSalaryPassword(@RequestParam ID salaryUserId) {
        Map<String, Object> map = salaryService.getSalaryPassword(salaryUserId);
        return ResponseHelper.ok(map, "success");
    }

    @RequestMapping("/getPwdByUserId")
    public ResponseBean<Map<String, Object>> getPwdByUserId(@RequestParam ID userId) {
        Map<String, Object> map = salaryService.getPwdByUserId(userId);
        return ResponseHelper.ok(map, "success");
    }

    /**
     * 重置密码
     * @param userDetailsId
     * @param dataMap
     * @return
     */
    @RequestMapping("/resetQueryPassword")
    public ResponseBean<Map<String, Object>> resetQueryPassword(@RequestParam("userDetailsId") ID userDetailsId, @RequestBody Map<String, Object> dataMap) {
        Map<String, Object> map = salaryService.resetQueryPassword(userDetailsId, dataMap);
        return ResponseHelper.ok(map, "success");
    }

    /**
     * 批量重置密码
     * @param dataMap
     * @return
     */
    @RequestMapping("/batchResetQueryPassword")
    public ResponseBean<String> batchResetQueryPassword(@RequestBody List<Map<String, Object>> dataMap) {
        for (Map<String, Object> map : dataMap) {
            ID user_detailsId = ID.valueOf(map.get("user_detailsId")) ;
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("query_password", map.get("query_password").toString());
            salaryService.resetQueryPassword(user_detailsId, paramMap);
        }
        return ResponseHelper.ok("success");
    }

    /**
     * 用户详情关联用户
     * @param userDetailsId
     * @param dataMap
     * @return
     */
    @RequestMapping("/associationUser")
    public ResponseBean<Map<String, Object>> associationUser(@RequestParam ID userDetailsId, @RequestBody Map<String, Object> dataMap) {
        Map<String, Object> map = salaryService.associationUser(userDetailsId, dataMap);
        return ResponseHelper.ok(map, "success");
    }

    /**
     * 编辑添加工资人员信息
     * @param userDetailsId
     * @param dataMap
     * @return
     */
    @RequestMapping("/addToSalaryUser")
    public ResponseBean<Map<String, Object>> addToSalaryUser(@RequestParam ID userDetailsId, @RequestBody Map<String, Object> dataMap) {
        Map<String, Object> map = salaryService.addToSalaryUser(userDetailsId, dataMap);
        return ResponseHelper.ok(map, "success");
    }


    /**
     * 更新信息阅读状态
     * @param noticeInfoId
     * @return
     */
    @RequestMapping("/updateReadStatus")
    public ResponseBean<Boolean> updateReadStatus(@RequestParam ID noticeInfoId) {
        Boolean flag = salaryService.updateReadStatus(noticeInfoId);
        return ResponseHelper.ok(flag, "success");
    }

    /**
     * 保存个人信息回复内容
     * @param noticeInfoId
     * @return
     */
    @RequestMapping("/saveReply")
    public ResponseBean<Boolean> saveReply(@RequestParam("noticeInfoId") ID noticeInfoId, @RequestParam("replyContent") String replyContent) {
        Boolean flag = salaryService.saveReply(noticeInfoId, replyContent);
        return ResponseHelper.ok(flag, "success");
    }

    /**
     * 根据用户详情ID删除工资人员
      * @param userDetailsId
     * @return
     */
    @RequestMapping("/deleteSalaryUser")
    public ResponseBean<Boolean> deleteSalaryUser(@RequestParam ID userDetailsId) {
        Boolean flag = salaryService.deleteSalaryUser(userDetailsId);
        return ResponseHelper.ok(flag, "success");
    }

    /**
     * 下载模板
     *
     * @param response
     */
    @GetMapping("/downloadTemple/{excelName}")
    public void download(HttpServletResponse response, @PathVariable String excelName) throws IOException {
        InputStream fileInputStream = this.getClass().getResourceAsStream("/template/" + excelName);
        response.reset();
        response.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + URLEncoder.encode(excelName, "UTF-8"));
        response.setContentType("application/vnd.ms-excel; charset=UTF-8");
        ServletOutputStream outputStream = response.getOutputStream();
        IoUtil.copy(fileInputStream, outputStream);
    }
    /**
     * 工资党费--统计每人每年预估应纳税费用
     * @param year
     * @param employeeId
     * @param unitId
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/calculateTheTaxableExpenses")
    public ResponseBean calculateTheTaxableExpenses(@RequestParam(name = "year",required = false) String year,
                                                    @RequestParam(name = "employeeId",required = false) String employeeId,
                                                    @RequestParam(name = "unitId",required = false) String unitId,
                                                    @RequestParam(name = "pageNo",defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize",defaultValue = "10") Integer pageSize) {
        return ResponseHelper.ok(salaryService.calculateTheTaxableExpenses(year, employeeId,unitId,pageNo,pageSize));
    }
    /**
     * 工资明细保存方法
     * @return
     */
    @PostMapping("/saveSalaryDetails")
    public ResponseBean saveSalaryDetails(@RequestBody List<Map<String,Object>> dataListMap) {
        return ResponseHelper.ok(salaryService.saveSalaryDetails(dataListMap));
    }

    /**
     * 人事信息调整统计
     * @param unitId
     * @param abnormalMovementType
     * @param startDate
     * @param endDate
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/personnelAdjustmentStats")
    public ResponseBean personnelAdjustmentStats(
            @RequestParam(name = "unitId", required = false) String unitId,
            @RequestParam(name = "abnormalMovementType") Integer abnormalMovementType,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(name = "startDate", required = false) Date startDate,
            @DateTimeFormat(pattern = "yyyy-MM-dd") @RequestParam(name = "endDate", required = false) Date endDate,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "20") Integer pageSize) {

        return ResponseHelper.ok(salaryService.personnelAdjustmentStats(
                unitId, abnormalMovementType, startDate, endDate, pageNo, pageSize));
    }
}
