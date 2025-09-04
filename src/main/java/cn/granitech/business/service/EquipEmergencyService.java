package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EquipEmergencyService {
    @Autowired
    CallerContext callerContext;
    @Autowired
    UserService userService;
    @Autowired
    CrudService crudService;
    @Autowired
    private OptionManagerService optionManagerService;

    /**
     * @Description 获取标准下拉选择条件
     * @Author xingshenda
     * @return List<Map<String, Object>>
     */
    public List<Map<String, Object>> getEmergencyStandardsDict() {
        // 设置查询条件
        String filter = null;
        filter = String.format(" state = 2 ");
        // 查询标准集合
        List<EntityRecord> standardList = crudService.queryListRecord("Equip_reserve_standards", filter, null, null, null, null);
        // 定义返回值
        List<Map<String, Object>> result = new ArrayList<>();
        for (EntityRecord record : standardList) {
            Map<String, Object> map = new HashMap<>();
            ID id = record.id();
            ID parentId = record.getFieldValue("parent_id");
            String name = record.getFieldValue("standard_name");
            map.put("key", id.getId());
            map.put("label", name);
            map.put("parentId", ObjectUtil.isNotEmpty(parentId) ? parentId.getId() : null);
            result.add(map);
        }
        // 转换为树形结构
        return convertToTree(result, "key", "parentId");
    }

    /**
     * @Description 根据标准获取组织下拉选择条件 (查询单位管理实体数据)
     * @Author xingshenda
     * @return List<Map<String, Object>>
     */
    public List<Map<String, Object>> getEmergencyStandardsUnitDict(String standardsId) {
        // 设置查询条件
        String filter = null;
        filter = String.format(" state = 1 and standards_id = '%s' ", standardsId);
        // 查询装备应急储备核定集合
        List<EntityRecord> reserveRangeList = crudService.queryListRecord("Equip_reserve_range", filter, null, null, null, null);
        // 定义单位管理数据ID集合
        List<ID> unitIds = new ArrayList<>();
        for (EntityRecord record : reserveRangeList) {
            ID unitId = record.getFieldValue("unit_id");
            unitIds.add(unitId);
        }
        // 判断是否为空值
        if (unitIds.isEmpty()) {
            return null;
        }
        // 数据ID转换为字符串
        String unitIdsStr = unitIds.stream().map(ID::getId).reduce((a, b) -> a + "','" + b).orElse("");
        // 查询单位管理数据
        List<EntityRecord> unitList = crudService.queryListRecord("Unit", String.format(" unitId in ('%s')",unitIdsStr), null, null, null, null);
        // 定义返回值
        List<Map<String, Object>> result = new ArrayList<>();
        for (EntityRecord unit : unitList) {
            Map<String, Object> map = new HashMap<>();
            ID id = unit.id();
            ID parentId = unit.getFieldValue("parent_id");
            String name = unit.getFieldValue("unit_name");
            map.put("key", id.getId());
            map.put("label", name);
            map.put("parentId", ObjectUtil.isNotEmpty(parentId) ? parentId.getId() : null);
            result.add(map);
        }
        // 转换为树形结构
        return convertToTree(result, "key", "parentId");
    }

    /**
     * @Description 物资达标情况  上面筛选条件选标准，左侧组织机构列表，右侧标准明细及超配、缺配等
     * @Author xingshenda
     * @param map 参数 { standardsId:标准ID ，unitId:组织ID }
     * @return List<Map<String, Object>>  {标准名称|单位名称|项目名称|项目标准数量|装备名称|装备标准数量|库存数量|超配数量|缺配数量}
     */
    public Map<String, Object> getStandardDetail(Map<String, Object> map) {
        Map<String, Object> result = new HashMap<>();
        // 获取分页参数
        Integer pageNum = map.get("pageNo") != null ? Integer.valueOf(map.get("pageNo").toString()) : 1;
        Integer pageSize = map.get("pageSize") != null ? Integer.valueOf(map.get("pageSize").toString()) : 10;

        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 获取装备目录ids 逗号分割
        List<String> equipCatalogIds = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(map.get("equipCatalogIds"))) {
            equipCatalogIds = (List<String>) map.get("equipCatalogIds");
        }
//      {standard_name:标准名称|unit_name:单位名称|items_name:项目名称|items_number:项目标准数量|catalogue_name:装备名称|standard_should_quantity:装备标准数量|stocknum:库存数量|overmatchedQuantity:超配数量|shortageQuantity:缺配数量}
        // 定义查询条件
        StringBuilder filter = new StringBuilder();
        //  获取标准ID
        String standardsId = String.valueOf(map.get("standardsId"));
        // 只有当 standardsId 不为空时，才拼接标准ID条件
        if (ObjectUtil.isNotEmpty(standardsId)) {
            filter.append(" AND rr.c_standards_id = '").append(standardsId).append("'");
        }
        // 只有当 unitId 不为空时，才拼接单位ID条件
        if (ObjectUtil.isNotEmpty(map.get("unitId"))) {
            //  获取组织ID
            String unitId = String.valueOf(map.get("unitId"));
            filter.append(" AND rr.c_unit_id = '").append(unitId).append("'");
        }
        // 判断是否指定了查询条件
        if (ObjectUtil.isNotEmpty(equipCatalogIds)) {
            // 转换字符串 ','分割
            String equipCatalogIds_str = equipCatalogIds.stream().map(id -> "'" + id + "'").collect(Collectors.joining(","));
            // 添加查询条件
            filter.append(" AND ec.equip_catalogid in (").append(equipCatalogIds_str).append(")");
        }
        // 查询总记录数
        String countSql = "SELECT COUNT(*) as total " +
                "FROM t_equip_reserve_range as rr " +
                "LEFT JOIN t_equip_reserve_standards as ers ON rr.c_standards_id = ers.equip_reserve_standardsid " +
                "LEFT JOIN t_equip_reserve_standards_items as ersi ON ers.equip_reserve_standardsid = ersi.mdequip_reserve_standardsid " +
                "LEFT JOIN t_equip_reserve_items as eri ON ersi.c_items_name = eri.equip_reserve_itemsid " +
                "LEFT JOIN t_equip_reserve_items_items as erii ON eri.equip_reserve_itemsid = erii.mdequip_reserve_itemsid " +
                "LEFT JOIN t_equip_catalog as ec ON erii.c_equip_name = ec.equip_catalogid " +
                "LEFT JOIN t_unit as u ON rr.c_unit_id = u.unitid " +
                "WHERE rr.isdeleted = 0 AND rr.c_state = 1 " + filter;
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql); // 与getCarCost一致
        int total = countList.isEmpty() ? 0 : Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total); // 总记录数键名与getCarCost一致


        // 定义查询SQL
        String sql = " select\n" +
                "\ters.c_standard_name as standard_name,\n" +
                "\trr.c_unit_id as unit_id,\n" +
                "\tu.c_unit_name as unit_name,\n" +
                "\teri.c_items_name as items_name,\n" +
                "\tersi.c_modify_the_number_of_items as items_number,\n" +
                "\tec.c_catalogue_name as catalogue_name,\n" +
                "\tec.equip_catalogid as catalogid,\n" +
                "\t(ersi.c_modify_the_number_of_items * erii.c_standard_quantity) as standard_should_quantity,\n" +
                "\t0 as stocknum,\n" +
                "\t0 as overmatchedquantity,\n" +
                "\t(ersi.c_modify_the_number_of_items * erii.c_standard_quantity) as shortagequantity\n" +
                "from\n" +
                "\tt_equip_reserve_range as rr\n" +
                "\tleft join t_equip_reserve_standards as ers on rr.c_standards_id = ers.equip_reserve_standardsid\n" +
                "\tleft join t_equip_reserve_standards_items as ersi on ers.equip_reserve_standardsid = ersi.mdequip_reserve_standardsid\n" +
                "\tleft join t_equip_reserve_items as eri on ersi.c_items_name = eri.equip_reserve_itemsid\n" +
                "\tleft join t_equip_reserve_items_items as erii on eri.equip_reserve_itemsid = erii.mdequip_reserve_itemsid\n" +
                "\tleft join t_equip_catalog as ec on erii.c_equip_name = ec.equip_catalogid \n" +
                "\tleft join t_unit as u on rr.c_unit_id = u.unitid \n" +
                "where\n" +
                "\trr.isdeleted = 0 and rr.c_state = 1\n" +
                "\t" + filter + "\n" +
                "order by rr.c_standards_id,rr.c_unit_id,eri.equip_reserve_itemsid,ec.equip_catalogid ";
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> dataList = crudService.queryListBySql(pageSql);
        /*// 根据sql查询数据
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);*/
        // 判断是否为空值
        if (ObjectUtil.isEmpty(dataList)) {
            return null;
        }
        // 获取数据中的装备Id (去重)
        List<String> catalogIds = dataList.stream().map(data -> String.valueOf(data.get("catalogid"))).collect(Collectors.toSet()).stream().collect(Collectors.toList());
        // 获取数据中的单位Id (去重)
        List<String> unitIds = dataList.stream().map(data -> String.valueOf(data.get("unit_id"))).collect(Collectors.toSet()).stream().collect(Collectors.toList());
        // 根据 装备ids 与 单位ids 查询库存数量
        String catalogIdsStr = catalogIds.stream().map(id -> "'" + id + "'").collect(Collectors.joining(","));
        String unitIdsStr = unitIds.stream().map(id -> "'" + id + "'").collect(Collectors.joining(","));
        // 定义查询条件
        StringBuilder stockFilter = new StringBuilder();
        // 添加装备ID条件
        if (!catalogIdsStr.isEmpty()) {
            stockFilter.append(" and ea.c_category_id in (").append(catalogIdsStr).append(")");
        }
        if (!unitIdsStr.isEmpty()) {
            stockFilter.append(" and ea.c_depot_unit_id in (").append(unitIdsStr).append(")");
        }

        /*stockFilter += String.format(" and ec.c_category_id in (%s) ", catalogIdsStr);
        // 添加单位ID条件
        stockFilter += String.format(" and ea.c_depot_unit_id in (%s) ", unitIdsStr);*/
        // 定义SQL
        String stockSql = "select\n" +
                "\tea.c_category_id as categoryId,\n" +
                "\tea.c_depot_unit_id as depotUnitId,\n" +
                "\tcount(*) as num\n" +
                "from\n" +
                "\tt_equip_assets as ea\n" +
                "left join t_equip_room as er on\n" +
                "\ter.equip_roomid = ea.c_warehouse_id\n" +
                "where\n" +
                "\ter.c_type_room = 2\n" +
                "\tand ea.c_assets_status in (1, 2)\n" + stockFilter + "\n" +
                "group by\n" +
                "\tea.c_category_id,\n" +
                "\tea.c_depot_unit_id";
        // 根据sql查询数据
        List<Map<String, Object>> stockDataList = crudService.queryListBySql(stockSql);
        // 判断是否有值
        if (ObjectUtil.isEmpty(stockDataList)) {
            //return dataList;
            result.put("data", dataList); // 分页数据
            result.put("total", total);   // 总记录数
            result.put("pageNo", pageNum); // 当前页码
            result.put("pageSize", pageSize); // 每页数量
            result.put("pages", (int) Math.ceil((double) total / pageSize)); // 总页数
            return result;
        }
        // 获取数据中的 Map<装备Id~单位Id,出现次数> 获取出现次数
        Map<String,Integer> dataFrequencyMap  = new HashMap<>();
        // 数据转换Map<装备Id~单位Id,库存数量>
        Map<String, Integer> stockDataMap = stockDataList.stream().collect(Collectors.toMap(data -> String.valueOf(data.get("categoryId")) + "~" + String.valueOf(data.get("depotUnitId")), data -> Integer.valueOf(String.valueOf(data.get("num")))));

        // 遍历数据列表
        for (Map<String, Object> data : dataList) {
            // 获取 装备Id
            String catalogId_sql = String.valueOf(data.get("catalogid"));
            // 获取 单位Id
            String unitId_sql = String.valueOf(data.get("unit_id"));
            // 拼接 装备Id~单位Id
            String key = catalogId_sql + "~" + unitId_sql;
            if (ObjectUtil.isNotEmpty(stockDataMap.get(key))) {
                // 初始化库存数量
                data.put("stocknum", stockDataMap.get(key));
            }
            // 获取出现次数
            Integer frequency = dataFrequencyMap.get(key);
            if (frequency != null) {
                // 增加出现次数
                frequency += 1;
            } else {
                frequency = 1; // 或其他合理的默认初始值，比如0，根据业务定
            }
            // 增加出现次数
            dataFrequencyMap.put(key, frequency);
        }
        // 遍历数据列表
        for (Map<String, Object> data : dataList) {
            // 获取 装备Id
            String catalogId_sql = String.valueOf(data.get("catalogid"));
            // 获取 单位Id
            String unitId_sql = String.valueOf(data.get("unit_id"));
            // 拼接 装备Id~单位Id
            String key = catalogId_sql + "~" + unitId_sql;
            // 获取装备标准数量
            Integer standardShouldquantity = Integer.valueOf(String.valueOf(data.get("standard_should_quantity")));
            // 获取当前单位以及装备的次数并减少
            Integer count = dataFrequencyMap.get(key);
            Integer frequency;
            if (count != null) {
                frequency = count - 1;
            } else {
                frequency = 0; // 或其他合理的默认初始值，比如0，根据业务定
            }
            dataFrequencyMap.put(key, frequency);
            // 判断是否存在
            if (ObjectUtil.isNotEmpty(stockDataMap.get(key))) {
                // 定义库存
                Integer stockNum = 0;
                // 获取库存
                stockNum = stockDataMap.get(key);
                // 进行判断并计算是否超配或缺配数量 ,并且减少库存数量 为了确保 同标准同单位不同项目相同装备 的计算数据正确
                // 1.判断库存数量是大于0
                if (stockNum > 0) {
                    // 2.数据对比 `库存数量` 等于 `标准数量` 重新赋值`超配数量`和`缺配数量`为0 ,并重新赋值`库存数量`为0
                    if (stockNum.equals(standardShouldquantity)) {
                        // `超配数量`赋值
                        data.put("overmatchedquantity", 0);
                        // `缺配数量`赋值
                        data.put("stocknum", 0);
                        // 重新赋值库存数量
                        stockDataMap.put(key, 0);
                    }else if (stockNum < standardShouldquantity) {
                        // 3.数据对比 `库存数量` 小于 `标准数量` 重新赋值`超配数量`为0,并重新赋值`缺配数量`为`标准数量`减去`库存数量`,并重新赋值`库存数量`为0
                        // `超配数量`赋值
                        data.put("overmatchedquantity", 0);
                        // `缺配数量`赋值
                        data.put("stocknum", standardShouldquantity - stockNum);
                        // 重新赋值库存数量
                        stockDataMap.put(key, 0);
                    }else if (stockNum > standardShouldquantity) {
                        // 4.数据对比 `库存数量` 大于 `标准数量` 重新赋值`超配数量`为`库存数量`减去`标准数量`,并重新赋值`缺配数量`为0,并重新赋值`库存数量`为`标准数量`
                        // 需要判断出现次数是否是最后一次出现 如果是最后一次出现 则重新赋值`超配数量`为`库存数量`减去`标准数量`
                        // 4.1 `缺配数量`赋值
                        data.put("stocknum", 0);
                        // 4.2 计算库存剩余数量
                        Integer stockNum_surplus = stockNum - standardShouldquantity;
                        // 4.3 重新赋值库存数量
                        stockDataMap.put(key, stockNum_surplus);
                        // 4.4 `超配数量`赋值
                        data.put("overmatchedquantity", 0);
                        // 4.5 判断是否为最后出现的次数
                        if (frequency == 0) {
                            // 4.6 `超配数量`赋值
                            data.put("overmatchedquantity", stockNum_surplus);
                        }
                    }
                }
            } else {
                // 当前装备没有库存情况
                // `库存数量`赋值
                data.put("stocknum", 0);
                // `超配数量`赋值
                data.put("overmatchedquantity", 0);
                // `缺配数量`赋值
                data.put("shortagequantity", data.get("standard_should_quantity"));
            }
        }
        result.put("data", dataList); // 分页数据
        result.put("total", total);   // 总记录数
        result.put("pageNo", pageNum); // 当前页码
        result.put("pageSize", pageSize); // 每页数量
        result.put("pages", (int) Math.ceil((double) total / pageSize)); // 总页数
        return result;
    }



    /**
     * 将扁平列表转换为树形结构的通用方法
     * @param list 扁平列表
     * @param idKey 节点ID的键名
     * @param parentIdKey 父节点ID的键名
     * @return 树形结构列表
     */
    public List<Map<String, Object>> convertToTree(List<Map<String, Object>> list, String idKey, String parentIdKey) {
        Map<Object, List<Map<String, Object>>> childrenMap = new HashMap<>();
        Set<Object> allIds = new HashSet<>();
        // 先将所有节点按父节点ID分组，并收集所有节点ID
        for (Map<String, Object> item : list) {
            Object id = item.get(idKey);
            Object parentId = item.get(parentIdKey);
            allIds.add(id);
            childrenMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(item);
        }

        // 找出所有没有父节点或者父节点不存在于列表中的节点作为根节点
        List<Map<String, Object>> rootNodes = new ArrayList<>();
        for (Map<String, Object> item : list) {
            Object parentId = item.get(parentIdKey);
            if (parentId == null || !allIds.contains(parentId)) {
                rootNodes.add(item);
            }
        }
        // 构建树形结构
        return buildTree(childrenMap, rootNodes, idKey);
    }

    /**
     * 递归构建树形结构
     * @param childrenMap 按父节点ID分组的节点映射
     * @param parentNodes 当前父节点列表
     * @param idKey 节点ID的键名
     * @return 当前父节点下的子节点列表
     */
    private List<Map<String, Object>> buildTree(Map<Object, List<Map<String, Object>>> childrenMap, List<Map<String, Object>> parentNodes, String idKey) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> parentNode : parentNodes) {
            Object parentId = parentNode.get(idKey);
            List<Map<String, Object>> children = childrenMap.getOrDefault(parentId, new ArrayList<>());
            if (!children.isEmpty()) {
                List<Map<String, Object>> subChildren = buildTree(childrenMap, children, idKey);
                parentNode.put("children", subChildren);
            }
            result.add(parentNode);
        }
        return result;
    }


    public List<Map<String, Object>> getEquipCatalogTree(Map<String, Object> map) {
        // 定义装备目录数据
        List<Map<String, Object>> equipCatalogTree = new ArrayList<>();
        // 1.查询装备分类目录树列表
        List<EntityRecord> catalogList = crudService.queryListRecord("Equip_catalog", null, null, null, null);
        // 2.定义装备目录数据
        List<Map<String, Object>> catalogData = new ArrayList<>();
        // 3.处理数据用于转换为树形结构
        for (EntityRecord record : catalogList) {
            Map<String, Object> data = new HashMap<>();
            // 基础属性
            data.put("id", record.getFieldValue("equip_catalogId"));
            data.put("parent_id", record.getFieldValue("parent_id"));
            data.put("name", record.getFieldValue("display_name"));
            // 扩展属性
            Boolean selectable = record.getFieldValue("selectable");
            data.put("selectable", selectable); // 是否可选择
            data.put("disabled", !selectable); // 是否可选择(树形列表使用)
            data.put("type", record.getFieldValue("classification_type")); // 目录类型
            data.put("level", record.getFieldValue("catalog_level")); // 层次类型
            catalogData.add(data);
        }
        // 4.将扁平列表转换为树形结构
        equipCatalogTree = convertToTree(catalogData, "id", "parent_id");
        return equipCatalogTree;
    }

    public List<Map<String,Object>> getEquipReserveItems(Map<String, Object> map) {
        List<Map<String,Object>> equipReserveItems = new ArrayList<>();
        // 1.查询应急储备统计数据
        List<EntityRecord> entityRecords = crudService.queryListRecord("Equip_reserve_items", null, null, null, null);
        // 2.处理数据用于转换为树形结构
        for (EntityRecord equipReserveItem : entityRecords) {
            Map<String,Object> equipReserveItemMap = new HashMap<>();
            equipReserveItemMap.put("id", equipReserveItem.getFieldValue("equip_reserve_itemsId"));
            equipReserveItemMap.put("name", equipReserveItem.getFieldValue("items_name"));
            equipReserveItems.add(equipReserveItemMap);
        }
        return equipReserveItems;
    }


    public List<Map<String,Object>> getEquipRoom(Map<String, Object> map) {
        List<Map<String,Object>> equipRoomList = new ArrayList<>();
        List<EntityRecord> entityRecords = crudService.queryListRecord("Equip_room", String.format(" type_room = 2 and unit_id = '%s'", map.get("unitId")), null, null, null);
        // 2.处理数据用于转换为树形结构
        for (EntityRecord equipRoom : entityRecords) {
            Map<String,Object> equipRoomMap = new HashMap<>();
            equipRoomMap.put("id", equipRoom.getFieldValue("equip_roomId"));
            equipRoomMap.put("name", equipRoom.getFieldValue("name_room"));
            equipRoomList.add(equipRoomMap);
        }
        return equipRoomList;
    }

    public List<Map<String,Object>> getEquipDistribution(Map<String, Object> map) {
        // 定义查询条件
        StringBuilder filter = new StringBuilder();

        // 获取标准id
        if (ObjectUtil.isNotEmpty(map.get("standardsId"))) {
            String standardsId = map.get("standardsId").toString();
            filter.append(" AND rr.c_standards_id = '").append(standardsId).append("'");
        }
        // 获取单位id
        if (ObjectUtil.isNotEmpty(map.get("unitId"))) {
            String unitId = map.get("unitId").toString();
            filter.append(" AND rr.c_unit_id = '").append(unitId).append("'");
        }
        // 获取仓库id
        if (ObjectUtil.isNotEmpty(map.get("equipRoomId"))) {
            String equipRoomId = map.get("equipRoomId").toString();
            filter.append(String.format(" AND er.equip_roomid = '%s'", equipRoomId));
        }
        // 获取项目id
        if (ObjectUtil.isNotEmpty(map.get("rItemIds"))) {
            List<String> rItemIds = (List<String>) map.get("rItemIds");
            // 转换字符串 ','分割
            String rItemIds_str = rItemIds.stream().map(id -> "'" + id + "'").collect(Collectors.joining(","));
            filter.append(" AND eri.equip_reserve_itemsid in (").append(rItemIds_str).append(")");
        }
        // 定义sql
        String sql = " select\n" +
                "    ers.equip_reserve_standardsid,\n" +
                "    ers.c_standard_name as standardname,\n" +
                "    eri.equip_reserve_itemsid,\n" +
                "    eri.c_items_name as itemsname,\n" +
                "    ec.equip_catalogid as catalogid,\n" +
                "    ec.c_catalogue_name as cataloguename,\n" +
                "    rr.c_unit_id as unit_id,\n" +
                "    u.c_unit_name as unitname,\n" +
                "    er.c_name_room as roomname,\n" +
                "    (case when er.c_name_room is not null then count(*) else 0 end) as socknum\n" +
                "    from\n" +
                "    t_equip_reserve_range as rr\n" +
                "    left join t_equip_reserve_standards as ers on rr.c_standards_id = ers.equip_reserve_standardsid\n" +
                "    left join t_equip_reserve_standards_items as ersi on ers.equip_reserve_standardsid = ersi.mdequip_reserve_standardsid\n" +
                "    left join t_equip_reserve_items as eri on ersi.c_items_name = eri.equip_reserve_itemsid\n" +
                "    left join t_equip_reserve_items_items as erii on eri.equip_reserve_itemsid = erii.mdequip_reserve_itemsid\n" +
                "    left join t_equip_catalog as ec on erii.c_equip_name = ec.equip_catalogid\n" +
                "    left join t_unit as u on rr.c_unit_id = u.unitid\n" +
                "    left join t_equip_assets as eass on eass.c_category_id = ec.equip_catalogid and eass.c_depot_unit_id = rr.c_unit_id\n" +
                "    left join t_equip_room as er on er.equip_roomid = eass.c_warehouse_id and er.c_type_room = 2\n" +
                "    where \n" +
                "    rr.isdeleted = 0 and rr.c_state = 1 and er.c_name_room is not null \n" + filter.toString() +
                "group by \n" +
                "    ers.equip_reserve_standardsid,\n" +
                "    ers.c_standard_name,\n" +
                "    eri.equip_reserve_itemsid,\n" +
                "    eri.c_items_name,\n" +
                "    ec.equip_catalogid,\n" +
                "    ec.c_catalogue_name,\n" +
                "    rr.c_unit_id ,\n" +
                "    u.c_unit_name,\n" +
                "    er.c_name_room\n" +
                "order by \n" +
                "    ers.equip_reserve_standardsid,\n" +
                "    eri.equip_reserve_itemsid,\n" +
                "    rr.c_unit_id ,\n" +
                "    ec.equip_catalogid";
        // 查询sql
        List<Map<String,Object>> equipDistributionList = crudService.queryListBySql(sql);
        return equipDistributionList;
    }
}
