package cn.granitech.business.service.entity;

import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.business.service.*;
import cn.granitech.util.person.EarlyWarningHelper;
import cn.granitech.util.person.entity.ComplyWithDataVO;
import cn.granitech.util.person.entity.WarningRule;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.vo.UserInfoVO;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.hash.Hash;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.util.StringUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:体检结果管理
 * @Author: 马鑫琼
 * @Date: 2025/03/06
 * @Version: 1.0
 */
@Service
public class HealthExaminationResultService extends BaseService {

    @Autowired
    CrudService crudService;
    //实体
    public static final String HEALTH_EXAMINATION_BATCH = "Health_examination_batch";//批次
    public static final String HEALTH_EX_BATCH_TARGET = "Health_ex_batch_target";//批次指标
    public static final String HEALTH_EXAMINATION_TARGET = "Health_examination_target";//指标
    public static final String HEALTH_EXAMINATION_TARGET_WARN = "Health_examination_target_warn";//指标预警表
    public static final String HEALTH_EXAMINATION_RESULT = "Health_examination_result";//结果
    public static final String HEALTH_EXAMINATION_RESULT_INFO = "Health_examination_result_info";//结果详细

    //字段
    public static final String MDHEALTH_EXAMINATION_BATCHID = "mdHealth_examination_batchId";//批次指标表关联批次
    public static final String HEALTH_EXAMINATION_TARGETID = "health_examination_targetId";//指标主键
    public static final String MDHEALTH_EXAMINATION_TARGETID = "mdHealth_examination_targetId";//预警关联指标主键

    public static final String HEALTH_EXAMINATION_RESULT_BATCH = "batch_id";//result关联批次
    public static final String USER_ID = "user_id";//结果关联人员
    //info表字段
    public static final String HEALTH_EXAMINATION_RESULT_INFOID = "health_examination_result_infoId";//info主键
    public static final String MDHEALTH_EXAMINATION_RESULTID = "mdHealth_examination_resultId";//info关联结果
    public static final String TARGET_ID = "target_id";//明细关联指标
    public static final String TARGET_ITEM_ID = "target_item_id";//明细关联指标项目
    public static final String TARGET_CODE = "target_code";//明细关联指标code
    public static final String TARGET_ITEM = "target_item";//明细关联指标项目名称
    public static final String TARGET_NAME = "target_name";//明细关联指标名称
    public static final String TARGET_LIMIT = "target_limit";//明细关联指标备注
    public static final String IF_WARN = "if_warn";//明细关联指标是否预警
    public static final String TARGET_DATA = "target_data";//明细关联指标数据
    public static final String WARN_CONTENT = "warn_content";//明细关联指标预警内容
    public static final String WARN_LEVEL = "warn_level";//明细关联指标预警级别
    public static final String WARN_COLOR = "warn_color";//明细关联指标预警颜色


    public Map<String, Object> getByRecordId(ID recordId) {
        //查询记录
        Map<String, Object> record = crudService.queryMapById(recordId);
        return record;
    }

