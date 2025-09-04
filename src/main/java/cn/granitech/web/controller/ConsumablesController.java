package cn.granitech.web.controller;

import cn.granitech.business.service.ConsumablesService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/consum")
public class ConsumablesController {
    @Autowired
    ConsumablesService consumablesService;

    @PostMapping("/getConsumables")
    public ResponseBean<Map<String, Object>> getConsumables(@RequestBody Map<String, Object> dataMap) {
        Map<String, Object> consumables = consumablesService.getConsumables(dataMap);
        return ResponseHelper.ok(consumables);
    }



    // 以下为消耗品购物车相关接口

    /**
     * 获取商品分类
     */
    @GetMapping("/getTreeCategory")
    public ResponseBean getTreeCategory() {
        List<Map<String, Object>> treeCategory = consumablesService.getTreeCategory();
        return ResponseHelper.ok(treeCategory);
    }

    /**
     * 获取商品列表
     */
    @PostMapping("/getConsumablesList")
    public ResponseBean getConsumablesList(@RequestBody Map<String, Object> dataMap) {
        Map<String, Object> consumablesList = consumablesService.getConsumablesList(dataMap);
        return ResponseHelper.ok(consumablesList);
    }

}
