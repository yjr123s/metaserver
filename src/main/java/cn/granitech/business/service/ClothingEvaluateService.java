package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.nutz.dao.entity.annotation.Id;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ClothingEvaluateService extends BaseService {
    @Autowired
    CrudService crudService;

    /**
     * 查询被装评价模板数据
     * @return
     */
    public List<Map<String, Object>> EvaluateModelList() {
        String sql="select m.clothing_evaluate_modelid,m.c_model_name, " +
                "classify_item.\"label\" as  modelclassify, " +
                "comment_item.\"label\" as   ifcomment, " +
                "file_item.\"label\" as   iffile, " +
                "m.c_model_description, " +
                "status_item.\"label\" as   statusinfo " +
                "from t_clothing_evaluate_model as m " +
                "left join t_option_item as classify_item " +
                "ON m.c_model_classify = classify_item.value " +
                "AND classify_item.entityname = 'Clothing_evaluate_model' " +
                "AND classify_item.fieldname = 'model_classify' " +
                "left join t_option_item as comment_item " +
                "ON m.c_model_classify = comment_item.value " +
                "AND comment_item.entityname = 'Clothing_evaluate_model' " +
                "AND comment_item.fieldname = 'if_comment' " +
                "left join t_option_item as file_item " +
                "ON m.c_model_classify = file_item.value " +
                "AND file_item.entityname = 'Clothing_evaluate_model' " +
                "AND file_item.fieldname = 'if_file' " +
                "left join t_option_item as status_item " +
                "ON m.c_model_classify = status_item.value " +
                "AND status_item.entityname = 'Clothing_evaluate_model' " +
                "AND status_item.fieldname = 'status_info' " +
                "where m.isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 名称过滤被装评价模板数据
     * @param modelname
     * @return
     */
    public List<Map<String, Object>> EvaluateModelListByName(String modelname) {
        String sql="select m.clothing_evaluate_modelid,m.c_model_name, " +
                "classify_item.\"label\" as  modelclassify, " +
                "comment_item.\"label\" as ifcomment, " +
                "file_item.\"label\" as iffile, " +
                "m.c_model_description, " +
                "status_item.\"label\" as statusinfo " +
                "from t_clothing_evaluate_model as m " +
                "inner join t_option_item as classify_item\n" +
                "                 ON m.c_model_classify = classify_item.value \n" +
                "    AND classify_item.entityname = 'Clothing_evaluate_model' \n" +
                "    AND classify_item.fieldname = 'model_classify'\n" +
                "    inner join t_option_item as comment_item\n" +
                "                 ON m.c_model_classify = comment_item.value \n" +
                "    AND comment_item.entityname = 'Clothing_evaluate_model' \n" +
                "    AND comment_item.fieldname = 'if_comment'\n" +
                "    inner join t_option_item as file_item\n" +
                "                 ON m.c_model_classify = file_item.value \n" +
                "    AND file_item.entityname = 'Clothing_evaluate_model' \n" +
                "    AND file_item.fieldname = 'if_file'\n" +
                "    inner join t_option_item as status_item\n" +
                "                 ON m.c_model_classify = status_item.value \n" +
                "    AND status_item.entityname = 'Clothing_evaluate_model' \n" +
                "    AND status_item.fieldname = 'status_info'" +
                "WHERE m.c_model_name like '%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,modelname));
        return mapList;
    }

    /**
     * 添加模板
     * @param params
     * @return
     */
    public Map<String, Object> createEvaluateModel(Map<String, Object> params) {
        // 初始化返回结果
        Map<String, Object> result = new HashMap<>();

        try {
            // 1.创建主表记录
            EntityRecord modelRecord = newRecord("Clothing_evaluate_model");
            // 设置基础字段
            modelRecord.setFieldValue("model_name", params.get("model_name"));
            String modelClassify = params.get("model_classify").toString();
            System.err.println(modelClassify);
            modelRecord.setFieldValue("model_classify", Integer.parseInt(modelClassify));
            modelRecord.setFieldValue("if_comment", "1".equals(params.get("if_comment")) ? 1 : 2);
            modelRecord.setFieldValue("if_file", "1".equals(params.get("if_file")) ? 1 : 2);
            String statusInfo = params.get("status_info").toString();
            System.err.println(statusInfo);
            modelRecord.setFieldValue("status_info", Integer.parseInt(statusInfo));
            modelRecord.setFieldValue("model_description", params.get("model_description"));

            // 保存主表
            ID record = crudService.createRecord(modelRecord);

            result.put("code", 200);
            result.put("message", "模板创建成功");
            result.put("data", record);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "模板创建失败：" + e.getMessage());
        }
        return result;
    }

    /**
     *  查询评价等级
     * @return
     */
    public List<Map<String, Object>> queryEvaluateLevel(String modelid) {
        String sql="select l.clothing_evaluate_model_levelid,m.c_model_name as model_name,m.c_model_classify as model_classify,l.c_level_name,l.c_level_description,l.c_score_lower,l.c_score_upper from t_clothing_evaluate_model_level as l " +
                "left join t_clothing_evaluate_model as m on l.c_model_id=m.clothing_evaluate_modelid " +
                "where l.c_model_id ='%s' and  l.isdeleted =0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,modelid));
        return mapList;
    }

    /**
     * 添加评价等级
     * @param levelparams
     * @return
     */
    public Map<String, Object> createEvaluateLevel(Map<String, Object> levelparams) {
        // 初始化返回结果
        Map<String, Object> result = new HashMap<>();

        try {
            // 1.创建主表记录
            EntityRecord levelRecord = newRecord("Clothing_evaluate_model_level");
            // 设置基础字段
            levelRecord.setFieldValue("level_name", levelparams.get("level_name"));
            levelRecord.setFieldValue("level_description", levelparams.get("level_description"));
            levelRecord.setFieldValue("mdClothing_evaluate_modelId", levelparams.get("mdClothing_evaluate_modelId"));
            levelRecord.setFieldValue("model_id", levelparams.get("mdClothing_evaluate_modelId"));
            if (levelparams.get("score_lower") != null) {
                levelRecord.setFieldValue("score_lower", new BigDecimal(levelparams.get("score_lower").toString()));
            }
            if (levelparams.get("score_upper") != null) {
                levelRecord.setFieldValue("score_upper", new BigDecimal(levelparams.get("score_upper").toString()));
            }
            // 保存主表
            ID record = crudService.createRecord(levelRecord);

            result.put("code", 200);
            result.put("message", "模板创建成功");
            result.put("data", record);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "模板创建失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加指标
     * @param taregetparams
     * @return
     */
    public Map<String, Object> createEvaluateTarget(Map<String, Object> taregetparams) {
        // 初始化返回结果
        Map<String, Object> result = new HashMap<>();
        try {
            // 1.创建主表记录
            EntityRecord targetRecord = newRecord("Clothing_evaluate_model_target");
            // 设置基础字段
            targetRecord.setFieldValue("target_id", taregetparams.get("target_id"));
            targetRecord.setFieldValue("model_target_description", taregetparams.get("model_target_description"));
            targetRecord.setFieldValue("mdClothing_evaluate_modelId", taregetparams.get("mdClothing_evaluate_modelId"));
            targetRecord.setFieldValue("model_id", taregetparams.get("mdClothing_evaluate_modelId"));
            targetRecord.setFieldValue("if_comment", "1".equals(taregetparams.get("if_comment")) ? 1 : 2);
            targetRecord.setFieldValue("if_file", "1".equals(taregetparams.get("if_file")) ? 1 : 2);
            // 标签处理添加空值判断
            String tagsIdStr = taregetparams.containsKey("tags_id") ?
                    taregetparams.get("tags_id").toString() : "";
            targetRecord.setFieldValue("tags_id",tagsIdStr);

            // 保存主表
            ID record = crudService.createRecord(targetRecord);

            result.put("code", 200);
            result.put("message", "模板创建成功");
            result.put("data", record);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "模板创建失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 查询标签列表
     */
    public List<Map<String, Object>> queryEvaluatetags(Map<String,Object> params) {
        String sql="select t.c_tags_name,t.clothing_evaluate_tagsid, " +
                "status_item.\"label\" as statusinfo, " +
                "tags_item.\"label\" as  tags_classify, " +
                "t.c_tags_description from t_clothing_evaluate_tags as t " +
                "inner join t_option_item as status_item " +
                "ON t.c_status_info = status_item.value " +
                "AND status_item.entityname = 'Clothing_evaluate_tags' " +
                "AND status_item.fieldname = 'status_info' " +
                "inner join t_option_item as tags_item " +
                "ON t.c_tags_classify = tags_item.value " +
                "AND tags_item.entityname = 'Clothing_evaluate_tags' " +
                "AND tags_item.fieldname = 'tags_classify' " +
                "where t.isdeleted =0 ";
        if (ObjectUtil.isNotEmpty(params.get("tags_classify"))) {
            sql += " and t.c_tags_classify = '" + params.get("tags_classify") + "'";
        }
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 查询指标列表
     * @return
     */
    public List<Map<String, Object>> queryEvaluatetarget(Map<String,Object> params) {
        String sql="select ta.c_target_name, " +
                "classify_item.\"label\" as tags_classify, " +
                "status_item.\"label\" as statusinfo, " +
                "ta.clothing_evaluate_targetid " +
                "from t_clothing_evaluate_target as ta " +
                "inner join t_option_item as status_item " +
                "ON ta.c_status_info = status_item.value " +
                "AND status_item.entityname = 'Clothing_evaluate_target' " +
                "AND status_item.fieldname = 'status_info' " +
                "inner join t_option_item as classify_item " +
                "ON ta.c_target_classify = classify_item.value " +
                "AND classify_item.entityname = 'Clothing_evaluate_target' " +
                "AND classify_item.fieldname = 'target_classify' ";
        if (ObjectUtil.isNotEmpty(params.get("target_classify"))) {
            sql += " where ta.c_target_classify = '" + params.get("target_classify") + "'";
        }
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 查询指标
     * @param modelid
     * @return
     */
    public List<Map<String, Object>> queryEvaluateTarget(String modelid) {
        String sql="SELECT " +
                "ta.clothing_evaluate_model_targetid, " +
                "MAX(t.c_target_name) AS target_name, " +
                "MAX(m.c_model_name) AS model_name, " +
                "MAX(ta.c_tags_id) AS tags_id, " +
                "STRING_AGG(g.c_tags_name, ', ') AS tags_name, " +
                "MAX(ta.c_if_comment ) AS if_comment, " +
                "MAX(ta.c_if_file) AS if_file, " +
                "MAX(ta.c_model_target_description) AS model_description " +
                "FROM t_clothing_evaluate_model_target AS ta " +
                "LEFT JOIN t_clothing_evaluate_model AS m " +
                "ON ta.c_model_id = m.clothing_evaluate_modelid " +
                "LEFT JOIN t_clothing_evaluate_tags AS g " +
                "ON g.clothing_evaluate_tagsid = ANY(string_to_array(ta.c_tags_id, ',')) " +
                "LEFT JOIN t_clothing_evaluate_target AS t " +
                "ON ta.c_target_id = t.clothing_evaluate_targetId " +
                "WHERE ta.c_model_id ='%s' and ta.isdeleted =0 " +
                "GROUP BY ta.clothing_evaluate_model_targetid ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,modelid));
        return mapList;
    }

    /**
     * 删除评价等级
     * @param gradeId
     * @return
     */
    public boolean deleteGrade(String gradeId){
        String sql="select * from t_clothing_evaluate_model_level where clothing_evaluate_model_levelid='%s' ";
       /* ID id = ID.valueOf(gradeId);
        EntityRecord entityRecord = super.queryRecordById(id);*/
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, gradeId));
        System.err.println("records========"+mapList);
        if(mapList!=null) {
            String clothingEvaluateModelLevelid =(String) mapList.get(0).get("clothing_evaluate_model_levelid");
            crudService.deleteRecord(ID.valueOf(clothingEvaluateModelLevelid));
            return true;
        }
        return false;
    }

    /**
     * 更新指标信息
     * @param updatedTargets
     * @return
     */
    public List<Map<String, Object>> updateEvaluateTargets(List<Map<String, Object>> updatedTargets) {
        for (Map<String, Object> updatedTarget : updatedTargets) {
            String  clothingEvaluateModelTargetId = (String)updatedTarget.get("clothing_evaluate_targetid");
            System.err.println("clothingEvaluateModelTargetId========"+clothingEvaluateModelTargetId);
            Object  modelTargetDescription = updatedTarget.get("model_target_description");
            Object ifComment = updatedTarget.get("if_comment");
            System.err.println("ifComment========"+ifComment);
            Object ifFile = updatedTarget.get("if_file");
            System.err.println("ifFile========"+ifFile);
            Object tagsId = updatedTarget.get("tags_id");
            System.err.println("tagsId========"+tagsId);
            Object enterpriseNames = updatedTarget.get("enterpriseNames");
            System.err.println("enterpriseNames========"+enterpriseNames);
            List<EntityRecord> records = crudService.queryListRecord("Clothing_evaluate_model_target", String.format(" clothing_evaluate_model_targetId='%s' ",clothingEvaluateModelTargetId), null, null, null);
            System.err.println("records========"+records);
            if (!records.isEmpty()) {
                // 更新操作
                EntityRecord entityRecord = records.get(0);
                if(tagsId!=null || tagsId==null){
                    entityRecord.setFieldValue("tags_id",tagsId);
                }
                if (ifComment!=null || ifComment==null) {
                    entityRecord.setFieldValue("if_comment",ifComment);
                }
                if(ifFile!=null || ifFile==null){
                    entityRecord.setFieldValue("if_file",ifFile);
                }
                crudService.updateRecord(entityRecord);
            }

        }
        return null;
    }

    /**
     * 添加适用厂家
     * @return
     */
   /* public List<Map<String, Object>> updateEvaluatescope(List<Map<String, Object>> params) {
        for (Map<String, Object> param : params) {
            String modelId = (String)param.get("model_id");
            String modelClassify =(String) param.get("model_classify");
            String enterpriseId = (String)param.get("enterprise_id");
            String categoryId = (String)param.get("category_id");
            List<EntityRecord> records = crudService.queryListRecord("Clothing_evaluate_model_scope", String.format("model_id='%s' ", modelId), null, null, null, null);
            if(records.isEmpty()){
                EntityRecord entityRecord = crudService.newRecord("Clothing_evaluate_model_scope");
                entityRecord.setFieldValue("model_id",modelId);
                entityRecord.setFieldValue("mdClothing_evaluate_modelId",modelId);
                if("1".equals(modelClassify)){
                    entityRecord.setFieldValue("enterprise_id",enterpriseId);
                }else if("2".equals(modelClassify)){
                    entityRecord.setFieldValue("category_id",categoryId);
                }
                crudService.createRecord(entityRecord);
            }else{
                EntityRecord entityRecord = records.get(0);
                if("1".equals(modelClassify)){
                    entityRecord.setFieldValue("enterprise_id",enterpriseId);
                }else if("2".equals(modelClassify)){
                    entityRecord.setFieldValue("category_id",categoryId);
                }
                crudService.updateRecord(entityRecord);
            }
        }

    }*/
    public List<Map<String, Object>> updateEvaluatescope(List<Map<String, Object>> params) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> param : params) {
            try {
                // 1. 参数提取与校验
                String modelId = (String) param.get("model_id");
                Object classifyObj = param.get("model_classify");
                int modelClassify;
                if (classifyObj instanceof Map) { // 处理前端传递的对象格式（如 {value: 2}）
                    Map<String, Object> classifyMap = (Map<String, Object>) classifyObj;
                    Object valueObj = classifyMap.get("value");
                    modelClassify = Integer.parseInt(valueObj.toString());
                } else { // 处理纯数字或字符串格式
                    modelClassify = Integer.parseInt(classifyObj.toString());
                }

                // 2. 根据模板类型处理字段
                String targetField = null;
                String targetValue = null;

                switch (modelClassify) {
                    case 1: // 厂家评价模板
                        String enterpriseId =(String) param.get("enterprise_id");
                        targetField = "enterprise_id";
                        targetValue = enterpriseId;
                        break;
                    case 2: // 产品评价模板
                        String categoryId =(String) param.get("category_id");
                        targetField = "category_id";
                        targetValue = categoryId;
                        break;
                    case 3: // 装备评价模板
                        String equip_catalog_id =(String) param.get("equip_catalog_id");
                        targetField = "equip_catalog_id";
                        targetValue = equip_catalog_id;
                        break;
                    default:
                        throw new IllegalArgumentException("无效的模板分类值: " + modelClassify);
                }

                // 3. 查询现有记录
                List<EntityRecord> records = crudService.queryListRecord(
                        "Clothing_evaluate_model_scope",
                        String.format("model_id='%s'", modelId),
                        null, null, null
                );

                EntityRecord entityRecord;
                if (records.isEmpty()) {
                    // 4. 创建新记录
                    entityRecord = crudService.newRecord("Clothing_evaluate_model_scope");
                    entityRecord.setFieldValue("model_id", modelId);
                    entityRecord.setFieldValue("mdClothing_evaluate_modelId", modelId);

                } else {
                    // 5. 更新现有记录
                    entityRecord = records.get(0);
                    // 6. 设置字段值并清空另一字段
                }

                // 1:enterprise_id  2:category_id  3:equip_catalog_id
                entityRecord.setFieldValue(targetField, targetValue);
                // 判断 modelClassify 字段值
                if (modelClassify == 1) {
                    entityRecord.setFieldValue("category_id",null);
                    entityRecord.setFieldValue("equip_catalog_id",null);
                } else if (modelClassify == 2) {
                    entityRecord.setFieldValue("enterprise_id",null);
                    entityRecord.setFieldValue("equip_catalog_id",null);
                } else if (modelClassify == 3) {
                    entityRecord.setFieldValue("enterprise_id",null);
                    entityRecord.setFieldValue("category_id",null);
                }
                // 7. 保存操作
                if (records.isEmpty()) {
                    crudService.createRecord(entityRecord);
                } else {
                    crudService.updateRecord(entityRecord);
                }

                // 8. 收集结果
                resultList.add(entityRecord.getValuesMap());
            } catch (Exception e) {
                // 9. 错误处理
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("error", e.getMessage());
                errorResult.put("input_param", param);
                resultList.add(errorResult);
            }
        }
        return resultList;
    }

    /**
     * 添加适用品类
     * @param modelId
     * @param categoryId
     * @return
     *//*
    public List<Map<String, Object>> updatecategory(String modelId,String categoryId) {
        String sql=" select " +
                "MAX(case " +
                "when m.c_model_classify=1 then '厂家评价模板' " +
                "when m.c_model_classify=2 then '产品评价模板' " +
                "end) as model_classify,MAX(m.c_model_name) as model_name , " +
                "STRING_AGG(dd.c_directory_name , ', ') AS directory_names, " +
                "MAX(s.clothing_evaluate_model_scopeid) as clothing_evaluate_model_scopeid, " +
                "MAX(s.c_category_id) as category_id, " +
                "MAX(s.mdclothing_evaluate_modelid) as mdclothing_evaluate_modelid from t_clothing_evaluate_model_scope as s join t_clothing_evaluate_model as m " +
                "on s.c_model_id =m.clothing_evaluate_modelid " +
                "join t_clothing_category_directory as dd on dd.clothing_category_directoryid = ANY(string_to_array(s.c_category_id, ',')) " +
                "where s.c_model_id ='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, modelId));
        System.err.println("records========"+mapList);
        if(mapList.isEmpty()) {
            EntityRecord entityRecord = crudService.newRecord("Clothing_evaluate_model_scope");
            entityRecord.setFieldValue("model_id", modelId);
            entityRecord.setFieldValue("category_id", categoryId);
            entityRecord.setFieldValue("mdClothing_evaluate_modelId", modelId);
            crudService.createRecord(entityRecord);
        }else{
            String clothingEvaluateModelScopeid = (String)mapList.get(0).get("clothing_evaluate_model_scopeid");
            List<EntityRecord> records = crudService.queryListRecord("Clothing_evaluate_model_scope", String.format(" clothing_evaluate_model_scopeId='%s' ", clothingEvaluateModelScopeid), null, null, null);
            EntityRecord entityRecord = records.get(0);
            entityRecord.setFieldValue("category_id", categoryId);
            crudService.updateRecord(entityRecord);
        }
        return null;
    }*/

    /**
     * 选中厂家回显
     * @param modelId
     * @return
     */
    public List<Map<String, Object>> queryenterprise(String modelId) {
        String sql="SELECT " +
                "STRING_AGG(d.c_clothing_name, ', ') AS clothing_names, " +
                "STRING_AGG(distinct s.c_enterprise_id, ', ') AS enterprise_ids " +
                "FROM t_clothing_evaluate_model_scope AS s " +
                "JOIN t_clothing_enterprise_directory AS d " +
                "ON d.clothing_enterprise_directoryid = ANY(string_to_array(s.c_enterprise_id, ',')) " +
                "WHERE s.c_model_id = '%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, modelId));
        return mapList;
    }

    /**
     * 选中品类回显
     * @param modelId
     * @return
     */
    public List<Map<String, Object>> querycategory(String modelId) {
        String sql="SELECT " +
                "STRING_AGG(d.c_directory_name , ', ') AS directory_names, " +
                "STRING_AGG(distinct s.c_category_id, ', ') AS category_ids " +
                "FROM t_clothing_evaluate_model_scope AS s " +
                "JOIN t_clothing_category_directory AS d " +
                "ON d.clothing_category_directoryid = ANY(string_to_array(s.c_category_id, ',')) " +
                "WHERE s.c_model_id ='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, modelId));
        return mapList;
    }

    /**
     * 选中装备回显
     * @param modelId
     * @return
     */
    public List<Map<String, Object>> queryEquipCategory(String modelId) {
        String sql="SELECT " +
                "STRING_AGG(d.c_display_name , ', ') AS directory_names, " +
                "STRING_AGG(distinct s.c_equip_catalog_id, ', ') AS category_ids " +
                "FROM t_clothing_evaluate_model_scope AS s " +
                "JOIN t_equip_catalog AS d " +
                "ON d.equip_catalogid = ANY(string_to_array(s.c_equip_catalog_id, ',')) " +
                "WHERE s.c_model_id ='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, modelId));
        return mapList;
    }

    /**
     * 删除指标信息
     * @param
     * @return
     */
    public boolean deleteTarget(String targetId){
        String sql="select * from t_clothing_evaluate_model_target where clothing_evaluate_model_targetid='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, targetId));
        System.err.println("records========"+mapList);
        if(mapList!=null) {
            String clothingEvaluateModelTargetid =(String) mapList.get(0).get("clothing_evaluate_model_targetid");
            crudService.deleteRecord(ID.valueOf(clothingEvaluateModelTargetid));
            return true;
        }
        return false;
    }

    /**
     * 查询企业列表
     * @return
     */
    public List<Map<String, Object>> queryEvaluateenterprise() {
        String sql="select e.clothing_enterprise_directoryid,e.c_clothing_name,c_province  from t_clothing_enterprise_directory as e ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 查询品类目录列表
     * @return
     */
    public List<Map<String, Object>> queryEvaluatecategory() {
        String sql="select d.c_directory_name,d.clothing_category_directoryid  from t_clothing_category_directory as d  ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 企业id查询评价
     * @param enterpriseId
     * @return
     */
    public List<Map<String, Object>> queryModel(String enterpriseId) {
        String sql="SELECT " +
                "MAX(main.enterprise_ids) as enterprise_ids, " +
                "MAX(main.clothing_names) as clothing_names, " +
                "MAX(main.c_model_name) as c_model_name, " +
                "MAX(main.model_classify) as model_classify, " +
                "MAX(main.c_level_name) as c_level_name, " +
                "MAX(main.tags_classify) as tags_classify, " +
                "MAX(main.target_classify) as target_classify, " +
                "MAX(main.model_id) as model_id, " +
               "jsonb_agg(DISTINCT " +
                "jsonb_build_object( " +
                "'target_classify',main.target_classify, " +
                "'target_name',main.target_name, " +
                "'tags_name', tag_sub.tags_name, " +
                "'if_comment', main.if_comment, " +
                "'if_file', main.if_file, " +
                "'target_id', main.target_id, " +
                "'tags_id', tag_sub.tags_id " +
                ") " +
                ") " +
                "AS indicators, " +
                "jsonb_agg(DISTINCT " +
                "jsonb_build_object( " +
                "'level_name', main.c_level_name, " +
                "'score_range', CONCAT(ROUND(main.score_lower,1), '-', ROUND(main.score_upper, 1)) " +
                ") " +
                ") level_ranges " +
                "FROM ( " +
                "SELECT " +
                "m.clothing_evaluate_modelid AS model_id, " +
                "STRING_AGG(DISTINCT d.clothing_enterprise_directoryid, ',') AS enterprise_ids, " +
                "STRING_AGG(DISTINCT d.c_clothing_name, ',') AS clothing_names, " +
                "m.c_model_name, " +
                "tt.c_target_classify as target_classify, " +
                "tt.clothing_evaluate_targetid AS target_id, " +
                "classify_item.\"label\" as model_classify, " +
                "l.c_level_name, " +
                "l.c_score_lower AS score_lower, " +
                "l.c_score_upper AS score_upper, " +
                "ta.c_if_comment " +
                "AS if_comment, " +
                "ta.c_if_file " +
                "AS if_file, " +
                "tags_item.\"label\" as tags_classify, " +
                "STRING_AGG(DISTINCT tt.c_target_name, ',') AS target_name " +
                "FROM " +
                "t_clothing_evaluate_model_scope AS s " +
                "JOIN " +
                "t_clothing_enterprise_directory AS d " +
                "ON d.clothing_enterprise_directoryid = ANY(string_to_array(s.c_enterprise_id, ',')) " +
                "JOIN t_clothing_evaluate_model AS m " +
                "ON s.c_model_id = m.clothing_evaluate_modelid " +
                "JOIN t_clothing_evaluate_model_level AS l " +
                "ON l.c_model_id = m.clothing_evaluate_modelid " +
                "JOIN t_clothing_evaluate_model_target AS ta " +
                "ON ta.c_model_id = m.clothing_evaluate_modelid " +
                "JOIN t_clothing_evaluate_target AS tt " +
                "ON ta.c_target_id = tt.clothing_evaluate_targetid " +
                "JOIN t_clothing_evaluate_tags AS t " +
                "ON t.clothing_evaluate_tagsid = ANY(string_to_array(ta.c_tags_id, ',')) " +
                "join  t_option_item as classify_item " +
                "ON m.c_model_classify = classify_item.value " +
                "AND classify_item.entityname = 'Clothing_evaluate_model' " +
                "AND classify_item.fieldname = 'model_classify' " +
                "join  t_option_item as tags_item " +
                "ON t.c_tags_classify = tags_item.value " +
                "AND tags_item.entityname = 'Clothing_evaluate_tags' " +
                "AND tags_item.fieldname = 'tags_classify' " +
                "WHERE " +
                "d.clothing_enterprise_directoryid = '%s' " +
                "AND l.isdeleted = 0 " +
                "AND ta.isdeleted = 0 " +
                "GROUP BY " +
                "m.clothing_evaluate_modelid, " +
                "d.clothing_enterprise_directoryid, " +
                "d.c_clothing_name, " +
                "m.c_model_name, " +
                "classify_item.\"label\", " +
                "l.c_level_name, " +
                "l.c_score_lower, " +
                "l.c_score_upper, " +
                "ta.c_if_comment, " +
                "ta.c_if_file, " +
                "tags_item.\"label\", " +
                "tt.c_target_classify, " +
                "tt.c_target_name, " +
                 "tt.clothing_evaluate_targetid " +
                ") AS main " +
                "LEFT JOIN ( " +
                "SELECT " +
                "ta.c_target_id, " +
                "STRING_AGG(DISTINCT g.c_tags_name, ',') AS tags_name, " +
                "STRING_AGG(DISTINCT g.clothing_evaluate_tagsid::TEXT, ',') AS tags_id " +
                "FROM " +
                "t_clothing_evaluate_model_target AS ta " +
                "JOIN t_clothing_evaluate_target AS tt " +
                "ON ta.c_target_id = tt.clothing_evaluate_targetid " +
                "JOIN t_clothing_evaluate_tags AS g " +
                "ON g.clothing_evaluate_tagsid = ANY(string_to_array(ta.c_tags_id, ',')) " +
                "GROUP BY " +
                "ta.c_target_id " +
                ") AS tag_sub " +
                "ON main.target_id = tag_sub.c_target_id " +
                "GROUP BY main.model_id ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, enterpriseId));
        return mapList;
    }

    /**
     * 品类id查询评价
     * @param categoryId
     * @return
     */
    public List<Map<String, Object>> queryModelBycategory(String categoryId) {
        String sql="SELECT " +
                "MAX(main.category_ids) AS category_ids, " +
                "MAX(main.directory_name) AS directory_name, " +
                "MAX(main.c_model_name) AS c_model_name, " +
                "MAX(main.model_classify) AS model_classify, " +
                "MAX(main.tags_classify) AS tags_classify, " +
                "MAX(main.target_classify) AS target_classify, " +
                "MAX(main.model_id) AS model_id, " +
                "jsonb_agg(DISTINCT " +
                "jsonb_build_object( " +
                "'target_classify', main.target_classify, " +
                "'target_name', main.target_name, " +
                "'target_id', main.target_id, " +
                "'tags_name', tag_sub.tags_name, " +
                "'tags_id', tag_sub.tags_id, " +
                "'if_comment', main.if_comment, " +
                "'if_file', main.if_file " +
                ") " +
                ") AS indicators, " +
                "jsonb_agg(DISTINCT " +
                "jsonb_build_object( " +
                "'level_name', main.c_level_name, " +
                "'score_range', CONCAT(ROUND(main.score_lower,1), '-', ROUND(main.score_upper, 1)) " +
                ") " +
                ") level_ranges " +
                "FROM ( " +
                "SELECT " +
                "m.clothing_evaluate_modelid AS model_id, " +
                "STRING_AGG(DISTINCT d.clothing_category_directoryid, ',') AS category_ids, " +
                "STRING_AGG(DISTINCT d.c_directory_name, ',') AS directory_name, " +
                "m.c_model_name, " +
                "tt.c_target_classify AS target_classify, " +
                "tt.clothing_evaluate_targetid AS target_id, " +
                "classify_item.\"label\" model_classify, " +
                "l.c_level_name, " +
                "l.c_score_lower as score_lower, " +
                "l.c_score_upper as score_upper, " +
                "ta.c_if_comment AS if_comment, " +
                "ta.c_if_file AS if_file, " +
                "tags_item.\"label\" AS tags_classify, " +
                "STRING_AGG(DISTINCT tt.c_target_name, ',') AS target_name  " +
                "FROM " +
                "t_clothing_evaluate_model_scope AS s " +
                "JOIN t_clothing_category_directory AS d " +
                "ON d.clothing_category_directoryid = ANY(string_to_array(s.c_category_id, ',')) " +
                "JOIN t_clothing_evaluate_model AS m " +
                "ON s.c_model_id = m.clothing_evaluate_modelid " +
                "JOIN t_clothing_evaluate_model_level AS l " +
                "ON l.c_model_id = m.clothing_evaluate_modelid " +
                "JOIN t_clothing_evaluate_model_target AS ta " +
                "ON ta.c_model_id = m.clothing_evaluate_modelid " +
                "JOIN t_clothing_evaluate_target AS tt " +
                "ON ta.c_target_id = tt.clothing_evaluate_targetid " +
                "JOIN t_clothing_evaluate_tags AS t " +
                "ON t.clothing_evaluate_tagsid = ANY(string_to_array(ta.c_tags_id, ',')) " +
                "join  t_option_item as classify_item " +
                "ON m.c_model_classify = classify_item.value " +
                "AND classify_item.entityname = 'Clothing_evaluate_model' " +
                "AND classify_item.fieldname = 'model_classify' " +
                "join  t_option_item as tags_item " +
                "ON t.c_tags_classify = tags_item.value " +
                "AND tags_item.entityname = 'Clothing_evaluate_tags' " +
                "AND tags_item.fieldname = 'tags_classify' " +
                "WHERE " +
                "d.clothing_category_directoryid = '%s' " +
                "AND l.isdeleted = 0 " +
                "AND ta.isdeleted = 0 " +
                "GROUP BY " +
                "d.clothing_category_directoryid, " +
                "d.c_directory_name," +
                "m.c_model_name," +
                "classify_item.\"label\", " +
                "l.c_level_name," +
                "l.c_score_lower," +
                "l.c_score_upper," +
                "ta.c_if_comment," +
                "ta.c_if_file," +
                "tags_item.\"label\", " +
                "tt.c_target_classify," +
                "m.clothing_evaluate_modelid," +
                "tt.clothing_evaluate_targetid,  " +
                "tt.c_target_name " +
                ") AS main " +
                "LEFT JOIN ( " +
                "SELECT " +
                "ta.c_target_id,  " +
                "STRING_AGG(DISTINCT g.c_tags_name, ',') AS tags_name, " +
                "STRING_AGG(DISTINCT g.clothing_evaluate_tagsid::TEXT, ',') AS tags_id  " +
                "FROM " +
                "t_clothing_evaluate_model_target AS ta " +
                "JOIN t_clothing_evaluate_target AS tt " +
                "ON ta.c_target_id = tt.clothing_evaluate_targetid " +
                "JOIN t_clothing_evaluate_tags AS g " +
                "ON g.clothing_evaluate_tagsid = ANY(string_to_array(ta.c_tags_id, ',')) " +
                "GROUP BY " +
                "ta.c_target_id  " +
                ") AS tag_sub " +
                "ON main.target_id = tag_sub.c_target_id  " +
                "GROUP BY " +
                "main.model_id ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, categoryId));
        return mapList;
    }

    /**
     * 添加数据被装评价分数表与被装评价分数明细表
     * @param scoreparams
     * @return
     */
    public List<Map<String, Object>> createEvaluateScore(Map<String, Object> scoreparams) throws ParseException {

        String distributionDetailsId =(String) scoreparams.get("distribution_details_id");
            String modelId =(String) scoreparams.get("model_id");
            String personId =(String) scoreparams.get("personal_id");
            String enterpriseId =(String) scoreparams.get("enterpriseId");

        Date formattedDate = parseDate(scoreparams.get("evaluate_time"));
            JSONArray list = JSONArray.parseArray(scoreparams.get("list").toString());
            List<BigDecimal> scores = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            JSONObject item = list.getJSONObject(i);
            Object totalScore = item.get("total_score");
            if (totalScore != null) {
                BigDecimal decimal;
                if (totalScore instanceof Number) {
                    decimal = new BigDecimal(totalScore.toString());
                } else {
                    try {
                        decimal = new BigDecimal(totalScore.toString());
                    } catch (NumberFormatException e) {
                        System.err.println("无效分数格式: " + totalScore);
                        continue;
                    }
                }
                scores.add(decimal);
            }
        }
        ID record=null;
            // 计算平均分
            BigDecimal averageScore = calculateAverage(scores);
            String sql="select d.*,e.c_clothing_name from t_clothing_evaluate_data as d " +
                    "join t_clothing_evaluate_model_scope as s on d.c_model_id =s.c_model_id " +
                    "join t_clothing_enterprise_directory  as e on e.clothing_enterprise_directoryid=ANY(string_to_array(s.c_enterprise_id, ',')) " +
                    "where c_distribution_details_id ='%s' and  '%s'=e.clothing_enterprise_directoryid ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, distributionDetailsId, enterpriseId));
        if(mapList.isEmpty()){
                EntityRecord entityRecord= crudService.newRecord("Clothing_evaluate_data");
                entityRecord.setFieldValue("distribution_details_id",distributionDetailsId);
                entityRecord.setFieldValue("model_id",modelId);
                entityRecord.setFieldValue("personal_id",personId);
                entityRecord.setFieldValue("evaluate_time",formattedDate);
                entityRecord.setFieldValue("evaluate_status",1);
                entityRecord.setFieldValue("total_score",averageScore);
                record = crudService.createRecord(entityRecord);
            }else{
            Map<String, Object> map = mapList.get(0);
            Object clothingEvaluateDataId = map.get("clothing_evaluate_dataId");
                record = new ID(clothingEvaluateDataId.toString());
                // 更新主表分数
                EntityRecord mainEntity = crudService.queryRecordById(record);
                mainEntity.setFieldValue("total_score", averageScore);
                crudService.updateRecord(mainEntity);
            }
        // 第二遍遍历：处理子表记录
        for (int i = 0; i < list.size(); i++) {
            JSONObject item = list.getJSONObject(i);
            BigDecimal score = parseScore(item.get("total_score"));
            String evaluateDescribe = item.getString("evaluate_describe");
            JSONArray evaluatePictureArray = item.getJSONArray("evaluate_picture");
            String evaluatePicture = evaluatePictureArray != null ? evaluatePictureArray.toJSONString() : null;
            String targetId = item.getString("target_id");
            // 处理标签列表
            JSONArray tagsArray = item.getJSONArray("tags_id");
            String tagsId = "";
            if (tagsArray != null && !tagsArray.isEmpty()) {
                StringBuilder tagNames = new StringBuilder();
                for (int j = 0; j < tagsArray.size(); j++) {
                    JSONObject tagObj = tagsArray.getJSONObject(j);
                    if (tagObj.getBooleanValue("status")) {
                        tagNames.append(tagObj.getString("tags_id"));
                        if (j < tagsArray.size() - 1) {
                            tagNames.append(",");
                        }
                    }
                }
                tagsId = tagNames.toString();
            }


            // 检查子表记录是否存在
            List<EntityRecord> detailRecords = crudService.queryListRecord(
                    "Clothing_evaluate_data_info",
                    String.format("mdClothing_evaluate_dataId = '%s' AND target_id = '%s'", record, targetId),
                    null, null, null, null
            );


            if (detailRecords.isEmpty()) {
                EntityRecord detailRecord = crudService.newRecord("Clothing_evaluate_data_info");
                detailRecord.setFieldValue("mdClothing_evaluate_dataId", record);
                detailRecord.setFieldValue("status_info", 1);
                detailRecord.setFieldValue("data_id", record);
                detailRecord.setFieldValue("target_id", targetId);
                detailRecord.setFieldValue("tags_id", tagsId);
                // 设置分数和其他字段
                detailRecord.setFieldValue("evaluate_score", score);
                detailRecord.setFieldValue("evaluate_comment", evaluateDescribe);
                detailRecord.setFieldValue("evaluate_files", evaluatePicture);
                crudService.createRecord(detailRecord);
            } else {
                for (EntityRecord entityRecord : detailRecords) {
                    entityRecord.setFieldValue("evaluate_score", score);
                    entityRecord.setFieldValue("evaluate_comment", evaluateDescribe);
                    entityRecord.setFieldValue("evaluate_files", evaluatePicture);
                    entityRecord.setFieldValue("target_id", targetId);
                    entityRecord.setFieldValue("tags_id", tagsId);
                    crudService.updateRecord(entityRecord);
                }
            }

        }

            EntityRecord detailRecord = crudService.queryById(new ID(distributionDetailsId));
            detailRecord.setFieldValue("status_info", 7);
            crudService.updateRecord(detailRecord);
        return  null;
    }
    // 日期解析并转换为 Date 类型
    private Date parseDate(Object timeObj) {
        if (timeObj == null || !(timeObj instanceof String)) return null;
        String timeStr = (String) timeObj;
        timeStr = timeStr.replaceAll("-", "/");
        try {
            LocalDate localDate = LocalDate.parse(timeStr,
                    DateTimeFormatter.ofPattern("[yyyy/M/d][yyyy/MM/d][yyyy/M/dd][yyyy/MM/dd]"));
            return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException e) {
            System.err.println("日期解析错误: " + timeStr);
            return null;
        }
    }
    // 解析分数（处理整数、小数、字符串格式）
    private BigDecimal parseScore(Object scoreObj) {
        if (scoreObj == null) return null;

        try {
            if (scoreObj instanceof Number) {
                // 处理数字类型（包括整数和小数）
                return new BigDecimal(scoreObj.toString());
            } else if (scoreObj instanceof String) {
                // 处理字符串类型
                return new BigDecimal((String) scoreObj);
            }
        } catch (NumberFormatException e) {
            System.err.println("无效分数格式: " + scoreObj);
        }

        return null;
    }
    // 计算平均分
    private BigDecimal calculateAverage(List<BigDecimal> scores) {
        if (scores.isEmpty()) return null;

        BigDecimal sum = scores.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return sum.divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
    }

/**
 * 评价详情
 *
 */
public List<Map<String, Object>> queryEvaluateScoredetail(String detailsId) {
    String sql="SELECT " +
            "dd.c_model_id AS model_id, " +
            "dd.c_distribution_details_id AS distribution_details_id, " +
            "dd.c_personal_id AS personal_id, " +
            "TO_CHAR(dd.c_evaluate_time, 'YYYY/MM/DD') AS evaluate_time, " +
            "jsonb_agg(DISTINCT " +
            "jsonb_build_object( " +
            "'target_classify',ta.c_target_classify, " +
            "'total_score', d.c_evaluate_score, " +
            "'evaluate_describe', d.c_evaluate_comment, " +
            "'evaluate_picture', d.c_evaluate_files, " +
            "'level_name', l.c_level_name, " +
            "'tags_id', ( " +
            "SELECT jsonb_agg  (distinct jsonb_build_object( " +
            "'tags_id', t.clothing_evaluate_tagsid, " +
            "'name', t.c_tags_name, " +
            "'status', true " +
            ")) " +
            "FROM t_clothing_evaluate_tags t " +
            "WHERE t.clothing_evaluate_tagsid = ANY(string_to_array(d.c_tags_id, ',')) " +
            "), " +
            "'target_id', ta.c_target_name  " +
            ") " +
            ") AS list " +
            "FROM t_clothing_evaluate_data_info d " +
            "JOIN t_clothing_evaluate_data dd ON d.c_data_id = dd.clothing_evaluate_dataid " +
            "JOIN t_clothing_evaluate_target ta ON d.c_target_id = ta.clothing_evaluate_targetid " +
            "join t_clothing_evaluate_model_target tt on tt.c_model_id=dd.c_model_id " +
            "join t_clothing_evaluate_model_level l on l.c_model_id=dd.c_model_id " +
            "AND d.c_evaluate_score > l.c_score_lower AND d.c_evaluate_score <= l.c_score_upper " +
            "WHERE dd.c_distribution_details_id = '%s' " +
            "AND d.isdeleted = 0 " +
            "GROUP BY " +
            "dd.c_model_id, " +
            "dd.c_distribution_details_id, " +
            "dd.c_personal_id, " +
            "dd.c_evaluate_time ";
    List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, detailsId));
    return mapList;
}



/**
 * 厂家评价审核
 */
public Map<String, Object> queryEvaluateScore(Map<String, Object> params) {
    Map<String, Object> result = new HashMap<>();
    Object statusInfoObj = params.get("status_info");
    String statusInfo=statusInfoObj != null ? statusInfoObj.toString() : null;
    String enterpriseId =(String) params.get("enterprise_id");
    String plannedBatchId =(String) params.get("planned_batch_id");

    String sql="select distinct de.c_planned_batch_id,status_item.\"label\" as status,dd.c_clothing_name, " +
            "ud.c_user_name,b.c_batch_name, dd.c_clothing_name ,d.c_evaluate_time,d.c_model_id ,d.c_personal_id , " +
            "d.c_total_score,d.c_distribution_details_id, " +
            "d.c_model_id " +
            "from t_clothing_evaluate_data as d " +
            "join t_clothing_distribution_details as de on d.c_distribution_details_id =de.clothing_distribution_detailsid " +
            "join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id " +
            "join t_clothing_enterprise_directory  as dd on dd.clothing_enterprise_directoryid =ANY(string_to_array(s.c_enterprise_id, ',')) " +
            "join t_clothing_plan_batch as b on de.c_planned_batch_id=b.clothing_plan_batchId " +
            "join t_clothing_distributionpersonnel as o on d.c_personal_id=o.c_user_id " +
            "join t_clothing_user as u on o.c_user_id=u.clothing_userid " +
            "join t_user_details as ud on u.c_user_detail=ud.user_detailsid " +
            "join t_option_item as status_item " +
            "ON d.c_evaluate_status = status_item.value " +
            "AND status_item.entityname = 'Clothing_evaluate_data' " +
            "AND status_item.fieldname = 'evaluate_status'" +
            "where 1=1 ";
    if(statusInfo!=null && !statusInfo.equals("")){
        sql+=" and d.c_evaluate_status ='"+statusInfo+"'";
    }
    if(enterpriseId!=null && !enterpriseId.isEmpty()){
        sql+=" and dd.clothing_enterprise_directoryid ='"+enterpriseId+"'";
    }
    if (plannedBatchId!= null &&!plannedBatchId.isEmpty()) {
        sql += " and de.c_planned_batch_id = '" + plannedBatchId + "'";
    }
    List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql+"and d.isdeleted=0 and de.c_status_info=7 "));
    result.put("data",mapList);
    result.put("code",200);
    result.put("msg","success");
    return result;
}

    /**
     * 产品评价审核
     */
    public Map<String, Object> queryCategoryEvaluateScore(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        Object statusInfo = params.get("status_info");
        String categoryId =(String) params.get("category_id");
        String plannedBatchId =(String) params.get("planned_batch_id");

        String sql=" select DISTINCT  de.c_planned_batch_id,ed.c_clothing_name,status_item.\"label\" AS status," +
                "ud.c_user_name,b.c_batch_name,dd.c_directory_name ,d.c_evaluate_time,d.c_personal_id , " +
                "d.c_total_score,d.c_distribution_details_id, " +
                "d.c_model_id " +
                "from t_clothing_evaluate_data as d " +
                "join t_clothing_distribution_details as de on d.c_distribution_details_id =de.clothing_distribution_detailsid " +
                "join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id " +
                "join t_clothing_enterprise_directory as ed on ed.clothing_enterprise_directoryid=ANY(string_to_array(s.c_enterprise_id, ',')) " +
                "join t_clothing_category_directory  as dd on dd.clothing_category_directoryid =ANY(string_to_array(s.c_category_id, ',')) " +
                "join t_clothing_plan_batch as b on de.c_planned_batch_id=b.clothing_plan_batchId " +
                "join t_clothing_distributionpersonnel as o on d.c_personal_id=o.c_user_id " +
                "join t_clothing_user as u on o.c_user_id=u.clothing_userid " +
                "join t_user_details as ud on u.c_user_detail=ud.user_detailsid  " +
                "join t_option_item as status_item " +
                "ON d.c_evaluate_status = status_item.value " +
                "AND status_item.entityname = 'Clothing_evaluate_data' " +
                "AND status_item.fieldname = 'evaluate_status'" +
                "where 1=1 ";
        if(statusInfo!=null && !statusInfo.equals("")){
            sql+=" and d.c_evaluate_status ='"+statusInfo+"'";
        }
        if(categoryId!=null && !categoryId.isEmpty()){
            sql+=" and dd.clothing_category_directoryid='"+categoryId+"'";
        }
        if (plannedBatchId!= null &&!plannedBatchId.isEmpty()) {
            sql += " and de.c_planned_batch_id = '" + plannedBatchId + "'";
        }
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql+" and d.isdeleted=0 and  de.c_status_info=7 "));
        result.put("data",mapList);
        result.put("code",200);
        result.put("msg","success");
        return result;
    }

    /**
     * 评价统计
     */
    public List<Map<String, Object>> queryEvaluateTotal(String plannedBatchId,String enterpriseId) {
        String sql=" select distinct de.c_planned_batch_id,e.clothing_enterprise_directoryid,MAX(b.c_batch_name) as batc_nameh, " +
                "MAX(e.c_clothing_name) as clothing_name, " +
                "STRING_AGG(t.c_target_name, ', ') AS target_names, " +
                "STRING_AGG(i.c_evaluate_score::TEXT, ', ') as evaluate_score, " +
                "MAX(d.c_total_score) as total_score  from t_clothing_evaluate_data_info as i " +
                "join t_clothing_evaluate_target as t on i.c_target_id =t.clothing_evaluate_targetid " +
                "join t_clothing_evaluate_data  as d on i.c_data_id=d.clothing_evaluate_dataid " +
                "join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id " +
                "join t_clothing_enterprise_directory as e on e.clothing_enterprise_directoryid=ANY(string_to_array(s.c_enterprise_id, ',')) " +
                "join t_clothing_distribution_details as de on d.c_distribution_details_id =de.clothing_distribution_detailsid " +
                "join t_clothing_plan_batch as b on de.c_planned_batch_id=b.clothing_plan_batchId " +
                "where 1=1 ";
        if(plannedBatchId!=null && !plannedBatchId.isEmpty()){
            sql+=" and de.c_planned_batch_id='"+plannedBatchId+"'";
        }
        if(enterpriseId!=null && !enterpriseId.isEmpty()){
            sql+=" and e.clothing_enterprise_directoryid='"+enterpriseId+"'";
        }
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql+"and d.isdeleted=0 and i.c_status_info=1 GROUP BY de.c_planned_batch_id,e.clothing_enterprise_directoryid "));
        return mapList;
    }

    /**
     * 产品评价统计
     * @param plannedBatchId
     * @param categoryId
     * @return
     */
    public List<Map<String, Object>> queryEvaluatecategoryTotal(String plannedBatchId,String categoryId) {
        String plansql="";
        String categorysql="";
        if(plannedBatchId!=null && !plannedBatchId.isEmpty()){
            plansql+=" and de.c_planned_batch_id='"+plannedBatchId+"'";
        }
        if(categoryId!=null && !categoryId.isEmpty()){
            categorysql+=" and e.clothing_category_directoryid='"+categoryId+"'";
        }
        String sql="select distinct de.c_planned_batch_id,e.clothing_category_directoryid,MAX(b.c_batch_name) as batc_nameh, \n" +
                "                MAX(e.c_directory_name) as clothing_name, \n" +
                "                STRING_AGG(t.c_target_name, ', ') AS target_names,\n" +
                "                STRING_AGG(i.c_evaluate_score::TEXT, ', ') as evaluate_score, \n" +
                "                MAX(d.c_total_score) as total_score  from t_clothing_evaluate_data_info as i \n" +
                "              LEFT   join t_clothing_evaluate_target as t on i.c_target_id =t.clothing_evaluate_targetid \n" +
                "              LEFT   join t_clothing_evaluate_data  as d on i.c_data_id=d.clothing_evaluate_dataid \n" +
                "             LEFT    join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id \n" +
                "             LEFT    join t_clothing_category_directory as e on e.clothing_category_directoryid=ANY(string_to_array(s.c_category_id, ',')) \n" +
                categorysql + " "  +
                "              LEFT   join t_clothing_distribution_details as de on d.c_distribution_details_id =de.clothing_distribution_detailsid \n" +
                "             LEFT    join t_clothing_plan_batch as b on de.c_planned_batch_id=b.clothing_plan_batchId  " +
                "WHERE d.isdeleted=0 and i.c_status_info=1 " +
                plansql + " " +
                " GROUP BY de.c_planned_batch_id,e.clothing_category_directoryid ";

       /* String sql="SELECT " +
                "        de.c_planned_batch_id, " +
                "       e.clothing_category_directoryid," +
                "       MAX(b.c_batch_name) as batch_name, " +
                "     MAX(e.c_directory_name) as clothing_name, " +
                "   STRING_AGG(COALESCE(t.c_target_name, 'N/A'), ', ') AS target_names, " +
                "    STRING_AGG(COALESCE(i.c_evaluate_score::TEXT, 'N/A'), ', ') as evaluate_score, " +
                "   MAX(COALESCE(d.c_total_score, 0)) as total_score " +
                "     FROM t_clothing_evaluate_data_info as i " +
                "    LEFT JOIN t_clothing_evaluate_target as t on i.c_target_id = t.clothing_evaluate_targetid " +
                "  LEFT JOIN t_clothing_evaluate_data as d on i.c_data_id = d.clothing_evaluate_dataid " +
                "     LEFT JOIN t_clothing_evaluate_model_scope as s on s.c_model_id = d.c_model_id " +
                "    LEFT JOIN t_clothing_category_directory as e " +
                "  ON e.clothing_category_directoryid = ANY(string_to_array(s.c_category_id, ',')) " +

                "    LEFT JOIN t_clothing_distribution_details as de " +
                "  ON d.c_distribution_details_id = de.clothing_distribution_detailsid " +
                "   LEFT JOIN t_clothing_plan_batch as b " +
                " ON de.c_planned_batch_id = b.clothing_plan_batchId " +
                "  WHERE d.isdeleted=0 and i.c_status_info=1 " +
                 plansql + " " +
                "  GROUP BY de.c_planned_batch_id, e.clothing_category_directoryid ";*/
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 评价审核通过接口
     */
    public List<Map<String, Object>> updateStatus(String detailsid,String enterpriseId) {
        String sql="select distinct status_item.\"label\" AS c_evaluate_status,de.c_planned_batch_id,ud.c_user_name,b.c_batch_name, dd.c_clothing_name ,d.c_evaluate_time,d.c_model_id ,d.c_personal_id ,d.c_total_score,d.c_distribution_details_id, " +
                "d.c_model_id,d.clothing_evaluate_dataid " +
                "from t_clothing_evaluate_data as d " +
                "join t_clothing_distribution_details as de on d.c_distribution_details_id =de.clothing_distribution_detailsid " +
                "join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id " +
                "join t_clothing_enterprise_directory  as dd on dd.clothing_enterprise_directoryid =ANY(string_to_array(s.c_enterprise_id, ',')) " +
                "join t_clothing_plan_batch as b on de.c_planned_batch_id=b.clothing_plan_batchId " +
                "join t_user_details as ud on d.c_personal_id= ud.c_user_id\n" +
                " join t_user as uu on ud.c_user_id=uu.userid\n" +
                "join t_option_item as status_item " +
                "ON d.c_evaluate_status = status_item.value " +
                "AND status_item.entityname = 'Clothing_evaluate_data' " +
                "AND status_item.fieldname = 'evaluate_status'" +
                "where d.c_distribution_details_id='%s' and d.isdeleted=0 and de.c_status_info=7 and d.c_evaluate_status=1 and dd.clothing_enterprise_directoryid='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, detailsid, enterpriseId));
        if(!mapList.isEmpty()){
            for (Map<String, Object> map : mapList) {
                Object cEvaluateStatus = map.get("c_evaluate_status");
                String clothingEvaluateDataid =(String) map.get("clothing_evaluate_dataid");
                if(cEvaluateStatus.equals("已提交")){
                    EntityRecord entityRecord = crudService.queryRecordById(new ID(clothingEvaluateDataid));
                    entityRecord.setFieldValue("evaluate_status", 2);
                    crudService.updateRecord(entityRecord);
                }
            }
        }
        return null;
    }

    /**
     * 产品评价审核通过接口
     */
    public List<Map<String, Object>> updateCategoryStatus(String detailsid,String categoryId) {
        String sql="select distinct status_item.\"label\" AS c_evaluate_status,de.c_planned_batch_id,ud.c_user_name,\n" +
                "               b.c_batch_name, d.c_evaluate_time,d.c_model_id ,d.c_personal_id ,d.c_total_score,d.c_distribution_details_id, \n" +
                "                d.c_model_id,d.clothing_evaluate_dataid,ed.c_directory_name \n" +
                "                from t_clothing_evaluate_data as d \n" +
                "                join t_clothing_distribution_details as de on d.c_distribution_details_id =de.clothing_distribution_detailsid \n" +
                "                join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id \n" +
                "                join t_clothing_category_directory  as ed on ed.clothing_category_directoryid =ANY(string_to_array(s.c_category_id, ',')) \n" +
                "                join t_clothing_plan_batch as b on de.c_planned_batch_id=b.clothing_plan_batchId \n" +
                "                join t_user_details as ud on d.c_personal_id= ud.c_user_id\n" +
                "                join t_user as uu on ud.c_user_id=uu.userid\n" +
                "                join t_option_item as status_item \n" +
                "                ON d.c_evaluate_status = status_item.value \n" +
                "                AND status_item.entityname = 'Clothing_evaluate_data' \n" +
                "                AND status_item.fieldname = 'evaluate_status'" +
                "where d.c_distribution_details_id='%s' and d.isdeleted=0 and de.c_status_info=7 and d.c_evaluate_status=1 and ed.clothing_category_directoryid='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, detailsid, categoryId));
        if(!mapList.isEmpty()){
            for (Map<String, Object> map : mapList) {
                Object cEvaluateStatus = map.get("c_evaluate_status");
                String clothingEvaluateDataid =(String) map.get("clothing_evaluate_dataid");
                if(cEvaluateStatus.equals("已提交")){
                    EntityRecord entityRecord = crudService.queryRecordById(new ID(clothingEvaluateDataid));
                    entityRecord.setFieldValue("evaluate_status", 2);
                    crudService.updateRecord(entityRecord);
                }
            }
        }
        return null;
    }
}
