package cn.granitech.web.controller;

import cn.granitech.business.service.EquipEmergencyService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Description 装备管理 -> 应急物资核定相关接口
 * @Author xingshenda
 */
@RestController
@RequestMapping("/equipEmergency")
public class EquipEmergencyController {

    @Autowired
    private EquipEmergencyService equipEmergencyService;


    /**
     * @Description 获取标准下拉选择数据源
     * @Author xingshenda
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @GetMapping("/getEmergencyStandardsDict")
    public ResponseBean getEmergencyStandardsDict(){
        return ResponseHelper.ok(equipEmergencyService.getEmergencyStandardsDict());
    }

    /**
     * @Description 根据标准获取组织下拉选择数据源 (查询单位管理实体数据)
     * @Author xingshenda
     * @param map 参数 { standardsId:标准ID }
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/getEmergencyStandardsUnitDict")
    public ResponseBean getEmergencyStandardsUnitDict(@RequestBody Map<String,Object> map){
        // 判断是否选择了标准
        if (ObjectUtil.isEmpty(map)) {
            return ResponseHelper.ok(null);
        }
        return ResponseHelper.ok(equipEmergencyService.getEmergencyStandardsUnitDict(String.valueOf(map.get("standardsId"))));
    }


    /**
     * @Description 物资达标情况  上面筛选条件选标准，左侧组织机构列表，右侧标准明细及超配、缺配等
     * @Author xingshenda
     * @param map 参数 { standardsId:标准ID ，unitId:组织ID, equipCatalogIds: 装备目录ids(选填,逗号分割字符串) }
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/getReserveRange")
    public ResponseBean getStandardDetail(@RequestBody Map<String,Object> map){
        // 判断 标准ID是否为空
        if (ObjectUtil.isEmpty(map.get("standardsId"))) {
            return ResponseHelper.ok(null);
        }
        return ResponseHelper.ok(equipEmergencyService.getStandardDetail(map));
    }



    // ------------------------------
    // 应急储备统计
    // 分单位、分类别进行统计，生成应急储备统计表（筛选条件：标准、单位；左侧装备目录树列表；右侧装备明细(装备信息列表(相同装备合并)  )
    // ------------------------------

    /**
     * 查询装备分类目录树列表
     */
    @PostMapping("/getEquipCatalogTree")
    public ResponseBean getEquipCatalogTree(@RequestBody Map<String,Object> map){
        return ResponseHelper.ok(equipEmergencyService.getEquipCatalogTree(map));
    }


    /**
     * 查询应急项目下拉数据源
     */
    @PostMapping("/getEquipReserveItems")
    public ResponseBean getEquipReserveItems(@RequestBody Map<String,Object> map){
        return ResponseHelper.ok(equipEmergencyService.getEquipReserveItems(map));
    }


    /**
     * 获取应急仓库列表 (根据单位id查询)
     */
    @PostMapping("/getEquipRoom")
    public ResponseBean getEquipRoom(@RequestBody Map<String,Object> map){
        if (ObjectUtil.isEmpty(map.get("unitId"))) {
            return ResponseHelper.fail("请选择单位");
        }
        return ResponseHelper.ok(equipEmergencyService.getEquipRoom(map));
    }


    /**
     * @Description 储备物资分布  分储备项目、储备仓库的应急储备物资 分布表。（筛选条件：标准、单位、仓库；左侧展示标准储备项目；右侧展示项目下装备库存明细）
     * @Author xingshenda
     * @param map 参数 { standardsId:标准ID(必填),unitId:组织ID,equipRoomId: 仓库id, rItemId: 项目id }
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/getEquipDistribution")
    public ResponseBean getEquipDistribution(@RequestBody Map<String,Object> map){
        // 判断 标准ID是否为空
        if (ObjectUtil.isEmpty(map.get("standardsId"))) {
            return ResponseHelper.fail("请选择标准");
        }
        return ResponseHelper.ok(equipEmergencyService.getEquipDistribution(map));
    }


}
