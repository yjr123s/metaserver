package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DistributionPersonnelService extends BaseService{
    @Autowired
    CrudService crudService;

    public List<Map<String, Object>> queryDetails(Map<String,Object> params) {
        String batchId = (String)params.get("batchId");
        List<String> unitIds = (List<String>) params.get("unitIds");
        // 处理部门ID列表，转换为SQL的IN条件
        String unitIdStr = String.join("','", unitIds);

        String sql="select DISTINCT uu.userName as username,ddd.c_directory_name,bb.c_batch_name,\n" +
                "a.c_apply_num as apply_num,us.c_unit_name,bb.c_max_balance_amount, \n" +
                "c.c_apply_amount as applyamount,s.c_additional_amount,s.c_standard_amount, \n" +
                "a.c_add_num as add_num,a.c_en_num as en_num,a.c_re_num as re_num , \n" +
                "(s.c_additional_amount + s.c_standard_amount - c.c_apply_amount) AS total_amount from t_clothing_distribution_details as a \n" +
                "join t_clothing_distribution_dept as b on a.c_planned_batch_id=b.c_planned_batch_id \n" +
                "join t_clothing_distributionpersonnel as c on c.c_planned_batch_id=b.c_planned_batch_id \n" +
                "AND c.c_user_id = a.c_personal_id \n" +
                "left join t_clothing_user as u on a.c_personal_id=u.clothing_userid \n" +
                "left join t_user_details as d on u.c_user_detail=d.user_detailsid\n" +
                "left join t_user as uu on d.c_user_id =uu.userId \n" +
                "left join t_clothing_category_directory as ddd on a.c_category_id =ddd.clothing_category_directoryid \n" +
                "left join t_clothing_plan_batch as bb on a.c_planned_batch_id=bb.clothing_plan_batchid\n" +
                "left join t_clothing_plan_fund_standards as s on s.c_plan_batch_id=a.c_planned_batch_id \n" +
                "left join t_unit as us on a.c_unit_id =us.unitid \n" +
                "where c.c_planned_batch_id='%s'  and a.isdeleted=0 and c.isdeleted=0 and u.isdeleted=0\n" +
                "and c.c_status_info=2 and c.c_unit_id in ('%s')";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, batchId,unitIdStr));
        return mapList;
    }

    public Map<String,Object> updatePerson(Map<String,Object> params) {
        Map<String, Object> result = new HashMap<>();
        Object batchIdObj = params.get("batchId");
        String batchId = batchIdObj != null ? batchIdObj.toString() : null;
        List<String> unitIds = new ArrayList<>();
        Object unitIdsObj = params.get("deptIds");
        if (unitIdsObj instanceof List<?>) {
            // 遍历列表，转换为String类型
            for (Object item : (List<?>) unitIdsObj) {
                if (item != null) {
                    unitIds.add(item.toString()); // 转换为字符串ID
                }
            }
        }
        for (String unitId : unitIds) {
            String sql = "select * from t_clothing_distributionpersonnel where c_planned_batch_id= '%s' " +
                    "and isdeleted=0 and c_unit_id in ('%s')";
            List<Map<String, Object>> list = crudService.queryListBySql(String.format(sql, batchId, unitId));
            for (Map<String, Object> map : list) {
                String clothingDistributionpersonnelid = (String) map.get("clothing_distributionpersonnelid");
                ID id = new ID(clothingDistributionpersonnelid);
                String unitid = (String) map.get("c_unit_id");
                EntityRecord entityRecord = crudService.queryById(id);
                Object status_infoObj = entityRecord.getFieldValue("status_info");
                String status_info = status_infoObj != null ? status_infoObj.toString() : "";
                if ("2".equals(status_info.toString())) {
                    entityRecord.setFieldValue("status_info", 3);
                    crudService.updateRecord(entityRecord);
                }
                String filter = String.format(" planned_batch_id='%s' and unit_id='%s'", batchId, unitid);
                List<EntityRecord> records = crudService.queryListRecord("Clothing_distribution_details", filter, null, null, null);
                for (EntityRecord record : records) {
                    Object fieldValue = record.getFieldValue("status_info");
                    String statusinfo = fieldValue != null ? fieldValue.toString() : "";
                    if ("2".equals(statusinfo)) {
                        record.setFieldValue("status_info", 3);
                        crudService.updateRecord(record);
                    }
                }
            }
        }
        result.put("code", 200);
        result.put("message", "核对状态更新成功");
        return result;
    }

        /*String clothingDistributionpersonnelid =(String) list.get(0).get("clothing_distributionpersonnelid");
        ID id = new ID(clothingDistributionpersonnelid);
        EntityRecord entityRecord = crudService.queryById(id);
        Object status_infoObj = entityRecord.getFieldValue("status_info");
        String status_info = status_infoObj != null ? status_infoObj.toString() : "";
        if("2".equals(status_info.toString())){
            entityRecord.setFieldValue("status_info",3);
            crudService.updateRecord(entityRecord);
            }
        String userid = (String)list.get(0).get("c_user_id");
        String filter=String.format(" planned_batch_id='%s' and personal_id='%s'",batchId,userid);
        List<EntityRecord> records = crudService.queryListRecord("Clothing_distribution_details", filter, null, null, null);
        for (EntityRecord record : records) {
            Object fieldValue = record.getFieldValue("status_info");
            String statusinfo = fieldValue != null ? fieldValue.toString() : "";
            if("2".equals(statusinfo)){
                record.setFieldValue("status_info",3);
                crudService.updateRecord(record);
            }
        }
        result.put("code", 200);
        result.put("message", "核对状态更新成功");
        return result;*/


    public List<Map<String,Object>> getTreeList(String batchId){
        String sql="select * from t_clothing_distribution_dept as u left join t_unit as de on u.c_unit_id=de.unitid\n" +
                "left join t_clothing_plan_batch as b on b.clothing_plan_batchid = u.c_planned_batch_id\n" +
                "where u.isdeleted = 0 and b.isdeleted = 0\n" +
                "and u.c_planned_batch_id='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, batchId));
        return mapList;
    }


    public Map<String,Object> updatePersonStatus(Map<String,Object> params) {
        Map<String, Object> result = new HashMap<>();
        List<String> invalidDepts = new ArrayList<>(); // 存储有无效状态人员的部门
        Object batchIdObj = params.get("batchId");
        String batchId = batchIdObj != null ? batchIdObj.toString() : null;
        List<String> unitIds = new ArrayList<>();
        Object unitIdsObj = params.get("deptIds");
        if (unitIdsObj instanceof List<?>) {
            // 遍历列表，转换为String类型
            for (Object item : (List<?>) unitIdsObj) {
                if (item != null) {
                    unitIds.add(item.toString()); // 转换为字符串ID
                }
            }
        }
        // 遍历每个选中的部门
        for (String unitId : unitIds) {
            // 1. 查询该部门、该批次下的所有人员
            String personSql = "select * from t_clothing_distributionpersonnel where c_unit_id in ('%s') and c_planned_batch_id = '%s' ";
            List<Map<String, Object>> personList = crudService.queryListBySql(String.format(personSql,unitId,batchId));
            // 检查是否存在未提交(1)或已提交(2)的人员
            boolean hasInvalidStatus = false;
            for (Map<String, Object> person : personList) {
                Object statusObj = person.get("c_status_info");
                String status = statusObj != null ? statusObj.toString() : "";
                // 若存在未提交(1)或已提交(2)的人员，标记并跳出循环
                if ("1".equals(status) || "2".equals(status)) {
                    hasInvalidStatus = true;
                    break;
                }
            }
            // 如果存在未提交或已提交的人员，跳过当前部门的处理
            if (hasInvalidStatus) {
                invalidDepts.add(unitId); // 记录无效部门
                continue; // 或记录日志，提示该部门存在不可上报的人员
            }
            // 2. 批量更新人员状态（已核对→已上报）
            for (Map<String, Object> person : personList) {
                String personId = (String) person.get("clothing_distributionpersonnelid");
                Object statusObj = person.get("c_status_info"); // 假设字段统一为status_info
                String status = statusObj != null ? statusObj.toString() : "";

                // 仅更新状态为"已核对"（3）的人员
                if ("3".equals(status)) {
                    ID id = new ID(personId);
                    EntityRecord personRecord = crudService.queryById(id);
                    if (personRecord != null) {
                        personRecord.setFieldValue("status_info", 4); // 4代表已上报
                        crudService.updateRecord(personRecord);
                    }

                    // 3. 更新对应明细状态（已核对→已上报）
                    String userId = (String) person.get("c_user_id");
                    String detailFilter = String.format("planned_batch_id = '%s' and personal_id = '%s' and unit_id in ('%s') ",batchId,userId,unitId);
                    List<EntityRecord> detailRecords = crudService.queryListRecord(
                            "Clothing_distribution_details",
                            detailFilter,
                            null, null, null
                    );
                    for (EntityRecord detail : detailRecords) {
                        Object detailStatusObj = detail.getFieldValue("status_info");
                        String detailStatus = detailStatusObj != null ? detailStatusObj.toString() : "";
                        if ("3".equals(detailStatus)) {
                            detail.setFieldValue("status_info", 4);
                            crudService.updateRecord(detail);
                        }
                    }
                }
            }
            //新增：重新查询人员状态，获取最新数据
            String updatedPersonSql = "select * from t_clothing_distributionpersonnel where c_unit_id in ('%s') and c_planned_batch_id = '%s' ";
            List<Map<String, Object>> updatedPersonList = crudService.queryListBySql(String.format(updatedPersonSql, unitId, batchId));
            // 检查该部门该批次下所有人员是否都已上报
            boolean allReported = true;
            for (Map<String, Object> person : updatedPersonList) {
                Object statusObj = person.get("c_status_info");
                String status = statusObj != null ? statusObj.toString() : "";
                if (!"4".equals(status)) { // 存在未上报的人员
                    allReported = false;
                    break;
                }
            }

            //  若所有人员已上报，更新部门状态为已上报
            if (allReported) {
                String deptSql = "select * from t_clothing_distribution_dept where c_unit_id in ('%s') and isdeleted=0 " +
                        "order by createdon desc";
                List<Map<String, Object>> deptList = crudService.queryListBySql(String.format(deptSql, unitId));
                if (!deptList.isEmpty()) {
                    String deptId = (String) deptList.get(0).get("clothing_distribution_deptid");
                    ID deptIdObj = new ID(deptId);
                    EntityRecord deptRecord = crudService.queryById(deptIdObj);
                    if (deptRecord != null) {
                        deptRecord.setFieldValue("status_info", 2); // 2代表部门已上报
                        crudService.updateRecord(deptRecord);
                    }
                }
            }
        }
        //返回结果
        if (!invalidDepts.isEmpty()) {
            result.put("code", 400); // 非200状态码表示存在错误
            result.put("message", "以下部门存在未提交或已提交人员，无法上报");
        } else {
            result.put("code", 200);
            result.put("message", "所有部门上报成功");
        }
        return result;
    }

}
