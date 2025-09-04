package cn.granitech.web.controller;

import cn.granitech.business.service.entity.ContractInfoService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

/**
 * 合同管理接口
 */
@RestController
@RequestMapping("/contractInfo")
public class ContractInfoController {

    @Autowired
    ContractInfoService contractInfoService;

    /**
     * 获取合同起草页面顶部统计数据
     * @Author jiang
     * @Date 2025年7月2日14:59:29
     * @return
     */
    @GetMapping("/getContractInfoTopData")
    public ResponseBean<JSONObject> getContractInfoTopData(){
        return ResponseHelper.ok(contractInfoService.getContractInfoTopData());
    }

    /**
     * 获取合同年份统计
     * @return
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    @GetMapping("/getContractByYear")
    public ResponseBean getContractByYear(){
        Collection<JSONObject> contractByYear = contractInfoService.getContractByYear();
        return ResponseHelper.ok(contractByYear);
    }
    /**
     * 获取单位内部合同统计
     * @return
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    @GetMapping("/getContractByUnit")
    public ResponseBean getContractByUnit(String year,String unit){
        List<JSONObject> contractByUnit = contractInfoService.getContractByUnit(year, unit);
        return ResponseHelper.ok(contractByUnit);
    }
    /**
     * 获取单位外部合同统计
     * @return
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    @GetMapping("/getContractByParty")
    public ResponseBean getContractByParty(String year,String partyId){
        List<JSONObject> contractByParty = contractInfoService.getContractByParty(year, partyId);
        return ResponseHelper.ok(contractByParty);
    }
}
