package cn.granitech.business.service.entity;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.FormQueryResult;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description:派车申请管理
 * @Author: 马鑫琼
 * @Date: 2025/03/03
 * @Version: 1.0
 */
@Service
public class VehicleDispatchService extends BaseService {

    @Autowired
    CrudService crudService;
    //实体
    public static final String VEHICLE = "Vehicle";
    public static final String VEHICLE_DISPATCH_FORM = "Vehicle_dispatch_form";
    public static final String VEHICLE_DISPATCH_FORM_PROCESS = "Vehicle_dispatch_form_process";
    public static final String VEHICLE_DISPATCH_ROLL_OUT = "Vehicle_dispatch_roll_out";
    public static final String VEHICLE_REFUEL_RECORD = "Vehicle_refuel_record";
    public static final String VEHICLE_MAINTENANCE_RECORDS = "Vehicle_maintenance_records";
    public static final String VEHICLE_OTHER_RECORD = "Vehicle_other_record";
    public static final String VEHICLE_RETURN_REFUEL = "Vehicle_return_refuel";
    public static final String VEHICLE_RETURN_ORTHER = "Vehicle_return_orther";


    //字段
//    public static final String VEHICLEID = "vehicleId";//1 闲置  2使用中  3封车中  4报废  5其他

    public static final String VEHICLE_DISPATCH_ROLL_OUTID = "vehicle_dispatch_roll_outId";//主键
    public static final String FORM = "form";//出车记录关联申请

    public static final String VEHICLE_ID = "vehicle_id";
    public static final String ACTUAL_END_TIME = "actual_end_time";
    public static final String ACTUAL_START_TIME = "actual_start_time";
    public static final String FORM_STATUS = "form_status";//1草稿 2已提交 3审批通过 4驳回 5使用中 6已归还 7取消
    public static final String STATUS = "status";//1草稿 2已提交 3审批通过 4驳回 5使用中 6已归还 7取消

    public static final String OPERATOR_DESCRIPTION = "operator_description";
    public static final String REMARK = "remark";
    public static final String OPERATOR_TYPE = "operator_type";//1编辑  2提交  3审核通过  4驳回  5取消  6开始使用  7归还车辆
    public static final String MDVEHICLE_DISPATCH_FORMID = "mdVehicle_dispatch_formId";


    @Transactional
    public FormQueryResult pickUpOrDropOff(Integer operator_type, ID recordId) {

        //查询更新人员
        List<EntityRecord> modifiedBy = super.queryListRecord(SystemEntities.User, String.format(" userId = '%s' ", callerContext.getCallerId()), null, null, null);
        String name = "";
        if (ObjectUtil.isNotEmpty(modifiedBy) && !modifiedBy.isEmpty()) {
            name = modifiedBy.get(0).getFieldValue("userName").toString();
        } else {
            name = "系统";
        }
        //创建记录
        Map<String, Object> dataMap = new HashMap<>();
        String description = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "-" + name + (operator_type == 5 ? "进行了取消操作" : operator_type == 6 ? "进行了取车操作，车辆状态变更为使用中" : "归还了车辆，车辆状态变更为闲置");
        dataMap.put(OPERATOR_TYPE, operator_type);
        dataMap.put(MDVEHICLE_DISPATCH_FORMID, recordId);
        dataMap.put(OPERATOR_DESCRIPTION, description);
        FormQueryResult result = crudService.saveRecord(VEHICLE_DISPATCH_FORM_PROCESS, null, dataMap);
        //更新申请状态和时间saveReco
        EntityRecord record = super.queryRecordById(recordId);
        //1编辑  2提交  3审核通过  4驳回  5取消  6开始使用  7归还车辆
        //1草稿 2已提交 3审批通过 4驳回 5使用中 6已归还 7取消
        if (operator_type == 5) {
            record.setFieldValue(FORM_STATUS, 7);
        } else if (operator_type == 6) {
            record.setFieldValue(FORM_STATUS, 5);
            record.setFieldValue(ACTUAL_START_TIME, new Date());
        } else if (operator_type == 7) {
            record.setFieldValue(FORM_STATUS, 6);
            record.setFieldValue(ACTUAL_END_TIME, new Date());
        }
        super.saveOrUpdateRecord(record.id(), record);
        if (operator_type == 6 || operator_type == 7) {
            //更新车辆状态
            EntityRecord vehiclerecord = super.queryRecordById(record.getFieldValue(VEHICLE_ID));
            if (operator_type == 6) {
                vehiclerecord.setFieldValue(FORM_STATUS, 2);
            } else if (operator_type == 7) {
                vehiclerecord.setFieldValue(FORM_STATUS, 1);
            }
            super.saveOrUpdateRecord(vehiclerecord.id(), vehiclerecord);
        }
        return result;
    }


    @Transactional(rollbackFor = Exception.class)
    public void rollOutSubmit(Map<String, Object> data, String recordId) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // 定义日期时间格式
        //申请记录
        Integer status = Integer.parseInt(data.get(STATUS).toString());//1出车 2收车
        //添加出车收车记录
        ID id = super.saveOrUpdateRecord(VEHICLE_DISPATCH_ROLL_OUT, ObjectUtil.isNotEmpty(recordId) ? ID.valueOf(recordId) : null, data);
        EntityRecord record = super.queryRecordById(id);
        EntityRecord formRecord = super.queryRecordById(record.getFieldValue(FORM));
        //添加加油记录
        if(data.get("Vehicle_return_refuel")!=null ){
            List<Map<String, Object>> vehicleRefuelRecordList = (List<Map<String, Object>>) data.get("Vehicle_return_refuel");
            if (CollUtil.isNotEmpty(vehicleRefuelRecordList)){
                for (Map<String, Object> vehicleRefuelRecord : vehicleRefuelRecordList) {
                    if (CollUtil.isNotEmpty(vehicleRefuelRecord)&& vehicleRefuelRecord.get("vehicle_id")!=null) {
                        vehicleRefuelRecord.put("vehicle_dispatch_id",record.getFieldValue(FORM));
                        vehicleRefuelRecord.put("mileage",data.get("mileage"));
                        ID id1=vehicleRefuelRecord.get("vehicle_refuel_recordId")!=null?ID.valueOf(vehicleRefuelRecord.get("vehicle_refuel_recordId").toString()):null;
                         id1 = super.saveOrUpdateRecord(VEHICLE_REFUEL_RECORD,id1 , vehicleRefuelRecord);
                        EntityRecord record1 = crudService.queryOneRecord(VEHICLE_RETURN_REFUEL, String.format("refuel_record = '%s' and mdVehicle_dispatch_roll_outId = '%s'", id1, id), null, null);
                        vehicleRefuelRecord.put("refuel_record", id1);
                        vehicleRefuelRecord.put("mdVehicle_dispatch_roll_outId", id);
                        ID id2 = record1 == null ? null : record1.id();
                        super.saveOrUpdateRecord(VEHICLE_RETURN_REFUEL, id2, vehicleRefuelRecord);
                    }
                }
            }
        }
        //添加维保记录
//        if (data.get("Vehicle_return_maintance")!=null){
//            List<Map<String, Object>> vehicleReturnMaintanceList = (List<Map<String, Object>>) data.get("Vehicle_return_maintance");
//            for (Map<String, Object> vehicleReturnMaintance : vehicleReturnMaintanceList) {
//                if (CollUtil.isNotEmpty(vehicleReturnMaintance)&& vehicleReturnMaintance.get("vehicle_id")!=null) {
//                    vehicleReturnMaintance.put("vehicle_dispatch_id", record.getFieldValue(FORM));
//                    super.saveOrUpdateRecord(VEHICLE_MAINTENANCE_RECORDS, null, vehicleReturnMaintance);
//                }
//            }
//        }

