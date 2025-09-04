package cn.granitech.web.controller;

import cn.granitech.business.service.entity.ClothingCategoryChangeService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/category")
public class ClothingCategoryChangeController {
    @Autowired
    private ClothingCategoryChangeService clothingCategoryChangeService;

    @RequestMapping(value = "/changes",method = RequestMethod.POST)
    public ResponseBean newPoliceStatistics(@RequestBody Map<String,Object> map){
        clothingCategoryChangeService.newPoliceAdd(map);
        return ResponseHelper.ok();
    }
    @RequestMapping(value = "/detail",method = RequestMethod.POST)
    public ResponseBean<List<Map<String,Object>>> getDetail(@RequestBody Map<String,Object> map){
        List<Map<String, Object>> details = clothingCategoryChangeService.getDetails(map);
        return ResponseHelper.ok(details);
    }

}
