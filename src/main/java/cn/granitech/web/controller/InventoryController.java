package cn.granitech.web.controller;

import cn.granitech.business.service.InventoryService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 被装库存信息
 */
@RestController
@RequestMapping("/clothing")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    /**
     * 获取库存单价汇总列表
     * @return
     */
    @RequestMapping("/getInventoryUnitPrice")
    public ResponseBean<List<Map<String, Object>>> getInventoryUnitPrice() {
        List<Map<String, Object>> result = inventoryService.getInventoryUnitPrice();
        return ResponseHelper.ok(result, "success");
    }

    /**
     * 根据部门 ID 查询出库单编号
     * @param params 包含 departmentIds 的参数
     * @return 查询结果
     */
    @RequestMapping("/fetchOutboundOrdersByDepartmentIds")
    public ResponseBean<Map<String, Object>> fetchOutboundOrdersByDepartmentIds(@RequestBody Map<String, Object> params) {
        List<String> departmentIds = (List<String>) params.get("departmentIds");
        Map<String, Object> result = inventoryService.fetchOrderNumbersByDepartmentIds(departmentIds);
        return ResponseHelper.ok(result, "success");
    }

    /**
     * 根据出库单编号获取入库单明细信息
     * @param params 包含 selectedOrderIds 的参数
     * @return 查询结果
     */
    @PostMapping("/fetchOrderDetails")
    public ResponseBean<Map<String, Object>> fetchOrderDetails(@RequestBody Map<String, Object> params) {
        List<String> selectedOrderIds = (List<String>) params.get("selectedOrderIds");
        Map<String, Object> result = inventoryService.getOrderDetailsBySerialCodes(selectedOrderIds);
        return ResponseHelper.ok(result, "success");
    }

    /**
     * 根据查询参数获取库存信息
     * @param params 查询参数，包括 warehouseId、contractId、deliveryUnit 和 categoryIds
     * @return 查询结果
     */
    @PostMapping("/searchInventory")
    public ResponseBean<Map<String, Object>> searchInventory(@RequestBody Map<String, Object> params) {
        String warehouseId = (String) params.get("warehouseId");
        String contractId = (String) params.get("contractId");
        String deliveryUnit = (String) params.get("deliveryUnit");
        List<String> categoryIds = (List<String>) params.get("categoryIds");

        Map<String, Object> result = inventoryService.searchInventory(warehouseId, contractId, deliveryUnit, categoryIds);
        return ResponseHelper.ok(result, "success");
    }
}