        //添加其他记录
        if (data.get("Vehicle_return_orther")!=null ){
            List<Map<String, Object>> vehicleReturnOtherList = (List<Map<String, Object>>) data.get("Vehicle_return_orther");
            for (Map<String, Object> vehicleReturnOther : vehicleReturnOtherList) {
                if (CollUtil.isNotEmpty(vehicleReturnOther)&& vehicleReturnOther.get("vehicle_id")!=null) {
                    vehicleReturnOther.put("vehicle_dispatch", record.getFieldValue(FORM));
                    ID id1=vehicleReturnOther.get("vehicle_other_recordId")!=null?ID.valueOf(vehicleReturnOther.get("vehicle_other_recordId").toString()):null;
                    id1 = super.saveOrUpdateRecord(VEHICLE_OTHER_RECORD, id1, vehicleReturnOther);
                    EntityRecord record1 = crudService.queryOneRecord(VEHICLE_RETURN_ORTHER, String.format("orther_record = '%s' and mdVehicle_dispatch_roll_outId = '%s'", id1, id), null, null);
                    vehicleReturnOther.put("orther_record", id1);
                    vehicleReturnOther.put("mdVehicle_dispatch_roll_outId", id);
                    ID id2 = record1 == null ? null : record1.id();
                    super.saveOrUpdateRecord(VEHICLE_RETURN_ORTHER, id2, vehicleReturnOther);
                }
            }
        }
        //添加操作记录
        //查询更新人员
        List<EntityRecord> modifiedBy = super.queryListRecord(SystemEntities.User, String.format(" userId = '%s' ", callerContext.getCallerId()), null, null, null);
        String name = "";
        if (ObjectUtil.isNotEmpty(modifiedBy) && !modifiedBy.isEmpty()) {
            name = modifiedBy.get(0).getFieldValue("userName").toString();
        } else {
            name = "系统";
        }
        //创建记录
        Map<String, Object> dataMap = new HashMap<>();
        String description = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "-" + name + (status == 1 ? "进行了出车登记，车辆状态变更为使用中" : status == 2 ? "进行了收车登记，车辆状态变更为闲置" : "");
        dataMap.put(OPERATOR_TYPE, status == 1 ? 6 : 7);
        dataMap.put(MDVEHICLE_DISPATCH_FORMID, formRecord.id());
        dataMap.put(OPERATOR_DESCRIPTION, description);
        FormQueryResult result = crudService.saveRecord(VEHICLE_DISPATCH_FORM_PROCESS, null, dataMap);
        //修改申请信息，实际开始时间为空添加，实际还车时间更新，状态修改
        //1编辑  2提交  3审核通过  4驳回  5取消  6开始使用  7归还车辆
        //1草稿 2已提交 3审批通过 4驳回 5使用中 6已归还 7取消
        if (status == 1) {
            formRecord.setFieldValue(FORM_STATUS, 5);
            if (ObjectUtil.isEmpty(formRecord.getFieldValue(ACTUAL_START_TIME))) {
                LocalDateTime localDateTime = LocalDateTime.parse(data.get("departure_time").toString(), formatter);
                Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
                formRecord.setFieldValue(ACTUAL_START_TIME, date);
            }
        } else if (status == 2) {
            formRecord.setFieldValue(FORM_STATUS, 6);
            LocalDateTime localDateTime = LocalDateTime.parse(data.get("return_time").toString(), formatter);
            Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            formRecord.setFieldValue(ACTUAL_END_TIME, date);
        }
        super.saveOrUpdateRecord(formRecord.id(), formRecord);
        //更新车辆状态
        EntityRecord vehiclerecord = super.queryRecordById(formRecord.getFieldValue(VEHICLE_ID));
        if (status == 1) {
            vehiclerecord.setFieldValue(STATUS, 2);
        } else if (status == 2) {
            vehiclerecord.setFieldValue(STATUS, 1);
        }
        super.saveOrUpdateRecord(vehiclerecord.id(), vehiclerecord);
    }


    public EntityRecord getRollOutRecord(ID recordId) {
        //根据申请id，当前用户id，查询未收车记录
        List<EntityRecord> record = super.queryListRecord(VEHICLE_DISPATCH_ROLL_OUT, String.format(" form = '%s' and status = 1", recordId.getId()), null, " departure_time DESC ", null);
        if (ObjectUtil.isNotEmpty(record)) {
            return record.get(0);
        } else {
            EntityRecord formRecord = super.queryRecordById(recordId);
            EntityRecord entityRecord = super.newRecord(VEHICLE_DISPATCH_ROLL_OUT);
            entityRecord.setFieldValue(FORM, recordId);
            entityRecord.setFieldValue("driver_id", formRecord.getFieldValue("driver_id"));
            entityRecord.setFieldValue("unit", formRecord.getFieldValue("unit_id"));
            entityRecord.setFieldValue("vehicle_id", formRecord.getFieldValue("vehicle_id"));
            entityRecord.setFieldValue(STATUS, 1);
            ID newRecordId = super.createRecord(entityRecord);
            return super.queryRecordById(newRecordId);
        }
    }

    /**
     * 车辆费用统计
     */
    public Map<String, Object> getCarCost(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;

        Object unitidObj = params.get("unitid");
        String unitid = unitidObj != null ? unitidObj.toString() : null;
        Object monthObj = params.get("month");
        String month = monthObj != null ? monthObj.toString() : null;
        Object vehicleidObj = params.get("vehicleid");
        String vehicleid = vehicleidObj != null ? vehicleidObj.toString() : null;
        String unitSql = "";
        if (unitid != null && !unitid.isEmpty()) {
            unitSql += " and v.c_unit_id = '" + unitid + "'";
        }
        String monthSql = "";
        if (month != null && !month.isEmpty()) {
            monthSql += " and COALESCE(\n" +
                    "        fr.month, \n" +
                    "        cr.month, \n" +
                    "        mr.month, \n" +
                    "        ir.month, \n" +
                    "        tr.month, \n" +
                    "        orr.month\n" +
                    "    ) = '" + month + "'";
        }
        String vehicleSql = "";
        if (vehicleid != null && !vehicleid.isEmpty()) {
            vehicleSql += " and v.c_car_number LIKE '%" + vehicleid + "%' ";
        }
        String sql = "    SELECT \n" +
                "    u.c_unit_name AS unitname,\n" +
                "    v.c_car_number AS carnumber,\n" +
                " i.\"label\" AS brand,\n" +
                "    oi.\"label\" as type, " +
                "    COALESCE(\n" +
                "        fr.month, \n" +
                "        cr.month, \n" +
                "        mr.month, \n" +
                "        ir.month, \n" +
                "        tr.month, \n" +
                "        orr.month\n" +
                "    ) AS report_month,\n" +
                "    MAX(COALESCE(fr.total_refuel, 0)) AS refuel_cost,\n" +
                "     MAX(COALESCE(tr.total_toll, 0)) AS etc_cost,\n" +
                "    MAX( COALESCE(mr.total_maintenance, 0)) AS maintenance_cost,\n" +
                "    MAX( COALESCE(ir.total_insurance, 0)) AS insurance_cost,\n" +
                "     MAX(COALESCE(orr.total_other, 0)) AS other_cost,\n" +
                "    MAX( COALESCE(cr.total_charge, 0)) AS charge_cost,\n" +
                "    MAX( COALESCE(fr.total_refuel, 0)) + \n" +
                "     MAX(COALESCE(cr.total_charge, 0)) + \n" +
                "     MAX(COALESCE(tr.total_toll, 0)) + \n" +
                "     MAX(COALESCE(mr.total_maintenance, 0)) + \n" +
                "     MAX(COALESCE(ir.total_insurance, 0)) + \n" +
                "    MAX( COALESCE(orr.total_other, 0)) AS total\n" +
                "FROM t_vehicle v\n" +
                "JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "left join t_option_item as i on v.c_brand=i.value \n" +
                "and i.entityname ='Vehicle'\n" +
                "and i.fieldname ='brand'\n" +
                "left join t_option_item as oi on v.c_rank_type =oi.value\n" +
                "and oi.entityname ='Unit_rank_standard'\n" +
                "and oi.fieldname ='vehicle_type' " +
                "-- 预聚合燃油费表\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        TO_CHAR(c_refueling_time, 'YYYY-MM') AS month,\n" +
                "        SUM(c_cost) AS total_refuel\n" +
                "    FROM t_vehicle_refuel_record\n" +
                "    WHERE isdeleted = 0\n" +
                "        AND c_refueling_time >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '11 months')\n" +
                "        AND c_refueling_time < DATE_TRUNC('month', CURRENT_DATE + INTERVAL '1 month')\n" +
                "    GROUP BY c_vehicle_id, TO_CHAR(c_refueling_time, 'YYYY-MM')\n" +
                ") fr ON v.vehicleid = fr.c_vehicle_id\n" +
                "-- 预聚合充电费表\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        r.c_vehicle_id,\n" +
                "        TO_CHAR(r.c_operator_time, 'YYYY-MM') AS month,\n" +
                "        SUM(r.c_cost) AS total_charge\n" +
                "    FROM t_vehicle_other_record r\n" +
                "    JOIN t_option_item i \n" +
                "        ON r.c_record_type = i.value \n" +
                "        AND i.entityname = 'Vehicle_other_record' \n" +
                "        AND i.fieldname = 'record_type' \n" +
                "        AND i.\"label\" = '充电'\n" +
                "    WHERE r.isdeleted = 0\n" +
                "        AND r.c_operator_time >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '11 months')\n" +
                "        AND r.c_operator_time < DATE_TRUNC('month', CURRENT_DATE + INTERVAL '1 month')\n" +
                "    GROUP BY r.c_vehicle_id, TO_CHAR(r.c_operator_time, 'YYYY-MM')\n" +
                ") cr ON v.vehicleid = cr.c_vehicle_id\n" +
                "-- 预聚合保养维修费表\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        TO_CHAR(c_maintenance_date, 'YYYY-MM') AS month,\n" +
                "        SUM(c_cost) AS total_maintenance\n" +
                "    FROM t_vehicle_maintenance_records\n" +
                "    WHERE isdeleted = 0\n" +
                "        AND c_maintenance_date >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '11 months')\n" +
                "        AND c_maintenance_date < DATE_TRUNC('month', CURRENT_DATE + INTERVAL '1 month')\n" +
                "    GROUP BY c_vehicle_id, TO_CHAR(c_maintenance_date, 'YYYY-MM')\n" +
                ") mr ON v.vehicleid = mr.c_vehicle_id\n" +
                "-- 预聚合保险费表\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        TO_CHAR(c_insurance_date, 'YYYY-MM') AS month,\n" +
                "        SUM(c_cost) AS total_insurance\n" +
                "    FROM t_vehicle_insurance_record\n" +
                "    WHERE isdeleted = 0\n" +
                "        AND c_insurance_date >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '11 months')\n" +
                "        AND c_insurance_date < DATE_TRUNC('month', CURRENT_DATE + INTERVAL '1 month')\n" +
                "    GROUP BY c_vehicle_id, TO_CHAR(c_insurance_date, 'YYYY-MM')\n" +
                ") ir ON v.vehicleid = ir.c_vehicle_id\n" +
                "-- 预聚合过路过桥费表\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        r.c_vehicle_id,\n" +
                "        TO_CHAR(r.c_operator_time, 'YYYY-MM') AS month,\n" +
                "        SUM(r.c_cost) AS total_toll\n" +
                "    FROM t_vehicle_other_record r\n" +
                "    JOIN t_option_item i \n" +
                "        ON r.c_record_type = i.value \n" +
                "        AND i.entityname = 'Vehicle_other_record' \n" +
                "        AND i.fieldname = 'record_type' \n" +
                "        AND i.\"label\" = '过路过桥'\n" +
                "    WHERE r.isdeleted = 0\n" +
                "        AND r.c_operator_time >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '11 months')\n" +
                "        AND r.c_operator_time < DATE_TRUNC('month', CURRENT_DATE + INTERVAL '1 month')\n" +
                "    GROUP BY r.c_vehicle_id, TO_CHAR(r.c_operator_time, 'YYYY-MM')\n" +
                ") tr ON v.vehicleid = tr.c_vehicle_id\n" +
                "-- 预聚合其他费用表\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        r.c_vehicle_id,\n" +
                "        TO_CHAR(r.c_operator_time, 'YYYY-MM') AS month,\n" +
                "        SUM(r.c_cost) AS total_other\n" +
                "    FROM t_vehicle_other_record r\n" +
                "    JOIN t_option_item i \n" +
                "        ON r.c_record_type = i.value \n" +
                "        AND i.entityname = 'Vehicle_other_record' \n" +
                "        AND i.fieldname = 'record_type' \n" +
                "        AND i.\"label\" NOT IN ('充电', '过路过桥')\n" +
                "    WHERE r.isdeleted = 0\n" +
                "        AND r.c_operator_time >= DATE_TRUNC('month', CURRENT_DATE - INTERVAL '11 months')\n" +
                "        AND r.c_operator_time < DATE_TRUNC('month', CURRENT_DATE + INTERVAL '1 month')\n" +
                "    GROUP BY r.c_vehicle_id, TO_CHAR(r.c_operator_time, 'YYYY-MM')\n" +
                ") orr ON v.vehicleid = orr.c_vehicle_id\n" +
                "WHERE 1=1 " + unitSql + " " + monthSql + " " + " " + vehicleSql + " " +
                "and v.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    u.c_unit_name,\n" +
                "    v.c_car_number,\n" +
                "oi.\"label\",\n" +
                "    i.\"label\", " +
                "    report_month\n" +
                "ORDER BY report_month, carnumber";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 单位查询
     *
     * @return
     */
    public List<Map<String, Object>> getUnit() {
        String sql = " select * from t_unit  where isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 查询车辆
     */
    public List<Map<String, Object>> getCar() {
        String sql = "  select * from t_vehicle where isdeleted=0 and c_car_number is not null ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 车辆材料消耗统计
     */
    public Map<String, Object> getVehicleMaterial(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;

        Object unitidObj = params.get("unitid");
        String unitid = unitidObj != null ? unitidObj.toString() : null;

        // 提取开始日期和结束日期
        Object startDateObj = params.get("startDate");
        String startDate = startDateObj != null ? startDateObj.toString() : null;
        Object endDateObj = params.get("endDate");
        String endDate = endDateObj != null ? endDateObj.toString() : null;

        // 构建基础SQL（移除固定的日期范围过滤）
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT ");
        // 月份
        sqlBuilder.append("TO_CHAR(r.c_maintenance_date, 'YYYY-MM') AS month_year, ");
        // 材料名称（如轮胎、螺丝等）
        sqlBuilder.append("vm.c_material_name, ");
        // 统计该材料当月总消耗
        sqlBuilder.append("SUM(COALESCE(c.c_material_quantity, 0)) AS total_quantity ");
        sqlBuilder.append("FROM t_vehicle AS v ");
        sqlBuilder.append("LEFT JOIN t_vehicle_maintenance_records AS r ON r.c_vehicle_id = v.vehicleid ");
        sqlBuilder.append("LEFT JOIN t_vehicle_maintenance_cost AS c ON c.mdvehicle_maintenance_recordsid = r.vehicle_maintenance_recordsid ");
        sqlBuilder.append("LEFT JOIN t_vehicle_material AS vm ON c.c_vehicle_material = vm.vehicle_materialid ");
        sqlBuilder.append("WHERE v.isdeleted = 0 AND c.c_cost_type = 2 AND vm.c_material_name IS NOT NULL ");

        // 动态添加日期过滤条件
        StringBuilder whereClause = new StringBuilder();

        if (startDate != null && !startDate.isEmpty()) {
            whereClause.append(" AND TO_CHAR(r.c_maintenance_date, 'YYYY-MM') >= '").append(startDate).append("'");
        }
        if (endDate != null && !endDate.isEmpty()) {
            whereClause.append(" AND TO_CHAR(r.c_maintenance_date, 'YYYY-MM') <= '").append(endDate).append("'");
        }

        // 添加单位过滤条件
        if (unitid != null && !unitid.isEmpty()) {
            whereClause.append(" AND v.c_unit_id = '").append(unitid).append("'");
        }

        // 将动态条件添加到基础SQL
        sqlBuilder.append(whereClause);
        // 添加分组条件
        sqlBuilder.append("GROUP BY TO_CHAR(r.c_maintenance_date, 'YYYY-MM'), vm.c_material_name ");
        sqlBuilder.append("ORDER BY month_year ");
        // 构建最终SQL
        String baseSql = sqlBuilder.toString();

        // 查询总记录数
        String countSql = "SELECT COUNT(*) AS total FROM (" + baseSql + ") AS subquery";
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = countList.isEmpty() ? 0 : Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据
        String pageSql = baseSql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 党政机关公务用车情况分类汇总
     */
    public Map<String, Object> getTypeList(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object unitidObj = params.get("unitid");
        String unitid = unitidObj != null ? unitidObj.toString() : null;
        String unitSql = "";
        if (unitid != null && !unitid.isEmpty()) {
            unitSql = "AND u.unitid = '" + unitid + "'";
        }
        String sql =
                "SELECT '公务用车编制数' AS 统计项目,\n" +
                        "  '公务用车编制数' AS 统计子项目, " +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)) AS 其他公务用车\n" +
                        "FROM t_vehicle as v\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 " +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '合计' AS 统计子项目,\n" +
                        "       ( third_row.total1+fourth_row.total2 + fiveth_row.total3 + six_row.total4 + seven_row.total5 + eight_row.total6\n" +
                        "       + nine_row.total7) AS 合计,\n" +
                        "       ( third_row.jiyao1+fourth_row.jiyao2 + fiveth_row.jiyao3 + six_row.jiyao4 + seven_row.jiyao5 + eight_row.jiyao6\n" +
                        "       + nine_row.jiyao7) AS 机要通信用车,\n" +
                        "       ( third_row.yingji1+fourth_row.yingji2 + fiveth_row.yingji3 + six_row.yingji4 + seven_row.yingji5 + eight_row.yingji6\n" +
                        "       + nine_row.yingji7) AS 应急保障用车,\n" +
                        "       ( third_row.zhifa1+fourth_row.zhifa2 + fiveth_row.zhifa3 + six_row.zhifa4 + seven_row.zhifa5 + eight_row.zhifa6\n" +
                        "       + nine_row.zhifa7) AS 执法执勤用车,\n" +
                        "       ( third_row.tezhong1+fourth_row.tezhong2 + fiveth_row.tezhong3 + six_row.tezhong4 + seven_row.tezhong5 + eight_row.tezhong6\n" +
                        "       + nine_row.tezhong7) AS 特种专业技术用车,\n" +
                        "       ( third_row.qita1+fourth_row.qita2 + fiveth_row.qita3 + six_row.qita4 + seven_row.qita5 + eight_row.qita6\n" +
                        "       + nine_row.qita7) AS 其他公务用车\n" +
                        "FROM \n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS total1,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 12) AS jiyao1,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 12) AS yingji1,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 12) AS zhifa1,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 12) AS tezhong1,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS qita1\n" +
                        "    FROM t_vehicle as v\n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS third_row,\n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS total2,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 12) AS jiyao2,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 12) AS yingji2,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 12) AS zhifa2,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 12) AS tezhong2,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS qita2\n" +
                        "    FROM t_vehicle as v \n" +
                        "        left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS fourth_row,\n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 1) AS total3,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 1) AS jiyao3,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 1) AS yingji3,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 1) AS zhifa3,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 1) AS tezhong3,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 1) AS qita3\n" +
                        "    FROM t_vehicle as v \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS fiveth_row,\n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 9) AS total4,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 9) AS jiyao4,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 9) AS yingji4,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 9) AS zhifa4,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 9) AS tezhong4,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 9) AS qita4\n" +
                        "    FROM t_vehicle as v\n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS six_row,\n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 3) AS total5,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 3) AS jiyao5,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 3) AS yingji5,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 3) AS zhifa5,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 3) AS tezhong5,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 3) AS qita5\n" +
                        "    FROM t_vehicle as v \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS seven_row,\n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 4) AS total6,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 4) AS jiyao6,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 4) AS yingji6,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 4) AS zhifa6,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 4) AS tezhong6,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 4) AS qita6\n" +
                        "    FROM t_vehicle as v\n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS eight_row,\n" +
                        "(\n" +
                        "    SELECT\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 5) AS total7,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 5) AS jiyao7,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 5) AS yingji7,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 5) AS zhifa7,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 5) AS tezhong7,\n" +
                        "        COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 5) AS qita7\n" +
                        "    FROM t_vehicle as v \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        ") AS nine_row\n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '其中：新能源汽车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 12) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 12) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 12) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 12) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS 其他公务用车\n" +
                        "FROM t_vehicle as v \n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '其中：自主品牌汽车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 12) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 12) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 12) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 12) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 12) AS 其他公务用车\n" +
                        "FROM t_vehicle as v \n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '轿车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 1) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 1) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 1) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 1) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 1) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 1) AS 其他公务用车\n" +
                        "FROM t_vehicle as v \n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '其他小型客车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 9) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 9) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 9) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 9) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 9) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 9) AS 其他公务用车\n" +
                        "FROM t_vehicle as v \n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '越野车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 3) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 3) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 3) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 3) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 3) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 3) AS 其他公务用车\n" +
                        "FROM t_vehicle as v\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '中型客车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 4) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 4) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 4) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 4) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 4) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 4) AS 其他公务用车\n" +
                        "FROM t_vehicle as v \n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "UNION ALL\n" +
                        "SELECT '配备车型情况（辆）' AS 统计项目,\n" +
                        "       '大型客车' AS 统计子项目,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10) AND v.c_car_type = 5) AS 合计,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 2 AND v.c_car_type = 5) AS 机要通信用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 3 AND v.c_car_type = 5) AS 应急保障用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 7 AND v.c_car_type = 5) AS 执法执勤用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type = 8 AND v.c_car_type = 5) AS 特种专业技术用车,\n" +
                        "       COUNT(*) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10) AND v.c_car_type = 5) AS 其他公务用车\n" +
                        "FROM t_vehicle as v \n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "union all\n" +
                        "SELECT '当年出车次数（次）' AS 统计项目,\n" +
                        "       '当年出车次数（次）' AS 统计子项目,\n" +
                        "       COUNT(o.c_vehicle_id) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)) AS 合计,\n" +
                        "       COUNT(o.c_vehicle_id) FILTER (WHERE v.c_rank_type = 2) AS 机要通信用车,\n" +
                        "       COUNT(o.c_vehicle_id) FILTER (WHERE v.c_rank_type = 3) AS 应急保障用车,\n" +
                        "       COUNT(o.c_vehicle_id) FILTER (WHERE v.c_rank_type = 7) AS 执法执勤用车,\n" +
                        "       COUNT(o.c_vehicle_id) FILTER (WHERE v.c_rank_type = 8) AS 特种专业技术用车,\n" +
                        "       COUNT(o.c_vehicle_id) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)) AS 其他公务用车\n" +
                        "FROM t_vehicle AS v\n" +
                        "LEFT JOIN t_vehicle_dispatch_roll_out AS o\n" +
                        "ON o.c_vehicle_id = v.vehicleid\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "AND EXTRACT(YEAR FROM o.c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "union all\n" +
                        "SELECT '当年行驶里程  （万公里）' AS 统计项目,\n" +
                        "       '燃油车' AS 统计子项目,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)),0) AS 合计,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 2),0)  AS 机要通信用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 3),0)  AS 应急保障用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 7),0)  AS 执法执勤用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 8) ,0) AS 特种专业技术用车,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)),0)  AS 其他公务用车\n" +
                        "FROM t_vehicle AS v\n" +
                        "LEFT JOIN t_vehicle_dispatch_roll_out AS o\n" +
                        "ON o.c_vehicle_id = v.vehicleid\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "AND v.c_fuel_type IN (1, 2)\n" +
                        "AND EXTRACT(YEAR FROM o.c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "union all\n" +
                        "SELECT '当年行驶里程  （万公里）' AS 统计项目,\n" +
                        "       '新能源车' as 统计子项目,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)),0) AS 合计,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 2),0)  AS 机要通信用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 3),0)  AS 应急保障用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 7),0)  AS 执法执勤用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 8) ,0) AS 特种专业技术用车,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)),0)  AS 其他公务用车\n" +
                        "FROM t_vehicle AS v\n" +
                        "LEFT JOIN t_vehicle_dispatch_roll_out AS o\n" +
                        "ON o.c_vehicle_id = v.vehicleid\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "AND v.c_fuel_type IN (4,5,6,7,8)\n" +
                        "AND EXTRACT(YEAR FROM o.c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "union all\n" +
                        "SELECT '累计行驶里程  （万公里）' AS 统计项目,\n" +
                        "       '燃油车' as 统计子项目,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)),0) AS 合计,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 2),0)  AS 机要通信用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 3),0)  AS 应急保障用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 7),0)  AS 执法执勤用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 8) ,0) AS 特种专业技术用车,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)),0)  AS 其他公务用车\n" +
                        "FROM t_vehicle AS v\n" +
                        "LEFT JOIN t_vehicle_dispatch_roll_out AS o\n" +
                        "ON o.c_vehicle_id = v.vehicleid\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "AND v.c_fuel_type IN (1, 2)\n" +
                        "union all\n" +
                        "SELECT '累计行驶里程  （万公里）' AS 统计项目,\n" +
                        "       '新能源车' as 统计子项目,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)),0) AS 合计,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 2),0)  AS 机要通信用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 3),0)  AS 应急保障用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 7),0)  AS 执法执勤用车,\n" +
                        "       COALESCE( SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type = 8) ,0) AS 特种专业技术用车,\n" +
                        "        COALESCE(SUM(COALESCE(o.c_end_mileage, 0) + COALESCE(o.c_start_mileage, 0)) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)),0)  AS 其他公务用车\n" +
                        "FROM t_vehicle AS v\n" +
                        "LEFT JOIN t_vehicle_dispatch_roll_out AS o\n" +
                        "ON o.c_vehicle_id = v.vehicleid\n" +
                        "left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "WHERE 1=1 " +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "AND v.c_fuel_type IN (4,5,6,7,8)\n" +
                        "union all\n" +
                        "SELECT \n" +
                        "    '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '合计' AS 统计子项目,\n" +
                        "    (fuel.total_fuel + charge.total_charge + total_insurance + total_maintenance + total_other + total_gs) AS 合计,\n" +
                        "    (fuel.jiyao_fuel + charge.jiyao_charge + jiyao_insurance + jiyao_maintenance + jiyao_other + jiyao_gs) AS 机要通信用车,\n" +
                        "    (fuel.yingji_fuel + charge.yingji_charge + yingji_insurance + yingji_maintenance + yingji_other + yingji_gs) AS 应急保障用车,\n" +
                        "    (fuel.zhifa_fuel + charge.zhifa_charge + zhifa_insurance + zhifa_maintenance + zhifa_other + zhifa_gs) AS 执法执勤用车,\n" +
                        "    (fuel.tezhong_fuel + charge.tezhong_charge + tezhong_insurance + tezhong_maintenance + tezhong_other + tezhong_gs) AS 特种专业技术用车,\n" +
                        "    (fuel.qita_fuel + charge.qita_charge + qita_insurance + qita_maintenance + qita_other + qita_gs) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_fuel\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_refuel_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_refueling_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and  v.isdeleted = 0 \n" +
                        "            AND v.c_fuel_type IN (1, 2)\n" +
                        "    ) AS fuel,\n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_charge\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        "  and    v.isdeleted = 0 \n" +
                        "            AND r.c_record_type = 3\n" +
                        "            AND v.c_fuel_type IN (1, 2)\n" +
                        "    ) AS charge,\n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_insurance\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_insurance_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_insurance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        "  and   v.isdeleted = 0  \n" +
                        "            AND v.c_fuel_type IN (1, 2)\n" +
                        "    ) AS insurance,\n" +
                        "     (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_maintenance\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_maintenance_records AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        "   and   v.isdeleted = 0 \n" +
                        "            AND v.c_fuel_type IN (1, 2)\n" +
                        "    ) AS maintenance,\n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_other\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and v.isdeleted = 0 \n" +
                        "            and r.c_record_type=2\n" +
                        "            AND v.c_fuel_type IN (1, 2)\n" +
                        "    ) AS other,\n" +
                        "     (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_gs\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        "     and   v.isdeleted = 0 \n" +
                        "            and r.c_record_type=1\n" +
                        "            AND v.c_fuel_type IN (1, 2)\n" +
                        "    ) AS gs\n" +
                        "union all\n" +
                        "SELECT \n" +
                        "     '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '燃油费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_refuel_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_refueling_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        " and  v.isdeleted = 0 \n" +
                        "    AND v.c_fuel_type IN (1, 2)\n" +
                        "union all\n" +
                        "SELECT \n" +
                        "    '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '充电费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and  v.isdeleted = 0\n" +
                        "    and r.c_record_type=3\n" +
                        "    AND v.c_fuel_type IN (1, 2)\n" +
                        "   union all\n" +
                        "SELECT \n" +
                        "     '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '保险费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_insurance_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "       left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_insurance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        " and   v.isdeleted = 0\n" +
                        "    AND v.c_fuel_type IN (1, 2)\n" +
                        "      union all\n" +
                        "SELECT \n" +
                        "     '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '维修保养费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_maintenance_records AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and  v.isdeleted = 0\n" +
                        "    AND v.c_fuel_type IN (1, 2)\n" +
                        "      union all\n" +
                        "SELECT \n" +
                        "    '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '过路过桥费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and  v.isdeleted = 0\n" +
                        "    and r.c_record_type=2\n" +
                        "    AND v.c_fuel_type IN (1, 2)\n" +
                        "       union all\n" +
                        "SELECT \n" +
                        "    '燃油车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '其他费用' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and   v.isdeleted = 0\n" +
                        "    and r.c_record_type=1\n" +
                        "    AND v.c_fuel_type IN (1, 2)  \n" +
                        "union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '合计' AS 统计子项目,\n" +
                        "    (fuel.total_fuel + charge.total_charge + total_insurance + total_maintenance + total_other + total_gs) AS 合计,\n" +
                        "    (fuel.jiyao_fuel + charge.jiyao_charge + jiyao_insurance + jiyao_maintenance + jiyao_other + jiyao_gs) AS 机要通信用车,\n" +
                        "    (fuel.yingji_fuel + charge.yingji_charge + yingji_insurance + yingji_maintenance + yingji_other + yingji_gs) AS 应急保障用车,\n" +
                        "    (fuel.zhifa_fuel + charge.zhifa_charge + zhifa_insurance + zhifa_maintenance + zhifa_other + zhifa_gs) AS 执法执勤用车,\n" +
                        "    (fuel.tezhong_fuel + charge.tezhong_charge + tezhong_insurance + tezhong_maintenance + tezhong_other + tezhong_gs) AS 特种专业技术用车,\n" +
                        "    (fuel.qita_fuel + charge.qita_charge + qita_insurance + qita_maintenance + qita_other + qita_gs) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_fuel,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_fuel\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_refuel_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "             left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_refueling_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and   v.isdeleted = 0 \n" +
                        "            AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "    ) AS fuel,\n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_charge,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_charge\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and    v.isdeleted = 0 \n" +
                        "            AND r.c_record_type = 3\n" +
                        "            AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "    ) AS charge,\n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_insurance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_insurance\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_insurance_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "             left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_insurance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and    v.isdeleted = 0 \n" +
                        "            AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "    ) AS insurance,\n" +
                        "     (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_maintenance,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_maintenance\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_maintenance_records AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "             left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        "    and    v.isdeleted = 0 \n" +
                        "            AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "    ) AS maintenance,\n" +
                        "    (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_other,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_other\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "             left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and     v.isdeleted = 0 \n" +
                        "            and r.c_record_type=2\n" +
                        "            AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "    ) AS other,\n" +
                        "     (\n" +
                        "        SELECT \n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS total_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS jiyao_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS yingji_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS zhifa_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS tezhong_gs,\n" +
                        "            COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS qita_gs\n" +
                        "        FROM \n" +
                        "            t_vehicle AS v\n" +
                        "        LEFT JOIN \n" +
                        "            t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid\n" +
                        "            left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "            AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "        WHERE 1=1\n" +
                        unitSql + " " +
                        " and       v.isdeleted = 0 \n" +
                        "            and r.c_record_type=1\n" +
                        "            AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "    ) AS gs\n" +
                        "union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '燃油费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_refuel_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_refueling_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and  v.isdeleted = 0  \n" +
                        "    AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '充电费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and  v.isdeleted = 0 \n" +
                        "    and r.c_record_type=3\n" +
                        "    AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "   union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '保险费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_insurance_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_insurance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        " and   v.isdeleted = 0 \n" +
                        "    AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "      union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '维修保养费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_maintenance_records AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_maintenance_date) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        "  and  v.isdeleted = 0 \n" +
                        "    AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "      union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '过路过桥费' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        " and  v.isdeleted = 0 \n" +
                        "    and r.c_record_type=2\n" +
                        "    AND v.c_fuel_type IN (4, 5,6,7,8)\n" +
                        "       union all\n" +
                        "SELECT \n" +
                        "    '新能源车：全年运行费用支出情况（万元）' AS 统计项目,\n" +
                        "    '其他费用' AS 统计子项目,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (2, 3, 7, 8, 1, 4, 5, 6, 9, 10)), 0) AS 合计,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 2), 0) AS 机要通信用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 3), 0) AS 应急保障用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 7), 0) AS 执法执勤用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type = 8), 0) AS 特种专业技术用车,\n" +
                        "    COALESCE(SUM(r.c_cost) FILTER (WHERE v.c_rank_type IN (1, 4, 5, 6, 9, 10)), 0) AS 其他公务用车\n" +
                        "FROM \n" +
                        "    t_vehicle AS v\n" +
                        "LEFT JOIN \n" +
                        "    t_vehicle_other_record AS r ON r.c_vehicle_id = v.vehicleid \n" +
                        "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                        "    AND EXTRACT(YEAR FROM r.c_operator_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                        "WHERE 1=1\n" +
                        unitSql + " " +
                        " and  v.isdeleted = 0 \n" +
                        "    and r.c_record_type=1\n" +
                        "    AND v.c_fuel_type IN (4, 5,6,7,8) ";

        String countSql = " SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery ";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 党政机关公务用车变动汇总
     */
    public Map<String, Object> getChangeList(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object unitidObj = params.get("unitid");
        String unitSql = "";
        if (unitidObj != null && !unitidObj.toString().isEmpty()) {
            unitSql = "AND u.unitid = '" + unitidObj.toString() + "'";
        }
        String sql = "SELECT \n" +
                "   '年初数' AS 统计项目,\n" +
                "    '年初数' AS 统计子项目,\n" +
                "    -- 合计_编制数（所有类型：2、3、7、8 + 其他）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                " and   v.isdeleted = 0 \n" +
                "    AND v.createdon < '2025-01-01' ";

        String sql1 = sql + " union all\n" +
                " SELECT \n" +
                "    '全年配备车辆' AS 统计项目,\n" +
                "    '购置' AS 统计子项目,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_access=1 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=1 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=1 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=1 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=1 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=1 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=1 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=1 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=1 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=1 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=1 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0 \n" +
                "    union all\n" +
                "     SELECT \n" +
                "    '全年配备车辆' AS 统计项目,\n" +
                "    '调拨' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_access=3 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=3 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=3 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=3 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=3 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=3 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=3 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=3 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=3 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=3 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=3 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0  ";

        String sql2 = sql1 + "  union all\n" +
                "     SELECT \n" +
                "    '全年配备车辆' AS 统计项目,\n" +
                "    '接受捐赠' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_access=4 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=4 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=4 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=4 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=4 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=4 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=4 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=4 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=4 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=4 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=4 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0 \n" +
                "    union all\n" +
                "         SELECT \n" +
                "    '全年配备车辆' AS 统计项目,\n" +
                "    '其他' AS 统计子项目,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_access=5 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=5 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=5 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=5 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=5 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=5 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=5 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=5 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=5 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=5 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +


                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_access=5 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0  ";

        String sql3 = sql2 + " union all\n" +
                "SELECT\n" +
                "    '全年配备车辆' AS 统计项目,\n" +
                "    '总计' AS 统计子项目,\n" +
                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0   AND v.c_access IN (1,3,4,5)) AS 合计_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5)) AS 合计_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5)) AS 合计_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5)) AS 合计_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "       left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "       left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + "" +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_access IN (1,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_账面净值_万元\n" +
                " union all\n" +
                "  SELECT \n" +
                "    '全年配备车辆' AS 统计项目,\n" +
                "    '其中：新能源汽车' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 新能源_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_fuel_type in (4,5,6,7,8) THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8)  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_fuel_type in (4,5,6,7,8) THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0  ";

        String sql4 = sql3 + " union all\n" +
                " SELECT \n" +
                "     '统计项目' AS 统计项目,\n" +
                "    '统计项目' AS 统计子项目,\n" +
                "    null AS 合计_编制数,\n" +
                "    null AS 合计_实有数,\n" +
                "    null AS 合计_购车价格_万元,\n" +
                "   null AS 合计_账面净值_万元,\n" +
                "    null AS 机要通信用车_编制数,\n" +
                "    null AS 机要通信用车_实有数,\n" +
                "    null AS 机要通信用车_购车价格_万元,\n" +
                "    null AS 机要通信用车_账面净值_万元,\n" +
                "    null AS 应急保障车_编制数,\n" +
                "    null AS 应急保障车_实有数,\n" +
                "    null AS 应急保障车_购车价格_万元,\n" +
                "    null AS 应急保障车_账面净值_万元,\n" +
                "    null AS 执法执勤用车_编制数,\n" +
                "    null AS 执法执勤用车_实有数,\n" +
                "    null AS 执法执勤用车_购车价格_万元,\n" +
                "    null AS 执法执勤用车_账面净值_万元,\n" +
                "    null AS 特种专业技术用车_编制数,\n" +
                "    null AS 特种专业技术用车_实有数,\n" +
                "    null AS 特种专业技术用车_购车价格_万元,\n" +
                "    null AS 特种专业技术用车_账面净值_万元,\n" +
                "    null AS 其他公务用车_编制数,\n" +
                "    null AS 其他公务用车_实有数,\n" +
                "    null AS 其他公务用车_购车价格_万元,\n" +
                "    null AS 其他公务用车_账面净值_万元\n" +
                " union all\n" +
                "  SELECT \n" +
                "    '全年处置车辆' AS 统计项目,\n" +
                "     '闲置' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_status=1 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=1 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=1 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=1 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=1 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=1 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=1 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=1 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=1 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=1 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=1 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0 \n" +
                " union all\n" +
                "   SELECT \n" +
                "    '全年处置车辆' AS 统计项目,\n" +
                "    '报废' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_status=4 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=4 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=4 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=4 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=4 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=4 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=4 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=4 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=4 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=4 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=4 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0  ";

        String sql5 = sql4 + " union all\n" +
                "    SELECT \n" +
                "    '全年处置车辆' AS 统计项目,\n" +
                "    '使用中' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_status=2 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=2 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=2 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=2 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=2 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=2 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=2 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=2 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=2 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=2 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=2 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0 \n" +
                "union all\n" +
                "    SELECT \n" +
                "     '全年处置车辆' AS 统计项目,\n" +
                "    '封车中' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_status=3 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=3 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=3 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=3 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=3 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=3 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=3 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=3 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=3 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=3 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=3 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0  ";

        String sql6 = sql5 + " union all\n" +
                "    SELECT \n" +
                "   '全年处置车辆' AS 统计项目,\n" +
                "    '其他' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and  v.c_status=5 THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=5 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=5 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=5 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=5 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=5 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=5 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=5 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=5 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=5 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5  THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) and v.c_status=5 THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                " and   v.isdeleted = 0 \n" +
                "union all\n" +
                "SELECT\n" +
                "      '全年处置车辆' AS 统计项目,\n" +
                "    '总计' AS 统计子项目,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5)) AS 合计_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "       left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0   AND v.c_status IN (1,2,3,4,5)) AS 合计_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5)) AS 合计_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5)) AS 合计_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0   AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 2) AS 机要通信用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                "  and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "       left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 3) AS 应急保障用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "       left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 7) AS 执法执勤用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "      left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v \n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type = 8) AS 特种专业技术用车_账面净值_万元,\n" +

                "    (SELECT COALESCE(SUM(s.c_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_编制数,\n" +

                "    (SELECT COALESCE(SUM(s.c_actual_num), 0) FROM t_vehicle v \n" +
                "     LEFT JOIN t_vehicle_unit_rank_standard s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_实有数,\n" +

                "    (SELECT COALESCE(SUM(v.c_purchase_price), 0) FROM t_vehicle v \n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_购车价格_万元,\n" +

                "    (SELECT COALESCE(SUM(v.c_car_value), 0) FROM t_vehicle v\n" +
                "    left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "     WHERE 1=1 " +
                unitSql + " " +
                " and v.isdeleted = 0  AND v.c_status IN (1,2,3,4,5) AND v.c_rank_type NOT IN (2,3,7,8)) AS 其他用车_账面净值_万元 ";

        String sql7 = sql6 + " union all\n" +
                "SELECT \n" +
                "     '年末数' AS 统计项目,\n" +
                "     '年末数' AS 统计子项目,\n" +

                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN s.c_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_num ELSE 0 END), 0) \n" +
                "    AS 合计_编制数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_actual_num ELSE 0 END), 0) \n" +
                "    AS 合计_实有数,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_purchase_price ELSE 0 END), 0) \n" +
                "    AS 合计_购车价格_万元,\n" +
                "    \n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type IN (2, 3, 7, 8) THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    + COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_car_value ELSE 0 END), 0) \n" +
                "    AS 合计_账面净值_万元,\n" +
                "    \n" +
                "    -- 机要通信用车_编制数（类型2）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN s.c_num ELSE 0 END), 0) AS 机要通信用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN s.c_actual_num ELSE 0 END), 0) AS 机要通信用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN v.c_purchase_price ELSE 0 END), 0) AS 机要通信用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN v.c_car_value ELSE 0 END), 0) AS 机要通信用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 应急保障车_编制数（类型3）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN s.c_num ELSE 0 END), 0) AS 应急保障车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN s.c_actual_num ELSE 0 END), 0) AS 应急保障车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN v.c_purchase_price ELSE 0 END), 0) AS 应急保障车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN v.c_car_value ELSE 0 END), 0) AS 应急保障车_账面净值_万元,\n" +
                "    \n" +
                "    -- 执法执勤用车_编制数（类型7）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN s.c_num ELSE 0 END), 0) AS 执法执勤用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN s.c_actual_num ELSE 0 END), 0) AS 执法执勤用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN v.c_purchase_price ELSE 0 END), 0) AS 执法执勤用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN v.c_car_value ELSE 0 END), 0) AS 执法执勤用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 特种专业技术用车_编制数（类型8）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN s.c_num ELSE 0 END), 0) AS 特种专业技术用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN s.c_actual_num ELSE 0 END), 0) AS 特种专业技术用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN v.c_purchase_price ELSE 0 END), 0) AS 特种专业技术用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN v.c_car_value ELSE 0 END), 0) AS 特种专业技术用车_账面净值_万元,\n" +
                "    \n" +
                "    -- 其他公务用车_编制数（类型 NOT IN (2, 3, 7, 8)）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_num ELSE 0 END), 0) AS 其他公务用车_编制数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN s.c_actual_num ELSE 0 END), 0) AS 其他公务用车_实有数,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_purchase_price ELSE 0 END), 0) AS 其他公务用车_购车价格_万元,\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type NOT IN (2, 3, 7, 8) THEN v.c_car_value ELSE 0 END), 0) AS 其他公务用车_账面净值_万元\n" +
                "FROM t_vehicle AS v \n" +
                "LEFT JOIN t_vehicle_unit_rank_standard AS s \n" +
                "    ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                "     left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "  and  v.isdeleted = 0 \n" +
                "  AND v.createdon < '2026-01-01'  ";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql7 + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql7 + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }


    /**
     * 处理党政机关公务用车划分级汇总
     */
    public Map<String, Object> listGovCarSummary(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object unitidObj = params.get("unitid");
        String unitid = unitidObj != null ? unitidObj.toString() : null;
        // 处理用户ID
        String unitSql = "";
        if (unitid != null && !unitid.isEmpty()) {
            unitSql = " AND u.unitid = '" + unitid + "'";
        }
        String sql = "SELECT \n" +
                "    u.c_unit_name AS \"统计项目\",\n" +
                "    COUNT(DISTINCT c.unitid) AS \"单位数量\", -- 子单位数量，可根据实际需求调整\n" +
                "    MAX(i.\"label\") AS \"单位层级\", -- 单位层级\n" +
                "    -- 合计编制数：关联编制表，按单位+类型聚合取编制数\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN s.c_num \n" +
                "                      WHEN v.c_rank_type = 3 THEN s.c_num \n" +
                "                      WHEN v.c_rank_type = 7 THEN s.c_num \n" +
                "                      WHEN v.c_rank_type = 8 THEN s.c_num \n" +
                "                      WHEN v.c_rank_type NOT IN (2,3,7,8) THEN s.c_num \n" +
                "                      ELSE 0 \n" +
                "                 END), 0) AS \"合计_编制数\",\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN c_actual_num \n" +
                "                      WHEN v.c_rank_type = 3 THEN c_actual_num \n" +
                "                      WHEN v.c_rank_type = 7 THEN c_actual_num \n" +
                "                      WHEN v.c_rank_type = 8 THEN c_actual_num \n" +
                "                      WHEN v.c_rank_type NOT IN (2,3,7,8) THEN c_actual_num \n" +
                "                      ELSE 0 \n" +
                "                 END), 0) AS \"合计_实有数\",\n" +
                "    -- 机要通信用车\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 2 THEN s.c_num ELSE 0 END), 0) AS \"机要通信用车_编制数\",\n" +
                "    COALESCE(sum( CASE WHEN v.c_rank_type = 2 THEN c_actual_num ELSE 0 END),0) AS \"机要通信用车_实有数\",\n" +
                "    -- 应急保障用车（同理，替换类型判断）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 3 THEN s.c_num ELSE 0 END), 0) AS \"应急保障用车_编制数\",\n" +
                "    COALESCE(sum( CASE WHEN v.c_rank_type = 3 THEN c_actual_num ELSE 0 END),0) AS \"应急保障用车_实有数\",\n" +
                "    -- 执法执勤用车（按需扩展更多类型）\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 7 THEN s.c_num ELSE 0 END), 0) AS \"执法执勤用车_编制数\",\n" +
                "    COALESCE(sum( CASE WHEN v.c_rank_type = 7 THEN c_actual_num ELSE 0 END),0) AS \"执法执勤用车_实有数\",\n" +
                "    COALESCE(SUM(CASE WHEN v.c_rank_type = 8 THEN s.c_num ELSE 0 END), 0) AS \"特种专业技术用车_编制数\",\n" +
                "    COALESCE(sum( CASE WHEN v.c_rank_type = 8 THEN c_actual_num ELSE 0 END),0) AS \"特种专业技术用车_实有数\",\n" +
                "     COALESCE(SUM(CASE WHEN v.c_rank_type not in (2,3,7,8) THEN s.c_num ELSE 0 END), 0) AS \"其他公务用车_编制数\",\n" +
                "    COALESCE(sum( CASE WHEN v.c_rank_type not in (2,3,7,8) THEN c_actual_num ELSE 0 END),0) AS \"其他公务用车_实有数\",\n" +
                "    -- 其他字段保持原有逻辑（可按需调整）\n" +
                "    COALESCE(SUM(DISTINCT v.c_purchase_price), 0) AS \"购车价格\",\n" +
                "    COALESCE(SUM(DISTINCT v.c_car_value), 0) AS \"账面净值（万元）\",\n" +
                "    COALESCE(SUM(d.dispatch_count), 0) AS \"当年出车次数（次）\",\n" +
                "    COALESCE(SUM(m.total_mileage), 0) AS \"累计行驶里程（万公里）\", \n" +
                "    COALESCE(SUM(y.current_year_mileage), 0) AS \"当年行驶里程（万公里）\", \n" +
                "    COALESCE(SUM(v.c_car_value), 0) AS \"账面净值（万元）\",\n" +
                "    COALESCE(SUM(f.total_cost), 0) AS \"当年运行费用总额（万元）\"\n" +
                "FROM \n" +
                "    t_unit u\n" +
                "INNER JOIN \n" +
                "    t_unit c ON c.c_parent_id = u.unitid\n" +
                "LEFT JOIN \n" +
                "    t_vehicle v ON v.c_unit_id = u.unitid\n" +
                "LEFT JOIN  \n" +
                "    t_option_item i ON u.c_level = i.value AND i.entityname = 'Unit' AND i.fieldname = 'level'\n" +
                "LEFT JOIN  \n" +
                "    t_option_item oi ON v.c_rank_type = oi.value AND oi.entityname = 'Unit_rank_standard' AND oi.fieldname = 'vehicle_type'\n" +
                "LEFT JOIN \n" +
                "    t_unit_rank_standard_main sm ON v.c_rank_standard_id = sm.unit_rank_standard_mainid\n" +
                "    left join t_vehicle_unit_rank_standard as s on s.c_unit_id=c.unitid\n" +
                "-- 原有子查询保持\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        COUNT(*) AS dispatch_count\n" +
                "    FROM \n" +
                "        t_vehicle_dispatch_roll_out\n" +
                "    WHERE \n" +
                "        EXTRACT(YEAR FROM c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        c_vehicle_id\n" +
                ") d ON v.vehicleid = d.c_vehicle_id\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        SUM(c_end_mileage + c_start_mileage) AS total_mileage \n" +
                "    FROM \n" +
                "        t_vehicle_dispatch_roll_out\n" +
                "    GROUP BY \n" +
                "        c_vehicle_id\n" +
                ") m ON v.vehicleid = m.c_vehicle_id\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        SUM(c_total_cost) AS total_cost  \n" +
                "    FROM \n" +
                "        t_vehicle_dispatch_roll_out\n" +
                "    GROUP BY \n" +
                "        c_vehicle_id\n" +
                ") f ON v.vehicleid = f.c_vehicle_id\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        c_vehicle_id,\n" +
                "        SUM(c_end_mileage + c_start_mileage) AS current_year_mileage  \n" +
                "    FROM \n" +
                "        t_vehicle_dispatch_roll_out\n" +
                "    WHERE \n" +
                "        EXTRACT(YEAR FROM c_departure_time) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        c_vehicle_id\n" +
                ") y ON v.vehicleid = y.c_vehicle_id\n" +
                "WHERE 1=1\n" +
                unitSql + " " +
                "   and u.c_parent_id IS NULL AND u.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    u.unitid, u.c_unit_name, u.c_level, sm.c_people_num, sm.c_unique_id\n" +
                "ORDER BY \n" +
                "    u.c_unit_name";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 超出规定标准配备车辆情况统计
     *
     * @param params
     * @return
     */
    public Map<String, Object> getOverVehicle(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object unitidObj = params.get("unitid");
        String unitSql = "";
        if (unitidObj != null && !unitidObj.toString().isEmpty()) {
            unitSql = "AND u.unitid = '" + unitidObj.toString() + "'";
        }
        //over_count可能为负数（当实际数量 < 标准数量时）。需改为：若实际数量 ≤ 标准数量，
        // over_count取 0；仅当实际数量 > 标准数量时，取 “实际 - 标准” 的差值
        String sql = "SELECT \n" +
                "    '全年超出规定标准配备车辆总数' AS \"统计项目\",\n" +
                "    '全年超出规定标准配备车辆总数' AS \"统计子项目\",\n" +

                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 THEN sub_query.over_count ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 THEN sub_query.over_count ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 THEN sub_query.over_count ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 THEN sub_query.over_count ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) THEN sub_query.over_count ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    -- 各类型列保持不变\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 THEN sub_query.over_count ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 THEN sub_query.over_count ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 THEN sub_query.over_count ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 THEN sub_query.over_count ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) THEN sub_query.over_count ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +

                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        MAX(vur.c_num) AS standard_count,\n" +
                "         GREATEST(MAX(c_actual_num) - MAX(vur.c_num), 0) AS over_count\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "    and    v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid\n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "    '其中：配备越野车总数' AS \"统计项目\",\n" +
                "     '其中：配备越野车总数' AS \"统计子项目\",\n" +

                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) and sub_query.c_car_type=3 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +

                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) and sub_query.c_car_type=3  THEN sub_query.actual_count ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +

                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type \n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "   and     v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid,v.c_car_type \n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "   '越野车配备单位情况' AS \"统计项目\",\n" +
                "    '部门本级' AS \"统计子项目\",\n" +

                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 and sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) and sub_query.c_car_type=3 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +

                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 and sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) and sub_query.c_car_type=3  THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +

                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        and u.c_parent_id is null\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid,v.c_car_type \n" +
                ") AS sub_query\n" +
                "\n" +
                "UNION ALL\n" +
                "SELECT \n" +
                "    '越野车配备单位情况' AS \"统计项目\",\n" +
                "    '二级单位' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "   and     v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND u.c_parent_id IN (SELECT unitid FROM t_unit WHERE c_parent_id IS NULL)  -- 二级单位条件\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid, v.c_car_type \n" +
                ") AS sub_query\n" +
                "\n" +
                "UNION ALL\n" +
                "SELECT \n" +
                "     '越野车配备单位情况' AS \"统计项目\",\n" +
                "    '三级单位' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND u.c_parent_id IN (\n" +
                "            SELECT unitid \n" +
                "            FROM t_unit \n" +
                "            WHERE c_parent_id IN (SELECT unitid FROM t_unit WHERE c_parent_id IS NULL)\n" +
                "        )  -- 三级单位条件\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid, v.c_car_type \n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "    '越野车排气量情况' AS \"统计项目\",\n" +
                "    '1.8L/T（含）以下' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=3 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type,\n" +
                "        v.c_emission_standards\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid, v.c_car_type,v.c_emission_standards\n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "    '越野车排气量情况' AS \"统计项目\",\n" +
                "    '1.8-3.0L/T（含）' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=6 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type,\n" +
                "        v.c_emission_standards\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid, v.c_car_type,v.c_emission_standards\n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "     '越野车排气量情况' AS \"统计项目\",\n" +
                "    '3.0-4.0L/T（含）' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=4 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type,\n" +
                "        v.c_emission_standards\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "   and     v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid, v.c_car_type,v.c_emission_standards\n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "     '越野车排气量情况' AS \"统计项目\",\n" +
                "    '4.0L/T以上' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type=3 and sub_query.c_emission_standards=2 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        COUNT(v.vehicleid) AS actual_count,\n" +
                "        v.c_car_type,\n" +
                "        v.c_emission_standards\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1 \n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                "    GROUP BY \n" +
                "        v.c_rank_type, u.unitid, v.c_car_type,v.c_emission_standards\n" +
                ") AS sub_query\n" +
                "union all\n" +
                "SELECT \n" +
                "   '越野车价格情况' AS \"统计项目\",\n" +
                "    '18万元以内' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price < 180000 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        v.c_car_type,\n" +
                "        c_purchase_price\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                ") AS sub_query\n" +
                "\n" +
                "UNION ALL\n" +

                "SELECT \n" +
                "    '越野车价格情况' AS \"统计项目\",\n" +
                "    '18-25万元（含）' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +

                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 180000 AND 250000 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        v.c_car_type,\n" +
                "        c_purchase_price\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                ") AS sub_query\n" +
                "\n" +
                "UNION ALL\n" +

                "SELECT \n" +
                "    '越野车价格情况' AS \"统计项目\",\n" +
                "    '25-45万元（含）' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price BETWEEN 250000 AND 450000 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        v.c_car_type,\n" +
                "        v.c_purchase_price\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "   and     v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                ") AS sub_query\n" +
                "\n" +
                "UNION ALL\n" +
                "\n" +
                "SELECT \n" +
                "     '越野车价格情况' AS \"统计项目\",\n" +
                "    '45万元以上' AS \"统计子项目\",\n" +
                "    COALESCE(\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END) +\n" +
                "        SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END),\n" +
                "        0\n" +
                "    ) AS \"合计\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 2 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END), 0) AS \"机要通信用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 3 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END), 0) AS \"应急保障用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 7 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END), 0) AS \"执法执勤用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type = 8 AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END), 0) AS \"特种专业技术用车\",\n" +
                "    COALESCE(SUM(CASE WHEN sub_query.c_rank_type NOT IN (2, 3, 7, 8) AND sub_query.c_car_type = 3 AND sub_query.c_purchase_price >= 450000 THEN 1 ELSE 0 END), 0) AS \"其他公务用车\"\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        v.c_rank_type,\n" +
                "        u.unitid,\n" +
                "        v.c_car_type,\n" +
                "        v.c_purchase_price\n" +
                "    FROM \n" +
                "        t_vehicle v\n" +
                "        JOIN t_unit u ON v.c_unit_id = u.unitid\n" +
                "        JOIN t_vehicle_unit_rank_standard vur \n" +
                "            ON u.unitid = vur.c_unit_id \n" +
                "            AND v.c_rank_type = vur.c_rank_type\n" +
                "    WHERE 1=1\n" +
                unitSql + " " +
                "  and      v.isdeleted = 0\n" +
                "        AND vur.isdeleted = 0\n" +
                "        AND EXTRACT(YEAR FROM v.createdon) = EXTRACT(YEAR FROM CURRENT_DATE)\n" +
                ") AS sub_query";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 监督检查工作情况
     */
    public Map<String, Object> getCheckWork(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object unitidObj = params.get("unitid");
        String unitSql = "";
        if (unitidObj != null && !unitidObj.toString().isEmpty()) {
            unitSql = "AND u.unitid = '" + unitidObj.toString() + "'";
        }
        String sql =
                "SELECT '查处问题数' AS 统计项目,\n" +
                        "'总计' AS 统计子项目,\n" +
                        "       (COALESCE(total, 0) + COALESCE(total1, 0)) AS 合计,\n" +
                        "       (COALESCE(jiyao, 0) + COALESCE(jiyao1, 0)) AS 机要通信用车,\n" +
                        "       (COALESCE(yingji, 0) + COALESCE(yingji1, 0)) AS 应急保障用车,\n" +
                        "       (COALESCE(zhifa, 0) + COALESCE(zhifa1, 0)) AS 执法执勤用车,\n" +
                        "       (COALESCE(tezhong, 0) + COALESCE(tezhong1, 0)) AS 特种专业技术用车,\n" +
                        "       (COALESCE(qita, 0) + COALESCE(qita1, 0)) AS 其他公务用车\n" +
                        "FROM (\n" +

                        "    SELECT \n" +
                        "        SUM(CASE WHEN s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS total,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 2 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS jiyao,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 3 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS yingji,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 7 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS zhifa,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 8 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS tezhong,\n" +
                        "        SUM(CASE WHEN v.c_rank_type NOT IN (2,3,7,8) AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS qita\n" +
                        "    FROM \n" +
                        "        t_vehicle AS v\n" +
                        "    LEFT JOIN \n" +
                        "        t_unit AS u ON v.c_unit_id = u.unitid\n" +
                        "    LEFT JOIN \n" +
                        "        t_vehicle_unit_rank_standard AS s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                        "    WHERE 1=1 \n" +
                        unitSql + " " +
                        "   and     v.isdeleted = 0\n" +
                        "        AND s.c_num IS NOT NULL\n" +
                        ") AS 超编制统计,\n" +
                        "(\n" +

                        "    SELECT \n" +
                        "        SUM(CASE WHEN s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS total1,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 2 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS jiyao1,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 3 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS yingji1,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 7 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS zhifa1,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 8 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS tezhong1,\n" +
                        "        SUM(CASE WHEN v.c_rank_type NOT IN (2,3,7,8) AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS qita1\n" +
                        "    FROM \n" +
                        "        t_vehicle AS v\n" +
                        "    LEFT JOIN \n" +
                        "        t_unit AS u ON v.c_unit_id = u.unitid\n" +
                        "    LEFT JOIN \n" +
                        "        t_vehicle_unit_rank_standard AS s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                        "    WHERE 1=1\n" +
                        unitSql + " " +
                        "   and  v.isdeleted = 0\n" +
                        ") AS 超标准统计\n" +
                        "\n" +
                        "UNION ALL\n" +
                        "\n" +

                        "SELECT '查处问题数' AS 统计项目,\n" +
                        "'超编制配备车辆' AS 统计子项目,\n" +
                        "       超编合计, 超编_机要, 超编_应急, 超编_执法, 超编_特种, 超编_其他\n" +
                        "FROM (\n" +
                        "    SELECT \n" +
                        "        SUM(CASE WHEN s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超编合计,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 2 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超编_机要,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 3 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超编_应急,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 7 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超编_执法,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 8 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超编_特种,\n" +
                        "        SUM(CASE WHEN v.c_rank_type NOT IN (2,3,7,8) AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超编_其他\n" +
                        "    FROM \n" +
                        "        t_vehicle AS v\n" +
                        "    LEFT JOIN \n" +
                        "        t_unit AS u ON v.c_unit_id = u.unitid\n" +
                        "    LEFT JOIN \n" +
                        "        t_vehicle_unit_rank_standard AS s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                        "    WHERE 1=1\n" +
                        unitSql + " " +
                        "  and   v.isdeleted = 0\n" +
                        ") AS 超编制明细\n" +
                        "\n" +
                        "UNION ALL\n" +

                        "SELECT '查处问题数' AS 统计项目,\n" +
                        "'超标准配备车辆' AS 统计子项目,\n" +
                        "       超标合计, 超标_机要, 超标_应急, 超标_执法, 超标_特种, 超标_其他\n" +
                        "FROM (\n" +
                        "    SELECT \n" +
                        "        SUM(CASE WHEN s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超标合计,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 2 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超标_机要,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 3 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超标_应急,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 7 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超标_执法,\n" +
                        "        SUM(CASE WHEN v.c_rank_type = 8 AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超标_特种,\n" +
                        "        SUM(CASE WHEN v.c_rank_type NOT IN (2,3,7,8) AND s.c_actual_num > s.c_num THEN s.c_actual_num - s.c_num ELSE 0 END) AS 超标_其他\n" +
                        "    FROM \n" +
                        "        t_vehicle AS v\n" +
                        "    LEFT JOIN \n" +
                        "        t_unit AS u ON v.c_unit_id = u.unitid\n" +
                        "    LEFT JOIN \n" +
                        "        t_vehicle_unit_rank_standard AS s ON v.c_rank_standard_id = s.vehicle_unit_rank_standardid\n" +
                        "    WHERE 1=1\n" +
                        unitSql + " " +
                        "   and  v.isdeleted = 0\n" +
                        ") AS 超标准明细 ";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 统计司机某时间段内的工作时长、公里数、违章、维修情况
     *
     * @param params
     * @return
     */
    public Map<String, Object> getDriverCheck(Map<String, Object> params) {

        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;

        Object driveridObj = params.get("driverid");
        String driverSql = "";
        if (driveridObj != null && !driveridObj.toString().isEmpty()) {
            driverSql = "AND d.vehicle_driverid = '" + driveridObj.toString() + "'";
        }
        // 提取开始日期和结束日期
        Object startDateObj = params.get("startDate");
        String startDate = startDateObj != null ? startDateObj.toString() : null;
        Object endDateObj = params.get("endDate");
        String endDate = endDateObj != null ? endDateObj.toString() : null;
        String monthSql = "";
        if (startDate != null && !startDate.isEmpty()) {

            monthSql += " AND  TO_CHAR(o.c_departure_time, 'YYYY-MM') >= '" + startDate + "'";
        }
        if (endDate != null && !endDate.isEmpty()) {

            monthSql += " AND TO_CHAR(o.c_return_time, 'YYYY-MM') <= '" + endDate + "'";
        }
        String sql = "SELECT \n" +
                "    d.vehicle_driverid,\n" +
                "    d.c_driver_name,\n" +
                "    SUM(\n" +
                "        EXTRACT(EPOCH FROM (\n" +
                "            LEAST(\n" +
                "                o.c_return_time, \n" +
                "                date_trunc('month', CURRENT_DATE) + INTERVAL '1 month' - INTERVAL '1 second'\n" +
                "            ) - \n" +
                "            GREATEST(\n" +
                "                o.c_departure_time, \n" +
                "                date_trunc('month', CURRENT_DATE)\n" +
                "            )\n" +
                "        ) / 3600\n" +
                "    )) AS work_hours,\n" +
                "    SUM(\n" +
                "        (o.c_end_mileage - o.c_start_mileage)  \n" +
                "    ) AS total_kilometers,\n" +
                "    COUNT(DISTINCT r.vehicle_other_recordid) AS violation_count,\n" +
                "    COUNT(DISTINCT m.vehicle_maintenance_recordsid) AS maintenance_count\n" +
                "FROM \n" +
                "    t_vehicle_driver AS d \n" +
                "INNER JOIN t_vehicle_dispatch_roll_out AS o \n" +
                "    ON o.c_driver_id = d.vehicle_driverid\n" +
                "    inner join t_vehicle_other_record as r\n" +
                "    on o.c_vehicle_other_record=r.vehicle_other_recordid\n" +
                "    inner join t_vehicle_maintenance_records as m \n" +
                "    on m.c_vehicle_id=o.c_vehicle_id\n" +
                "WHERE 1=1\n" +
                driverSql + " " + monthSql + " " +
                " and o.isdeleted = 0 \n" +
                "    AND d.isdeleted = 0\n" +
                "     AND r.c_record_type = 5\n" +
                "    AND o.c_return_time IS NOT NULL\n" +
                "    AND o.c_departure_time <= (date_trunc('month', CURRENT_DATE) + INTERVAL '1 month' - INTERVAL '1 second')\n" +
                "    AND o.c_return_time >= date_trunc('month', CURRENT_DATE)\n" +
                "    AND o.c_end_mileage >= o.c_start_mileage  " +
                "GROUP BY d.vehicle_driverid,d.c_driver_name";

        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 查询车辆最后一次出车登记
     * @param params
     * @return
     */
    public Map<String,Object> getRollForm(Map<String, Object> params){
        Object vehicleDispatchFormObj = params.get("vehicle_dispatch_formId");
        Object vehicleIdObj = params.get("vehicle_id");
        String vehicleDispatchFormId = null;
        if (vehicleDispatchFormObj instanceof String) {
            vehicleDispatchFormId = (String) vehicleDispatchFormObj;
        } else if (vehicleDispatchFormObj instanceof Map) {
            // 如果参数是 Map 类型，从中提取 ID
            Map<String, Object> formMap = (Map<String, Object>) vehicleDispatchFormObj;
            Object idObj = formMap.get("id");
            if (idObj instanceof String) {
                vehicleDispatchFormId = (String) idObj;
            } else if (idObj != null) {
                vehicleDispatchFormId = idObj.toString();
            }
        } else if (vehicleDispatchFormObj != null) {
            vehicleDispatchFormId = vehicleDispatchFormObj.toString();
        }

        // 验证并转换 driverId
        String vehicleId = null;
        if (vehicleIdObj instanceof String) {
            vehicleId = (String) vehicleIdObj;
        } else if (vehicleIdObj instanceof Map) {
            // 如果参数是 Map 类型，从中提取 ID
            Map<String, Object> driverMap = (Map<String, Object>) vehicleIdObj;
            Object idObj = driverMap.get("id");
            if (idObj instanceof String) {
                vehicleId = (String) idObj;
            } else if (idObj != null) {
                vehicleId = idObj.toString();
            }
        } else if (vehicleIdObj != null) {
            vehicleId = vehicleIdObj.toString();
        }
        List<EntityRecord> records = crudService.queryListRecord("Vehicle_dispatch_roll_out", String.format("vehicle_id='%s' and form='%s' ", vehicleId,vehicleDispatchFormId),null,"departure_time desc",null);
        if(records==null || records.isEmpty()){
            Map<String, Object> result = new HashMap<>();
            result.put("end_mileage", null);
            result.put("beudou_end_mileage",null);
            return result;
        }
        EntityRecord entityRecord = records.get(0);
        Object fieldValue =entityRecord.getFieldValue("end_mileage");
        Object beudoumileage = entityRecord.getFieldValue("beudou_end_mileage");
        BigDecimal endMileage = null;
        BigDecimal beidouEndMileage = null;


        if (fieldValue instanceof BigDecimal) {
            endMileage = (BigDecimal) fieldValue;
        } else if (fieldValue != null) {
            // 处理非 BigDecimal 类型的情况（如 String、Integer 等）
            try {
                endMileage = new BigDecimal(fieldValue.toString());
            } catch (NumberFormatException e) {
                // 记录日志或处理异常
                System.err.println("字段值无法转换为 BigDecimal: " + fieldValue);
            }
        }
        if (beudoumileage instanceof BigDecimal) {
            beidouEndMileage = (BigDecimal) beudoumileage;
        } else if (beudoumileage != null) {
            // 处理非 BigDecimal 类型的情况（如 String、Integer 等）
            try {
                beidouEndMileage = new BigDecimal(beudoumileage.toString());
            } catch (NumberFormatException e) {
                // 记录日志或处理异常
                System.err.println("字段值无法转换为 BigDecimal: " + beudoumileage);
            }
        }

        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("end_mileage",endMileage);
        hashMap.put("beudou_end_mileage",beidouEndMileage);
        return hashMap;
    }

    /**
     * 油耗统计
     */
    public Map<String,Object> refuelstatic(Map<String, Object> params){
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object vehicleidObj = params.get("vehicleid");
        String vehicleSql = "";
        if (vehicleidObj != null && !vehicleidObj.toString().isEmpty()) {
            vehicleSql = "AND v.vehicleid = '" + vehicleidObj.toString() + "'";
        }
        String sql="select  distinct v.vehicleid,u.c_unit_name as \"单位\",v.c_model as \"品牌型号\",v.c_car_number as \"车牌号\",i.\"label\" as \"颜色\",\n" +
                "v.c_vin_number as \"车架号\",v.c_purchase_price as \"购车价格\",\n" +
                "v.c_purchase_date as \"购置时间\",type.\"label\"  as \"车辆类型\",fuel.\"label\"  as \"燃料种类\",v.c_car_standardfuel as \"标准油耗(L/100km)\",\n" +
                "       ROUND(\n" +
                "        CASE \n" +
                "            WHEN COALESCE(SUM(CASE WHEN o.c_end_mileage > o.c_start_mileage \n" +
                "                                THEN o.c_end_mileage - o.c_start_mileage \n" +
                "                                ELSE 0 END), 0) = 0 THEN 0\n" +
                "            ELSE COALESCE(SUM(r.c_refuel_liters), 0) / \n" +
                "                 NULLIF(SUM(CASE WHEN o.c_end_mileage > o.c_start_mileage \n" +
                "                              THEN o.c_end_mileage - o.c_start_mileage \n" +
                "                              ELSE 0 END), 0) * 100 \n" +
                "        END, \n" +
                "        2\n" +
                "    ) AS \"实际油耗(L/100km)\"\n" +
                "from t_vehicle as v left join t_unit as u on v.c_unit_id=u.unitid\n" +
                "left join t_option_item as i on i.value =v.c_color and i.entityname ='Vehicle' and i.fieldname ='color'\n" +
                "left join t_option_item as type on type.value =v.c_color and type.entityname ='Vehicle' and type.fieldname ='car_type'\n" +
                "left join t_option_item as fuel on fuel.value =v.c_color and fuel.entityname ='Vehicle' and type.fieldname ='fuel_type'\n" +
                "left join t_vehicle_refuel_record as r on r.c_vehicle_id=v.vehicleid\n" +
                "left join t_vehicle_dispatch_roll_out as o on o.c_vehicle_id =v.vehicleid\n" +
                "where  1=1 " +
                vehicleSql + " " +
                "and v.isdeleted=0 and u.isdeleted=0\n" +
                "group by\n" +
                "v.vehicleid,u.c_unit_name,v.c_model,v.c_car_number, i.\"label\",v.c_vin_number,v.c_purchase_price,\n" +
                "v.c_purchase_date , type.\"label\",fuel.\"label\",v.c_car_standardfuel";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 保险统计
     */
    public Map<String,Object> insurancestatic(Map<String, Object> params){
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object vehicleidObj = params.get("vehicleid");
        String vehicleSql = "";
        if (vehicleidObj != null && !vehicleidObj.toString().isEmpty()) {
            vehicleSql = "AND p.c_vehicle_id = '" + vehicleidObj.toString() + "'";
        }
        String sql="  select  p.insurance_policyid ,p.c_product_name,p.c_policy_number,p.c_price,\n" +
                "   MAX(v.c_car_number),MAX(c.c_company_name) as name ,\n" +
                "   p.c_start_date,p.c_end_date\n" +
                "   from t_insurance_policy as p \n" +
                "                left join t_vehicle as v on p.c_vehicle_id =v.vehicleid\n" +
                "              \n" +
                "                left join t_insurance_company as c on p.c_insurance_company=c.insurance_companyid\n" +
                "where  1=1 " +
                vehicleSql + " " +
                "and p.isdeleted=0 and v.isdeleted=0 " +
                " group by p.insurance_policyid,p.c_product_name,p.c_policy_number,p.c_price,p.c_start_date,p.c_end_date ";
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        // 查询总记录数
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = Integer.parseInt(countList.get(0).get("total").toString());
        result.put("total", total);
        // 分页查询数据（在主查询后添加 LIMIT 和 OFFSET）
        String pageSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);
        result.put("mapList", mapList);
        return result;
    }

    /**
     * 维保站点黑名单修改状态
     */
    public Map<String,Object> updateVehicleBlacklist(Map<String, Object> params){
        Map<String, Object> result = new HashMap<>();
        String vehicleStationId = (String)params.get("vehicle_stationId");
        // 获取Object类型的参数
        Object isblacklistObj = params.get("isblacklist");
        Integer isblacklist = null;

        // 安全转换为Integer
        if (isblacklistObj != null) {
            if (isblacklistObj instanceof Number) {
                isblacklist = ((Number) isblacklistObj).intValue();
            }
            else if (isblacklistObj instanceof String) {
                isblacklist = Integer.parseInt((String) isblacklistObj);
            }
        } else {
            result.put("code", 400);
            result.put("message", "缺少参数");
            return result;
        }
        List<EntityRecord> records = crudService.queryListRecord("Vehicle_station", String.format("vehicle_stationId='%s' ", vehicleStationId), null, null, null);
        for (EntityRecord record : records) {
            record.setFieldValue("isblacklist",isblacklist);
            Boolean b = crudService.updateRecord(record);
            if (b) {
                result.put("code", 200);
                result.put("message", isblacklist == 1 ? "加入黑名单成功" : "移除黑名单成功");
            } else {
                result.put("code", 500);
                result.put("message", "数据库更新失败");
            }
        }
        return result;
    }

    /**
     * 保险公司黑名单修改状态
     */
    public Map<String,Object> updateInsuranceBlacklist(Map<String, Object> params){
        Map<String, Object> result = new HashMap<>();
        String vehicleStationId = (String)params.get("insurance_companyId");
        // 获取Object类型的参数
        Object isblacklistObj = params.get("isblacklist");
        Integer isblacklist = null;

        // 安全转换为Integer
        if (isblacklistObj != null) {
            if (isblacklistObj instanceof Number) {
                isblacklist = ((Number) isblacklistObj).intValue();
            }
            else if (isblacklistObj instanceof String) {
                isblacklist = Integer.parseInt((String) isblacklistObj);
            }
        } else {
            result.put("code", 400);
            result.put("message", "缺少参数");
            return result;
        }
        List<EntityRecord> records = crudService.queryListRecord("Insurance_company", String.format("insurance_companyId='%s' ", vehicleStationId), null, null, null);
        for (EntityRecord record : records) {
            record.setFieldValue("isblacklist",isblacklist);
            Boolean b = crudService.updateRecord(record);
            if (b) {
                result.put("code", 200);
                result.put("message", isblacklist == 1 ? "加入黑名单成功" : "移除黑名单成功");
            } else {
                result.put("code", 500);
                result.put("message", "数据库更新失败");
            }
        }
        return result;
    }

    /**
     * 确认收车
     * @param data
     */
    public void confirmFinishDriving(Map<String, Object> data) {
        System.out.println( data);
    }

    /**
     * 根据车辆获取卡号和站点
     * @param vehicleId 车辆id
     * @return
     */
    public List<Map<String, Object>> getVehicleCardAndSite(String vehicleId) {
        String sql ="select tvsc.vehicle_station_cardid as vehicle_station_cardid,\n" +
                "       tvsc.c_card_number as card_number,\n" +
                "       tvs.c_station_name as station_name,\n" +
                "       tvs.vehicle_stationid as vehicle_stationid,\n" +
                "       tvs.c_gas_station_brand as gas_station_brand,\n" +
                "       tvs.c_location as location\n" +
                "from t_vehicle_station_card tvsc\n" +
                "-- 将tvs.isdeleted=0移至LEFT JOIN的ON子句中，确保主表记录始终保留\n" +
                "left join t_vehicle_station tvs on tvs.vehicle_stationid=tvsc.c_station_id and tvs.isdeleted=0\n" +
                "where tvsc.isdeleted=0  -- 仅保留主表未删除的记录\n" +
                "and tvsc.c_vehicle='%s'";
        return crudService.queryListBySql(String.format(sql,vehicleId));
    }
}


