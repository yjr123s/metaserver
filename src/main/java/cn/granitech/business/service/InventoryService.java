package cn.granitech.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 库存
 */
@Service
public class InventoryService extends BaseService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private CrudService crudService;

    @Transactional
    public List<Map<String, Object>> getInventoryUnitPrice() {
        String sql = "SELECT \n" +
                "  ccd.c_directory_code as code,\n" +
                "  wh.c_warehouse_name AS warehouseName,\n" +
                "  ccd.c_directory_name AS categoryName,\n" +
                "  ccd.c_unit AS unit,\n" +
                "  cd.c_unit_price AS unitPrice,\n" +
                "  SUM(cd.c_oper_number) AS unitPriceNum,\n" +
                "  (cd.c_unit_price * SUM(cd.c_oper_number)) AS amount\n" +
                "FROM\n" +
                "  t_clothing_in_out_details cd\n" +
                "JOIN\n" +
                "  t_clothing_inventory ci ON cd.c_warehouse_id = ci.c_warehouse_id AND cd.c_category_id = ci.c_category_id\n" +
                "JOIN \n" +
                "  t_clothing_warehouse wh ON cd.c_warehouse_id = wh.clothing_warehouseid\n" +
                "JOIN \n" +
                "  t_clothing_category_directory ccd ON cd.c_category_id = ccd.clothing_category_directoryid\n" +
                "WHERE\n" +
                "  ci.c_state = 1\n" +
                "  AND ci.isdeleted = 0 \n" +
                "  AND ccd.isdeleted = 0 \n" +
                "GROUP BY \n" +
                "  wh.c_warehouse_name,\n" +
                "  ccd.c_directory_name,\n" +
                "  cd.c_unit_price,\n" +
                "  ccd.c_unit,\n" +
                "  ccd.c_directory_code;";
        List<Map<String, Object>> maps = queryListBySql(sql);
        // 检查 maps 是否为 null
        if (maps == null) {
            return new ArrayList<>();
        }
        for (Map<String, Object> map : maps) {
            map.put("code", map.get("code"));
            map.put("warehouseName", map.get("warehouseName"));
            map.put("categoryName", map.get("categoryName"));
            map.put("unit", map.get("unit"));

            // 处理 unitPrice
            formatAndPut(map, "unitPrice");
            // 处理 unitPriceNum
            formatAndPutLong(map, "unitPriceNum");
            // 处理 amount
            formatAndPut(map, "amount");
        }
        return maps;
    }
    private void formatAndPut(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            map.put(key, "0.00");
            return;
        }
        try {
            double doubleValue = Double.parseDouble(value.toString());
            map.put(key, String.format("%.2f", doubleValue));
        } catch (NumberFormatException e) {
            map.put(key, "0.00");
        }
    }
    private void formatAndPutLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            map.put(key, "0");
            return;
        }
        try {
            long longValue = Long.parseLong(value.toString());
            map.put(key, String.valueOf(longValue));
        } catch (NumberFormatException e) {
            map.put(key, "0");
        }
    }

    @Transactional
    public Map<String, Object> fetchOrderNumbersByDepartmentIds(List<String> departmentIds) {
        Map<String, Object> resultMap = new HashMap<>();
        List<String> orderNumbers = new ArrayList<>();

        if (departmentIds != null && !departmentIds.isEmpty()) {
            // 构造 IN 子句的占位符部分，例如: (?, ?, ?)
            String placeholders = String.join(", ", Collections.nCopies(departmentIds.size(), "?"));
            String sql = String.format("SELECT c_serial_code FROM t_clothing_in_out WHERE c_category = 2 and c_consignee_unit IN (%s)", placeholders);

            // 将 departmentIds 转换为 Object[] 数组
            Object[] params = departmentIds.toArray();

            // 使用 jdbcTemplate 查询
            orderNumbers = jdbcTemplate.query(sql, params, (rs, rowNum) -> rs.getString("c_serial_code"));
        }

        resultMap.put("orderNumbers", orderNumbers);
        resultMap.put("count", orderNumbers.size());

        return resultMap;
    }

    @Transactional
    public Map<String, Object> getOrderDetailsBySerialCodes(List<String> selectedOrderIds) {
        Map<String, Object> resultMap = new HashMap<>();
        List<Map<String, Object>> orderDetailsList = new ArrayList<>();

        if (selectedOrderIds != null && !selectedOrderIds.isEmpty()) {
            // 第一步：根据订单编号获取主表的 ID 主键
            String placeholders = String.join(", ", Collections.nCopies(selectedOrderIds.size(), "?"));
            String sqlForMainTable = String.format("SELECT clothing_in_outid FROM t_clothing_in_out WHERE c_serial_code IN (%s)", placeholders);
            Object[] paramsForMainTable = selectedOrderIds.toArray();

            List<String> mainTableIds = jdbcTemplate.query(sqlForMainTable, paramsForMainTable, (rs, rowNum) -> rs.getString("clothing_in_outid"));

            if (!mainTableIds.isEmpty()) {
                // 第二步：根据主表的 ID 主键获取明细表数据
                String placeholdersForDetails = String.join(", ", Collections.nCopies(mainTableIds.size(), "?"));
                String sqlForDetails = String.format("SELECT \n" +
                                "cc.c_directory_name AS categoryName,\n " +
                                "SUM(dtl.c_oper_number) AS categoryQuantity, \n" +
                                "cc.c_unit AS unit, \n" +
                                "tci.c_category_details AS clothingNumber,\n " +
                                "SUM(CASE WHEN tci.c_category_details IS NOT NULL THEN dtl.c_oper_number ELSE 0 END) AS sizeQuantity \n" +
                                "FROM t_clothing_in_out_details dtl \n" +
                                "JOIN t_clothing_in_out cio ON dtl.mdclothing_in_outid = cio.clothing_in_outid \n" +
                                "JOIN t_clothing_category_directory cc ON dtl.c_category_id = cc.clothing_category_directoryid \n" +
                                "LEFT JOIN t_clothing_size_category_info tci ON dtl.c_size_type_id = tci.clothing_size_category_infoid \n" +
                                "WHERE cio.clothing_in_outid IN (%s)\n " +
                                "GROUP BY cc.c_directory_name, cc.c_unit, tci.c_category_details",
                        placeholdersForDetails);
                Object[] paramsForDetails = mainTableIds.toArray();

                // 打印SQL语句到日志
                System.out.println("SQL查询语句: " + sqlForDetails);
                System.out.println("查询参数: " + Arrays.toString(paramsForDetails));

                orderDetailsList = jdbcTemplate.query(sqlForDetails, paramsForDetails, (rs, rowNum) -> {
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("categoryName", rs.getString("categoryName"));
                    detail.put("categoryQuantity", rs.getInt("categoryQuantity"));
                    detail.put("unit", rs.getString("unit"));
                    detail.put("clothingNumber", rs.getString("clothingNumber"));
                    detail.put("sizeQuantity", rs.getInt("sizeQuantity"));
                    return detail;
                });
            }
        }

        resultMap.put("orderDetailsList", orderDetailsList);
        resultMap.put("count", orderDetailsList.size());

        return resultMap;
    }

    @Transactional
    public Map<String, Object> searchInventory(String warehouseId, String contractId, String deliveryUnit, List<String> categoryIds) {
        Map<String, Object> resultMap = new HashMap<>();
        List<Map<String, Object>> inventoryList = new ArrayList<>();

        // 构建动态条件
        List<Object> params = new ArrayList<>();
        String whereClause = "WHERE 1=1";

        if (warehouseId != null && !warehouseId.isEmpty()) {
            whereClause += " AND cid.c_warehouse_id = ?";
            params.add(warehouseId);
        }

        if (contractId != null && !contractId.isEmpty()) {
            whereClause += " AND cio.c_contract_id LIKE ?";
            params.add("%" + contractId + "%");
        }

        if (deliveryUnit != null && !deliveryUnit.isEmpty()) {
            whereClause += " AND cio.c_delivery_unit LIKE ?";
            params.add("%" + deliveryUnit + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            String inClause = String.join(",", Collections.nCopies(categoryIds.size(), "?"));
            whereClause += String.format(" AND cid.c_category_id IN (%s)", inClause);
            params.addAll(categoryIds);
        }

        // 构建完整 SQL 查询
        String sql = String.format(
                "WITH cte AS (\n" +
                        "  SELECT\n" +
                        "    cci.c_contract_code AS 合同编号,\n" +
                        "    ccid.c_directory_name AS 品种名称,\n" +
                        "    SUM(CASE\n" +
                        "      WHEN cio.c_category = '1' THEN cid.c_oper_number\n" +
                        "      WHEN cio.c_category IN ('3', '4') AND cid.c_oper_number < 0 THEN cid.c_oper_number\n" +
                        "      WHEN cio.c_category = '5' THEN cid.c_oper_number\n" +
                        "      ELSE 0\n" +
                        "    END) AS 入库数量,\n" +
                        "    SUM(CASE\n" +
                        "      WHEN cio.c_category = '1' THEN cid.c_all_price\n" +
                        "      WHEN cio.c_category IN ('3', '4') AND cid.c_oper_number < 0 THEN cid.c_all_price\n" +
                        "      WHEN cio.c_category = '5' THEN cid.c_all_price\n" +
                        "      ELSE 0\n" +
                        "    END) AS 入库金额,\n" +
                        "    SUM(CASE\n" +
                        "      WHEN cio.c_category IN ('3', '4') THEN\n" +
                        "        CASE\n" +
                        "          WHEN cid.c_oper_number < 0 THEN ABS(cid.c_oper_number)\n" +
                        "          ELSE 0\n" +
                        "        END\n" +
                        "      ELSE 0\n" +
                        "    END) AS 调账数量,\n" +
                        "    SUM(CASE\n" +
                        "      WHEN cio.c_category IN ('3', '4') THEN\n" +
                        "        CASE\n" +
                        "          WHEN cid.c_oper_number < 0 THEN ABS(cid.c_oper_number * cid.c_unit_price)\n" +
                        "          ELSE 0\n" +
                        "        END\n" +
                        "      ELSE 0\n" +
                        "    END) AS 调账金额\n" +
                        "  FROM\n" +
                        "    t_clothing_in_out cio\n" +
                        "    JOIN t_clothing_in_out_details cid ON cio.clothing_in_outid = cid.mdclothing_in_outid\n" +
                        "    JOIN t_clothing_category_directory ccid ON cid.c_category_id = ccid.clothing_category_directoryid\n" +
                        "    JOIN t_clothing_contract_info cci ON cci.clothing_contract_infoid = cio.c_contract_id\n" +
                        "%s\n" + // 动态条件
                        "  GROUP BY\n" +
                        "    cci.c_contract_code, ccid.c_directory_name\n" +
                        ")\n" +
                        "SELECT\n" +
                        "  合同编号,\n" +
                        "  品种名称,\n" +
                        "  入库数量,\n" +
                        "  入库金额,\n" +
                        "  调账数量,\n" +
                        "  调账金额,\n" +
                        "  (入库数量 - 调账数量) AS 数量差额,\n" +
                        "  (入库金额 - 调账金额) AS 金额差额 \n" +
                        "FROM\n" +
                        "  cte",
                whereClause
        );

        // 执行查询
        inventoryList = jdbcTemplate.query(sql, params.toArray(), (rs, rowNum) -> {
            Map<String, Object> inventory = new HashMap<>();
            inventory.put("合同编号", rs.getString("合同编号"));
            inventory.put("品种名称", rs.getString("品种名称"));
            inventory.put("入库数量", rs.getInt("入库数量"));
            inventory.put("入库金额", rs.getDouble("入库金额"));
            inventory.put("调账数量", rs.getInt("调账数量"));
            inventory.put("调账金额", rs.getDouble("调账金额"));
            inventory.put("数量差额", rs.getInt("数量差额"));
            inventory.put("金额差额", rs.getDouble("金额差额"));
            return inventory;
        });

        // 准备结果
        resultMap.put("inventoryList", inventoryList);
        resultMap.put("count", inventoryList.size());

        return resultMap;
    }

}