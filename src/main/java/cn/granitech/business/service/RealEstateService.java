package cn.granitech.business.service;

import cn.granitech.util.JsonHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.UnitStaffingDto;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:房产管理接口
 * @Author: hxf
 * @Date: 2025/4/7 10:52
 * @Version: 1.0
 */

@Service
public class RealEstateService extends BaseService {

    @Autowired
    CrudService crudService;

    @Transactional
    public boolean markRoomType(String roomId, String roomTypeId) {
        EntityRecord roomRecord = crudService.queryRecordById(ID.valueOf(roomId));
        EntityRecord roomTypeRecord = crudService.queryRecordById(ID.valueOf(roomTypeId));
        if (roomTypeRecord != null) {
            Object parentId = roomTypeRecord.getFieldValue("parent_id");
            if (parentId != null) {
                // 房间用途
                roomRecord.setFieldValue("room_type", parentId.toString());
                roomRecord.setFieldValue("room_usage", roomTypeId);
            }else {
                // 房间类型
                roomRecord.setFieldValue("room_type", roomTypeId);
                roomRecord.setFieldValue("room_usage", null);
            }
        }
        return crudService.updateRecord(roomRecord);
    }

    @Transactional
    public boolean distributeRoomDept(String roomId, String deptId) {
        EntityRecord roomRecord = crudService.queryRecordById(ID.valueOf(roomId));
        roomRecord.setFieldValue("use_unit_id", deptId);
        return crudService.updateRecord(roomRecord);
    }

    @Transactional
    public boolean vacateRoomPeople(String roomId) {
        List<EntityRecord> roomPeopleLink = crudService.queryListRecord("Real_estate_room_people_link", String.format(" mdReal_estate_roomId = '%s' ", roomId), null, null, null);
        if (roomPeopleLink != null && roomPeopleLink.size() > 0) {
            for (EntityRecord record : roomPeopleLink) {
                crudService.deleteRecord(ID.valueOf(record.id()));
                String peopleId = record.getFieldValue("people_id").toString();
                EntityRecord roomPeopleRecord = crudService.queryRecordById(ID.valueOf(peopleId));
                if (roomPeopleRecord != null) {
                    roomPeopleRecord.setFieldValue("room_address", null);
                    roomPeopleRecord.setFieldValue("location_address", null);
                    roomPeopleRecord.setFieldValue("if_arrange", 2);
                    crudService.updateRecord(roomPeopleRecord);
                }
            }
        }
        return true;
    }

