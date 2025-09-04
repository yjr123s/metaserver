package cn.granitech.web.controller;

import cn.granitech.business.service.entity.ClothingStatisticsService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 被装统计
 */

@RestController
@RequestMapping("/statistics")
public class ClothingStatisticsController {
    @Autowired
    private ClothingStatisticsService clothingStatisticsService;

    /**
     * 新警统计
     * @param map
     * @return list
     */
    @RequestMapping(value="/new/police", method = RequestMethod.POST)
    public ResponseBean<List<Map<String,Object>>> newPoliceStatistics(@RequestBody Map<String,Object> map){
        if (ObjectUtil.isEmpty(map)){
            return ResponseHelper.fail("error");
        }
        List<Map<String,Object>> list = clothingStatisticsService.newPoliceStatistics(map);
        return ResponseHelper.ok(list);
    }

    /**
     * 着装变动统计
     * @param map
     * @return
     */
    @RequestMapping(value = "/clothing", method = RequestMethod.POST)
    public ResponseBean<List<Map<String,Object>>> clothingStatistics(@RequestBody Map<String,Object> map){
        if (ObjectUtil.isEmpty(map)){
            return ResponseHelper.fail("error");
        }
        List<Map<String,Object>> list = clothingStatisticsService.clothingStatistics(map);
        return ResponseHelper.ok(list);
    }
}
