package cn.granitech.web.controller;

import cn.granitech.business.service.EquipAssetsService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import com.google.j2objc.annotations.AutoreleasePool;
import com.google.protobuf.ServiceException;
import com.googlecode.aviator.spring.SringContextFunctionLoader;
import org.apache.commons.collections.BagUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/equip")
public class EquipAssetsController {
    @Autowired
    private EquipAssetsService assetsService;
    /**
     * @Description 查询用户权限
     * @Author liding
     * @param
     * @return
     */
    @RequestMapping(value = "/getEquipExpired", method = RequestMethod.GET)
    public ResponseBean<Map<String, Object>> getEquipExpired() throws ParseException {
        return ResponseHelper.ok(assetsService.getEquipExpired());
    }
    /**
     * @Description 查询装备配备标准
     * @Author liding
     * @param map
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @RequestMapping(value = "/getEquipStandard", method = RequestMethod.POST)
    public ResponseBean getEquipStandard(@RequestBody Map<String,Object> map) throws ParseException {
        return ResponseHelper.ok(assetsService.getEquipStandard(map));
    }
    /**
     * @Description 装备资产上图下表查询
     * @Author liding
     * @param
     * @return ResponseBean
     */
    @RequestMapping(value = "/getEquipAssets", method = RequestMethod.POST)
    public ResponseBean getEquipAssets() throws ParseException {
        return ResponseHelper.ok(assetsService.getEquipAssets());
    }
    /**
     * @Description 装备资产处置上图下表查询
     * @Author liding
     * @param
     * @return ResponseBean
     */
    @RequestMapping(value = "/getEquipScrap", method = RequestMethod.POST)
    public ResponseBean getEquipScrap() throws ParseException {
        return ResponseHelper.ok(assetsService.getEquipScrap());
    }
    /**
     * @Description 装备调拨上图下表查询
     * @Author liding
     * @param
     * @return ResponseBean
     */
    @RequestMapping(value = "/getEquipTransfer", method = RequestMethod.POST)
    public ResponseBean getEquipTransfer() throws ParseException {
        return ResponseHelper.ok(assetsService.getEquipTransfer());
    }

    /**
     * 根据`单位管理`ID 查询 单位名称，总装备数，使用中,储备,待报废 ,父级id，经度，纬度，地理编码
     * return {
     *     unitName: 单位名称,
     *     inUse_number: 使用中数量,
     *     reserve_number: 储备数量,
     *     scrap_number: 待报废数量,
     *     total_number: 总数
     * }
     */
    @GetMapping("/getEquipCountByUnitId")
    public ResponseBean getEquipCountByUnitId(@RequestParam("unitId") String unitId) throws Exception {
        return ResponseHelper.ok(assetsService.getEquipCountByUnitId(unitId));
    }


    // ------------------------------------------------------------------------------------------------------------


    /**
     * 核定因素列表
     * @param map
     * @return
     * @throws Exception
     */
    @PostMapping("/approvedFactorsList")
    public ResponseBean approvedFactorsList(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.approvedFactorsList(map));
    }


    /**
     * @Description 套用标准(设置编制人数)
     * @Author xingshenda
     * @param map
     * @return ResponseBean
     */
    @PostMapping("/applyStandards")
    public ResponseBean applyStandards(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.applyStandards(map));
    }


    /**
     * @Description 获取核定结果以及配备明细
     * @Author xingshenda
     * @param map
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/getApprovedResults")
    public ResponseBean getApprovedResults(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.getApprovedResults(map));
    }
    /**
     * @Description 获取核定结果以及配备明细
     * @Author liding
     * @param map
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/saveStandards")
    public ResponseBean saveStandards(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.saveStandards(map));
    }
    /**
     * @Description 获取核定结果以及配备明细
     * @Author liding
     * @param map
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/equipmentCalculation")
    public ResponseBean equipmentCalculation (@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.equipmentCalculation(map));
    }
/**
     * @Description 核定因素编辑生成结果
     * @Author liding
     * @param map
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/editEquipmentCalculation")
    public ResponseBean editEquipmentCalculation (@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.editEquipmentCalculation(map));
    }


    /**
     * @Description 装备应急套用标准
     * @Author xingshenda
     * @param map
     * @return
     */
    @PostMapping("/getReserveRange")
    public ResponseBean getReserveRange(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.getReserveRange(map));
    }


    /**
     * @Description 单位核定查询
     * @Author liding
     * @param
     * @return
     */
    @PostMapping("/getUnitVerification")
    public ResponseBean getUnitVerification(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.getUnitVerification(map));
    }

    /**
     * @Description 单位配备项目核定明细
     * @Author liding
     * @param
     * @return
     */
    @PostMapping("/getUnitProjectApproved")
    public ResponseBean getUnitProjectApproved(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.getUnitProjectApproved(map));
    }
    /**
     * @Description 配备项目核定明细
     * @Author liding
     * @param
     * @return
     */
    @PostMapping("/getProjectApproved")
    public ResponseBean getProjectApproved(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.getProjectApproved(map));
    }

    /**
     * @Description 根据标准获取组织下拉选择数据源 (查询单位管理实体数据)
     * @Author liding
     * @param map 参数 { standardsId:标准ID }
     * @return ResponseBean<List<Map<String, Object>>>
     */
    @PostMapping("/getStandardsUnitDict")
    public ResponseBean getStandardsUnitDict(@RequestBody Map<String,Object> map){
        // 判断是否选择了标准
        if (ObjectUtil.isEmpty(map)) {
            return ResponseHelper.ok(null);
        }
        return ResponseHelper.ok(assetsService.getStandardsUnitDict(String.valueOf(map.get("standardsId"))));
    }
    /**
     * @Description 达标核定分析
     * @Author liding
     * @param map 参数 { contentsId:标准ID,unitId:单位id }
     * @return ResponseBean<Map<String, Object>>
     */
    @PostMapping("/getStandardStatistics")
    public ResponseBean getStandardStatistics(@RequestBody Map<String,Object> map) throws Exception {
        return ResponseHelper.ok(assetsService.getStandardStatistics(map));
    }



    /**
     * 查询编码库
     * @param map 参数 { unitId:单位ID , categoryId: 分类ID }
     * @return
     */
    @PostMapping(value = "/getCodeLibrary")
    public ResponseBean getCodeLibrary(@RequestBody Map<String,Object> map) throws ServiceException {
        return ResponseHelper.ok(assetsService.getCodeLibrary(map));
    }



}
