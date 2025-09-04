package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.ListQueryResult;
import cn.hutool.core.util.ObjectUtil;
import com.google.protobuf.ServiceException;
import com.googlecode.aviator.spring.SringContextFunctionLoader;
import com.googlecode.aviator.utils.ArrayHashMap;
import org.apache.catalina.session.StandardManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnJava;
import org.springframework.data.redis.core.script.ReactiveScriptExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.MalformedParameterizedTypeException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EquipAssetsService {
    @Autowired
    CallerContext callerContext;
    @Autowired
    UserService userService;
    @Autowired
    CrudService crudService;
    @Autowired
    private OptionManagerService optionManagerService;
    @Autowired
    private EquipEmergencyService equipEmergencyService;

    public Map<Integer, String> getOption(String entityName, String fieldName) {
        List<OptionModel> optionModelList = optionManagerService.getOptionList(entityName, fieldName);
        Map<Integer, String> optionMap = new HashMap<>();
        for (OptionModel optionModel : optionModelList) {
            optionMap.put(optionModel.getValue(), optionModel.getLabel());
        }
        return optionMap;
    }

    @Transactional
    public Map<String, Object> getEquipExpired() throws ParseException {
        String userId = callerContext.getCallerId();
        String departmentID = callerContext.getDepartmentId();
        List<Map<String, Object>> userRoleList = userService.getUserRole(ID.valueOf(userId));// 查询用户角色
        boolean role = false;
        for (Map<String, Object> userRole : userRoleList) {// 是否为装备管理员
            if (userRole.get("roleName").equals("所队管理员")) {
                role = true;
                break;
            }
        }
        Map<String, Object> resultMap = new HashMap<>();
        if (role) {
            String sql = "SELECT\n" +
                    "  assets.equip_assetsid AS assets_id, --资产id\n" +
                    "  equip_use_items.c_equip_code AS equip_code, --装备编码\n" +
                    "  assets.c_asset_code AS asset_code, --资产编码\n" +
                    "  equip_datalog.c_catalogue_name AS catalogue_name, --目录名称\n" +
                    "  equip_use.c_use_date AS use_date, --使用日期\n" +
                    "  equip_basic_info.c_return_cycle AS return_cycle --归还周期\n" +
                    "FROM\n" +
                    "  t_equip_assets assets\n" +
                    "  LEFT JOIN t_equip_catalog equip_datalog ON assets.c_category_id = equip_datalog.equip_catalogid\n" +
                    "  LEFT JOIN t_equip_basic_info equip_basic_info ON equip_datalog.equip_catalogid = equip_basic_info.c_category_id\n" +
                    "  LEFT JOIN t_equip_use_items equip_use_items ON equip_use_items.c_equip_name = assets.equip_assetsid\n" +
                    "  LEFT JOIN t_equip_use equip_use ON equip_use.equip_useid = equip_use_items.mdequip_useid\n" +
                    "WHERE\n" +
                    "  assets.isdeleted = 0\n" +
                    "  AND equip_datalog.isdeleted = 0\n" +
                    "  AND equip_basic_info.isdeleted = 0\n" +
                    "  AND equip_use_items.isdeleted = 0\n" +
                    "  AND equip_use.isdeleted = 0\n" +
                    "  AND assets.c_state_item in( 2,5 ) \n" +
                    "  AND assets.ownerdepartment = '" + departmentID + "'";
            List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            List<String> resultList = new ArrayList<>();
            for (Map<String, Object> data : dataList) {
                LocalDate useDate = LocalDate.parse(data.get("use_date").toString(), formatter);
                LocalDate returnCycleDate = useDate.plusDays(Integer.parseInt(data.get("return_cycle").toString()));
                if (returnCycleDate.isBefore(LocalDate.now())) {
                    resultList.add(data.get("catalogue_name").toString());
                }
            }
            resultList = resultList.stream().distinct().collect(Collectors.toList());
            resultMap.put("result", resultList);
        }
        resultMap.put("role", role);
        return resultMap;

    }

    @Transactional
    public List<Map<String, Object>> getEquipStandard(Map<String, Object> map) {
        // 序号 | 配备项目 | 计量单位 | 配备数量 | 配备类型 | 配备对象 | 备注
        // 获取标准
        String contentsId = "";
        if (ObjectUtil.isNotEmpty(map.get("contentsId"))) {
            contentsId = String.valueOf(map.get("contentsId"));
        }
        // 判断是否选择了配备标准 如果没有则报错
        if (ObjectUtil.isEmpty(contentsId)) {
            return null;
        }
        // 定义SQL
        String sql = "select \n" +
                "it.c_items_name as display_name,\n" +
                "it.equip_standard_itemsid as equip_project,\n" +
                "un.c_units_name as unitsName,\n" +
                "unit.c_unit_of_measurement as unit_id,\n" +
                "unit.c_whether_as_needed as on_demand,\n" +
                "unit.c_modify_the_number_of_items as item_quantity,\n" +
                "unit.c_standard_number_of_people as standard_person, \n" +
                "unit.c_is_it_mandatory as necessary_id, \n" +
                "unit.c_remarks as description_str \n" +
                "from t_equip_standard_units un\n" +
                "left join t_equip_standard_units_item unit on un.equip_standard_unitsid = unit.mdequip_standard_unitsid  \n" +
                "left join t_equip_standard_items it on unit.c_project_catalogue = it.equip_standard_itemsid \n" +
                "where un.isdeleted = 0 and un.c_standard_contents_id = '" + contentsId + "'\n" +
                "order by it.createdon asc \n";

        // 查询数据
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        List<Map<String, Object>> resultList = new ArrayList<>();

        Map<Integer, String> unit_option = getOption("Equip_standard_units_item", "unit_of_measurement");
        // 获取项目ID
        List<String> projectIdList = new ArrayList<>();
        // 序号:index | 配备项目:display_name | 计量单位:unit | 配备数量:standardCount | 配备类型:necessary | 配备对象:unitsName | 备注:description_str
        for (int i = 0; i < dataList.size(); i++) {
            // 获取查询数据
            Map<String, Object> data = dataList.get(i);
            // 定义返回数据
            Map<String, Object> resultMap = new HashMap<>();
            // 处理数据
            resultMap.put("equip_project", data.get("equip_project"));
            resultMap.put("display_name", data.get("display_name"));
            resultMap.put("unit", unit_option.get(Integer.parseInt(String.valueOf(data.get("unit_id")))) + "/人");
            resultMap.put("standardCount", (String.valueOf(data.get("on_demand")).equals("1") ? "按需" : (String.valueOf(data.get("item_quantity")) + "/" + String.valueOf(data.get("standard_person")))));
            resultMap.put("unitsName", String.valueOf(data.get("unitsName")));
            resultMap.put("necessary", data.get("necessary_id").equals(1) ? "必配" : "选配");
            resultMap.put("description_str", data.get("description_str"));
            // 添加到结果列表
            resultList.add(resultMap);
            // 添加项目ID
            projectIdList.add(String.valueOf(data.get("equip_project")));
        }

        String sql_items = "SELECT\n" +
                "  it.c_items_name AS equip_project_name,\n" +
                "  it.equip_standard_itemsid AS equip_project,\n" +
                "  ut.c_equip_name AS equip_name_id,\n" +
                "  cl.c_display_name AS equip_name,\n" +
                "  cl.equip_catalogid AS catalogid,\n" +
                "  ut.c_standard_quantity AS standard_quantity,\n" +
                "  it.createdon  \n" +
                "FROM\n" +
                "  t_equip_standard_units un\n" +
                "  LEFT JOIN t_equip_standard_units_item unit ON un.equip_standard_unitsid = unit.mdequip_standard_unitsid\n" +
                "  LEFT JOIN t_equip_standard_items it ON unit.c_project_catalogue = it.equip_standard_itemsid\n" +
                "  LEFT JOIN t_equip_standard_items_units ut ON ut.mdEquip_standard_itemsId = it.equip_standard_itemsid\n" +
                "  LEFT JOIN t_equip_catalog cl ON cl.equip_catalogid = ut.c_equip_name\n" +
                "WHERE\n" +
                "  un.isdeleted = 0\n" +
                "  AND unit.isdeleted = 0\n" +
                "  AND it.isdeleted = 0\n" +
                "  AND ut.isdeleted = 0\n" +
                "  AND cl.isdeleted = 0\n" +
                "  AND it.equip_standard_itemsid IN ('" + String.join("','", projectIdList) + "')\n" +
                "GROUP BY\n" +
                "  it.c_items_name,\n" +
                "  it.equip_standard_itemsid,\n" +
                "  ut.c_equip_name,\n" +
                "  cl.c_display_name,\n" +
                "  ut.c_standard_quantity,\n" +
                "  cl.equip_catalogid,\n" +
                "  it.createdon  \n" +
                "ORDER BY\n" +
                "  it.createdon ASC;";
        // 查询数据
        List<Map<String, Object>> dataItemList = crudService.queryListBySql(sql_items);
        // 数据转换
        Map<String, List<Map<String, Object>>> dataItemMap = dataItemList.stream()
                .collect(Collectors.groupingBy(data -> data.get("equip_project").toString()));


        // 循环处理数据
        resultList.forEach(resultMap -> {
            String equip_project = String.valueOf(resultMap.get("equip_project"));
            List<Map<String, Object>> equipItemsList = dataItemMap.get(equip_project);
            equipItemsList.forEach(equipItem -> {
//            配备项目 | 装备名称 | 应配数量(提示公式) | 实际数量 | 编制人数 | 实际配备(提示公式)
                equipItem.put("equip_project", equip_project);
            });
            resultMap.put("equipItemsList", equipItemsList);
        });

        return resultList;
    }

    @Transactional
    public Map getEquipAssets() throws ParseException {
        String departmentID = callerContext.getDepartmentId();
        String countSql = "SELECT\n" +
                "  COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_assets\n" +
                "WHERE\n" +
                "  isdeleted = 0 \n";
        // "AND c_department_id = '"+departmentID+"'";
        String statusCountSql = "SELECT\n" +
                "  COUNT(*),\n" +
                "  c_assets_status\n" +
                "FROM\n" +
                "  t_equip_assets\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                // "  AND c_department_id = '\"+departmentID+\"'" +
                "GROUP BY\n" +
                "  c_assets_status";
        String itemCountSql = "SELECT\n" +
                "  COUNT(*),\n" +
                "  c_state_item\n" +
                "FROM\n" +
                "  t_equip_assets\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                // "  AND c_department_id = '\"+departmentID+\"'" +
                "GROUP BY\n" +
                "  c_state_item";
        Map<String, Object> countMap = crudService.queryMapBySql(countSql);
        List<Map<String, Object>> statusCountList = crudService.queryListBySql(statusCountSql);
        List<Map<String, Object>> itemCountList = crudService.queryListBySql(itemCountSql);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("count", countMap);
        resultMap.put("statusCount", statusCountList);
        resultMap.put("itemCount", itemCountList);
        return resultMap;
    }

    @Transactional
    public Map getEquipScrap() {
        String departmentID = callerContext.getDepartmentId();
        String scrapSql = "SELECT\n" +
                " COUNT(*)\n" +
                "FROM\n" +
                "  t_equip_assets\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  AND c_assets_status = 3\n";
        // "  AND c_department_id = '"+departmentID+"'" ;
        String countSql = "SELECT\n" +
                "  c_state_item,\n" +
                "  COUNT(c_state_item)\n" +
                "FROM\n" +
                "  t_equip_assets\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  AND c_state_item in  (3,4,5,6)\n" +
                // "  AND c_department_id = ''\n" +
                "  GROUP BY\n" +
                "  c_state_item";
        Map<String, Object> scrapMap = crudService.queryMapBySql(scrapSql);
        List<Map<String, Object>> scrapList = crudService.queryListBySql(countSql);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.putAll(scrapMap);
        resultMap.put("scrapList", scrapList);
        return resultMap;
    }

    @Transactional
    public Map getEquipTransfer() {
        String departmentID = callerContext.getDepartmentId();
        EntityRecord unitRecord = crudService.queryOneRecord("Unit", String.format("dept_id = '%s'", departmentID), null, null, null);
        String countSql = "SELECT\n" +
                "  count(*)" +
                "FROM\n" +
                "  t_equip_transfer\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "   AND c_to_unit_id = '" + unitRecord.id() + "'\n" +
                "   OR c_from_unit_id = '" + unitRecord.id() + "'\n";
        String transferSql = "SELECT\n" +
                "  c_state,\n" +
                "  COUNT(c_state)\n" +
                "FROM\n" +
                "  t_equip_transfer\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "   AND c_to_unit_id = '" + unitRecord.id() + "'\n" +
                "   OR c_from_unit_id = '" + unitRecord.id() + "'\n" +
                "  GROUP BY c_state";
        Map<String, Object> transferMap = crudService.queryMapBySql(countSql);
        List<Map<String, Object>> transferList = crudService.queryListBySql(transferSql);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.putAll(transferMap);
        resultMap.put("transferList", transferList);
        String dateSql = "WITH date_series AS (\n" +
                "    -- 生成最近7天的每一天（从今天往前推）\n" +
                "    SELECT generate_series(\n" +
                "               date_trunc('day', NOW() - INTERVAL '6 days'),\n" +
                "               date_trunc('day', NOW()),\n" +
                "               INTERVAL '1 day'\n" +
                "           )::date AS day\n" +
                "),\n" +
                "transfer_data AS (\n" +
                "    -- 原始统计数据\n" +
                "  SELECT\n" +
                "    date_trunc('day', c_transfer_date) :: DATE AS DAY,\n" +
                "    COUNT(*) FILTER (WHERE c_state = 1) AS transfer_count,\n" +
                "    COUNT(*) FILTER (WHERE c_state = 2) AS complete_transfer_count,\n" +
                "    COUNT(*) FILTER (WHERE c_state = 3) AS cancel_transfer_count\n" +
                "  FROM\n" +
                "    t_equip_transfer\n" +
                "  WHERE\n" +
                "    isdeleted = 0\n" +
                "    AND (c_to_unit_id = '" + unitRecord.id() + "' " +
                "    OR c_from_unit_id = '" + unitRecord.id() + "')\n" +
                "    AND c_transfer_date >= NOW() - INTERVAL '7 days'\n" +
                "  GROUP BY\n" +
                "    DAY\n" +
                ")\n" +
                "-- 将完整日期序列和真实数据进行 LEFT JOIN\n" +
                "SELECT \n" +
                "    ds.day,\n" +
                "    COALESCE(td.transfer_count, 0) AS transfer_count,\n" +
                "    COALESCE(td.complete_transfer_count, 0) AS complete_transfer_count,\n" +
                "    COALESCE(td.cancel_transfer_count, 0) AS cancel_transfer_count\n" +
                "FROM \n" +
                "    date_series ds\n" +
                "LEFT JOIN \n" +
                "    transfer_data td ON ds.day = td.day\n" +
                "ORDER BY \n" +
                "    ds.day;";
        List<Map<String, Object>> dateList = crudService.queryListBySql(dateSql);
        resultMap.put("dateList", dateList);
        return resultMap;
    }


    @Transactional
    public Object approvedFactorsList(Map<String, Object> map) throws Exception {
        // 固定参数
        Integer pageSize = 10;
        Integer pageNo = 1;
        String filter = null;
        // 获取参数
        if (ObjectUtil.isNotEmpty(map.get("pageSize"))) {
            pageSize = Integer.valueOf(String.valueOf(map.get("pageSize")));
        }
        if (ObjectUtil.isNotEmpty(map.get("pageNo"))) {
            pageNo = Integer.valueOf(String.valueOf(map.get("pageNo")));
        }
        int offset = (pageNo - 1) * pageSize;
        // 判断是否选择里标准
        if (ObjectUtil.isNotEmpty(map.get("contentsId"))) {
            String contentsId = String.valueOf(map.get("contentsId"));
            filter = String.format("contents_id = '%s'", contentsId);
        }
        Pagination pagination = new Pagination();
        pagination.setPageNo(pageNo);
        pagination.setPageSize(pageSize);
        String sort = null;
        sort = "createdOn desc";
        // 根据标准ID查询
        List<EntityRecord> unit_equipment_list = crudService.queryListRecord("Equip_unit_equipment", filter, null, sort, pagination, null);
        pagination.setTotal(unit_equipment_list.size());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("dataList", unit_equipment_list);
        resultMap.put("pagination", pagination);

        return resultMap;
    }


    /**
     * 套用标准(设置编制人数) 查询是否有值,如果没有值则返回默认值
     * @param map
     * @return
     * @throws Exception
     */
    @Transactional
    public List<Map<String, Object>> applyStandards(Map<String, Object> map) throws Exception {
        // 判断是否选择了标准
        if (ObjectUtil.isEmpty(map.get("contentsId"))) {
            throw new Exception("请选择标准");
        }
        // 获取标准ID
        String contentsId = String.valueOf(map.get("contentsId"));
        // 定义返回数据
        List<Map<String, Object>> resultListMap = new ArrayList<>();
        // 获取配备对象(装备配备单元目录)
        List<EntityRecord> unitEquipItemsList = crudService.queryListRecord("Equip_standard_units", String.format("standard_contents_id = '%s'", contentsId), null, null, null, null);
        // 循环添加相关数据
        for (int i = 0; i < unitEquipItemsList.size(); i++) {
            EntityRecord standardUnitEntityRecord = unitEquipItemsList.get(i);
            Map<String, Object> equipItems = new HashMap<>();
            String units_name = standardUnitEntityRecord.getFieldValue("units_name");
            equipItems.put("units_id", standardUnitEntityRecord.id());
            equipItems.put("units_name", units_name);
            equipItems.put("headcount", 0);
            resultListMap.add(equipItems);
        }
        return resultListMap;
    }


    @Transactional
    public List<Map<String, Object>> getApprovedResults(Map<String, Object> map) throws Exception {
        // 判断是否选择了标准
        if (ObjectUtil.isEmpty(map.get("contentsId"))) {
            throw new Exception("请选择标准");
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        // 获取标准
        String contentsId = String.valueOf(map.get("contentsId"));
        // 定义SQL
        String sql = "select\n" +
                "\tit.c_items_name as equip_project_name,\n" +
                "\tit.equip_standard_itemsid as equip_project,\n" +
                "\tunit.c_unit_of_measurement as unit_id,\n" +
                "\tunit.c_whether_as_needed as on_demand,\n" +
                "\tunit.c_modify_the_number_of_items as item_quantity,\n" +
                "\tunit.c_standard_number_of_people as standard_person,\n" +
                "\tunit.c_is_it_mandatory as necessary_id,\n" +
                "\tunit.c_remarks as remarks,\n" +
                "\tun.c_units_name as equip_object_name,\n" +
                "\tun.equip_standard_unitsid as equip_object\n" +
                "from\n" +
                "\tt_equip_standard_units un\n" +
                "left join t_equip_standard_units_item unit on un.equip_standard_unitsid = unit.mdequip_standard_unitsid\n" +
                "left join t_equip_standard_items it on unit.c_project_catalogue = it.equip_standard_itemsid\n" +
                "where un.isdeleted = 0 and un.c_standard_contents_id = '" + contentsId + "'\n" +
                "order by it.createdon asc\n";
        // 查询数据
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        // 定义单位
        Map<Integer, String> unit_option = getOption("Equip_standard_units_item", "unit_of_measurement");
        // 获取项目ID
        List<String> projectIdList = new ArrayList<>();
        // 循环处理数据
        for (int i = 0; i < dataList.size(); i++) {
            // 获取查询数据
            Map<String, Object> data = dataList.get(i);
            // 定义返回数据
            Map<String, Object> resultMap = new HashMap<>();
            // 处理数据
            resultMap.put("equip_project_name", data.get("equip_project_name"));
            resultMap.put("equip_project", data.get("equip_project"));
            resultMap.put("unit_name_str", unit_option.get(Integer.parseInt(String.valueOf(data.get("unit_id")))) + "/人");
            resultMap.put("unit_name", data.get("unit_id"));
            resultMap.put("equip_quantity", (String.valueOf(data.get("on_demand")).equals("1") ? "按需" : (String.valueOf(data.get("item_quantity")) + "/" + String.valueOf(data.get("standard_person")))));
            resultMap.put("necessary", data.get("necessary_id").equals(1) ? "必配" : "选配");
            resultMap.put("necessary_id", data.get("necessary_id"));
            resultMap.put("remarks", data.get("remarks"));
            resultMap.put("equip_object_name", String.valueOf(data.get("equip_object_name")));
            resultMap.put("equip_object", String.valueOf(data.get("equip_object")));
            resultMap.put("actual_equip", " - "); // 实际配备
            // 添加到结果列表
            resultList.add(resultMap);
            // 添加项目ID
            projectIdList.add(String.valueOf(data.get("equip_project")));
        }

        String sql_items = "SELECT\n" +
                "  it.c_items_name AS equip_project_name,\n" +
                "  it.equip_standard_itemsid AS equip_project,\n" +
                "  ut.c_equip_name AS equip_name_id,\n" +
                "  cl.c_display_name AS equip_name,\n" +
                "  cl.equip_catalogid AS catalogid,\n" +
                "  ut.c_standard_quantity AS standard_quantity,\n" +
                "  COUNT(assets.equip_assetsid) AS actual_quantity,\n" +
                "  it.createdon  \n" +
                "FROM\n" +
                "  t_equip_standard_units un\n" +
                "  LEFT JOIN t_equip_standard_units_item unit ON un.equip_standard_unitsid = unit.mdequip_standard_unitsid\n" +
                "  LEFT JOIN t_equip_standard_items it ON unit.c_project_catalogue = it.equip_standard_itemsid\n" +
                "  LEFT JOIN t_equip_standard_items_units ut ON ut.mdEquip_standard_itemsId = it.equip_standard_itemsid\n" +
                "  LEFT JOIN t_equip_catalog cl ON cl.equip_catalogid = ut.c_equip_name\n" +
                "  LEFT JOIN t_equip_assets assets \n" +
                "    ON assets.c_category_id = cl.equip_catalogid\n" +
                "    AND assets.isdeleted = 0\n" +
                "WHERE\n" +
                "  un.isdeleted = 0\n" +
                "  AND unit.isdeleted = 0\n" +
                "  AND it.isdeleted = 0\n" +
                "  AND ut.isdeleted = 0\n" +
                "  AND cl.isdeleted = 0\n" +
                "  AND it.equip_standard_itemsid IN ('" + String.join("','", projectIdList) + "')\n" +
                "GROUP BY\n" +
                "  it.c_items_name,\n" +
                "  it.equip_standard_itemsid,\n" +
                "  ut.c_equip_name,\n" +
                "  cl.c_display_name,\n" +
                "  ut.c_standard_quantity,\n" +
                "  cl.equip_catalogid,\n" +
                "  it.createdon  \n" +
                "ORDER BY\n" +
                "  it.createdon ASC;";
        // 查询数据
        List<Map<String, Object>> dataItemList = crudService.queryListBySql(sql_items);
        // 数据转换
        Map<String, List<Map<String, Object>>> dataItemMap = dataItemList.stream()
                .collect(Collectors.groupingBy(data -> data.get("equip_project").toString()));

        // 循环处理数据
        resultList.forEach(resultMap -> {
            String equip_project = String.valueOf(resultMap.get("equip_project"));
            String equip_project_name = String.valueOf(resultMap.get("equip_project_name"));
            String actual_equip = String.valueOf(resultMap.get("actual_equip"));
            List<Map<String, Object>> equipItemsList = dataItemMap.get(equip_project);
            equipItemsList.forEach(equipItem -> {
//            配备项目 | 装备名称 | 应配数量(提示公式) | 实际数量 | 编制人数 | 实际配备(提示公式)
                equipItem.put("equip_project", equip_project);
                equipItem.put("actual_equip", actual_equip);
                equipItem.put("headcount", 0);
                equipItem.put("quantity_required", "-");
                // equipItem.put("actual_quantity", " - ");
            });
            resultMap.put("equipItemsList", equipItemsList);
        });
        return resultList;
    }

    /**
     * 保存套用标准
     * @param map
     * @return
     * @throws Exception
     */
    @Transactional
    public EntityRecord saveStandards(Map<String, Object> map) throws Exception {
        String departmentId = callerContext.getDepartmentId();
        EntityRecord unitRecord = crudService.queryOneRecord("Unit", String.format("dept_id = '%s'", departmentId), null, null, null);
        List<EntityRecord> equipmentList = crudService.queryListRecord("Equip_unit_equipment", String.format("contents_id = '%s' and depot_id = '%s'", map.get("contents_id").toString(), departmentId), null, null, null);
        for (EntityRecord entityRecord : equipmentList) {
            entityRecord.setFieldValue("is_history", true);
            crudService.updateRecord(entityRecord);
        }
        // 添加因素管理
        EntityRecord equipmentRecord = crudService.newRecord("Equip_unit_equipment");
        equipmentRecord.setFieldValue("contents_name", map.get("contents_name"));
        equipmentRecord.setFieldValue("contents_id", map.get("contents_id"));
        equipmentRecord.setFieldValue("unit_id", unitRecord.id().toString());
        equipmentRecord.setFieldValue("depot_id", departmentId);
        equipmentRecord.setFieldValue("state", 1);
        equipmentRecord.setFieldValue("is_history", false);
        crudService.createRecord(equipmentRecord);
        List<Map<String, Object>> unitDataList = (List<Map<String, Object>>) map.get("unitTableData");
        // 添加核定因素配备对象编制人数
        for (Map<String, Object> unitData : unitDataList) {
            EntityRecord equipmentItemRecord = crudService.newRecord("Equip_unit_equipment_items");
            equipmentItemRecord.setFieldValue("headcount", Integer.parseInt(unitData.get("headcount").toString()));
            equipmentItemRecord.setFieldValue("units_id", unitData.get("units_id"));
            equipmentItemRecord.setFieldValue("mdEquip_unit_equipmentId", equipmentRecord.id().toString());
            crudService.createRecord(equipmentItemRecord);
        }
        // 添加核定结果
        List<Map<String, Object>> resultDataList = (List<Map<String, Object>>) map.get("resultsTableData");
        for (Map<String, Object> resultData : resultDataList) {
            EntityRecord approvedResultsRecord = crudService.newRecord("Equip_approved_results");
            approvedResultsRecord.setFieldValue("equipment_id", equipmentRecord.id().toString());
            approvedResultsRecord.setFieldValue("equip_project", resultData.get("equip_project"));
            approvedResultsRecord.setFieldValue("equip_quantity", resultData.get("equip_quantity").toString());
            approvedResultsRecord.setFieldValue("remarks", resultData.get("remarks"));
            approvedResultsRecord.setFieldValue("actual_equip", resultData.get("actual_equip").toString());
            approvedResultsRecord.setFieldValue("unit_name", resultData.get("unit_name"));
            EntityRecord standardRecord = crudService.queryById(ID.valueOf(resultData.get("equip_project")));
            approvedResultsRecord.setFieldValue("equip_type", standardRecord.getFieldValue("is_necessary"));
            approvedResultsRecord.setFieldValue("equip_object", resultData.get("equip_object"));
            crudService.createRecord(approvedResultsRecord);
            // 添加核定结果配备明细
            List<Map<String, Object>> detailsList = (List<Map<String, Object>>) resultData.get("detailList");
            for (Map<String, Object> details : detailsList) {
                EntityRecord approvedResultsItems = crudService.newRecord("Equip_approved_results_items");
                approvedResultsItems.setFieldValue("mdEquip_approved_resultsId", approvedResultsRecord.id().toString());
                approvedResultsItems.setFieldValue("quantity_required", resultData.get("equip_quantity").toString().equals("按需") ? 0 : details.get("quantity_required"));
                approvedResultsItems.setFieldValue("actual_quantity", details.get("actual_quantity"));
                approvedResultsItems.setFieldValue("equip_name", details.get("equip_name_id"));
                approvedResultsItems.setFieldValue("headcount", Integer.parseInt(details.get("headcount").toString()));
                crudService.createRecord(approvedResultsItems);
            }
        }
        return equipmentRecord;
    }

    //                装备标准数量 | 项目标准数量 | 项目标准人数 | 编制人数
//
//                 配备数量 = 计算需要一个人需要配备多少个项目 ->   项目标准数量/项目标准人数   案例: 项目标准数量:1 项目标准人数:2  展现: 1/2   数值: 0.5
//                 项目应配 = 计算需要配备多少个项目 -> 编制人数 * 配备数量  案例: 根据上述数据  编制人数:12  配备数量:0.5  数值: 6
//                 项目实配 = 计算实际库存计算配备情况是否足够配备出来(比例) ->  (需要计算项目下装备能够配备出几套项目) / 项目应配    计算&&展现: (实际套数) / 项目应配
//                 装备应配 = 计算需要配备多少个装备 -> 项目应配 * 装备标准数量   案例: 装备标准数量:1 项目应配:6  数值: 6
//                 实际数量 = 展现: 装备库存数量
//                 装备实配 = 计算实际配备了多少装备(比例) -> 实际数量 / 装备应配   展现:  实际数量 / 装备应配
    @Transactional
    public List equipmentCalculation(Map<String, Object> map) throws Exception {
        List<Map<String, Object>> equipmentItemList = (List<Map<String, Object>>) map.get("equipmentItemList");// Equip_unit_equipment_items编制人数列表
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) map.get("resultList");// Equip_approved_results核定结果列表
        Map<String, List<Map<String, Object>>> resultMap = new HashMap<>();
        String departmentId = callerContext.getDepartmentId();
        for (Map<String, Object> result : resultList) {
            if (resultMap.containsKey(result.get("equip_object"))) {
                resultMap.get(result.get("equip_object")).add(result);
            } else {
                List<Map<String, Object>> list = new ArrayList();
                list.add(result);
                resultMap.put(result.get("equip_object").toString(), list);
            }
        }
        List<Map<String, Object>> returnList = new ArrayList<>();
        for (Map<String, Object> equipmentItem : equipmentItemList) {
            List<Map<String, Object>> list = resultMap.get(equipmentItem.get("units_id"));
            for (Map<String, Object> data : list) {
                if (!data.get("equip_quantity").toString().equals("按需")) {
                    String equip_quantity = data.get("equip_quantity").toString();
                    String[] parts = equip_quantity.split("/");
                    double equipQuantity = Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
                    List<Map<String, Object>> detailsList = (List<Map<String, Object>>) data.get("equipItemsList");
                    List<Map<String, Object>> detailList = new ArrayList<>();
                    int headcount = Integer.parseInt(equipmentItem.get("headcount").toString());
                    for (Map<String, Object> details : detailsList) {
                        details.put("headcount", headcount);// 编制人数
                        String sql = "select count(*) as assetsCount from t_equip_assets where isdeleted = 0 and c_department_id = '" + departmentId + "' and c_category_id = '" + details.get("equip_name_id").toString() + "' and c_assets_status in (1,2)";
                        Map<String, Object> assetsCount = crudService.queryMapBySql(sql);// 查询装备库存数量
                        details.put("actual_quantity", assetsCount.get("assetsCount"));// 装备实际数量
                        String sql1 = "SELECT\n" +
                                "  *\n" +
                                "FROM\n" +
                                "  t_equip_standard_items_units\n" +
                                "WHERE\n" +
                                "  mdequip_standard_itemsid = '" + details.get("equip_project").toString() + "'\n" +
                                "  AND c_equip_name = '" + details.get("equip_name_id").toString() + "'";
                        Map<String, Object> itemsCount = crudService.queryMapBySql(sql1);
                        details.put("quantity_required", (Math.ceil(headcount * equipQuantity)) * Integer.parseInt(itemsCount.get("c_standard_quantity").toString()));// 装备应配
                        details.put("actual_equip", assetsCount.get("assetsCount") + "/" + (int) ((Math.ceil(headcount * equipQuantity)) * Integer.parseInt(itemsCount.get("c_standard_quantity").toString())));// 装备实配
                        details.put("actualEquip", Math.ceil(Integer.parseInt(assetsCount.get("assetsCount").toString()) * equipQuantity));
                        detailList.add(details);
                    }
                    OptionalInt minValue = detailsList.stream()
                            .mapToInt(rec -> (int) Double.parseDouble(rec.get("actualEquip").toString()))
                            .min();
                    if (minValue.isPresent()) {
                        data.put("actual_equip", minValue.getAsInt() + "/" + (int) (Math.ceil(headcount * equipQuantity)));
                    } else {
                        data.put("actual_equip", 0);
                    }
                    data.put("detailList", detailsList);
                } else {
                    data.put("detailList", data.get("equipItemsList"));
                }
                returnList.add(data);
            }
        }
        return returnList;
    }

    @Transactional
    public List editEquipmentCalculation(Map<String, Object> map) throws Exception {
        List<Map<String, Object>> equipmentItemList = (List<Map<String, Object>>) map.get("equipmentItemList");// Equip_unit_equipment_items编制人数列表
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) map.get("resultList");// Equip_approved_results核定结果列表
        Map<String, List<Map<String, Object>>> resultMap = new HashMap<>();
        String departmentId = callerContext.getDepartmentId();
        for (Map<String, Object> result : resultList) {
            if (resultMap.containsKey(result.get("equip_object"))) {
                resultMap.get(result.get("equip_object")).add(result);
            } else {
                List<Map<String, Object>> list = new ArrayList();
                list.add(result);
                resultMap.put(result.get("equip_object").toString(), list);
            }
        }
        List<Map<String, Object>> returnList = new ArrayList<>();
        for (Map<String, Object> equipmentItem : equipmentItemList) {
            List<Map<String, Object>> list = resultMap.get(equipmentItem.get("units_id"));
            for (Map<String, Object> data : list) {
                if (!data.get("equip_quantity").toString().equals("按需")) {
                    String equip_quantity = data.get("equip_quantity").toString();
                    String[] parts = equip_quantity.split("/");
                    double equipQuantity = Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
                    List<Map<String, Object>> detailsList = crudService.queryListBySql("SELECT\n" +
                            "  *\n" +
                            "FROM\n" +
                            "  t_equip_approved_results_items\n" +
                            "WHERE\n" +
                            "  mdequip_approved_resultsid = '" + data.get("equip_approved_resultsId") + "'\n" +
                            "  AND isdeleted = 0");
                    List<Map<String, Object>> detailList = new ArrayList<>();
                    int headcount = Integer.parseInt(equipmentItem.get("headcount").toString());
                    for (Map<String, Object> details : detailsList) {
                        details.put("headcount", headcount);// 编制人数
                        String sql = "select count(*) as assetsCount from t_equip_assets where isdeleted = 0 and c_department_id = '" + departmentId + "' and c_category_id = '" + details.get("c_equip_name").toString() + "' and c_assets_status in (1,2)";
                        Map<String, Object> equip_name = crudService.queryMapBySql(sql);// 查询装备库存数量
                        details.put("actual_quantity", equip_name.get("assetsCount"));// 装备实际数量
                        String sql1 = "SELECT\n" +
                                "  *\n" +
                                "FROM\n" +
                                "  t_equip_standard_items_units\n" +
                                "WHERE\n" +
                                "  mdequip_standard_itemsid = '" + data.get("equip_project").toString() + "'\n" +
                                "  AND c_equip_name = '" + details.get("c_equip_name").toString() + "'";
                        Map<String, Object> itemsCount = crudService.queryMapBySql(sql1);
                        details.put("quantity_required", (Math.ceil(headcount * equipQuantity)) * Integer.parseInt(itemsCount.get("c_standard_quantity").toString()));// 装备应配
                        details.put("actual_equip", equip_name.get("assetsCount") + "/" + (int) ((Math.ceil(headcount * equipQuantity)) * Integer.parseInt(itemsCount.get("c_standard_quantity").toString())));// 装备实配
                        details.put("actualEquip", Math.ceil(Integer.parseInt(equip_name.get("assetsCount").toString()) * equipQuantity));
                        EntityRecord catalogName = crudService.queryById(ID.valueOf(details.get("c_equip_name").toString()));
                        Map map1 = new HashMap();
                        map1.put("name", catalogName.getFieldValue("display_name"));
                        details.put("equip_name", map1);
                        detailList.add(details);
                    }
                    OptionalInt minValue = detailsList.stream()
                            .mapToInt(rec -> (int) Double.parseDouble(rec.get("actualEquip").toString()))
                            .min();
                    if (minValue.isPresent()) {
                        data.put("actual_equip", minValue.getAsInt() + "/" + (int) (Math.ceil(headcount * equipQuantity)));
                    } else {
                        data.put("actual_equip", 0);
                    }
                    data.put("detailList", detailsList);
                } else {
                    data.put("detailList", data.get("equipItemsList"));
                }
                returnList.add(data);
            }
        }
        return returnList;
    }


    @Transactional
    public Boolean getReserveRange(Map<String, Object> map) throws Exception {
        // 获取标准
        if (ObjectUtil.isEmpty(map.get("standards_id"))) {
            throw new Exception("请选择标准");
        }
        // 获取标准ID
        String standards_id = String.valueOf(map.get("standards_id"));
        // 获取标准名称
        String standards_name = String.valueOf(map.get("standards_name"));
        // 获取状态
        String state = String.valueOf(map.get("state"));
        // 获取单位IDs 逗号分割字符串
        String unit_ids = String.valueOf(map.get("unit_ids"));
        // 获取值
        List<String> unitIdList = Arrays.asList(unit_ids.split(","));
        // 获取单位ids 处理为查询条件
        String unit_ids_sql = String.join("','", unitIdList);
        // 查询是否有存在的数据 如果有则跳过
        List<EntityRecord> reserve_rangeList = crudService.queryListRecord("Equip_reserve_range", String.format("standards_id = '%s' and unit_id in ('%s')", standards_id, unit_ids_sql), null, null, null, null);
        // 定义排除单位管理的ID
        List<String> excludeUnitIds = new ArrayList<>();
        // 判断是否有值
        if (ObjectUtil.isNotEmpty(reserve_rangeList)) {
            reserve_rangeList.forEach(reserve_range -> {
                ID unit_id_ID = reserve_range.getFieldValue("unit_id");
                excludeUnitIds.add(unit_id_ID.getId());
            });
        }
        // 返回unitIdList中不包含excludeUnitIds的元素
        List<String> unitId_new = unitIdList.stream().filter(unitId -> !excludeUnitIds.contains(unitId)).collect(Collectors.toList());
        if (ObjectUtil.isNotEmpty(unitId_new)) {
            // 获取单位ids 处理为查询条件
            String unit_ids_new_sql = String.join("','", unitId_new);

            // 查询单位管理
            List<EntityRecord> unitEntityList = crudService.queryListRecord("Unit", String.format("unitId in ('%s')", unit_ids_new_sql), null, null, null, null);

            Map<String, String> unitEntityMap = new HashMap<>();
            //
            for (int i = 0; i < unitEntityList.size(); i++) {
                EntityRecord unitEntityRecord = unitEntityList.get(i);
                // 定义返回数据
                ID deptId_ID = unitEntityRecord.getFieldValue("dept_id");
                // 处理成需要的字段
                unitEntityMap.put(unitEntityRecord.id().toString(), deptId_ID.getId());
            }

            // 定义新增数据
            for (int i = 0; i < unitId_new.size(); i++) {
                // 获取单位id
                String unit_id_new = unitId_new.get(i);
                String deptId_str = unitEntityMap.get(unit_id_new);
                // 定义实体 Equip_reserve_range
                EntityRecord reserveRangeEntity = crudService.newRecord("Equip_reserve_range");
                reserveRangeEntity.setFieldValue("standards_id", standards_id);
                reserveRangeEntity.setFieldValue("standards_name", standards_name);
                reserveRangeEntity.setFieldValue("unit_id", unit_id_new);
                reserveRangeEntity.setFieldValue("depot_id", deptId_str);
                reserveRangeEntity.setFieldValue("state", Integer.valueOf(state));
                ID reserveRangeEntity_ID = crudService.createRecord(reserveRangeEntity);
            }
        }
        return true;
    }

    @Transactional
    public List getUnitVerification(Map<String, Object> map) throws Exception {
        String contentsId = map.get("contentsId").toString();
        String categoryName = map.get("categoryName").toString();
        String unitName = map.get("unitName").toString();
        String categoryNameSql = "";
        if (!categoryName.equals("")) {
            categoryNameSql = "AND category.c_display_name like '%" + categoryName + "%'\n";
        }
        String unitNameSql = "";
        if (!unitName.equals("")) {
            unitNameSql = "AND unit.c_unit_name like '%" + unitName + "%'\n";
        }
        EntityRecord contentsRecord = crudService.queryById(ID.valueOf(contentsId));
        ID[] unit_ids = contentsRecord.getFieldValue("unit_ids");
        if (ObjectUtil.isEmpty(unit_ids)) {
            return null;
        }
        List<ID> unitIds = Arrays.asList(unit_ids);
        String unitIdsStr = unitIds.stream().map(ID::getId).reduce((a, b) -> a + "','" + b).orElse("");
        String sql = "WITH ranked_data AS (\n" +
                "  SELECT\n" +
                "    unit.c_unit_name AS unit_name,\n" +
                "    contents.c_standard_name AS standard_name,\n" +
                "    results_items.c_quantity_required,\n" +
                "    results_items.c_actual_quantity,\n" +
                "    results_items.c_equip_name,\n" +
                "    results_items.c_headcount,\n" +
                "    category.c_display_name,\n" +
                "    equipment.c_contents_id AS contents_id,\n" +
                "    equipment.createdon,\n" +
                "    ROW_NUMBER() OVER (\n" +
                "      PARTITION BY \n" +
                "        unit.c_unit_name, \n" +
                "        contents.c_standard_name, \n" +
                "        category.c_display_name\n" +
                "      ORDER BY equipment.createdon DESC\n" +
                "    ) AS rn_by_group\n" +
                "  FROM\n" +
                "    t_unit unit\n" +
                "    LEFT JOIN t_equip_unit_equipment equipment ON equipment.c_unit_id = unit.unitid\n" +
                "    LEFT JOIN t_equip_standard_contents contents ON equipment.c_contents_id = contents.equip_standard_contentsid\n" +
                "    LEFT JOIN t_equip_approved_results results ON equipment.equip_unit_equipmentid = results.c_equipment_id\n" +
                "    LEFT JOIN t_equip_approved_results_items results_items ON results.equip_approved_resultsid = results_items.mdequip_approved_resultsid\n" +
                "    LEFT JOIN t_equip_catalog category ON results_items.c_equip_name = category.equip_catalogid\n" +
                "  WHERE\n" +
                "    unit.isdeleted = 0\n" +
                "    AND unit.unitid IN ('" + unitIdsStr + "')\n" +
                "    AND (equipment.isdeleted = 0 OR equipment.isdeleted IS NULL)\n" +
                "    AND (contents.isdeleted = 0 OR contents.isdeleted IS NULL)\n" +
                "    AND (results.isdeleted = 0 OR results.isdeleted IS NULL)\n" +
                "    AND (results_items.isdeleted = 0 OR results_items.isdeleted IS NULL)\n" +
                "    AND (category.isdeleted = 0 OR category.isdeleted IS NULL)\n" +
                "    AND (equipment.c_contents_id = '" + contentsId + "' OR equipment.c_contents_id IS NULL)\n" +
                unitNameSql +
                categoryNameSql +
                ")\n" +
                "SELECT\n" +
                "  unit_name,\n" +
                "  standard_name,\n" +
                "  c_quantity_required,\n" +
                "  c_actual_quantity,\n" +
                "  c_equip_name,\n" +
                "  c_headcount,\n" +
                "  c_display_name,\n" +
                "  contents_id,\n" +
                "  createdon\n" +
                "FROM\n" +
                "  ranked_data\n" +
                "WHERE\n" +
                "  rn_by_group = 1;\n";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        return dataList;
    }

    @Transactional
    public List getUnitProjectApproved(Map<String, Object> map) throws Exception {
        String unitId = map.get("unitId").toString();
        String standardsId = map.get("standardsId").toString();
        String sql = "SELECT\n" +
                "contents.c_standard_name,\n" +
                "  unit.c_unit_name,\n" +
                "  results_items.c_quantity_required,\n" +
                "  results_items.c_actual_quantity,\n" +
                "  results_items.c_equip_name,\n" +
                "  results_items.c_headcount,\n" +
                "  category.c_display_name\n" +
                "FROM\n" +
                "  t_equip_unit_equipment equipment\n" +
                "  JOIN (\n" +
                "    SELECT DISTINCT ON\n" +
                "      (c_unit_id, c_contents_id) equip_unit_equipmentid,\n" +
                "      c_unit_id,\n" +
                "      c_contents_id\n" +
                "    FROM\n" +
                "      t_equip_unit_equipment\n" +
                "    WHERE\n" +
                "      isdeleted = 0\n" +
                "    ORDER BY\n" +
                "      c_unit_id,\n" +
                "      c_contents_id,\n" +
                "      createdOn DESC\n" +
                "  ) latest USING (equip_unit_equipmentid)\n" +
                "  JOIN t_equip_standard_contents contents ON equipment.c_contents_id = contents.equip_standard_contentsid\n" +
                "  JOIN t_equip_approved_results results ON equipment.equip_unit_equipmentid = results.c_equipment_id\n" +
                "  JOIN t_equip_approved_results_items results_items ON results.equip_approved_resultsid = results_items.mdequip_approved_resultsid\n" +
                "  JOIN t_unit unit ON equipment.c_unit_id = unit.unitid\n" +
                "  JOIN t_equip_catalog category ON results_items.c_equip_name = category.equip_catalogid\n" +
                "\n" +
                "WHERE\n" +
                "  equipment.isdeleted = 0\n" +
                "  AND contents.isdeleted = 0\n" +
                "  AND results.isdeleted = 0\n" +
                "  AND results_items.isdeleted = 0\n" +
                "  AND unit.isdeleted = 0\n" +
                "  AND contents.equip_standard_contentsid = '" + standardsId + "'\n" +
                "  AND equipment.c_unit_id = '" + unitId + "'";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        return dataList;
    }

    /**
     * 单位核定查询
     * @param map
     * @Author liding
     * @return
     * @throws Exception
     */
    @Transactional
    public List getProjectApproved(Map<String, Object> map) throws Exception {
        String unitId = map.get("unitId").toString();
        String projectName = map.get("projectName").toString();
        String unitIdSql = "";
        if (!unitId.equals("")) {
            unitIdSql = "AND equipment.c_depot_id =  '" + unitId + "'\n";
        }
        String projectNameSql = "";
        if (!projectName.equals("")) {
            projectNameSql = "AND standard_items.c_items_name  like '%" + projectName + "%'\n";
        }
        String dataSql = "WITH ranked_data AS (\n" +
                "  SELECT\n" +
                "    contents.c_standard_name AS standard_name, --标准名称\n" +
                "    contents.equip_standard_contentsid AS equip_standard_contentsid, --标准id\n" +
                "    results_items.c_actual_quantity AS actual_quantity, --实配数量\n" +
                "    results_items.c_quantity_required AS quantity_required, --应配数量\n" +
                "    category.equip_catalogid AS equip_catalogid, --装备id\n" +
                "    standard_items.c_items_name AS project_name, --项目名称\n" +
                "    standard_items_unit.c_max_quantity, --最大配备\n" +
                "    standard_items_unit.c_min_quantity,--最小 配备\n" +
                "    standard_items_unit.c_is_quantity,--是否高低限\n" +
                "    standard_items_unit.c_standard_quantity,--\n" +
                "    results_items.c_headcount,--编制人数\n" +
                "    equipment.createdOn, --创建时间\n" +
                "    equipment.c_depot_id, --单位\n" +
                "    ROW_NUMBER() OVER (PARTITION BY equipment.c_depot_id, contents.equip_standard_contentsid, category.equip_catalogid ORDER BY equipment.createdOn DESC) AS rn_by_group\n" +
                "  FROM\n" +
                "    t_equip_unit_equipment equipment --核定因素\n" +
                "    JOIN t_equip_approved_results results ON results.c_equipment_id = equipment.equip_unit_equipmentid --结果\n" +
                "    JOIN t_equip_approved_results_items results_items ON results.equip_approved_resultsid = results_items.mdequip_approved_resultsid --结果明细\n" +
                "    JOIN t_equip_standard_contents contents ON equipment.c_contents_id = contents.equip_standard_contentsid --套用标准\n" +
                "    JOIN t_equip_catalog category ON results_items.c_equip_name = category.equip_catalogid\n" +
                "    JOIN t_equip_standard_units units ON results.c_equip_object = units.equip_standard_unitsid\n" +
                "    JOIN t_equip_standard_units_item units_item ON units.equip_standard_unitsid = units_item.mdequip_standard_unitsid\n" +
                "    JOIN t_equip_standard_items standard_items ON standard_items.equip_standard_itemsid = results.c_equip_project\n" +
                "    JOIN t_equip_standard_items_units standard_items_unit ON standard_items_unit.mdequip_standard_itemsid = standard_items.equip_standard_itemsid\n" +
                "  WHERE\n" +
                "    results.isdeleted = 0\n" +
                "    AND equipment.isdeleted = 0\n" +
                "    AND results_items.isdeleted = 0\n" +
                "    AND contents.isdeleted = 0\n" +
                "    AND contents.c_state = 2\n" +
                "    AND category.isdeleted = 0\n" +
                "    AND standard_items.isdeleted = 0\n" +
                "    AND standard_items_unit.isdeleted = 0\n" +
                "    -- AND equipment.c_state = 3\n" +
                projectNameSql +
                unitIdSql +
                ") SELECT\n" +
                "  standard_name,\n" +
                "  equip_standard_contentsid,\n" +
                "  actual_quantity,\n" +
                "  equip_catalogid,\n" +
                "  project_name,\n" +
                "  createdOn,\n" +
                "  c_depot_id,\n" +
                "  quantity_required,\n" +
                "  c_is_quantity,\n" +
                "  c_max_quantity,\n" +
                "  c_min_quantity,\n" +
                "  c_headcount,\n" +
                "  c_standard_quantity\n" +
                "FROM\n" +
                "  ranked_data\n" +
                "WHERE\n" +
                "  rn_by_group = 1;";
        List<Map<String, Object>> dataList = crudService.queryListBySql(dataSql);
        return dataList;
    }

    /**
     * @Description 根据标准获取组织下拉选择条件 (查询单位管理实体数据)
     * @Author xingshenda
     * @return List<Map < String, Object>>
     */
    public List<Map<String, Object>> getStandardsUnitDict(String standardsId) {
        // 查询装备应急储备核定集合
        EntityRecord contentsRecord = crudService.queryById(ID.valueOf(standardsId));
        // 定义单位管理数据ID集合
        ID[] unit_ids = contentsRecord.getFieldValue("unit_ids");
        if (ObjectUtil.isEmpty(unit_ids)) {
            return null;
        }
        List<ID> unitIds = Arrays.asList(unit_ids);
        // 数据ID转换为字符串
        String unitIdsStr = unitIds.stream().map(ID::getId).reduce((a, b) -> a + "','" + b).orElse("");
        // 查询单位管理数据
        List<EntityRecord> unitList = crudService.queryListRecord("Unit", String.format(" unitId in ('%s')", unitIdsStr), null, null, null, null);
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
        return equipEmergencyService.convertToTree(result, "key", "parentId");
    }

    /**
     * 单位核定查询
     * @param map
     * @Author liding
     * @return
     * @throws Exception
     */
    @Transactional
    public Map<String, Object> getStandardStatistics(Map<String, Object> map) throws Exception {
        String contentsId = map.get("contentsId").toString();
        // 添加校验
        if (ObjectUtil.isEmpty(contentsId)) {
            throw new ServiceException("请选择配备标准");
        }
        String unitId = map.get("unitId").toString();
        // 添加校验
        if (ObjectUtil.isEmpty(unitId)) {
            throw new ServiceException("请选择适用单位");
        }
        String sql = "SELECT\n" +
                "results_items.equip_approved_results_itemsid,--结果明细\n" +
                "  results_items.c_quantity_required, -- 应配数量\n" +
                "  results_items.c_actual_quantity, --实配数量\n" +
                "  results_items.c_headcount, --编制人数\n" +
                "  results_items.c_equip_name, --编制人数\n" +
                "  items_units.c_is_quantity,--是否高低限\n" +
                "  items_units.c_max_quantity,--最大数量\n" +
                "  items_units.c_min_quantity,--最小数量\n" +
                "  units_items.c_modify_the_number_of_items,--项目数量\n" +
                "  units_items.c_standard_number_of_people,--项目数量\n" +
                "  units_items.c_is_it_mandatory--是否必配\n" +
                "FROM\n" +
                "  t_equip_unit_equipment equipment --核定因素\n" +
                "  JOIN t_equip_approved_results results ON equipment.equip_unit_equipmentid = results.c_equipment_id --核定结果\n" +
                "  JOIN t_equip_approved_results_items results_items ON results.equip_approved_resultsid = results_items.mdequip_approved_resultsid --结果明细\n" +
                "  JOIN t_equip_standard_items_units items_units ON results_items.c_equip_name = items_units.c_equip_name --项目\n" +
                "  JOIN t_equip_standard_units_item units_items ON items_units.mdequip_standard_itemsid = units_items.c_project_catalogue --单元\n" +
                "WHERE\n" +
                "  equipment.isdeleted = 0\n" +
                "  AND equipment.c_is_history = 0\n" +
                "  AND results.isdeleted = 0\n" +
                "  AND results_items.isdeleted = 0\n" +
                "  AND items_units.isdeleted = 0\n" +
                "  AND units_items.isdeleted = 0\n"+
                "   AND equipment.c_contents_id = '"+contentsId+"'\n" +
                "   AND equipment.c_unit_id = '"+unitId+"'";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        int standards = 0;// 达标
        int noStandard = 0;// 不达标
        int missNum = 0;// 缺配
        int superNum = 0;// 超配
        int missCount = 0;// 缺配
        int superCount = 0;// 超配
        int actual_quantity = 0;
        int quantity_required = 0;
        for (Map<String, Object> data : dataList) {
            if (data.get("c_is_quantity").equals(1)) {
                int setNum = (int) data.get("c_quantity_required") / (int) data.get("c_standard_number_of_people");// 需要的套数
                int maxNum = setNum * (int) data.get("c_max_quantity");// 最大数量
                int minNum = setNum * (int) data.get("c_min_quantity");// 最小数量
                if ((int) data.get("c_actual_quantity") < minNum) {
                    noStandard += 1;
                    missNum += minNum - (int) data.get("c_actual_quantity");
                    missCount += 1;
                } else if ((int) data.get("c_actual_quantity") > maxNum) {
                    noStandard += 1;
                    superNum += (int) data.get("c_actual_quantity") - maxNum;
                    superCount += 1;
                } else {
                    standards += 1;
                }
            } else {// 没有开始数量高低限为达标
                standards += 1;
                if ((int) data.get("c_actual_quantity") < (int) data.get("c_quantity_required")) {
                    missNum += (int) data.get("c_quantity_required") - (int) data.get("c_actual_quantity");
                } else {
                    superNum += (int) data.get("c_actual_quantity") - (int) data.get("c_quantity_required");
                }
            }
            actual_quantity += (int) data.get("c_actual_quantity");
            quantity_required += (int) data.get("c_quantity_required");
        }
        Map<String, Object> resultMap = new HashMap<>();
        double standardRadio = Math.round(((double) standards / (standards + noStandard)) * 100);
        List list1 = new ArrayList();
        int finalQuantity_required = quantity_required;
        int finalActual_quantity = actual_quantity;
        int finalActual_quantity1 = actual_quantity;
        int finalSuperNum = superNum;
        int finalMissNum = missNum;
        list1.add(new HashMap<String, Object>() {{
            put("label", "应配");
            put("value", finalQuantity_required);
        }});
        list1.add(new HashMap<String, Object>() {{
            put("value", finalActual_quantity1);
            put("label", "实配");
        }});
        list1.add(new HashMap<String, Object>() {{
            put("value", finalSuperNum);
            put("label", "超配");
        }});
        list1.add(new HashMap<String, Object>() {{
            put("value", finalMissNum);
            put("label", "缺配");
        }});
        list1.add(new HashMap<String, Object>() {{
            put("value", (int)standardRadio + "%");
            put("label", "达标率");
        }});
        resultMap.put("map1", list1);
        List list2 = new ArrayList();
        int finalStandards = standards;
        list2.add(new HashMap<String, Object>() {{
            put("value", finalStandards);
            put("name", "达标");
        }});
        int finalSuperCount = superCount;
        list2.add(new HashMap<String, Object>() {{
            put("value", finalSuperCount);
            put("name", "超配");
        }});
        int finalMissCount = missCount;
        list2.add(new HashMap<String, Object>() {{
            put("value", finalMissCount);
            put("name", "缺配");
        }});
        resultMap.put("map2", list2);
        String sql2 = "SELECT\n" +
                "units.equip_standard_unitsid,--对象id\n" +
                "units.c_units_name ,--配备对象\n" +
                "items.c_items_name,--项目名称\n" +
                "items_units.c_is_quantity,--是否开启数量高低限\n" +
                "items_units.c_max_quantity,--最大数量\n" +
                "items_units.c_min_quantity,--最小数量\n" +
                "items_units.c_equip_name,--装备名称\n" +
                "items_units.c_standard_quantity,--标准数量\n" +
                "results_items.c_quantity_required,--应配\n" +
                "results_items.c_actual_quantity,--应配\n" +
                "results_items.c_headcount--编制人数\n" +
                "FROM\n" +
                "  t_equip_standard_units units\n" +
                "  JOIN t_equip_standard_units_item units_item ON units.equip_standard_unitsid = units_item.mdequip_standard_unitsid\n" +
                "  JOIN t_equip_standard_items items ON units_item.c_project_catalogue = items.equip_standard_itemsid\n" +
                "  JOIN t_equip_standard_items_units items_units ON items.equip_standard_itemsid = items_units.mdequip_standard_itemsid\n" +
                "  JOIN t_equip_approved_results_items results_items ON items_units.c_equip_name = results_items.c_equip_name\n" +
                "  JOIN t_equip_approved_results results ON results_items.mdequip_approved_resultsid = results.equip_approved_resultsid\n" +
                "  JOIN t_equip_unit_equipment equipment ON results.c_equipment_id = equipment.equip_unit_equipmentid\n" +
                "WHERE\n" +
                "  units.isdeleted = 0\n" +
                "  AND units_item.isdeleted = 0\n" +
                "  AND items.isdeleted = 0\n" +
                "  AND items_units.isdeleted = 0\n" +
                "  AND results_items.isdeleted = 0\n" +
                "  AND results.isdeleted = 0\n" +
                "  AND equipment.isdeleted = 0\n" +
                "  AND equipment.c_is_history = 0\n" +
                "   AND equipment.c_contents_id = '"+contentsId+"'\n" +
                "   AND equipment.c_unit_id = '"+unitId+"'";
        List<Map<String, Object>> unitsList = crudService.queryListBySql(sql2);
        Map<String, List<Map<String, Object>>> unitsMap = new HashMap<>();
        for (Map<String, Object> data : unitsList) {
            if (unitsMap.containsKey(data.get("equip_standard_unitsid"))) {
                unitsMap.get(data.get("equip_standard_unitsid")).add(data);
            } else {
                List list = new ArrayList();
                list.add(data);
                unitsMap.put(data.get("equip_standard_unitsid").toString(), list);
            }
        }
        List<String> unitsIdList = unitsList.stream().map(data -> data.get("equip_standard_unitsid").toString()).distinct().collect(Collectors.toList());
        List unitsData = new ArrayList();
        for (String unitsId : unitsIdList) {
            Map<String, Object> unitsDataMap = new HashMap<>();
            for (Map<String, Object> units : unitsMap.get(unitsId)) {
                if (ObjectUtil.isEmpty(unitsDataMap)) {
                    unitsDataMap.put("equip_standard_unitsid", units.get("equip_standard_unitsid"));
                    unitsDataMap.put("units_name", units.get("c_units_name"));
                    unitsDataMap.put("standard", 0);
                    unitsDataMap.put("noStandard", 0);
                }
                if (units.get("c_is_quantity").equals(0)) {
                    unitsDataMap.put("standard", (int) unitsDataMap.get("standard") + 1);
                } else {
                    int setNum = (int) units.get("c_quantity_required") / (int) units.get("c_standard_quantity");
                    int maxNum = setNum * (int) units.get("c_max_quantity");
                    int minNum = setNum * (int) units.get("c_min_quantity");
                    if ((int) units.get("c_actual_quantity") > maxNum || (int) units.get("c_actual_quantity") < minNum) {
                        unitsDataMap.put("noStandard", (int) unitsDataMap.get("noStandard") + 1);
                    } else {
                        unitsDataMap.put("standard", (int) unitsDataMap.get("standard") + 1);
                    }
                }
            }
            unitsData.add(unitsDataMap);
        }
        resultMap.put("map3", unitsData);
        String sql3 = "SELECT\n" +
                "assets.c_category_id,--装备目录id\n" +
                "assets.c_purchase_price,--购置单价\n" +
                "assets.c_category_name,--装备名称\n" +
                "items_units.c_is_price,--是否开始金额高低限\n" +
                "items_units.c_max_price,--最大金额\n" +
                "items_units.c_min_price--最小金额\n" +
                "FROM\n" +
                "  t_equip_unit_equipment equipment --核定因素\n" +
                "  JOIN t_equip_approved_results results ON equipment.equip_unit_equipmentid = results.c_equipment_id --核定结果\n" +
                "  JOIN t_equip_approved_results_items results_items ON results.equip_approved_resultsid = results_items.mdequip_approved_resultsid --结果明细\n" +
                "  JOIN t_equip_standard_items_units items_units ON results_items.c_equip_name = items_units.c_equip_name --项目\n" +
                "  JOIN t_equip_assets assets on items_units.c_equip_name = assets.c_category_id\n" +
                "WHERE\n" +
                "  equipment.isdeleted = 0\n" +
                "  AND equipment.c_is_history = 0\n" +
                "  AND results.isdeleted = 0\n" +
                "  AND results_items.isdeleted = 0\n" +
                "  AND items_units.isdeleted = 0\n" +
                "  AND assets.isdeleted = 0\n"+
                "   AND equipment.c_contents_id = '"+contentsId+"'\n" +
                "   AND equipment.c_unit_id = '"+unitId+"'";
        List<Map<String, Object>> data2 = crudService.queryListBySql(sql3);
        List<String> categoryList = data2.stream().map(data -> data.get("c_category_id").toString()).distinct().collect(Collectors.toList());
        List<Map<String, Object>> list = new ArrayList();
        for (String categoryId : categoryList) {
            Map<String, Object> standardMap = new HashMap<>();
            for (Map<String, Object> data : data2) {
                if (data.get("c_category_id").equals(categoryId)) {
                    if (ObjectUtil.isEmpty(standardMap)) {
                        standardMap.put("categoryId", data.get("c_category_id"));
                        standardMap.put("categoryName", data.get("c_category_name"));
                        standardMap.put("price", 0);
                        standardMap.put("quantity", 0);
                    }
                    if (data.get("c_is_price").equals(0)) {// 没开启金额高低限为达标
                        standardMap.put("price", (int) standardMap.get("price") + 1);
                    } else {
                        if ((new BigDecimal(data.get("c_purchase_price").toString()).compareTo(new BigDecimal(data.get("c_min_price").toString())) > 0
                                && new BigDecimal(data.get("c_max_price").toString()).compareTo(new BigDecimal(data.get("c_purchase_price").toString())) > 0)
                                || new BigDecimal(data.get("c_purchase_price").toString()).compareTo(new BigDecimal(data.get("c_min_price").toString())) == 0
                                || new BigDecimal(data.get("c_max_price").toString()).compareTo(new BigDecimal(data.get("c_purchase_price").toString())) == 0) {
                            standardMap.put("price", (int) standardMap.get("price") + 1);
                        }
                    }
                }
            }
            for (Map<String, Object> data1 : dataList) {

                if (data1.get("c_equip_name").equals(categoryId)) {
                    if (data1.get("c_is_quantity").equals(1)) {
                        int setNum = (int) data1.get("c_quantity_required") / (int) data1.get("c_standard_number_of_people");// 需要的套数
                        int maxNum = setNum * (int) data1.get("c_max_quantity");// 最大数量
                        int minNum = setNum * (int) data1.get("c_min_quantity");// 最小数量
                        if ((int) data1.get("c_actual_quantity") > minNum || (int) data1.get("c_actual_quantity") < maxNum) {
                            standardMap.put("quantity", (int) standardMap.get("quantity") + 1);
                        }
                    } else {// 没有开始数量高低限为达标
                        standardMap.put("quantity", (int) standardMap.get("quantity") + 1);
                    }
                }
            }
            list.add(standardMap);
        }
        resultMap.put("map4", list);
        return resultMap;
    }


    public Map<String,Object> getEquipCountByUnitId(String unitId) throws Exception {
        if (ObjectUtil.isEmpty(unitId)) {
            throw new ServiceException("未获取到当前单位信息");
        }
        // 定义返回内容
        Map<String,Object> resultMap = new HashMap<>();
        // 查询单位名称
        EntityRecord unitRecord = crudService.queryOneRecord("Unit", String.format(" unitId = '%s'", unitId), null, null, null);
        // 获取单位名称
        String unitName = unitRecord.getFieldValue("unit_name");
        resultMap.put("unitName",unitName); // 单位名称
        resultMap.put("inUse_number",0); // 在用数量
        resultMap.put("reserve_number",0); // 储备数量
        resultMap.put("scrap_number",0); // 待报废数量
        resultMap.put("total_number",0); // 总数
        // 2025.07.31 新增字段
        resultMap.put("parentId",unitRecord.getFieldValue("parent_id")); // 父级id
        resultMap.put("longitude",unitRecord.getFieldValue("longitude")); // 经度
        resultMap.put("latitude",unitRecord.getFieldValue("latitude")); // 纬度
        resultMap.put("administrative_code",unitRecord.getFieldValue("administrative_code")); // 地理编码
        resultMap.put("urban_area",unitRecord.getFieldValue("urban_area")); // 城区名称
        // 定义筛选条件
        String filter = "";
        // 添加筛选条件
        filter += " and c_depot_unit_id = '"+unitId+"'";
        filter += " and c_state_item in (1,2,3)";
        // c_assets_status  1: 在用 2:储备 3:待报废
        // c_state_item  1: 使用中 2:储备 3:待报废 4:报废 5:拍卖 6:转赠 7:借用 8:待保养 9:保养中 10:维修中
        // 定义查询 状态为使用中的装备
        String sql = "select \n" +
                "\tc_state_item as i_state,\n" +
                "\tcount(*) as num\n" +
                "from  \n" +
                "t_equip_assets \n" +
                "where isdeleted = 0" +
                filter +
                "group by c_state_item;";
        List<Map<String, Object>> data = crudService.queryListBySql(sql);
        // 总数
        int totalNum = 0;
        // 获取不同状态装备数量
        for (Map<String, Object> dat : data) {
            if (String.valueOf(dat.get("i_state")).equals("1")) {
                resultMap.put("inUse_number",dat.get("num"));
            }else if (String.valueOf(dat.get("i_state")).equals("2")) {
                resultMap.put("reserve_number",dat.get("num"));
            }else if (String.valueOf(dat.get("i_state")).equals("3")) {
                resultMap.put("scrap_number",dat.get("num"));
            }
            totalNum += Integer.valueOf(String.valueOf(dat.get("num")));
        }
        resultMap.put("total_number",totalNum);
        return resultMap;
    }

    public Map<String,Object> getCodeLibrary(Map<String, Object> map) throws ServiceException {
        // 定义返回内容
        Map<String,Object> resultMap = new HashMap<>();
        // 获取参数
        if (ObjectUtil.isEmpty(map.get("unitId"))) {
            throw new ServiceException("未获取到当前单位信息");
        }
        if (ObjectUtil.isEmpty(map.get("categoryId"))) {
            throw new ServiceException("未获取到当前装备分类信息");
        }
        // 查询参数
        String unitId = String.valueOf(map.get("unitId"));
        String categoryId = String.valueOf(map.get("categoryId"));
        // 分页参数
        Integer currentPage = Integer.valueOf(String.valueOf(map.get("currentPage")));
        Integer pageSize = Integer.valueOf(String.valueOf(map.get("pageSize")));
        resultMap.put("currentPage",currentPage);
        resultMap.put("pageSize",pageSize);
        // 查询单位管理数据
        EntityRecord unitRecord = crudService.queryById(ID.valueOf(unitId));
        if (ObjectUtil.isEmpty(unitRecord)) {
            throw new ServiceException("未获取到当前单位信息");
        }
        // 获取当前单位管理地级市编码
        String unitCityCode = unitRecord.getFieldValue("unit_city_code");
        // 获取名称
        String unitName = unitRecord.getFieldValue("unit_name");
        // 获取关联部门
        ID deptId = unitRecord.getFieldValue("dept_id");
        // 查询装备分类数据
        EntityRecord categoryRecord = crudService.queryById(ID.valueOf(categoryId));
        if (ObjectUtil.isEmpty(categoryRecord)) {
            throw new ServiceException("未获取到当前装备分类信息");
        }
        // 获取装备名称
        String catalogueName = categoryRecord.getFieldValue("catalogue_name");
        // 获取装备编码
        String wholeCode = categoryRecord.getFieldValue("whole_code");
        // 定义装备编码数据
        List<Map<String,Object>> equipCodeList = new ArrayList<>();
        // 四位数编码 定义编码总数 从0001开始 9999结束
        int equipCodeNum = 9999;
        // 循环添加装备编码
        for (int i = 1; i <= equipCodeNum; i++) {
            // 定义map存储数据
            Map<String,Object> code_map = new HashMap<>();
            // 添加固定数据
            code_map.put("catalogueName",catalogueName); // 装备名称
            code_map.put("unitName",unitName); // 单位名称
            code_map.put("isUsed",false); // 是否被占用
            code_map.put("index",i); // 顺序
            // 动态参数 目录编码 + 单位地级市编码 + 自动生成四位数
            String equipCode = wholeCode + unitCityCode + String.format("%04d", i);
            code_map.put("equipCode",equipCode); // 装备编码
            // 插入数据
            equipCodeList.add(code_map);
        }
        resultMap.put("total",equipCodeList.size());
        // 查询数据(装备编码是否被占用)
        String sql = "select c_equip_code_full_name as equipCodeFullName from t_equip_assets where isdeleted = 0";
        sql += " and c_department_id = '"+deptId.getId()+"'";
        sql += " and c_category_id = '"+categoryId+"'";
        // 查询数据
        List<Map<String, Object>> equipCodeData = crudService.queryListBySql(sql);
        // 遍历装备编码数据
        for (Map<String, Object> equipCode : equipCodeList) {
            // 遍历查询数据
            for (Map<String, Object> equipCodeData1 : equipCodeData) {
                // 装备编码相等
                if (equipCode.get("equipCode").equals(equipCodeData1.get("equipCodeFullName"))) {
                    // 被占用
                    equipCode.put("isUsed",true);
                }
            }
        }
        // 对数据进行排序
        equipCodeList.sort(Comparator.comparing(index -> (Integer) index.get("index")));
        // 根据分页情况进行返回
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, equipCodeList.size());
        List<Map<String, Object>> paginatedList = equipCodeList.subList(startIndex, endIndex);
        resultMap.put("data", paginatedList);
        return resultMap;
    }
}
