package cn.granitech.web.controller;

import cn.granitech.business.service.EquipAssetsService;
import cn.granitech.business.service.EquipScreenService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.Map;

@RestController
@RequestMapping("/equipScreen")
public class EquipScreenController {
    @Autowired
    private EquipScreenService equipScreenService;

    /**
     * @Description 装备数据大屏审批查询
     * @Author liding
     * @param
     * @return
     */
    @RequestMapping(value = "/approvalStatistics/{unitId}", method = RequestMethod.GET)
    public ResponseBean approvalStatistics(@PathVariable("unitId") String unitId) {
        return ResponseHelper.ok(equipScreenService.approvalStatistics(unitId));
    }

    /**
     * @Description 装备数据大屏核定排名查询
     * @Author liding
     * @param
     * @return
     */
    @RequestMapping(value = "/equipVerification/{unitId}", method = RequestMethod.GET)
    public ResponseBean equipVerification(@PathVariable("unitId") String unitId) {
        return ResponseHelper.ok(equipScreenService.equipVerification(unitId));
    }

    /**
     * @Description 装备数据大屏核定装备库存查询
     * @Author liding
     * @param
     * @return
     */
    @RequestMapping(value = "/equipCount/{unitId}", method = RequestMethod.GET)
    public ResponseBean equipCount(@PathVariable("unitId") String unitId) {
        return ResponseHelper.ok(equipScreenService.equipCount(unitId));
    }

}
