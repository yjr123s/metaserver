package cn.granitech.web.controller;

import cn.granitech.business.service.EquipCatalogService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.Map;

@RestController
@RequestMapping("/catalog")
public class EquipCatalogController {
    @Autowired
    EquipCatalogService equipCatalogService;

    /**
     * @Description 查询分类装备目录
     * @Author liding
     * @param
     * @return
     */
    @RequestMapping(value = "/getCatalog", method = RequestMethod.GET)
    public ResponseBean getCatalog(String catalogName) throws ParseException {
        return ResponseHelper.ok(equipCatalogService.getCatalog(catalogName));
    }

    /**
     * 修改归档状态
     * @param equipProcurementRequestId
     * @return
     */
    @RequestMapping(value = "/updateArchivingStatus", method = RequestMethod.GET)
    public ResponseBean updateArchivingStatus(@RequestParam String equipProcurementRequestId)  {
        return ResponseHelper.ok(equipCatalogService.updateArchivingStatus(equipProcurementRequestId));
    }

    /**
     * 统计每个单位的装备采购申请状态
     * @param unitName
     * @param pageNo
     * @param pageSize
     * @return
     */
    @RequestMapping(value = "/queryPurchasingStatus", method = RequestMethod.GET)
    public ResponseBean queryPurchasingStatus(@RequestParam(required = false) String unitName,
                                              @RequestParam(defaultValue = "1") Integer pageNo,
                                              @RequestParam(defaultValue = "10") Integer pageSize)  {
        return ResponseHelper.ok(equipCatalogService.queryPurchasingStatus(unitName,pageNo,pageSize));
    }


}
