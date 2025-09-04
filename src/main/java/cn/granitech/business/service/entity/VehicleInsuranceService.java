package cn.granitech.business.service.entity;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * @Description:车辆保险管理
 * @Author: 马鑫琼
 * @Date: 2025/03/23
 * @Version: 1.0
 */
@Service
public class VehicleInsuranceService extends BaseService {

    @Autowired
    CrudService crudService;
    //实体
    public static final String VEHICLE = "Vehicle";
    public static final String INSURANCE_COMPANY = "Insurance_company";//保险公司
    public static final String INSURANCE_POLICY = "Insurance_policy";//保单管理
    public static final String INSURANCE_PAYMENT_RECORD = "Insurance_payment_record";//付款记录
    public static final String INSURANCE_CLAIM_RECORD = "Insurance_claim_record";//理赔记录
    public static final String VEHICLE_INSURANCE_RECORD = "Vehicle_insurance_record";//保险记录

    //字段
    public static final String VEHICLE_ID = "vehicle_id";//车辆id
//    public static final String INSURANCE_POLICY = "insurance_policy";//车辆保险记录关联保单
//    public static final String INSURANCE_COMPANY = "insurance_company";//车辆保险记录关联保险公司
    public static final String INSURANCE_AGENT = "insurance_agent";//车辆保险代理人
    public static final String INSURANCE_AGENT_CODE = "insurance_agent_code";//车辆保险代理人编号
    public static final String INSURANCE_AGENT_PHONE = "insurance_agent_phone";//车辆保险代理人电话
    public static final String INSURANCE_DATE = "insurance_date";//车辆保险投保日期
    public static final String EXPIRY_DATE = "expiry_date";//车辆保险到期日期


    @Transactional
    public Map<String, Object> getInsuranceDetail( ID recordId) {
        //获取保险记录
        Map<String, Object> record = crudService.queryMapById(recordId);
        ID insurance_policy_id = (ID) record.get(INSURANCE_POLICY);
        //获取保单记录
        Map<String, Object> policyRecord = crudService.queryMapById(insurance_policy_id);
        if(ObjectUtil.isNotEmpty(policyRecord)) {
            record.put("product_name",policyRecord.get("product_name"));
            record.put("policy_number",policyRecord.get("policy_number"));
            record.put("product_description",policyRecord.get("product_description"));
            record.put("coverage",policyRecord.get("coverage"));
        }
        System.err.println(record);
        return record;
    }


    public void saveInsurancePolicy(Map<String,Object> data, ID recordId){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // 定义日期时间格式
        EntityRecord insuranceRecord = null;
        if(ObjectUtil.isNotEmpty(recordId)){
            insuranceRecord = crudService.queryById(recordId);
        }else{
            insuranceRecord = newRecord(VEHICLE_INSURANCE_RECORD);
        }
        super.saveOrUpdateRecord(VEHICLE_INSURANCE_RECORD,recordId,data);
        EntityRecord policyRecord = null;
        ID insurance_policy_id = null;
        if(ObjectUtil.isNotEmpty(insuranceRecord.getFieldValue(INSURANCE_POLICY))){
            insurance_policy_id = (ID) insuranceRecord.getFieldValue(INSURANCE_POLICY);
            policyRecord = crudService.queryById(insurance_policy_id);
        }else{
            policyRecord = crudService.newRecord(INSURANCE_POLICY);
            //TODO 其他字段
            policyRecord.setFieldValue("insurance_company",data.get("insurance_company"));
            policyRecord.setFieldValue("price",data.get("cost"));
            policyRecord.setFieldValue("status",1);//1有效 2过期
            policyRecord.setFieldValue("start_date",data.get("insurance_date"));
            policyRecord.setFieldValue("end_date",data.get("expiry_date"));
        }
        policyRecord.setFieldValue("product_name",data.get("product_name"));
        policyRecord.setFieldValue("policy_number",data.get("policy_number"));
        policyRecord.setFieldValue("product_description",data.get("product_description"));
        policyRecord.setFieldValue("coverage",data.get("coverage"));
        super.saveOrUpdateRecord(insurance_policy_id,policyRecord);
    }



}