    public List<Map<String, Object>> getByTargetList(ID recordId) {
        //通过结果id查批次和info
        EntityRecord resultRecord = super.queryRecordById(recordId);
        ID batchId = resultRecord.getFieldValue(HEALTH_EXAMINATION_RESULT_BATCH);
        //通过批次查指标，和info中数据
        String targetSql = "select a.health_ex_batch_targetid as health_ex_batch_targetId,a.mdhealth_examination_batchid as mdhealth_examination_batchId,a.c_target_id as target_id,a.c_target_limit as target_limit,b.health_examination_targetid as health_examination_targetId,b.c_target_name as target_name,b.c_target_code as target_code,b.c_unit as unit,b.c_input_method as input_method,b.c_option_content as option_content,b.c_upper_limit as upper_limit,b.c_lower_limit as lower_limit,b.c_sort as sort,b.c_item_id as item_id,b.c_if_focus as if_focus,b.c_remark as remark,d.c_target_data as target_data,d.health_examination_result_infoid,d.mdhealth_examination_resultid \n" +
                "from t_health_ex_batch_target as a join t_health_examination_target as b on a.c_target_id=b.health_examination_targetid \n" +
                "and a.mdhealth_examination_batchid = '%s' and a.isdeleted=0 and b.isdeleted=0 " +
                "left join t_health_examination_result_info as d " +
                "on d.c_target_id=a.c_target_id and d.mdhealth_examination_resultid = '%s' and d.isdeleted=0";
        List<Map<String, Object>> targetRecords = super.queryListBySql(String.format(targetSql, batchId.getId(), recordId.getId()));
        List<Map<String, Object>> targetRecords1 = targetRecords.stream().map(ret -> {
            if (ObjectUtil.isEmpty(ret.get(TARGET_LIMIT))) {
                if (ObjectUtil.isNotEmpty(ret.get("remark"))) {
                    ret.put(TARGET_LIMIT, ret.get("remark"));
                } else {
                    if (ObjectUtil.isNotEmpty(ret.get("input_method")) && ret.get("input_method").toString().equals("2")) {
                        if (ObjectUtil.isNotEmpty(ret.get("lower_limit")) || ObjectUtil.isNotEmpty(ret.get("upper_limit"))) {
                            String limit = (ObjectUtil.isNotEmpty(ret.get("lower_limit")) ? ret.get("lower_limit").toString() : "") + " ~ " + (ObjectUtil.isNotEmpty(ret.get("upper_limit")) ? ret.get("upper_limit").toString() : "");
                            ret.put(TARGET_LIMIT, limit);
                        }
                    }
                }
            }
            return ret;
        }).collect(Collectors.toList());
        //通过批次查info多余的指标，并且删除
       /* List<Map<String, Object>> targetRecords1 = targetRecords.stream().map(ret->{
            String targetId = ret.get(TARGET_ID).toString();
            EntityRecord info = super.queryOneRecord(HEALTH_EXAMINATION_RESULT_INFO,String.format(" "+TARGET_ID+" = '%s' and "+MDHEALTH_EXAMINATION_RESULTID+" = '%s'",targetId,recordId.getId()),null,null);
            ret.put(MDHEALTH_EXAMINATION_RESULTID,recordId);
            ret.put(IF_WARN,false);
            if(ObjectUtil.isNotEmpty(info)){
                ret.put(HEALTH_EXAMINATION_RESULT_INFOID,info.id());
                ret.put(TARGET_DATA,info.getFieldValue(TARGET_DATA));
            }
            //后边不要
            EntityRecord target = super.queryRecordById(targetId);
            Map<String, Object> retMap = null;
            if(ObjectUtil.isNotEmpty(target)){
                if(ObjectUtil.isNotEmpty(info)){
                    retMap = info.getValuesMap();
                }else{
                    retMap = new HashMap<>();
                    retMap.put(MDHEALTH_EXAMINATION_RESULTID,recordId);
                    retMap.put(IF_WARN,false);
                }
                retMap.put(TARGET_ID,targetId);
                retMap.put(TARGET_CODE,ObjectUtil.isNotEmpty(ret.getFieldValue(TARGET_CODE))?ret.getFieldValue(TARGET_CODE):(ObjectUtil.isNotEmpty(target)&&ObjectUtil.isNotEmpty(target.getFieldValue(TARGET_CODE)))?target.getFieldValue(TARGET_CODE):null);
                retMap.put(TARGET_NAME,ObjectUtil.isNotEmpty(ret.getFieldValue(TARGET_NAME))?ret.getFieldValue(TARGET_NAME):(ObjectUtil.isNotEmpty(target)&&ObjectUtil.isNotEmpty(target.getFieldValue(TARGET_NAME)))?target.getFieldValue(TARGET_NAME):null);
                retMap.put(TARGET_ITEM_ID,ObjectUtil.isNotEmpty(ret.getFieldValue(TARGET_ITEM_ID))?ret.getFieldValue(TARGET_ITEM_ID):(ObjectUtil.isNotEmpty(target)&&ObjectUtil.isNotEmpty(target.getFieldValue("item_id")))?target.getFieldValue("item_id"):null);
                if(ObjectUtil.isNotEmpty(ret.getFieldValue(TARGET_ITEM))){
                    retMap.put(TARGET_ITEM,ret.getFieldValue(TARGET_ITEM));
                }else{
                    if(ObjectUtil.isNotEmpty(target)) {
                        EntityRecord item = super.queryRecordById(target.getFieldValue("item_id"));
                        if (ObjectUtil.isNotEmpty(item) && ObjectUtil.isNotEmpty(item.getFieldValue("item_name"))) {
                            retMap.put(TARGET_ITEM, item.getFieldValue("item_name"));
                        }
                    }
                }
                if(ObjectUtil.isEmpty(info.getFieldValue(TARGET_LIMIT))){
                    if(ObjectUtil.isNotEmpty(ret.getFieldValue(TARGET_LIMIT))){
                        retMap.put(TARGET_LIMIT,ret.getFieldValue(TARGET_LIMIT));
                    }else{
                        if(ObjectUtil.isNotEmpty(target)&&ObjectUtil.isNotEmpty(target.getFieldValue("remark"))){
                            retMap.put(TARGET_LIMIT,target.getFieldValue("remark"));
                        }else if(ObjectUtil.isNotEmpty(target)&&ObjectUtil.isNotEmpty(target.getFieldValue("lower_limit"))){
                            retMap.put(TARGET_LIMIT,target.getFieldValue("lower_limit")+" ~ "+target.getFieldValue("upper_limit"));
                        }
                    }
                }
                if(ObjectUtil.isNotEmpty(target)){
                    retMap.put("input_method",target.getFieldValue("input_method"));
                    retMap.put("option_content",target.getFieldValue("option_content"));
                    retMap.put("lower_limit",target.getFieldValue("lower_limit"));
                    retMap.put("upper_limit",target.getFieldValue("upper_limit"));
                    retMap.put("unit",target.getFieldValue("unit"));
                    retMap.put("remark",target.getFieldValue("remark"));
                }
            }
            return retMap;

            return ret;
        }).collect(Collectors.toList());*/
        return targetRecords1;
    }


