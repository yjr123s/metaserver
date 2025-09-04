package cn.granitech.web.controller;

import cn.granitech.business.service.ClothingEvaluateService;
import cn.granitech.business.service.PropertyService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/property")
@Service
public class PropertyController {

    @Autowired
    PropertyService propertyService;

    /**
     * 报修记录明细
     * @return
     */
    @RequestMapping(value = "/queryRepairDetail", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryRepairDetail(@RequestBody Map<String, Object> params){
        Map<String, Object> map = propertyService.queryRepairDetail(params);
        return ResponseHelper.ok(map,"success");
    }

    /**
     *部门列表查询
     */
    @RequestMapping(value = "/queryDepartmentList", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryDepartmentList(){
        List<Map<String, Object>> map = propertyService.queryDepartmentList();
        return ResponseHelper.ok(map,"success");
    }
}
