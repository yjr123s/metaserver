package cn.granitech.web.controller;

import cn.granitech.business.service.ClothingService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * @Description:被装管理接口
 * @Author: hxf
 * @Date: 2025/4/30 15:24
 * @Version: 1.0
 */

@RestController
@RequestMapping("/clothing")
public class ClothingController extends BaseController {

    @Autowired
    ClothingService clothingService;

    /**
     * 被装发放统计表
     * @return
     */
    @RequestMapping("/getClothingDistribution")
    public ResponseBean<ListQueryResult> getClothingDistribution(@RequestBody Map<String, Object> map) {
        ListQueryResult queryResult = clothingService.getDistributionStatistics(map);
        return new ResponseBean<>(200, null, "success", queryResult);
    }

    /**
     * 人员经费编制下拉数据源
     * @return
     */
    @RequestMapping("/getFundsEstablishment")
    public ResponseBean<List<Map<String, Object>>> getFundsEstablishment() {
        return ResponseHelper.ok(clothingService.getFundsEstablishment());
    }
    /**
     * 被装库存结转
     * @return
     */
    @RequestMapping(value = "/addCarryForward",method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> addCarryForward(@RequestBody Map<String,Object> map) throws ParseException {
        return ResponseHelper.ok(clothingService.addCarryForward(map));
    }
    /**
     * 被装库存分布
     * @return
     */
    @RequestMapping(value = "/inventoryDistribution",method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getInventoryDistribution(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(clothingService.getInventoryDistribution(map));
    }

    /**
     * 查询补发
     * @return
     */
    @RequestMapping("/getQueryReissue")
    public ResponseBean<Map<String, Object>> getQueryReissue(@RequestBody Map<String, Object> map) {
        Map<String, Object> result = clothingService.getQueryReissue(map);
        return new ResponseBean<>(200, null, "success", result);
    }

    /**
     * 查询补发查看明细
     * @return
     */
    @RequestMapping("/getQueryReissueDetails")
    public ResponseBean<Map<String, Object>> getQueryReissueDetails(@RequestBody Map<String, Object> map) {
        Map<String, Object> result = clothingService.getQueryReissueDetails(map);
        return new ResponseBean<>(200, null, "success", result);
    }

}