    public void saveResultInfoTargetList(Map<String, Object> info_data) {
        JSONObject targetForm = JSON.parseObject(JSON.toJSONString(info_data.get("targetForm")));
        JSONArray Health_examination_result_infos = JSON.parseArray(JSON.toJSONString(info_data.get("Health_examination_result_infos")));
        for (Object info : Health_examination_result_infos) {
            Map<String, Object> resultData1 = BeanUtil.beanToMap(info);
            String targetId = resultData1.get("health_examination_targetid").toString();
            EntityRecord infoRecord = null;
            ID recordId = null;
            if (ObjectUtil.isNotEmpty(resultData1.get("health_examination_result_infoid"))) {
                recordId = new ID(resultData1.get("health_examination_result_infoid").toString());
                infoRecord = crudService.queryById(recordId);
            } else {
                infoRecord = newRecord(HEALTH_EXAMINATION_RESULT_INFO);
            }
            infoRecord.setFieldValue(TARGET_ID, new ID(targetId));
            infoRecord.setFieldValue(TARGET_ITEM_ID, new ID(resultData1.get("item_id").toString()));
            infoRecord.setFieldValue(TARGET_CODE, resultData1.get(TARGET_CODE));
            infoRecord.setFieldValue(TARGET_NAME, resultData1.get(TARGET_NAME));
            if (ObjectUtil.isEmpty(infoRecord.getFieldValue(TARGET_LIMIT))) {
                if (ObjectUtil.isNotEmpty(resultData1.get("remark"))) {
                    infoRecord.setFieldValue(TARGET_LIMIT, resultData1.get("remark"));
                } else if (ObjectUtil.isNotEmpty(resultData1.get("lower_limit"))) {
                    infoRecord.setFieldValue(TARGET_LIMIT, resultData1.get("lower_limit") + " ~ " + resultData1.get("upper_limit"));
                }
            }
            if (ObjectUtil.isNotEmpty(targetForm.get(targetId))) {
                //判断target类型
                Integer input_method = Integer.parseInt(resultData1.get("input_method").toString());
                String target_data = null;
                if (input_method == 4) {
                    JSONArray data = JSON.parseArray(JSON.toJSONString(targetForm.get(targetId)));
                    target_data = data.stream().map(Object::toString)
                            .collect(Collectors.joining(",")); // 用逗号拼接;

                } else {
                    target_data = targetForm.get(targetId).toString();
                }
                infoRecord.setFieldValue(TARGET_DATA, target_data);
                //查询预警信息
                List<EntityRecord> warnRecords = crudService.queryListRecord(HEALTH_EXAMINATION_TARGET_WARN, String.format(" " + MDHEALTH_EXAMINATION_TARGETID + " = '%s' ", targetId), null, null, null);
                if (ObjectUtil.isNotEmpty(warnRecords) && !warnRecords.isEmpty()) {
                    for (EntityRecord record : warnRecords) {
                        //预警数据
                        String warn_data = record.getFieldValue("warn_data").toString();
                        Integer level = Integer.parseInt(record.getFieldValue("level").toString());
                        Integer color = Integer.parseInt(record.getFieldValue("color").toString());
                        String content = record.getFieldValue("content").toString();
                        boolean if_warn = false;
                        if ((input_method.equals(1) || input_method.equals(3)) && target_data.equals(warn_data)) {//文本、单选
                            if_warn = true;
                        } else if (input_method.equals(2)) {//数字
                            Integer lower_numerate_type = ObjectUtil.isNotEmpty(record.getFieldValue("lower_numerate_type")) ? Integer.parseInt(record.getFieldValue("lower_numerate_type").toString()) : 0;//1包含 2不包含
                            Integer upper_numerate_type = ObjectUtil.isNotEmpty(record.getFieldValue("upper_numerate_type")) ? Integer.parseInt(record.getFieldValue("upper_numerate_type").toString()) : 0;//1包含 2不包含
                            Double warn_lower_limit = ObjectUtil.isNotEmpty(record.getFieldValue("warn_lower_limit")) ? Double.parseDouble(record.getFieldValue("warn_lower_limit").toString()) : 999999999;//下限
                            Double warn_upper_limit = ObjectUtil.isNotEmpty(record.getFieldValue("warn_upper_limit")) ? Double.parseDouble(record.getFieldValue("warn_upper_limit").toString()) : -999999999;//上限
                            Double dataDouble = Double.parseDouble(target_data);
                            /*if(lower_numerate_type.equals(1)&&upper_numerate_type.equals(1)&&(dataDouble<=warn_lower_limit||dataDouble>=warn_upper_limit)){
                                if_warn= true;
                            } else if (lower_numerate_type.equals(1)&&upper_numerate_type.equals(2)&&(dataDouble<=warn_lower_limit||dataDouble>warn_upper_limit)) {
                                if_warn= true;
                            } else if (lower_numerate_type.equals(2)&&upper_numerate_type.equals(2)&&(dataDouble<warn_lower_limit||dataDouble>warn_upper_limit)) {
                                if_warn= true;
                            } else if (lower_numerate_type.equals(2)&&upper_numerate_type.equals(1)&&(dataDouble<=warn_lower_limit||dataDouble>warn_upper_limit)) {
                                if_warn= true;
                            }*/
                            if (!lower_numerate_type.equals(0)) {
                                if ((lower_numerate_type.equals(1) && dataDouble <= warn_lower_limit) || (lower_numerate_type.equals(2) && dataDouble < warn_lower_limit)) {
                                    if_warn = true;
                                }
                            } else if (!upper_numerate_type.equals(0)) {
                                if ((upper_numerate_type.equals(1) && dataDouble >= warn_upper_limit) || (upper_numerate_type.equals(2) && dataDouble > warn_upper_limit)) {
                                    if_warn = true;
                                }
                            }
                        } else if (input_method.equals(4)) {//多选
                            //判断是不是数组targetForm.get(targetId)
                            JSONArray data = JSON.parseArray(JSON.toJSONString(targetForm.get(targetId)));
                            // 输出结果
                            if (data.contains(warn_data)) {
                                if_warn = true;
                            }

                        }
                        if (if_warn) {
                            infoRecord.setFieldValue(IF_WARN, true);
                            infoRecord.setFieldValue(WARN_CONTENT, content);
                            infoRecord.setFieldValue(WARN_LEVEL, level);
                            infoRecord.setFieldValue(WARN_COLOR, color);
                        }/*else{
                            infoRecord.setFieldValue(IF_WARN,false);
                            infoRecord.setFieldValue(WARN_CONTENT,null);
                            infoRecord.setFieldValue(WARN_LEVEL,null);
                            infoRecord.setFieldValue(WARN_COLOR,null);
                        }*/
                    }
                }
            }
//            System.err.println(infoRecord.getValuesMap());
            ID id = crudService.saveOrUpdateRecord(recordId, infoRecord);
        }
    }

/**
    查询数据以树形结构
 */
    public List<Map<String, Object>> getByTarget(ID recordId) {
        //通过结果id查批次和info
        EntityRecord resultRecord = super.queryRecordById(recordId);
        ID batchId = resultRecord.getFieldValue(HEALTH_EXAMINATION_RESULT_BATCH);
        //通过批次查指标，和info中数据
        String targetSql = "SELECT DISTINCT  a.health_ex_batch_targetid AS health_ex_batch_targetId, " +
                "a.mdhealth_examination_batchid AS mdhealth_examination_batchId, " +
                "a.c_target_id AS target_id, " +
                "a.c_target_limit AS target_limit, " +
                "b.health_examination_targetid AS health_examination_targetId, " +
                "b.c_target_name AS target_name, " +
                "b.c_target_code AS target_code, " +
                "b.c_unit AS unit, " +
                "b.c_input_method AS input_method, " +
                "b.c_option_content AS option_content, " +
                "b.c_upper_limit AS upper_limit, " +
                "b.c_lower_limit AS lower_limit, " +
                "b.c_sort AS sort, " +
                "b.c_item_id AS item_id, " +
                "i.c_item_name AS item_name, " + // 新增 item_name 查询
                "b.c_if_focus AS if_focus, " +
                "b.c_remark AS remark, " +
                "b.c_if_file as file, " +
                "d.c_target_data AS target_data, " +
                "d.c_if_file AS if_file, " +
                "d.c_file_picture AS file_picture, " +
                "d.c_target_file AS target_file, " +
                "d.health_examination_result_infoid, " +
                "d.mdhealth_examination_resultid, " +
                "u.c_if_focus as user_if_focus " +
                "FROM t_health_ex_batch_target AS a " +
                "JOIN t_health_examination_target AS b ON a.c_target_id = b.health_examination_targetid " +
                "join t_health_examination_batch_user as u on u.mdhealth_examination_batchid=a.mdhealth_examination_batchid " +
                "AND a.mdhealth_examination_batchid = '%s' AND a.isdeleted = 0 AND b.isdeleted = 0 " +
                "LEFT JOIN t_health_examination_result_info AS d ON d.c_target_id = a.c_target_id AND d.mdhealth_examination_resultid = '%s' AND d.isdeleted = 0 " +
                "JOIN t_health_examination_item AS i ON b.c_item_id = i.health_examination_itemid";
        List<Map<String, Object>> targetRecords = super.queryListBySql(String.format(targetSql, batchId.getId(), recordId.getId()));
        List<Map<String, Object>> targetRecords1 = targetRecords.stream().map(ret -> {
            if (ObjectUtil.isEmpty(ret.get(TARGET_LIMIT))) {
                if (ObjectUtil.isNotEmpty(ret.get("remark"))) {
                    ret.put(TARGET_LIMIT, ret.get("remark"));
                } else {
                    if (ObjectUtil.isNotEmpty(ret.get("input_method")) && ret.get("input_method").toString().equals("2")) {
                        if (ObjectUtil.isNotEmpty(ret.get("lower_limit")) || ObjectUtil.isNotEmpty(ret.get("upper_limit"))) {
                            String limit = (ObjectUtil.isNotEmpty(ret.get("lower_limit")) ? ret.get("lower_limit").toString() : "") + " ~ " + (ObjectUtil.isNotEmpty(ret.get("upper_limit")) ? ret.get("upper_limit").toString() : "");
                            ret.put(TARGET_LIMIT, limit);
                        }
                    }
                }
            }
            return ret;
        }).collect(Collectors.toList());

        // 构建动态树形结构
        Map<String, Map<String, Object>> treeMap = new HashMap<>();
        for (Map<String, Object> record : targetRecords1) {
            String itemId = (String) record.get("item_id");
            String itemName = (String) record.get("item_name");
            if (!treeMap.containsKey(itemId)) {
                // 使用 LinkedHashMap 保证插入顺序
                Map<String, Object> parentNode = new LinkedHashMap<>();
                parentNode.put("item_name", itemName);
                parentNode.put("children", new ArrayList<Map<String, Object>>());
                treeMap.put(itemId, parentNode);
            }
            Map<String, Object> childNode = new HashMap<>(record);
            childNode.remove("item_name");
            ((List<Map<String, Object>>) treeMap.get(itemId).get("children")).add(childNode);
        }

        return new ArrayList<>(treeMap.values());
    }