    @Transactional
    public Map<String, Object> validateRoomPeopleArea(Map<String, Object> dataMap) {
        Map<String, Object> result = new HashMap<>();
        String roomType = dataMap.get("room_type").toString();
        String useUnitId = dataMap.get("use_unit_id").toString();
        Double usedArea = dataMap.get("used_area") != null ? Double.parseDouble(dataMap.get("used_area").toString()) : 0.00;
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) dataMap.get("dataList");
        if ("办公室".equals(roomType)) {
            Double totalArea = 0.00;
            for (int i = 0; i < dataList.size(); i++) {
                Map<String, Object> data = dataList.get(i);
                String standard_area = data.get("standard_area") != null?data.get("standard_area").toString():"0.00";
                totalArea += Double.parseDouble(standard_area);
            }
            if (totalArea < usedArea) {
                // 人员分配面积总和应大于等于房间使用面积,小于使用面积时系统不允许录入
                result.put("tip", "人员分配面积总和小于使用面积,不允许录入!");
            }else {
                result.put("tip", "success");
            }
        }else {
            // 单位对应级别下的人员面积标准
            EntityRecord unitRecord = crudService.queryRecordById(ID.valueOf(useUnitId));
            if (unitRecord != null) {
                String countryLevel = unitRecord.getFieldValue("county_level") != null ? unitRecord.getFieldValue("county_level").toString() : "";
                String sql = "select * from t_unit_rank_standard_main tursm left join t_real_estate_room_type trert on tursm.c_room_type = trert.real_estate_room_typeid " +
                        "where tursm.isdeleted = 0 and trert.isdeleted = 0 and tursm.c_rank_type = 1 and tursm.c_standard_type = 1 " +
                        "and tursm.c_county_level = "+countryLevel+" and trert.c_type_name = '"+roomType+"'";
                Map<String, Object> map = super.queryMapBySql(sql);
                if (map != null) {
                    int num = dataList.size();
                    double perArea = usedArea / num;
                    double standardArea = Double.parseDouble(map.get("c_standard_area").toString());
                    if (perArea > standardArea) {
                        // 每人分配面积超过标准面积
                        result.put("tip", "人员分配面积超出每人标准面积,不允许录入!");
                    }else {
                        result.put("tip", "success");
                    }
                }else {
                    result.put("tip", "请检查当前房间单位对应的编制标准是否存在!");
                }
            }else {
                result.put("tip", "单位不存在或已经删除!");
            }
        }
        return result;
    }

    @Transactional
    public ListQueryResult getUnitRoomExceedStandard(Map<String, Object> dataMap) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        Pagination pagination = new Pagination();
        List<Map<String, Object>> exceedStandardUnitList = new ArrayList<>();
        // 查询当前用户单位
        List<Map<String, Object>> unitList = getCurrentDeptUnit(null);
        for (Map<String, Object> unitMap : unitList) {
            String unitId = unitMap.get("unitid").toString();
            Map<String, Object> exceedStandard = getExceedStandard(unitId);
            if (exceedStandard != null) {
                if ("1".equals(exceedStandard.get("ifOver").toString())) {
                    // 添加用房超标单位
                    exceedStandardUnitList.add(unitMap);
                }
            }
        }
        if (dataMap.get("unitName") != null && !"".equals(dataMap.get("unitName").toString())) {
            exceedStandardUnitList = exceedStandardUnitList.stream()
                    .filter(unit -> dataMap.get("unitName").toString().equals(unit.get("c_unit_name").toString()))
                    .collect(Collectors.toList());
        }
        for (Map<String, Object> map : exceedStandardUnitList) {
            Map<String, Object> result = new HashMap<>();
            String unitId = map.get("unitid").toString();
            String name = map.get("c_unit_name").toString();
            // 1.编制总人数/实有总人数
            EntityRecord entityRecord = crudService.queryOneRecord("Vehicle_unit_rank_realestate", String.format("unit_id = '%s' and rank_type = 1 and standard_type = 2 ", unitId), null, null, null);
            String staffingCount = "0.00";
            String actualCount = "0.00";
            if (entityRecord != null) {
                staffingCount = entityRecord.getFieldValue("headcount") != null ? entityRecord.getFieldValue("headcount").toString() : "0.00";
                actualCount = entityRecord.getFieldValue("actual_number") != null ? entityRecord.getFieldValue("actual_number").toString() : "0.00";
            }
            // 2.超标办公室面积=实有办公室使用面积-核定办公室面积
            Double totalUseArea = 0.00;
            EntityRecord roomTypeRecord = crudService.queryOneRecord("Real_estate_room_type", String.format("type_name = '%s'", "办公室"), null, null, null);
            String roomTypeId = roomTypeRecord.getFieldValue("real_estate_room_typeId").toString();
            String format = String.format("use_unit_id = '%s' and room_type = '%s'", unitId, roomTypeId);
            List<EntityRecord> roomList = crudService.queryListRecord("Real_estate_room", format, null, null, null);
            if (roomList != null && roomList.size() > 0) {
                for (EntityRecord record : roomList) {
                    if (record.getFieldValue("used_area") != null && record.getFieldValue("used_area") != "") {
                        // 实有办公室使用面积
                        Double usedArea = Double.parseDouble(record.getFieldValue("used_area").toString());
                        totalUseArea += usedArea;
                    }
                }
            }
            // 核定办公室面积
            Double approvalArea = getRoomApproveArea(unitId, "办公室", 1);
            // 超标办公室面积
            Double exceedArea = totalUseArea - approvalArea;
            result.put("unit", name);
            result.put("staffingcount", staffingCount);
            result.put("actualcount", actualCount);
            result.put("actualusearea", totalUseArea);
            result.put("approvalarea", approvalArea);
            result.put("exceedarea", exceedArea);
            dataList.add(result);
        }
        ListQueryResult queryResult = new ListQueryResult();
        pagination.setPageSize(pageSize);
        pagination.setPageNo(pageNo);
        pagination.setTotal(dataList.size());
        queryResult.setPagination(pagination);
        int fromIndex = (pageNo - 1) * pageSize;
        // 如果起始索引超出数据范围，返回空列表
        if (fromIndex >= dataList.size()) {
            queryResult.setDataList(new ArrayList<>());
            return queryResult;
        }
        int toIndex = Math.min(pageNo * pageSize, dataList.size());
        queryResult.setDataList(dataList.subList(fromIndex, toIndex));
        return queryResult;
    }

    /**
     * 查询单位办公室实有/核定面积
     * @param unitId
     * @return
     */
    public Map<String, Object> getExceedStandard(String unitId) {
        Map<String, Object> result = new HashMap<>();
        Double officeApproveArea = getRoomApproveArea(unitId, "办公室", 1);
        Double totalUseArea = 0.00;
        EntityRecord roomTypeRecord = crudService.queryOneRecord("Real_estate_room_type", String.format("type_name = '%s'", "办公室"), null, null, null);
        String roomTypeId = roomTypeRecord.getFieldValue("real_estate_room_typeId").toString();
        String format = String.format("use_unit_id = '%s' and room_type = '%s'", unitId, roomTypeId);
        List<EntityRecord> roomList = crudService.queryListRecord("Real_estate_room", format, null, null, null);
        if (roomList != null && roomList.size() > 0) {
            for (EntityRecord record : roomList) {
                if (record.getFieldValue("used_area") != null && record.getFieldValue("used_area") != "") {
                    Double usedArea = Double.parseDouble(record.getFieldValue("used_area").toString());
                    totalUseArea += usedArea;
                }
            }
        }
        result.put("officeApproveArea", officeApproveArea);
        result.put("totalUseArea", totalUseArea);
        Integer ifOver = -1;
        // 单位办公室超标
        if (totalUseArea > officeApproveArea) {
            ifOver = 1;
        }
        result.put("ifOver", ifOver);
        return result;
    }

    @Transactional
    public List<Map<String, Object>> getUnitTreeData() {
        return buildUnitTree();
    }

    public List<Map<String, Object>> buildUnitTree() {
        //整理部门数据为map
        Map<String, Map<String, Object>> units = new LinkedHashMap<>();
        // 获取当前用户所在部门单位本级及子级
        List<Map<String, Object>> unitList = getCurrentDeptUnit(null);
        List<String> unitIdList = unitList.stream().map(unit -> {
            return unit.get("unitid").toString();
        }).collect(Collectors.toList());
//        String filter = String.format(" unitid in ('%s')", unitIds);
//        String filter = String.format(" unitid in (" + unitIds + ")");
//        List<EntityRecord> departmentList = super.queryListRecord("Unit", filter, null, null, null);
        String sql = "select * from t_unit tu where isdeleted=0 ";
        String unitIds = null;
        if (unitIdList.size() > 0) {
            unitIds = unitIdList.stream()
                    .map(s -> "'" + s + "'")
                    .collect(Collectors.joining(","));
            sql += " and unitid in (" + unitIds + ")";
        }
        List<Map<String, Object>> unitDataList = crudService.queryListBySql(sql);
        unitDataList.forEach(unit -> {
            Map<String, Object> unitMap = new HashMap<>();
            unitMap.put("id", unit.get("unitid"));
            unitMap.put("label", unit.get("c_unit_name").toString());
            if (unit.get("c_parent_id") != null) {
                unitMap.put("parentId", unit.get("c_parent_id").toString());
            }else {
                unitMap.put("parentId", null);
            }
            unitMap.put("children", new ArrayList<>());
            units.put(unit.get("unitid").toString(),unitMap);
        });
        //整理层级关系
        units.keySet().forEach(key -> {
            Map<String, Object> unit = units.get(key);
            Object parentId = unit.get("parentId");
            if (!ObjectUtils.isEmpty(parentId)) {
                if (!units.keySet().contains(parentId)){
                    unit.put("parentId",null);
                }
                Map<String, Object> parentMap = units.get(unit.get("parentId"));
                if (parentMap != null) {
                    ((List) parentMap.get("children")).add(unit);
                }
            }
        });
        List<Map<String, Object>> resultList = new ArrayList<>();
        units.keySet().forEach(key -> {
            Map<String, Object> dep = units.get(key);
            if(dep.get("parentId") == null){
                resultList.add(dep);
            }
        });
        return resultList;
    }

    private List<Map<String, Object>> getCurrentDeptUnit(ID unitId) {
        String departmentID = "";
        if (unitId == null) {
            departmentID = callerContext.getDepartmentId();
        }else {
            EntityRecord entityRecord = crudService.queryById(unitId);
            departmentID = entityRecord.getFieldValue("dept_id").toString();
        }
        String sql = "WITH RECURSIVE sub_units AS (\n" +
                "  SELECT unitid, c_unit_name, c_unit_code, c_parent_id\n" +
                "  FROM t_unit\n" +
                "  WHERE c_dept_id = '"+departmentID+"'\n" +
                "  UNION ALL\n" +
                "  SELECT d.unitid, d.c_unit_name, d.c_unit_code, d.c_parent_id\n" +
                "  FROM t_unit d\n" +
                "  INNER JOIN sub_units sd ON d.c_parent_id = sd.unitid\n" +
                ")\n" +
                "SELECT unitid,c_unit_name,c_unit_code FROM sub_units";
        List<Map<String, Object>> unitList = super.queryListBySql(sql);
        return unitList;
    }

    @Transactional
    public Map<String, Object> getUnitStaffingData(ID unitId) {
        Map<String,Object> resultMap=new HashMap<>();
        List<Map<String, Object>> resultList = new ArrayList<>();
        // 查询单位编制是否存在
        EntityRecord realEstateRecord = super.queryOneRecord("Vehicle_unit_rank_realestate", String.format(" unit_id = '%s' and rank_type = 1 and standard_type = 2 ", unitId), null, null, null);
        Integer auditStatus=null;
        if (realEstateRecord != null) {
            auditStatus = realEstateRecord.getFieldValue("audit_status");
            // 查询单位编制数据
            List<EntityRecord> infoList = super.queryListRecord("Vehicle_unit_rank_re_info", String.format("mdVehicle_unit_rank_realestateId = '%s' ", realEstateRecord.id()), null, null, null);
            // 编制数量
            String headcount = realEstateRecord.getFieldValue("headcount").toString();
            // 实际数量
            String actualNumber = realEstateRecord.getFieldValue("actual_number").toString();
            for (EntityRecord record : infoList) {
                Map<String, Object> infoMap = new HashMap<>();
                infoMap.put("standard_id", record.getFieldValue("standard").toString());
                infoMap.put("standard_name", record.getFieldValue("standard_name").toString());
                infoMap.put("people_num", record.getFieldValue("num").toString());
                infoMap.put("actual_num", record.getFieldValue("actual_num").toString());
                infoMap.put("headcount", headcount);
                infoMap.put("actualNumber", actualNumber);
                infoMap.put("recordId", realEstateRecord.id());
                resultList.add(infoMap);
            }
        }else {
            // 初始化 单位编制数量
            EntityRecord entityRecord = super.queryRecordById(unitId);
            Integer countyLevel = entityRecord.getFieldValue("county_level") != null?Integer.parseInt(entityRecord.getFieldValue("county_level").toString()):-1;
            // 根据编制类型“房产”，标准类型“人员”，省市级别查询
            String filter = String.format(" rank_type = 1 and standard_type = 2 and county_level = %d ", countyLevel);
            List<EntityRecord> entityRecordList = super.queryListRecord("Unit_rank_standard_main", filter, null, null, null);
            if (entityRecordList.size() > 0) {
                int sum = entityRecordList.stream().mapToInt(m -> {
                    Integer num = m.getFieldValue("people_num") != null ? Integer.parseInt(m.getFieldValue("people_num").toString()) : 0;
                    return num;
                }).sum();
                for (EntityRecord record : entityRecordList) {
                    Map<String, Object> infoMap = new HashMap<>();
                    infoMap.put("standard_id", record.getFieldValue("unit_rank_standard_mainId")!= null?record.getFieldValue("unit_rank_standard_mainId").toString():"");
                    infoMap.put("standard_name", record.getFieldValue("standard_name")!= null?record.getFieldValue("standard_name").toString():"");
                    infoMap.put("people_num", record.getFieldValue("people_num")!= null?record.getFieldValue("people_num").toString():"");
                    infoMap.put("actual_num", 0);
                    infoMap.put("headcount", sum);
                    infoMap.put("actualNumber", 0);
                    infoMap.put("recordId", null);
                    resultList.add(infoMap);
                }
            }
        }
        resultMap.put("audit_status", auditStatus);
        resultMap.put("resultList", resultList);
        return resultMap;
    }

    @Transactional
    public boolean saveUnitStaffing(UnitStaffingDto unitStaffingDto) {
        List<Map<String, Object>> dataList = unitStaffingDto.getUnitStaffingList();
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("audit_status",unitStaffingDto.getAuditStatus());//审核状态
        dataMap.put("rank_type", 1);
        dataMap.put("standard_type", 2);
        dataMap.put("unit_id", dataList.get(0).get("unit_id"));
        Integer headcount = Integer.parseInt(dataList.get(0).get("headcount").toString());
        Integer actualNumber = Integer.parseInt(dataList.get(0).get("actualNumber").toString());
        dataMap.put("headcount", dataList.get(0).get("headcount"));
        dataMap.put("actual_number", dataList.get(0).get("actualNumber"));
        if (actualNumber > headcount) {
            dataMap.put("if_exceed", 1);
        }else {
            dataMap.put("if_exceed", 2);
        }
        ID recordId = null;
        if (dataList.get(0).get("recordId") != null) {
            recordId = ID.valueOf(dataList.get(0).get("recordId"));
        }
        // 房产编制实体
        ID id = crudService.saveOrUpdateRecord("Vehicle_unit_rank_realestate", recordId, dataMap);
        for (Map<String, Object> data : dataList) {
            Map<String, Object> infoMap = new HashMap<>();
            // 房产编制明细实体
            String filter = String.format(" mdVehicle_unit_rank_realestateId = '%s' and standard = '%s' ", id, data.get("standard_id"));
            EntityRecord infoRecord = crudService.queryOneRecord("Vehicle_unit_rank_re_info", filter, null, null, null);
            ID infoRecordId = null;
            if (infoRecord != null) {
                infoRecordId = infoRecord.id();
            }
            infoMap.put("mdVehicle_unit_rank_realestateId", id);
            infoMap.put("standard", data.get("standard_id"));
            infoMap.put("standard_name", data.get("standard_name"));
            infoMap.put("num", data.get("people_num"));
            infoMap.put("actual_num", data.get("actual_num"));
            crudService.saveOrUpdateRecord("Vehicle_unit_rank_re_info", infoRecordId, infoMap);
        }
        return true;
    }

    @Transactional
    public Map<String, Object> getUnitApprovalData(Map<String, Object> map) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultList = new ArrayList<>();
        int pageSize = Integer.parseInt(map.get("pageSize").toString());
        int pageNo = Integer.parseInt(map.get("pageNo").toString());
        int offset = (pageNo - 1) * pageSize;
        // 获取单位本级及子级单位
        ID unitId = map.get("unitId") != "" ? ID.valueOf(map.get("unitId").toString()) : null;
        List<Map<String, Object>> unitList = getCurrentDeptUnit(unitId);
        List<String> unitIds = unitList.stream().map(unit -> {
            return unit.get("unitid").toString();
        }).collect(Collectors.toList());
        String sql = "select u.unitid as unit_id,u.c_unit_name as unit_name,urr.c_headcount as staffingCount,urr.c_actual_number as actualCount " +
                "from t_unit u left join t_vehicle_unit_rank_realestate urr on u.unitid = urr.c_unit_id " +
                "where u.isdeleted = 0 and urr.isdeleted = 0 and urr.c_rank_type = 1 and c_standard_type = 2 ";
        String sqlCount = "select count(1) as total from t_unit u left join t_vehicle_unit_rank_realestate urr on u.unitid = urr.c_unit_id " +
                "where u.isdeleted = 0 and urr.isdeleted = 0 and urr.c_rank_type = 1 and c_standard_type = 2 ";
        if (unitId == null || unitId.equals("")) {
            if (unitIds.size() > 0) {
                String ids = unitIds.stream()
                        .map(s -> "'" + s + "'")
                        .collect(Collectors.joining(","));
                sql += " and urr.c_unit_id in ("+ids+") ";
                sqlCount += " and urr.c_unit_id in ("+ids+") ";
            }
        }else {
            sql += " and urr.c_unit_id = '"+unitId+"'";
            sqlCount += " and urr.c_unit_id = '"+unitId+"'";
        }
        if (map.get("unitName") != null && !"".equals(map.get("unitName").toString())) {
            sql += " and u.c_unit_name like '%"+map.get("unitName").toString()+"%'";
            sqlCount += " and u.c_unit_name like '%"+map.get("unitName").toString()+"%'";
        }
        sql += "limit "+pageSize+" offset " + offset;
        Map<String, Object> totalMap = crudService.queryMapBySql(sqlCount);
        int total = Optional.ofNullable(totalMap)
                .map(o -> (Long) o.get("total"))
                .orElse(0L).intValue();
        List<Map<String, Object>> units = crudService.queryListBySql(sql);
        for (Map<String, Object> unit : units) {
            Map<String, Object> dataMap = new HashMap<>();
            String unit_id = unit.get("unit_id").toString();
            Double staffingCount = Double.parseDouble(unit.get("staffingCount").toString());
            Double actualCount = Double.parseDouble(unit.get("actualCount").toString());
            dataMap.put("unitId", unit.get("unit_id"));
            dataMap.put("unitName", unit.get("unit_name"));
             // 编制总人数
            dataMap.put("staffingCount", staffingCount);
            // 实有总人数
            dataMap.put("actualCount", actualCount);
            // 办公室
            Double officeRoomArea = getRoomApproveArea(unit_id, "办公室", 1);
            // 设备用房
            Double deviceRoomArea = getRoomApproveArea(unit_id, "设备用房", 1);
            dataMap.put("officeRoom", officeRoomArea);
            dataMap.put("deviceRoom", deviceRoomArea);
            // 附属用房/业务用房
            EntityRecord approveRecord = super.queryOneRecord("Unit_verification", String.format(" unit_id = '%s' ", unit_id), null, null, null);
            if (approveRecord != null) {
                dataMap.put("subsidiaryRoom", approveRecord.getFieldValue("subsidiary_room"));
                dataMap.put("businessRoom", approveRecord.getFieldValue("business_room"));
            }else {
                dataMap.put("subsidiaryRoom", 0.00);
                dataMap.put("businessRoom", 0.00);
            }
            // 服务用房标准
            Double serviceRoomStandard = roomTypeStandardArea(unit.get("unit_id").toString(), "服务用房", 1);
            // 服务用房
            Double serviceRoomArea = staffingCount * serviceRoomStandard;
            dataMap.put("serviceRoom", serviceRoomArea);
            // 总计=办公室+服务用房+设备用房
            Double officeTotal = officeRoomArea + serviceRoomArea + deviceRoomArea;
            dataMap.put("total", officeTotal);
            dataMap.put("serviceRoomStandard", serviceRoomStandard);
            resultList.add(dataMap);
        }
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("total", total);
        // 如果起始索引超出数据范围，返回空列表
        if (offset >= total) {
            result.put("dataList", null);
            return result;
        }
        result.put("dataList", resultList);
        return result;
    }

    /**
     * 查询单位办公室/服务用房/设备用房 核定面积
     * @param unitId
     * @param typeName
     * @param typeClassify
     * @return
     */
    public Double getRoomApproveArea(String unitId, String typeName, Integer typeClassify) {
        String sql = "select * from t_real_estate_room r left join t_real_estate_room_type rt on r.c_room_type = rt.real_estate_room_typeid " +
                "where r.isdeleted = 0 and rt.isdeleted = 0 and rt.c_type_classify = " + typeClassify + " and rt.c_type_name  = '"+typeName+"' and rt.c_parent_id is null " +
                "and r.c_use_unit_id = '"+unitId+"'";
        List<Map<String, Object>> roomList = crudService.queryListBySql(sql);
        Double roomArea = 0.00;
        if (roomList.size() > 0) {
            if ("办公室".equals(typeName)) {
                for (Map<String, Object> roomRecord : roomList) {
                    String officeTypeSql = "select r.real_estate_roomid,sum(rpl.c_standard_area) as standard_area from t_real_estate_room r " +
                            "left join t_real_estate_room_people_link rpl on r.real_estate_roomid = rpl.mdreal_estate_roomid " +
                            "where r.isdeleted = 0 and rpl.isdeleted = 0 " +
                            "and r.real_estate_roomid = '"+roomRecord.get("real_estate_roomid")+"' group by r.real_estate_roomid";
                    Map<String, Object> map = crudService.queryMapBySql(officeTypeSql);
                    roomArea += (map != null && map.get("standard_area") != null)?Double.parseDouble(map.get("standard_area").toString()):0.00;
                }
            }else {
                Double typeArea = roomTypeStandardArea(unitId, typeName, typeClassify);
                roomArea = typeArea * roomList.size();
            }
        }
        return roomArea;
    }

    /**
     * 查询单位各类型用房标准
     * @param unitId
     * @return
     */
    public Double roomTypeStandardArea(String unitId, String typeName, Integer typeClassify) {
        String sql = "select c_standard_area as standard_area from t_unit_rank_standard_main rsm " +
                "left join t_unit u on rsm.c_county_level = u.c_county_level " +
                "left join t_real_estate_room_type rt on rt.real_estate_room_typeid = rsm.c_room_type " +
                "where c_rank_type = 1 and c_standard_type = 1 " +
                "and rt.c_type_name = '"+typeName+"' and rt.c_type_classify = "+typeClassify+" and rt.c_parent_id is null " +
                "and u.unitid = '"+unitId+"'";
        Map<String, Object> map = crudService.queryMapBySql(sql);
        Double standardArea = map.get("standard_area") != null ? Double.parseDouble(map.get("standard_area").toString()) : 0.00;
        return standardArea;
    }

    @Transactional
    public boolean saveUnitApprove(Map<String, Object> dataMap) {
        Map<String, Object> result = new HashMap<>();
        String unitId = dataMap.get("unitId").toString();
        ID recordId = null;
        EntityRecord entityRecord = crudService.queryOneRecord("Unit_verification", String.format(" unit_id = '%s' ", unitId), null, null, null);
        if (entityRecord != null) {
            recordId = entityRecord.id();
        }
        result.put("unit_id", unitId);
        result.put("subsidiary_room", dataMap.get("subsidiaryRoom"));
        result.put("business_room", dataMap.get("businessRoom"));
        crudService.saveOrUpdateRecord("Unit_verification", recordId, result);
        return true;
    }

    @Transactional
    public Map<String, Object> addToRoomPeople(ID userDetailsId, Map<String, Object> dataMap) {
        Map<String, Object> map = new HashMap<>();
        Boolean flag = false;
        EntityRecord record = crudService.queryRecordById(userDetailsId);
        // 查询是否已有房产人员
        EntityRecord roomPeopleRecord = crudService.queryOneRecord("Real_estate_room_people", String.format(" user_details = '%s' ", userDetailsId), null, null);
        ID recordId = null;
        if (roomPeopleRecord != null) {
            // 更新人员
            recordId = roomPeopleRecord.id();
        }else {
            // 添加人员
            roomPeopleRecord = crudService.newRecord("Real_estate_room_people");
            roomPeopleRecord.setFieldValue("user_details",userDetailsId);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date entryDate = new Date();
        if (dataMap.get("entry_date") != null) {
            try {
                entryDate = sdf.parse(dataMap.get("entry_date").toString());
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        Date birthday = new Date();
        if (dataMap.get("birthday") != null) {
            try {
                birthday = sdf.parse(dataMap.get("birthday").toString());
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        roomPeopleRecord.setFieldValue("unit_id",dataMap.get("unit_id"));
        roomPeopleRecord.setFieldValue("people_name",dataMap.get("user_name"));
        roomPeopleRecord.setFieldValue("user_name",dataMap.get("user_name"));
        roomPeopleRecord.setFieldValue("rank_standard",dataMap.get("rank_standard"));
        roomPeopleRecord.setFieldValue("position_rank",dataMap.get("position_rank"));
        roomPeopleRecord.setFieldValue("phone",dataMap.get("phone"));
        roomPeopleRecord.setFieldValue("gender",dataMap.get("gender"));
        roomPeopleRecord.setFieldValue("location_department",dataMap.get("location_department"));
        roomPeopleRecord.setFieldValue("people_type",dataMap.get("people_type"));
        roomPeopleRecord.setFieldValue("people_nature",dataMap.get("people_nature"));
        roomPeopleRecord.setFieldValue("employment_status",dataMap.get("employment_status"));
        roomPeopleRecord.setFieldValue("people_code",dataMap.get("people_code"));
        roomPeopleRecord.setFieldValue("entry_date",entryDate);
        roomPeopleRecord.setFieldValue("birthday",birthday);
        roomPeopleRecord.setFieldValue("people_num",1);
        roomPeopleRecord.setFieldValue("room_address","");
        roomPeopleRecord.setFieldValue("remark",dataMap.get("remark"));
        BigDecimal standardArea = BigDecimal.ZERO;
        if (dataMap.get("standard_area") != null) {
            standardArea = BigDecimal.valueOf(Double.parseDouble(dataMap.get("standard_area").toString()));
        }
        roomPeopleRecord.setFieldValue("standard_area",standardArea);
        roomPeopleRecord.setFieldValue("location_address",dataMap.get("location_address"));
        roomPeopleRecord.setFieldValue("if_arrange",2);
        //保存房间人员数据
        ID triggerRecordId = crudService.saveOrUpdateRecord(recordId, roomPeopleRecord);
        // 更新用户详情
        EntityRecord peopleRecord = crudService.queryById(triggerRecordId);
        record.setFieldValue("real_estate_room_people",triggerRecordId);
        record.setFieldValue("unit_id",peopleRecord.getFieldValue("unit_id"));
        record.setFieldValue("people_name",peopleRecord.getFieldValue("people_name"));
        record.setFieldValue("rank_standard",peopleRecord.getFieldValue("rank_standard"));
        record.setFieldValue("position_rank",peopleRecord.getFieldValue("position_rank"));
        record.setFieldValue("location_department",peopleRecord.getFieldValue("location_department"));
        record.setFieldValue("people_type",peopleRecord.getFieldValue("people_type"));
        record.setFieldValue("people_nature",peopleRecord.getFieldValue("people_nature"));
        record.setFieldValue("employment_status",peopleRecord.getFieldValue("employment_status"));
        record.setFieldValue("people_code",peopleRecord.getFieldValue("people_code"));
        record.setFieldValue("entry_date",peopleRecord.getFieldValue("entry_date"));
        record.setFieldValue("birthday",peopleRecord.getFieldValue("birthday"));
        record.setFieldValue("people_num",1);
        record.setFieldValue("room_address",peopleRecord.getFieldValue("room_address"));
        record.setFieldValue("room_people_remark",peopleRecord.getFieldValue("remark"));
        record.setFieldValue("standard_area",peopleRecord.getFieldValue("standard_area"));
        record.setFieldValue("location_address",peopleRecord.getFieldValue("location_address"));
        record.setFieldValue("if_arrange",2);
        flag = crudService.updateRecord(record);
        if (flag) {
            map.put("count", 1);
        }else {
            map.put("count", 0);
        }
        return map;
    }

    @Transactional
    public Boolean deleteRoomPeople(ID userDetailsId) {
        String filter = String.format(" user_details = '%s' ", userDetailsId);
        EntityRecord entityRecord = crudService.queryOneRecord("Real_estate_room_people", filter, null, null);
        if (entityRecord != null) {
            String peopleId = entityRecord.getFieldValue("real_estate_room_peopleId").toString();
            crudService.deleteRecord(ID.valueOf(peopleId));
            // 清空用户详情对应值
            EntityRecord record = crudService.queryRecordById(userDetailsId);
            record.setFieldValue("real_estate_room_people",null);
            record.setFieldValue("unit_id",null);
            record.setFieldValue("people_name",null);
            record.setFieldValue("rank_standard",null);
            record.setFieldValue("position_rank",null);
            record.setFieldValue("location_department",null);
            record.setFieldValue("people_type",null);
            record.setFieldValue("people_nature",null);
            record.setFieldValue("employment_status",null);
            record.setFieldValue("people_code",null);
            record.setFieldValue("entry_date",null);
            record.setFieldValue("birthday",null);
            record.setFieldValue("people_num",null);
            record.setFieldValue("room_address",null);
            record.setFieldValue("room_people_remark",null);
            record.setFieldValue("standard_area",null);
            record.setFieldValue("location_address",null);
            record.setFieldValue("if_arrange",null);
            crudService.updateRecord(record);
        }
        return true;
    }

    @Transactional
    public EntityRecord getPeopleIdByUserDetails(ID userDetailsId) {
        EntityRecord entityRecord = crudService.queryOneRecord("Real_estate_room_people", String.format(" user_details = '%s' ", userDetailsId), null, null, null);
        return entityRecord;
    }

    @Transactional
    public Map<String, Object> getUnitRoomExceed(Map<String, Object> dataMap) {
        Map<String, Object> result = new HashMap<>();
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int offset = (pageNo - 1) * pageSize;
        // 查询当前用户单位
        List<Map<String, Object>> unitList = getCurrentDeptUnit(null);
        List<String> unitIds = unitList.stream().map(unit -> {
            return unit.get("unitid").toString();
        }).collect(Collectors.toList());
        // 查询个人超标的房间及单位
        String sql = "select c.unit_id,c.unit_name,c.actualusearea,c.approvalarea,c.exceedarea,urr.c_headcount as staffingcount,urr.c_actual_number as actualcount from\n" +
                "(select b.*,(actualusearea-approvalarea) as exceedarea from\n" +
                "(select a.c_use_unit_id as unit_id,tu.c_unit_name as unit_name,sum(a.used_area) as actualusearea,sum(a.standard_area) as approvalarea  from \n" +
                "(select r.real_estate_roomid as room_id,r.c_room_name,r.c_use_unit_id,r.c_used_area as used_area,sum(rpl.c_standard_area) as standard_area\n" +
                "from t_real_estate_room r \n" +
                "left join t_real_estate_room_people_link rpl on r.real_estate_roomid = rpl.mdreal_estate_roomid\n" +
                "left join t_real_estate_room_type rt on rt.real_estate_room_typeid = r.c_room_type\n" +
                "where r.isdeleted = 0 and rpl.isdeleted = 0 and rt.c_type_name = '办公室'\n" +
                "group by r.real_estate_roomid,r.c_room_name,r.c_use_unit_id,r.c_used_area) a\n" +
                "left join t_unit tu on tu.unitid = a.c_use_unit_id\n" +
                "group by a.c_use_unit_id,tu.c_unit_name) b\n" +
                "where actualusearea > approvalarea) c\n" +
                "left join t_vehicle_unit_rank_realestate urr on urr.c_unit_id = c.unit_id\n" +
                "where urr.c_rank_type = 1 and urr.c_standard_type = 2";
        String sqlCount = "select count(1) as total from\n" +
                "(select b.*,(actualusearea-approvalarea) as exceedarea from\n" +
                "(select a.c_use_unit_id as unit_id,tu.c_unit_name as unit_name,sum(a.used_area) as actualusearea,sum(a.standard_area) as approvalarea  from \n" +
                "(select r.real_estate_roomid as room_id,r.c_room_name,r.c_use_unit_id,r.c_used_area as used_area,sum(rpl.c_standard_area) as standard_area\n" +
                "from t_real_estate_room r \n" +
                "left join t_real_estate_room_people_link rpl on r.real_estate_roomid = rpl.mdreal_estate_roomid\n" +
                "left join t_real_estate_room_type rt on rt.real_estate_room_typeid = r.c_room_type\n" +
                "where r.isdeleted = 0 and rpl.isdeleted = 0 and rt.c_type_name = '办公室'\n" +
                "group by r.real_estate_roomid,r.c_room_name,r.c_use_unit_id,r.c_used_area) a\n" +
                "left join t_unit tu on tu.unitid = a.c_use_unit_id\n" +
                "group by a.c_use_unit_id,tu.c_unit_name) b\n" +
                "where actualusearea > approvalarea) c\n" +
                "left join t_vehicle_unit_rank_realestate urr on urr.c_unit_id = c.unit_id\n" +
                "where urr.c_rank_type = 1 and urr.c_standard_type = 2";
        if (unitIds.size() > 0) {
            String ids = unitIds.stream()
                    .map(s -> "'" + s + "'")
                    .collect(Collectors.joining(","));
            sql += " and c.unit_id in ("+ids+") ";
            sqlCount += " and c.unit_id in ("+ids+") ";
        }
        if (dataMap.get("unitName") != null && !"".equals(dataMap.get("unitName").toString())) {
            sql += " and c.unit_name like '%" + dataMap.get("unitName") + "%'";
            sqlCount += " and c.unit_name like '%" + dataMap.get("unitName") + "%'";
        }
        sql += " limit "+pageSize+" offset " + offset;
        List<Map<String, Object>> list = crudService.queryListBySql(sql);
        List<Map<String, Object>> dataList = list.stream()
                .filter(map1 -> unitList.stream()
                        .anyMatch(map2 -> map1.get("unit_id").equals(map2.get("unitid"))))
                .collect(Collectors.toList());
        Map<String, Object> totalMap = crudService.queryMapBySql(sqlCount);
        int total = Optional.ofNullable(totalMap)
                .map(o -> (Long) o.get("total"))
                .orElse(0L).intValue();
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("total", total);
        // 如果起始索引超出数据范围，返回空列表
        if (offset >= total) {
            result.put("dataList", null);
            return result;
        }
        result.put("dataList", dataList);
        return result;
    }

    @Transactional
    public ListQueryResult getPersonExceedStatistics(Map<String, Object> dataMap) {
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        Pagination pagination = new Pagination();
        // 查询当前用户单位
        List<Map<String, Object>> unitList = getCurrentDeptUnit(null);
        List<String> unitIds = unitList.stream().map(unit -> {
            return unit.get("unitid").toString();
        }).collect(Collectors.toList());
        // 查询个人超标的房间及单位
        String sql = "select b.c_use_unit_id, b.unit_code, b.unit_name, sum(b.exceed_area) as exceed_area, sum(people_num) as exceed_num from\n" +
                "(select a.*,tu.c_unit_name as unit_name,tu.c_unit_code as unit_code from \n" +
                "(select r.real_estate_roomid as room_id,r.c_room_name,r.c_use_unit_id,r.c_used_area as used_area,sum(rpl.c_standard_area) as standard_area,\n" +
                "(r.c_used_area-sum(rpl.c_standard_area)) as exceed_area,count(rpl.real_estate_room_people_linkid) as people_num  from t_real_estate_room r \n" +
                "left join t_real_estate_room_people_link rpl on r.real_estate_roomid = rpl.mdreal_estate_roomid\n" +
                "left join t_real_estate_room_type rt on rt.real_estate_room_typeid = r.c_room_type\n" +
                "where r.isdeleted = 0 and rpl.isdeleted = 0 and rt.c_type_name = '办公室'\n" +
                "group by r.real_estate_roomid,r.c_room_name,r.c_use_unit_id,r.c_used_area) a \n" +
                "left join t_unit tu on tu.unitid = a.c_use_unit_id\n" +
                "where used_area > standard_area\n";
        if (unitIds.size() > 0) {
            String ids = unitIds.stream()
                    .map(s -> "'" + s + "'")
                    .collect(Collectors.joining(","));
            sql += " and c_use_unit_id in ("+ids+")) b ";
        }else {
            sql += " ) b ";
        }
        if (dataMap.get("unitName") != null && !"".equals(dataMap.get("unitName").toString())) {
            sql += " where b.unit_name like '%" + dataMap.get("unitName") + "%'";
        }
        sql += "group by b.c_use_unit_id, b.unit_code, b.unit_name";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
//        List<Map<String, Object>> dataList = list.stream()
//                .filter(map1 -> unitList.stream()
//                        .anyMatch(map2 -> map1.get("c_use_unit_id").equals(map2.get("unitid"))))
//                .collect(Collectors.toList());
        ListQueryResult queryResult = new ListQueryResult();
        pagination.setPageSize(pageSize);
        pagination.setPageNo(pageNo);
        pagination.setTotal(dataList.size());
        queryResult.setPagination(pagination);
        int fromIndex = (pageNo - 1) * pageSize;
        // 如果起始索引超出数据范围，返回空列表
        if (fromIndex >= dataList.size()) {
            queryResult.setDataList(new ArrayList<>());
            return queryResult;
        }
        int toIndex = Math.min(pageNo * pageSize, dataList.size());
        queryResult.setDataList(dataList.subList(fromIndex, toIndex));
        return queryResult;
    }

    @Transactional
    public Map<String, Object> getPersonMultipleRoom(Map<String, Object> dataMap) {
        Map<String, Object> result = new HashMap<>();
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int offset = (pageNo - 1) * pageSize;
        String sql = "SELECT rpl.mdreal_estate_roomid as room_id,rp.autoid,rp.real_estate_room_peopleid,rp.createdon,rp.createdby,rp.owneruser,rp.ownerdepartment, \n" +
                "rp.modifiedon,rp.modifiedby,rp.isdeleted,rp.c_people_name as people_name,rp.c_position_rank as position_rank,rp.c_phone as phone, \n" +
                "case when rp.c_gender = 1 then '男' else '女' end as gender,rp.c_location_department as location_department, \n" +
                "case when rp.c_people_type = 1 then '公务员' when rp.c_people_type = 2 then '参公' when rp.c_people_type = 3 then '事业' when rp.c_people_type = 4 then '聘用' when rp.c_people_type = 5 then '借用' else '' end as people_type, \n" +
                "case when rp.c_people_nature = 1 then '编制内' when rp.c_people_type = 2 then '编制外' else '' end as people_nature, \n" +
                "case when rp.c_employment_status = 1 then '在职' when rp.c_employment_status = 2 then '离休' when rp.c_employment_status = 3 then '退休' else '' end as employment_status, \n" +
                "rp.c_people_code as people_code,rp.c_entry_date as entry_date,rp.c_birthday as birthday,rp.c_people_num as people_num,rp.c_remark as remark, \n" +
                "rp.c_if_arrange as if_arrange,rp.c_standard_area as standard_area,rp.c_average_use_area as average_use_area, \n" +
                "CONCAT_WS('', r.c_location_address, r.c_unit_name, r.c_building_name, r.c_floor_name, r.c_room_name) AS room_address,\n" +
                "case when rp.c_if_exceed = 1 then '是' when rp.c_if_exceed = 0 then '否' else '否' end as if_exceed,\n" +
                "tu.c_unit_name as unit_name,rsm.c_standard_name as rank_standard\n" +
                "FROM t_real_estate_room_people rp\n" +
                "JOIN (SELECT c_people_id, COUNT(1) FROM t_real_estate_room_people_link GROUP BY c_people_id  HAVING COUNT(1) > 1) multi_room_persons \n" +
                "ON rp.real_estate_room_peopleid = multi_room_persons.c_people_id\n" +
                "JOIN t_real_estate_room_people_link rpl ON rp.real_estate_room_peopleid = rpl.c_people_id\n" +
                "JOIN t_real_estate_room r ON rpl.mdreal_estate_roomid = r.real_estate_roomid\n" +
                "JOIN t_unit tu on tu.unitid = rp.c_unit_id \n" +
                "JOIN t_unit_rank_standard_main rsm on rsm.unit_rank_standard_mainid = rp.c_rank_standard " +
                "WHERE rp.isdeleted = 0 and rpl.isdeleted = 0 and r.isdeleted = 0 and tu.isdeleted = 0 and rsm.isdeleted = 0";
        String sqlCount = "SELECT count(1) AS total FROM t_real_estate_room_people rp\n" +
                "JOIN (SELECT c_people_id, COUNT(1) FROM t_real_estate_room_people_link GROUP BY c_people_id  HAVING COUNT(1) > 1) multi_room_persons \n" +
                "ON rp.real_estate_room_peopleid = multi_room_persons.c_people_id\n" +
                "JOIN t_real_estate_room_people_link rpl ON rp.real_estate_room_peopleid = rpl.c_people_id\n" +
                "JOIN t_real_estate_room r ON rpl.mdreal_estate_roomid = r.real_estate_roomid\n" +
                "JOIN t_unit tu on tu.unitid = rp.c_unit_id \n" +
                "JOIN t_unit_rank_standard_main rsm on rsm.unit_rank_standard_mainid = rp.c_rank_standard " +
                "WHERE rp.isdeleted = 0 and rpl.isdeleted = 0 and r.isdeleted = 0 and tu.isdeleted = 0 and rsm.isdeleted = 0";
        if (dataMap.get("unitName") != null && dataMap.get("unitName") != "") {
            sql += " and tu.c_unit_name like '%"+dataMap.get("unitName").toString()+"%'";
            sqlCount += " and tu.c_unit_name like '%"+dataMap.get("unitName").toString()+"%'";
        }
        sql += " ORDER BY rp.real_estate_room_peopleid, r.real_estate_roomid LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String, Object> totalMap = crudService.queryMapBySql(sqlCount);
        int total = Optional.ofNullable(totalMap)
                .map(o -> (Long) o.get("total"))
                .orElse(0L).intValue();
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("total", total);
        // 如果起始索引超出数据范围，返回空列表
        if (offset >= total) {
            result.put("dataList", null);
            return result;
        }
        result.put("dataList", dataList);
        return result;
    }

    /**
     * 查询指定单位下所有下级单位
     * @param deptId
     * @return
     */
    public String queryAllSubordinateUnits(String deptId) {
        String sql = "WITH RECURSIVE sub_units AS (\n" +
                "  SELECT unitid, c_parent_id\n" +
                "  FROM t_unit\n" +
                "  WHERE c_dept_id = '"+deptId+"'\n" +
                "  UNION ALL\n" +
                "  SELECT d.unitid, d.c_parent_id\n" +
                "  FROM t_unit d\n" +
                "  INNER JOIN sub_units sd ON d.c_parent_id = sd.unitid\n" +
                ")\n" +
                "SELECT unitid FROM sub_units";
        List<Map<String, Object>> currentDeptUnit = crudService.queryListBySql(sql);
        String unitids = currentDeptUnit.stream().map(item -> String.valueOf(item.get("unitid")))
                .collect(Collectors.joining(","));
        return unitids;
    }
    /**
     * 闲置房间统计
     * @return
     */
    public Map<String, Object> statisticsOfIdleRooms(Integer pageNo, Integer pageSize, String unitId, String sortSql) {
        List<Map<String, Object>> mapList = crudService.queryListBySql(statisticsOfIdleRoomsSql(pageNo, pageSize, unitId, sortSql));
        Map<String, Object> totalMap = crudService.queryMapBySql(statisticsOfIdleRoomsTotalSql(unitId));
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("total",totalMap.get("total"));
        resultMap.put("dataList",mapList);
        return resultMap;
    }

    /**
     * 统计空置房间sql
     * @param pageNo
     * @param pageSize
     * @param unitId
     * @param sortSql
     * @return
     */
    private String statisticsOfIdleRoomsSql(Integer pageNo, Integer pageSize, String unitId, String sortSql) {
        int offset = (pageNo - 1) * pageSize;

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT \n")
                .append("    unit.c_unit_name,\n")
                .append("    SUM(room.c_building_area) AS sum_building_area,\n")
                .append("    COUNT(*) AS room_num\n")
                .append("FROM t_real_estate_room AS room\n")
                .append("INNER JOIN t_unit AS unit ON room.c_unit_id = unit.unitid AND unit.isdeleted = 0\n")
                .append("WHERE room.c_use_status = 9\n")
                .append("  AND room.isdeleted = 0\n");

        if (StringUtils.isNotBlank(unitId)) {
            sql.append("  AND room.c_unit_id = '").append(unitId).append("'\n");
        }

        sql.append("GROUP BY unit.c_unit_name\n");

        // 排序逻辑
        if (sortSql != null && !sortSql.trim().isEmpty()) {
            sql.append("ORDER BY ").append(sortSql).append("\n");
        } else {
            sql.append("ORDER BY sum_building_area DESC\n");
        }

        // 分页
        sql.append("LIMIT ").append(pageSize)
                .append(" OFFSET ").append(offset).append(";");

        return sql.toString();
    }

    /**
     * 统计空置房间总条数
     * @param unitId
     * @return
     */
    private String statisticsOfIdleRoomsTotalSql(String unitId) {
        StringBuilder sqlBuilder = new StringBuilder();

        sqlBuilder.append("SELECT COUNT(DISTINCT unit.c_unit_name) AS total \n")
                .append("FROM t_real_estate_room AS room \n")
                .append("INNER JOIN t_unit AS unit \n")
                .append("ON room.c_unit_id = unit.unitid \n")
                .append("AND unit.isdeleted = 0 \n")
                .append("WHERE room.c_use_status = 9 \n")
                .append("AND room.isdeleted = 0 \n");

        if (StringUtils.isNotBlank(unitId)) {
            sqlBuilder.append("AND room.c_unit_id = '").append(unitId).append("' \n");
        }

        return sqlBuilder.toString();
    }

    public List<Map<String, Object>> getLocatedUnits(String unitId) {
        if (StringUtils.isEmpty(unitId)) {
            String departmentID = callerContext.getDepartmentId();
            EntityRecord entityRecord = crudService.queryOneRecord("Unit", String.format(" dept_id = '%s' ", departmentID), null, null);
            unitId = entityRecord.getFieldValue("unitId");
        }
        String sql = "SELECT u.* FROM t_unit u \n" +
                "WHERE EXISTS (SELECT 1 FROM t_real_estate_located l WHERE u.unitid = l.c_unit_id and l.isdeleted = 0)\n" +
                "AND u.isdeleted = 0\n" +
                "AND u.c_parent_id = '%s'";
        List<Map<String, Object>> dataList = crudService.queryListBySql(String.format(sql,unitId));
        return dataList;
    }

    public List<Map<String, Object>> getUnitLocatedList(String unitId) {
        String sql = "select l.* from t_real_estate_located l left join t_unit u on u.unitid = l.c_unit_id and u.isdeleted = 0 and l.isdeleted = 0 and l.c_audit_status = 2\n" +
                " where u.unitid = '%s' or u.c_parent_id = '%s'\n";
        List<Map<String, Object>> loactedList = crudService.queryListBySql(String.format(sql,unitId, unitId));
        return loactedList;
    }

    public Map<String, Object> getLocatedWarrants(String locatedId) {
        String sql = "select * from t_real_estate_located where isdeleted = 0 and c_audit_status = 2 and real_estate_locatedid = '%s'";
        Map<String, Object> locatedMap = crudService.queryMapBySql(String.format(sql, locatedId));
        if (!ObjectUtils.isEmpty(locatedMap)) {
            String warrantSql = "select * from t_real_warrant_management where isdeleted = 0 and c_audit_status = 3 and c_located_address = '%s'";
            List<Map<String, Object>> warrantList = crudService.queryListBySql(String.format(warrantSql, locatedId));
            locatedMap.put("warrantList", warrantList);
        }
        return locatedMap;
    }

    /**
     * 获取组织架构目录
     * @return
     */
    public List<Map<String,Object>> getZoneCatalogue(String id,String type, Object queryValue) {

        if (StrUtil.isBlank( type) && Objects.isNull(queryValue)) {
            //查区域
            String sqlStr = "select split_part(trel.c_region, ',', 3) AS district from t_real_estate_located trel where isdeleted = 0 group by district";
            List<Map<String, Object>> dataList = crudService.queryListBySql(sqlStr);
            List<Map<String, Object>> resultMapList = dataList.stream().filter(x -> x.get("district")!= null).map(x -> {
                Map<String, Object> node = new HashMap<>();
                if (CollUtil.isNotEmpty(x)) {
                    node.put("id", x.get("district"));
                    node.put("label", x.get("district"));
                }else {
                    node.put("id", "其他");
                    node.put("label", "其他");
                }
                node.put("leaf", false);
                node.put("children", Collections.emptyList());
                node.put("type", "district");
                return node;
            }).collect(Collectors.toList());
            return resultMapList;
        }else if ("district".equals( type) && Objects.nonNull(queryValue)){
            //查地址
            String sqlStr = "select trel.real_estate_locatedid as id,trel.c_address as address from t_real_estate_located trel where trel.isdeleted = 0 and trel.c_region like '%"+queryValue+"%'";
            List<Map<String, Object>> dataList = crudService.queryListBySql(sqlStr);
            List<Map<String, Object>> mapList = dataList.stream().filter(x -> x.get("address")!= null&&x.get("id")!=null).map(x -> {
                Map<String, Object> node = new HashMap<>();
                node.put("id", x.get("id"));
                node.put("label", x.get("address"));
                node.put("value", "id");
                node.put("leaf", false);
                node.put("children", Collections.emptyList());
                node.put("type", "address");
                node.put("parentId", queryValue);
                return node;
            }).collect(Collectors.toList());
            return mapList;
        }else if ("address".equals( type)&& Objects.nonNull(queryValue)&& StrUtil.isNotBlank(id)){
            //查楼栋
            String sqlStr = "select treb.c_building_name as buildingName,treb.real_estate_buildingid as id from t_real_estate_building treb where treb.isdeleted = 0 and treb.c_located_id = '"+id+"'";
            List<Map<String, Object>> dataList = crudService.queryListBySql(sqlStr);
            List<Map<String, Object>> mapList = dataList.stream().filter(x -> x.get("buildingName")!= null&&x.get("id")!=null).map(x -> {
                Map<String, Object> node = new HashMap<>();
                node.put("id", x.get("id"));
                node.put("label", x.get("buildingName"));
                node.put("value", "id");
                node.put("leaf", false);
                node.put("children", Collections.emptyList());
                node.put("type", "floor");
                node.put("parentId", queryValue);
                return node;
            }).collect(Collectors.toList());
            return mapList;

        }else if ("floor".equals( type) && Objects.nonNull(queryValue) && StrUtil.isNotBlank(id)){
            //查楼层
            String sqlStr = "select tref.c_floor_name as floorName,tref.real_estate_floorid as id from t_real_estate_floor tref where tref.isdeleted = 0 and tref.mdreal_estate_buildingid = '"+id+"'";
            List<Map<String, Object>> dataList = crudService.queryListBySql(sqlStr);
            List<Map<String, Object>> mapList = dataList.stream().filter(x -> x.get("floorName")!= null&&x.get("id")!=null).map(x -> {
                Map<String, Object> node = new HashMap<>();
                node.put("id", x.get("id"));
                node.put("label", x.get("floorName"));
                node.put("value", "id");
                node.put("leaf", true);
                node.put("children", Collections.emptyList());
                node.put("type", "floor");
                node.put("parentId", queryValue);
                return node;
            }).collect(Collectors.toList());
            return mapList;
        }

        return null;
    }

    /**
     * 更新房间审核状态
     * @param roomId
     * @return
     */
    public boolean updateRoomStatus(String roomId) {
        EntityRecord entityRecord = crudService.queryRecordById(new ID(roomId));
        entityRecord.setFieldValue("audit_status", 2);
        return crudService.updateRecord(entityRecord);
    }
}
