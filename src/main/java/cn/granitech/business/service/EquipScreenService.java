package cn.granitech.business.service;

import cn.granitech.variantorm.persistence.EntityRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EquipScreenService {
    @Autowired
    CrudService crudService;

    /**
     * @Description 装备数据大屏审批统计查询
     * @Author liding
     * @Date 2025年6月10日17:13:34
     * @lastModifiedDate 2025年6月10日17:13:45
     * @return Map
     */
    public Map approvalStatistics(String unitId) {
        List<String> categories = Arrays.asList("领用", "配发", "调拨", "申请");
        List<Integer> completeList = new ArrayList<>();
        List<Integer> examineList = new ArrayList<>();
        String useSql = "SELECT\n" +
                "  COUNT(*) AS total_count,\n" +
                "  COUNT(*) FILTER (WHERE use.c_state = 1) as complete_count,\n" +
                "  COUNT(*) FILTER (WHERE use.c_state = 2) as examine_count\n" +
                "FROM\n" +
                "  t_equip_use use \n" +
                "  join t_equip_use_items items on items.mdequip_useid = use.equip_useid\n" +
                "  join t_equip_assets assets on assets.equip_assetsid = items.c_equip_name\n" +
                "  JOIN t_equip_room room on assets.c_warehouse_id = room.equip_roomid\n" +
                "WHERE\n" +
                "  use.isdeleted = 0\n" +
                "  AND items.isdeleted = 0\n" +
                "  AND assets.isdeleted = 0\n" +
                "  AND room.isdeleted = 0\n" +
                "  AND use.c_user_type = 1\n" +
                "  AND room.c_unit_id = '" + unitId + "'";
        Map<String, Object> useData = crudService.queryMapBySql(useSql);// 领用单据
        completeList.add(-Integer.parseInt(useData.get("complete_count").toString()));
        examineList.add(Integer.parseInt(useData.get("examine_count").toString()));
        String distributionSql = "SELECT\n" +
                "  COUNT(*) AS total_count,\n" +
                "  COUNT(*) FILTER (WHERE distribution.c_state = 1) as examine_count,\n" +
                "  COUNT(*) FILTER (WHERE distribution.c_state = 2) as complete_count\n" +
                "FROM\n" +
                "  t_equip_distribution distribution\n" +
                "  JOIN t_equip_distribution_item item ON item.mdequip_distributionid = distribution.equip_distributionid\n" +
                "  JOIN t_equip_assets assets ON assets.equip_assetsid = item.c_assets_id\n" +
                "  JOIN t_equip_room room ON assets.c_warehouse_id = room.equip_roomid\n" +
                "WHERE\n" +
                "  distribution.isdeleted = 0\n" +
                "  AND item.isdeleted = 0\n" +
                "  AND assets.isdeleted = 0\n" +
                "  AND room.isdeleted = 0" +
                "  and c_unit_id = '" + unitId + "'";
        Map<String, Object> distributionData = crudService.queryMapBySql(distributionSql);// 配发单据
        completeList.add(-Integer.parseInt(distributionData.get("complete_count").toString()));
        examineList.add(Integer.parseInt(distributionData.get("examine_count").toString()));
        String transferSql = "SELECT\n" +
                "  COUNT(*) AS total_count,\n" +
                "  COUNT(*) FILTER (WHERE transfer.c_state = 1) as complete_count,\n" +
                "  COUNT(*) FILTER (WHERE transfer.c_state = 2) as examine_count\n" +
                "FROM\n" +
                "  t_equip_transfer transfer\n" +
                "  JOIN t_equip_transfer_items items ON items.mdequip_transferid = transfer.equip_transferid\n" +
                "  JOIN t_equip_assets assets ON assets.equip_assetsid = items.c_assets_id\n" +
                "  JOIN t_equip_room room ON assets.c_warehouse_id = room.equip_roomid\n" +
                "WHERE\n" +
                "  transfer.isdeleted = 0\n" +
                "  AND items.isdeleted = 0\n" +
                "  AND assets.isdeleted = 0\n" +
                "  AND room.isdeleted = 0\n" +
                "  and room.c_unit_id = '" + unitId + "'";
        Map<String, Object> transferData = crudService.queryMapBySql(transferSql);// 调拨单据
        completeList.add(-Integer.parseInt(transferData.get("complete_count").toString()));
        examineList.add(Integer.parseInt(transferData.get("examine_count").toString()));
        String requestSql = "SELECT\n" +
                "  COUNT(*) AS total_count,\n" +
                "  COUNT(*) FILTER (WHERE c_request_status = 2) as examine_count,\n" +
                "  COUNT(*) FILTER (WHERE c_request_status = 3) as complete_count\n" +
                "FROM\n" +
                "  t_equip_procurement_request\n" +
                "WHERE\n" +
                "  isdeleted = 0"+
                "  and c_unit_id = '" + unitId + "'";
        Map<String, Object> requestData = crudService.queryMapBySql(requestSql);// 配置申请单据
        completeList.add(-Integer.parseInt(requestData.get("complete_count").toString()));
        examineList.add(Integer.parseInt(requestData.get("examine_count").toString()));
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> examineMap = new HashMap<>();// 完成
        examineMap.put("name", "已完成");
        examineMap.put("type", "bar");
        examineMap.put("stack", "总量");
        examineMap.put("label", new HashMap<>().put("show", true));
        examineMap.put("emphasis", new HashMap<>().put("focus", "series"));
        examineMap.put("data", examineList);
        series.add(examineMap);
        Map<String, Object> completeMap = new HashMap<>();// 审批中
        completeMap.put("name", "未完成");
        completeMap.put("type", "bar");
        completeMap.put("stack", "总量");
        completeMap.put("label", new HashMap<>().put("show", true));
        completeMap.put("emphasis", new HashMap<>().put("focus", "series"));
        completeMap.put("data", completeList);
        series.add(completeMap);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("series", series);
        resultMap.put("categories", categories);
        return resultMap;
    }

    /**
     * @Description 装备数据大屏装备核定排名查询
     * @Author liding
     * @Date 2025年6月11日11:28:13
     * @lastModifiedDate 2025年6月11日11:28:19
     * @return Map
     */
    public Map equipVerification(String unitId) {
        String assetsSql = "SELECT\n" +
                "  c_category_id,\n" +
                "  COUNT(c_category_id)\n" +
                "FROM\n" +
                "  t_equip_assets\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  and c_state_item = 1\n" +
                "GROUP BY\n" +
                "  c_category_id";
        List<Map<String, Object>> assetsDataList = crudService.queryListBySql(assetsSql);
        Map<String, Integer> assetsDataMap = new HashMap<>();
        for (Map<String, Object> assetsData : assetsDataList) {
            assetsDataMap.put(assetsData.get("c_category_id").toString(), Integer.parseInt(assetsData.get("count").toString()));// 查询装备库存数量
        }
        String sql = "SELECT\n" +
                "  equipment.c_personnel_num AS personnel_num, --单元人数\n" +
                "  items_units.c_min_num AS min_num, --最小配备数量\n" +
                "  items_units.c_max_num AS max_num, --最大配备数量\n" +
                "  items_units.c_personnel_num AS c_personnel_num, --分配人数\n" +
                "  items.c_unit AS unit, --单位\n" +
                "  items.c_is_necessary AS necessary, --配备类型\n" +
                "  units.c_units_name AS units_name, --单元名称\n" +
                "  contents.c_police_type AS police_type, --警种\n" +
                "  contents.c_standard_name AS standard_name, --标准名称\n" +
                "  contents.c_standard_type AS standard_type, --标准类别\n" +
                "  equip_catalog.c_catalogue_name AS catalogue_name, --配备项目\n" +
                "  equip_catalog.equip_catalogid AS equip_catalogid, --配备项目id\n" +
                "  equip_catalog.c_display_name AS display_name, --配备项目展现名称\n" +
                "  equip_catalog.c_description_str AS description_str, --备注\n" +
                "  equip_catalog.c_parent_id AS parent_id, --父级\n" +
                "  equip_catalog.c_classification_type AS \"type\" --目录类型\n" +
                "FROM\n" +
                "  t_equip_unit_equipment equipment\n" +
                "  LEFT JOIN t_equip_standard_items items ON equipment.c_item_id = items.equip_standard_itemsid -- 项目目录\n" +
                "  LEFT JOIN t_equip_standard_units units ON equipment.c_unit_id = units.equip_standard_unitsid -- 单元目录\n" +
                "  LEFT JOIN t_equip_standard_items_units items_units ON items_units.mdequip_standard_itemsid = items.equip_standard_itemsid -- 项目单元关系\n" +
                "  LEFT JOIN t_equip_standard_contents contents ON items.c_content_id = contents.equip_standard_contentsid -- 项目单元关系\n" +
                "  LEFT JOIN t_equip_catalog equip_catalog ON equip_catalog.equip_catalogid = items.c_category -- 配备项目\n" +
                "WHERE\n" +
                "  equipment.isdeleted = 0\n" +
                "  AND items.isdeleted = 0\n" +
                "  AND units.isdeleted = 0\n" +
                "  AND items_units.isdeleted = 0\n" +
                "  AND equip_catalog.isdeleted = 0\n" +
                "  AND contents.isdeleted = 0\n" +
                "  AND equipment.c_state = 3\n" +
                "  AND units.c_state = 1\n" +
                "  AND items.c_state = 1\n" +
                "  AND contents.c_state = 1\n" +
                "  AND equipment.c_dept_id = '" + unitId + "'";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String, Object> resultMap = new HashMap<>();
        List<String> lack = new ArrayList<>();
        List<String> more = new ArrayList<>();
        for (Map<String, Object> data : dataList) {
            double standardCount = ((double) Integer.parseInt(data.get("c_personnel_num").toString()) / Integer.parseInt(data.get("min_num").toString()));
            double realCount = Math.ceil((double) Integer.parseInt(data.get("personnel_num").toString()) * standardCount);
            if (realCount > assetsDataMap.get(data.get("equip_catalogid"))) {// 缺配
                if (data.get("type").equals(3)) {
                    EntityRecord entityRecord = crudService.queryOneRecord("Equip_catalog",String.format("equip_catalogId = '%s'",data.get("parent_id")),null,null);
                    lack.add(entityRecord.id().toString());
                } else {
                    lack.add(data.get("equip_catalogid").toString());
                }
            } else if (realCount > assetsDataMap.get(data.get("equip_catalogid"))) {// 超配
                if (data.get("type").equals(3)) {
                    EntityRecord entityRecord = crudService.queryOneRecord("Equip_catalog",String.format("equip_catalogId = '%s'",data.get("parent_id")),null,null);
                    more.add(entityRecord.id().toString());
                } else {
                    more.add(data.get("equip_catalogid").toString());
                }
            }
        }
        resultMap.put("lack", lack.stream().distinct().collect(Collectors.toList()).size());
        resultMap.put("more", more.stream().distinct().collect(Collectors.toList()).size());
        return resultMap;
    }

    /**
     * @Description 装备数据大屏装备核定排名查询
     * @Author liding
     * @Date 2025年6月11日14:00:43
     * @lastModifiedDate 2025年6月11日14:00:51
     * @return Map
     */
    public List<Map<String, Object>> equipCount(String unitId) {
        String sql = "SELECT\n" +
                "  items.c_category AS category_id,\n" +
                "  ROUND(SUM(assets.c_purchase_price::NUMERIC), 0) AS price,\n" +
                "  COUNT(items.c_category) AS item_count,\n" +
                "  catalog.c_catalogue_name AS catalog_name\n" +
                "FROM\n" +
                "  t_equip_standard_items items\n" +
                "  JOIN t_equip_assets assets ON items.c_category = assets.c_category_id\n" +
                "  JOIN t_equip_room room on assets.c_warehouse_id = room.equip_roomid\n" +
                "  JOIN t_equip_catalog catalog ON items.c_category = catalog.equip_catalogid\n" +
                "WHERE\n" +
                "  items.isdeleted = 0\n" +
                "  AND assets.isdeleted = 0\n" +
                "  AND room.isdeleted = 0\n" +
                "  AND room.c_unit_id = '" + unitId + "'\n" +
                "GROUP BY\n" +
                "  items.c_category,\n" +
                "  catalog.c_catalogue_name\n" +
                "LIMIT 3";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> data : dataList) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("label", data.get("catalog_name"));
            resultMap.put("value", "¥" + data.get("price"));
            resultMap.put("data", data.get("item_count"));
            resultList.add(resultMap);
        }
        return resultList;
    }
}