    public void saveResultInfoList(Map<String, Object> info_data) {
        Map<String, Object> user_idMap = (Map<String, Object>) info_data.get("user_id");
        String userId = (String) user_idMap.get("id");
        JSONObject targetForm = JSON.parseObject(JSON.toJSONString(info_data.get("targetForm")));

        Object targetFile = info_data.get("target_file");
        JSONArray formattedFiles = new JSONArray();

        if (ObjectUtil.isNotEmpty(targetFile)) {
            JSONArray fileArray = JSON.parseArray(JSON.toJSONString(targetFile));
            for (Object item : fileArray) {
                if (item instanceof JSONObject) {
                    JSONObject fileItem = (JSONObject) item;
                    // 使用无参构造函数（默认就是有序的）
                    JSONObject standardFile = new JSONObject();
                    standardFile.put("name", fileItem.getString("name"));
                    standardFile.put("url", fileItem.getString("url"));
                    standardFile.put("uid", String.valueOf(fileItem.get("uid")));
                    standardFile.put("status", fileItem.getString("status"));
                    formattedFiles.add(standardFile);
                }
            }
        }
        String targetFileJson = formattedFiles.toJSONString();


        JSONArray resultInfo = JSON.parseArray(JSON.toJSONString(info_data.get("Health_examination_result_info")));
        for (Object result : resultInfo) {
            Map<String, Object> resultData1 = BeanUtil.beanToMap(result);
            // 获取children数组
            List<Map<String, Object>> children = (List<Map<String, Object>>) resultData1.get("children");
            for (Map<String, Object> child : children) {
                String resultInfoId = child.get("health_examination_result_infoid").toString();


                String mdhealthExaminationResultid = child.get("mdhealth_examination_resultid").toString();
                Object targetCode = child.get("target_code");
                Object targetData = child.get("target_data");
                Object targetLimit = child.get("target_limit");
                Object filePicture = child.get("file_picture");
                    // 更新记录
                EntityRecord entityRecord = crudService.queryById(new ID(resultInfoId));
                //entityRecord.setFieldValue("target_data", ObjectUtil.isNotEmpty(targetData) ? targetData.toString() : "");

                String targetDataStr;
                if (ObjectUtil.isNotEmpty(targetData)) {
                    // 将数组元素转为 String 并用逗号连接
                    targetDataStr =
                            // 处理 List/Set 类型
                            (targetData instanceof java.util.Collection) ?
                                    ((java.util.Collection<?>) targetData).stream()
                                            .map(String::valueOf) // 统一转为 String
                                            .collect(Collectors.joining(",")) :
                                    // 处理数组类型
                                    (targetData instanceof Object[]) ?
                                            Arrays.stream((Object[]) targetData)
                                                    .map(String::valueOf)
                                                    .collect(Collectors.joining(",")) :
                                            // 其他类型直接转 String
                                            String.valueOf(targetData);
                } else {
                    targetDataStr = "";
                }
                entityRecord.setFieldValue("target_data", targetDataStr);
                entityRecord.setFieldValue("target_limit", ObjectUtil.isNotEmpty(targetLimit) ? targetLimit.toString() : "");
                entityRecord.setFieldValue("file_picture", ObjectUtil.isNotEmpty(filePicture) ? filePicture.toString() : null);
                entityRecord.setFieldValue("target_file",ObjectUtil.isNotEmpty(targetFileJson) ? targetFileJson : null);
                crudService.updateRecord(entityRecord);

                List<EntityRecord> records1 = crudService.queryListRecord("Health_examination_result", String.format("health_examination_resultId = '%s' and user_id = '%s' ", mdhealthExaminationResultid, userId), null, null, null, null);
                EntityRecord entityRecord1 = records1.get(0);
                entityRecord1.setFieldValue("result_file", ObjectUtil.isNotEmpty(targetFileJson) ? targetFileJson : null);
                crudService.updateRecord(entityRecord1);

                List<EntityRecord> records = crudService.queryListRecord("Health_key_target_data", String.format("result_id = '%s' and user_id = '%s' ", mdhealthExaminationResultid,userId), null,null,null,null);
                for (EntityRecord record : records) {
                    if(record.getFieldValue("xz_target_data")!=null || record.getFieldValue("ng_target_data")!=null){
                        if("XDT".equals(targetCode.toString())){
                            Object targetData1 = child.get("target_data");
                            record.setFieldValue("xz_target_data", targetData1);
                            crudService.updateRecord(record);
                        } else if ("NBCT".equals(targetCode.toString())) {
                            Object targetData1 = child.get("target_data");
                            record.setFieldValue("ng_target_data", targetData1);
                            crudService.updateRecord(record);
                        }
                    }else{
                        if("XDT".equals(targetCode.toString())){
                            record.setFieldValue("xz_target_data", targetDataStr);
                        } else if ("NBCT".equals(targetCode.toString())) {
                            record.setFieldValue("ng_target_data", targetDataStr);
                        }
                        // 检查记录是否已存在，如果不存在再创建
                        List<EntityRecord> existingRecords = crudService.queryListRecord("Health_key_target_data", String.format("result_id = '%s' ",
                                mdhealthExaminationResultid), null,null,null,null);
                        if(existingRecords.isEmpty()){
                            crudService.createRecord(record);
                        }else{
                            crudService.updateRecord(record);
                        }

                    }
                }


            }

        }

    }


    /**
     * 单位人员年度体检统计表
     */
    public Map<String, Object> getStatistics(Map<String, Object> params) {
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;

        Map<String, Object> hashMap = new HashMap<>();
        Object batchIdObj = params.get("batchid");
        //String batchid = batchIdObj != null ? batchIdObj.toString() : null;
        Object userIdObj = params.get("userId");
        //String userid = userIdObj != null ? userIdObj.toString() : null;


        //  处理体检年度（batchid）条件
        String batchSql = "";
        if (batchIdObj != null && batchIdObj instanceof List) {
            List<String> batchIds = (List<String>) batchIdObj;
            if (!batchIds.isEmpty()) {
                batchSql = "AND b.c_batch_year IN ('" + String.join("', '", batchIds) + "')";
            }
        }
        // 处理用户ID
        String userSql = "";
        if (userIdObj != null && !userIdObj.toString().isEmpty()) {
            userSql = "AND u.c_user_id = '" + userIdObj.toString() + "'";
        }

        String sql = " SELECT \n" +
                "    i.c_target_code AS target_code,\n" +
                "    i.c_target_name AS target_name,\n" +
                "    i.c_target_item AS target_item,\n" +
                "    ei.c_item_name AS item_name,\n" +
                "    JSONB_AGG(\n" +
                "        JSONB_BUILD_OBJECT(\n" +
                "            'user_id', u.c_user_id,\n" +
                "            'user_name', u.c_user_name,\n" +
                "            'years', COALESCE(years_data.years, '{}'::jsonb)\n" +
                "        )\n" +
                "    ) AS datas\n" +
                "FROM \n" +
                "    t_health_examination_batch_user AS u\n" +
                "LEFT JOIN \n" +
                "    t_user_details AS d ON u.c_user_id = d.c_user_id\n" +
                "LEFT JOIN \n" +
                "    t_health_examination_result AS r ON u.c_user_id = r.c_user_id\n" +
                "LEFT JOIN \n" +
                "    t_health_examination_batch AS b ON r.c_batch_id = b.health_examination_batchid\n" +
                "LEFT JOIN \n" +
                "    t_health_examination_result_info AS i ON r.health_examination_resultid = i.mdhealth_examination_resultid\n" +
                "LEFT JOIN \n" +
                "    t_health_examination_item AS ei ON i.c_target_item_id = ei.health_examination_itemid\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        r_inner.c_user_id,\n" +
                "        i_inner.c_target_code,\n" +
                "        JSONB_OBJECT_AGG(\n" +
                "            b_inner.c_batch_year::TEXT, \n" +
                "            JSONB_BUILD_OBJECT(\n" +
                "                'target_data', i_inner.c_target_data,\n" +
                "                'level', i_inner.c_warn_level,\n" +
                "                'color', i_inner.c_warn_color\n" +
                "            )\n" +
                "        ) AS years\n" +
                "    FROM \n" +
                "        t_health_examination_result AS r_inner\n" +
                "    JOIN \n" +
                "        t_health_examination_result_info AS i_inner \n" +
                "        ON r_inner.health_examination_resultid = i_inner.mdhealth_examination_resultid\n" +
                "    JOIN \n" +
                "        t_health_examination_batch AS b_inner \n" +
                "        ON r_inner.c_batch_id = b_inner.health_examination_batchid\n" +
                "    WHERE \n" +
                "        b_inner.c_batch_year IS NOT NULL\n" +
                "        AND r_inner.isdeleted = 0\n" +
                "        AND i_inner.isdeleted = 0\n" +
                "    GROUP BY \n" +
                "        r_inner.c_user_id, \n" +
                "        i_inner.c_target_code\n" +
                ") AS years_data \n" +
                "    ON u.c_user_id = years_data.c_user_id \n" +
                "    AND i.c_target_code = years_data.c_target_code\n" +
                "WHERE 1=1\n" +
                batchSql + " " + userSql + " \n" +
                "  and  u.isdeleted = 0 \n" +
                "    AND u.c_if_focus = 0 \n" +
                "    AND i.isdeleted = 0 \n" +
                "    AND r.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    i.c_target_code,\n" +
                "    i.c_target_name,\n" +
                "    i.c_target_item,\n" +
                "    ei.c_item_name,\n" +
                "    i.c_warn_level,\n" +
                "    i.c_warn_color\n" +
                "ORDER BY \n" +
                "    i.c_target_code";
        // 查询总记录数
        String countSql = "SELECT COUNT(DISTINCT subquery.target_code) FROM (" + sql + ") AS subquery";
        List<Map<String, Object>> mapList1 = crudService.queryListBySql(countSql);
        int total = mapList1.isEmpty() ? 0 : Integer.parseInt(mapList1.get(0).values().iterator().next().toString());

        // 应用分页参数到查询SQL
        String pagedSql = sql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pagedSql);

        hashMap.put("data", mapList);
        hashMap.put("code", 200);
        hashMap.put("msg", "success");
        hashMap.put("total", total);
        hashMap.put("pageNum", pageNum);
        hashMap.put("pageSize", pageSize);
        return hashMap;
    }

    /**
     * 重点人员统计
     */
    public Map<String, Object> getImportantPeople(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;

        Map<String, Object> hashMap = new HashMap<>();
        Object batchIdObj = params.get("batchId");
        String batchid = batchIdObj != null ? batchIdObj.toString() : null;
        Object userIdObj = params.get("userId");
        String userid = userIdObj != null ? userIdObj.toString() : null;
        String userSql = "";
        if(userid!=null && !userid.isEmpty()){
            userSql+=" and u.c_user_id = '"+userid+"'";
        }
        String batchSql = "";
        if(batchid!=null && !batchid.isEmpty()){
            batchSql+=" and u.mdhealth_examination_batchid = '"+batchid+"'";
        }

        String sql="select distinct u.health_examination_batch_userid,u.mdhealth_examination_batchid ,u.c_user_id,u.c_user_name,u.c_if_focus,\n" +
                "    d.c_birthday,d.c_gender,d.c_identity_card,d.c_position_rank ,d.c_phone_number,o.\"label\" as gender \n" +
                "    from t_health_examination_batch_user as u \n" +
                "    left join t_user_details as d on u.c_user_id =d.c_user_id\n" +
                " left join t_option_item as o on d.c_gender=o.value " +
                "and o.entityname='User_details'\n" +
                "               and o.fieldname='gender' " +
                "WHERE 1=1 " + batchSql + " " + userSql + " " +
                "and u.isdeleted=0 and u.c_if_focus=1 ";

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
     * 重点人员体检结果统计
     */
    public Map<String, Object> getImportantPeopleResult(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object batchIdObj = params.get("batchId");
        String batchid = batchIdObj != null ? batchIdObj.toString() : null;
        Object userIdObj = params.get("userId");
        String userid = userIdObj != null ? userIdObj.toString() : null;
        String userSql = "";
        if(userid!=null && !userid.isEmpty()){
            userSql+=" and u.c_user_id = '"+userid+"'";
        }
        String batchSql = "";
        if(batchid!=null && !batchid.isEmpty()){
            batchSql+=" and u.mdhealth_examination_batchid = '"+batchid+"'";
        }
        String sql="   select distinct u.health_examination_batch_userid,u.mdhealth_examination_batchid ,u.c_user_id,u.c_user_name,u.c_if_focus,\n" +
                "   i.c_target_code,i.c_target_name ,i.c_target_item,i.c_target_data,ei.c_item_name\n" +
                "    from t_health_examination_batch_user as u\n" +
                "    left join t_user_details as d on u.c_user_id =d.c_user_id\n" +
                "    left join t_health_examination_result as r on u.c_user_id=r.c_user_id\n" +
                "    left join t_health_examination_result_info as i on r.health_examination_resultid=i.mdhealth_examination_resultid\n" +
                " left join t_health_examination_item as ei on i.c_target_item_id=ei.health_examination_itemid " +
                "WHERE 1=1 " + batchSql + " " + userSql + " " +
                "   and u.isdeleted=0 and u.c_if_focus=1 and i.isdeleted=0 and r.isdeleted=0 ";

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
     * 查询体检批次
     */
    public List<Map<String,Object>> getExaminationBatch(){
        String sql="select health_examination_batchid as batchid,c_batch_name as name,c_batch_year as year from t_health_examination_batch where isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 查询人员
     */
    public List<Map<String,Object>> getPerson(){
        String sql="select d.user_detailsid as detailsid,d.c_user_id as userid,userName as userName from t_user_details as d\n" +
                "left join t_user as u on d.c_user_id=u.userId\n" +
                "where d.isdeleted=0 and u.isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 上图下表统计
     * @return
     */
    public List<Map<String,Object>> getTotalCount(){
        String sql="SELECT\n" +
                "  total_count AS \"体检总人数\",\n" +
                "  completed_count AS \"已完成体检人数\",\n" +
                "  (total_count - completed_count) AS \"未完成体检人数\",\n" +
                "  TO_CHAR(\n" +
                "    (completed_count * 100.0 / NULLIF(total_count, 0)),  \n" +
                "    'FM999.00'  \n" +
                "  ) || '%' AS \"体检进度\"  \n" +
                "FROM (\n" +
                "  SELECT COUNT(DISTINCT her.c_user_id) AS total_count\n" +
                "  FROM t_health_examination_result her\n" +
                "  WHERE her.isdeleted = 0\n" +
                ") AS total,\n" +
                "(\n" +
                "  SELECT COUNT(DISTINCT her.c_user_id) AS completed_count\n" +
                "  FROM t_health_examination_result her\n" +
                "  WHERE her.isdeleted = 0\n" +
                "    AND EXISTS (\n" +
                "      SELECT 1\n" +
                "      FROM t_health_examination_result_info heri\n" +
                "      WHERE heri.mdhealth_examination_resultid = her.health_examination_resultid\n" +
                "    )\n" +
                ") AS completed ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 重点指标统计上图下表
     * @return
     */
    public List<Map<String,Object>> getImportkrytarget(){
        String sql="SELECT\n" +
                "    COUNT(CASE WHEN c_zl_target_data IS NOT NULL THEN 1 END) AS \"肿瘤数据\",\n" +
                "    TO_CHAR(\n" +
                "        COUNT(CASE WHEN c_zl_target_data IS NOT NULL THEN 1 END) * 100.0 / COUNT(*),\n" +
                "        'FM9999999990.00'\n" +
                "    ) || '%' AS \"肿瘤数据占比\",\n" +
                "    COUNT(CASE WHEN c_xz_target_data IS NOT NULL THEN 1 END) AS \"心脏病指标数量\",\n" +
                "    TO_CHAR(\n" +
                "        COUNT(CASE WHEN c_xz_target_data IS NOT NULL THEN 1 END) * 100.0 / COUNT(*),\n" +
                "        'FM9999999990.00'\n" +
                "    ) || '%' AS \"心脏病指标数量占比\",\n" +
                "    COUNT(CASE WHEN c_ng_target_data IS NOT NULL THEN 1 END) AS \"脑梗指标数量\",\n" +
                "    TO_CHAR(\n" +
                "        COUNT(CASE WHEN c_ng_target_data IS NOT NULL THEN 1 END) * 100.0 / COUNT(*),\n" +
                "        'FM9999999990.00'\n" +
                "    ) || '%' AS \"脑梗指标数量占比\"\n" +
                "FROM t_health_key_target_data\n" +
                "WHERE isdeleted = 0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 年度体检统计表
     * @return
     */
    public List<Map<String,Object>> getImportTargets(){
        String sql="SELECT \n" +
                "  t.c_target_name,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2016 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2016,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2017 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2017,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2018 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2018,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2019 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2019,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2020 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2020,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2021 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2021,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2022 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2022,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2023 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2023,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2024 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2024,\n" +
                "  COALESCE(SUM(CASE WHEN b.c_batch_year = 2025 AND b.isdeleted = 0 THEN 1 ELSE 0 END), 0) AS year_2025\n" +
                "FROM t_health_examination_target AS t\n" +
                "LEFT JOIN t_health_examination_result_info AS i \n" +
                "  ON i.c_target_id = t.health_examination_targetid\n" +
                "  AND i.isdeleted = 0\n" +
                "LEFT JOIN t_health_examination_result AS r \n" +
                "  ON i.mdhealth_examination_resultid = r.health_examination_resultid\n" +
                "  AND r.isdeleted = 0\n" +
                "LEFT JOIN t_health_examination_batch AS b \n" +
                "  ON r.c_batch_id = b.health_examination_batchid\n" +
                "  AND b.isdeleted = 0 \n" +
                "WHERE \n" +
                "  t.isdeleted = 0      \n" +
                "  AND t.c_if_focus = 1 \n" +
                "GROUP BY \n" +
                "  t.health_examination_targetid, \n" +
                "  t.c_target_name\n" +
                "ORDER BY \n" +
                "  t.c_target_name ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 预警颜色
     * @return
     */
    public List<Map<String,Object>> getWarncolor(){
        String sql="SELECT \n" +
                "  indicators.指标名称,\n" +
                "  COALESCE(SUM(CASE WHEN r.c_warn_color = 1 THEN 1 ELSE 0 END), 0) AS 红色数量,\n" +
                "  COALESCE(SUM(CASE WHEN r.c_warn_color = 2 THEN 1 ELSE 0 END), 0) AS 橙色数量,\n" +
                "  COALESCE(SUM(CASE WHEN r.c_warn_color = 3 THEN 1 ELSE 0 END), 0) AS 黄色数量,\n" +
                "  COALESCE(SUM(CASE WHEN r.c_warn_color = 4 THEN 1 ELSE 0 END), 0) AS 绿色数量,\n" +
                "  COALESCE(SUM(CASE WHEN r.c_warn_color = 5 THEN 1 ELSE 0 END), 0) AS 灰色数量\n" +
                "FROM (\n" +
                "  SELECT '艾滋病' AS 指标名称, 1 AS sort_order\n" +
                "  UNION ALL SELECT '腹部彩超', 2\n" +
                "  UNION ALL SELECT '身高', 3\n" +
                "  UNION ALL SELECT '跑步', 4\n" +
                "  UNION ALL SELECT '丙肝', 5\n" +
                "  UNION ALL SELECT '听力', 6\n" +
                ") indicators\n" +
                "LEFT JOIN t_health_examination_result_info r \n" +
                "  ON r.c_target_id = (\n" +
                "    SELECT health_examination_targetid \n" +
                "    FROM t_health_examination_target \n" +
                "    WHERE c_target_name = indicators.指标名称\n" +
                "    LIMIT 1 \n" +
                "  )\n" +
                "  AND r.isdeleted = 0\n" +
                "  AND r.c_if_warn = 1\n" +
                "GROUP BY indicators.sort_order, indicators.指标名称\n" +
                "ORDER BY indicators.sort_order ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    public Map<String,Object> getTargetresultList(Map<String, Object> params){
        Map<String, Object> result = new HashMap<>();
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Object batchIdObj = params.get("batchId");
        String batchid = batchIdObj != null ? batchIdObj.toString() : null;
        Object userIdObj = params.get("userId");
        String userid = userIdObj != null ? userIdObj.toString() : null;
        String userSql = "";
        if(userid!=null && !userid.isEmpty()){
            userSql+=" and r.c_user_id = '"+userid+"'";
        }
        String batchSql = "";
        if(batchid!=null && !batchid.isEmpty()){
            batchSql+=" and r.c_batch_id = '"+batchid+"'";
        }
        String sql="SELECT \n" +
                "  r.c_user_name as user_name, b.c_batch_name as batch_name, \n" +
                "  json_agg(\n" +
                "    json_build_object(\n" +
                "      'target_name', i.c_target_name,  \n" +
                "      'target_data', i.c_target_data   \n" +
                "    )\n" +
                "  ) as target_list \n" +
                "FROM t_health_examination_result_info as i\n" +
                "  LEFT JOIN t_health_examination_result as r \n" +
                "    ON i.mdhealth_examination_resultid = r.health_examination_resultid\n" +
                "  LEFT JOIN t_health_examination_batch as b \n" +
                "    ON r.c_batch_id = b.health_examination_batchid\n" +
                "where 1=1 " + batchSql + " " + userSql + " " +
                " and i.isdeleted = 0 AND b.isdeleted = 0  AND r.isdeleted = 0 " +
                " GROUP BY  r.c_user_name, b.c_batch_name";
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
}