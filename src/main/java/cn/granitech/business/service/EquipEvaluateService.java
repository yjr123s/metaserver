package cn.granitech.business.service;


import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class EquipEvaluateService extends BaseService {
    @Autowired
    CrudService crudService;

    /**
     * 装备评价统计
     * @param catalogId
     * @return
     */
    public List<Map<String, Object>> queryCategoryEvaluateScore(String catalogId){
        if ("null".equals(catalogId)) {
            catalogId = null;
        }

        String sql=" SELECT distinct c.equip_catalogid,MAX(c.c_display_name) AS name,d.c_personal_id,\n" +
                "                    t.c_target_name AS target_names,d.c_evaluate_time, \n" +
                "                                i.c_evaluate_score::TEXT AS evaluate_score,MAX(d.c_total_score) AS total_score\n" +
                "                                FROM (\n" +
                "                                  SELECT DISTINCT s.c_model_id,\n" +
                "                                 unnest(string_to_array(COALESCE(s.c_equip_catalog_id, ''), ',')) AS equip_catalog_id\n" +
                "                                  FROM t_clothing_evaluate_model_scope s\n" +
                "                                 WHERE s.c_equip_catalog_id IS NOT null AND s.c_equip_catalog_id != ''\n" +
                "                                ) AS valid_catalogs\n" +
                "                                LEFT JOIN t_equip_catalog c \n" +
                "                                  ON c.equip_catalogid = valid_catalogs.equip_catalog_id\n" +
                "                              LEFT JOIN t_clothing_evaluate_model_scope s \n" +
                "                                  ON s.c_model_id = valid_catalogs.c_model_id\n" +
                "                                LEFT JOIN t_clothing_evaluate_data d \n" +
                "                                 ON d.c_model_id = s.c_model_id\n" +
                "                                  AND d.isdeleted = 0\n" +
                "                                LEFT JOIN t_clothing_evaluate_data_info i \n" +
                "                                  ON i.mdclothing_evaluate_dataid = d.clothing_evaluate_dataid \n" +
                "                                  AND i.c_status_info = 1\n" +
                "                                LEFT JOIN t_clothing_evaluate_target t \n" +
                "                                 ON t.clothing_evaluate_targetid = i.c_target_id \n" +
                "                                 AND t.c_target_classify = 3 where 1=1 ";
        if(catalogId!=null && !catalogId.isEmpty()){
            String[] ids = catalogId.split(",");
            // 转换为 'id1','id2','id3' 格式
            String inClause = Arrays.stream(ids)
                    .map(id -> "'" + id.trim() + "'") // 每个ID加单引号
                    .collect(Collectors.joining(",", "(", ")")); // 用括号包裹
            // 拼接条件
            sql += " AND c.equip_catalogid IN " + inClause;
        }
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql + " and c.isdeleted=0\n" +
                "  and c.equip_catalogid IS NOT null and d.c_evaluate_time is not null GROUP BY c.equip_catalogid,\n" +
                "                    c.c_display_name,d.c_personal_id,c_target_name,i.c_evaluate_score,d.c_evaluate_time ");
        return mapList;
    }



    /**
     * 装备评价统计详情
     * @param equipcatalogid
     * @return
     */
    public List<Map<String, Object>> queryEvaluateScoredetail(String equipcatalogid) {
        String sql="  SELECT \n" +
                "                 dd.c_model_id AS model_id, \n" +
                "                 dd.c_distribution_details_id AS distribution_details_id, \n" +
                "                dd.c_personal_id AS personal_id,\n" +
                "                dd.c_equip_assets_id as assets_id,\n" +
                "                 TO_CHAR(dd.c_evaluate_time, 'YYYY/MM/DD') AS evaluate_time, \n" +
                "                 jsonb_agg(DISTINCT \n" +
                "                 jsonb_build_object( \n" +
                "                 'target_classify',ta.c_target_classify, \n" +
                "                'total_score', d.c_evaluate_score, \n" +
                "                 'evaluate_describe', d.c_evaluate_comment,\n" +
                "                'evaluate_picture', d.c_evaluate_files,\n" +
                "                 'level_name', l.c_level_name, \n" +
                "                 'tags_id', (\n" +
                "                 SELECT jsonb_agg  (distinct jsonb_build_object( \n" +
                "                 'tags_id', t.clothing_evaluate_tagsid, \n" +
                "                'name', t.c_tags_name, \n" +
                "                 'status', true \n" +
                "                 )) \n" +
                "                   FROM t_clothing_evaluate_tags t \n" +
                "                 WHERE t.clothing_evaluate_tagsid = ANY(string_to_array(d.c_tags_id, ','))\n" +
                "                 ), \n" +
                "                'target_id', ta.c_target_name \n" +
                "                 ) \n" +
                "                 ) AS list \n" +
                "                 FROM t_clothing_evaluate_data_info d\n" +
                "                 JOIN t_clothing_evaluate_data dd ON d.c_data_id = dd.clothing_evaluate_dataid \n" +
                "                JOIN t_clothing_evaluate_target ta ON d.c_target_id = ta.clothing_evaluate_targetid \n" +
                "                 join t_clothing_evaluate_model_target tt on tt.c_model_id=dd.c_model_id \n" +
                "                 join t_clothing_evaluate_model_level l on l.c_model_id=dd.c_model_id \n" +
                "                  AND d.c_evaluate_score > l.c_score_lower AND d.c_evaluate_score <= l.c_score_upper \n" +
                "                 where dd.c_equip_assets_id='%s'\n" +
                "                 AND d.isdeleted = 0 \n" +
                "                 GROUP BY \n" +
                "                 dd.c_model_id, \n" +
                "                 dd.c_distribution_details_id,\n" +
                "                 dd.c_personal_id,\n" +
                "                 dd.c_equip_assets_id,\n" +
                "                 dd.c_evaluate_time    ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, equipcatalogid));
        return mapList;
    }

    public List<Map<String, Object>> updateCategoryStatus(String catalogId,String assetsid) {
        String sql="select distinct status_item.\"label\" AS c_evaluate_status,\n" +
                " d.c_evaluate_time,d.c_model_id ,ud.c_user_name,\n" +
                " d.c_personal_id ,d.c_total_score,d.c_distribution_details_id,c.equip_catalogid, \n" +
                " d.c_model_id,d.clothing_evaluate_dataid,d.c_equip_assets_id ,c.c_catalogue_name\n" +
                " from t_clothing_evaluate_data as d \n" +
                " join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id \n" +
                " left join t_equip_catalog as c on c.equip_catalogid =ANY(string_to_array(s.c_equip_catalog_id, ','))\n" +
                " left join t_user_details as ud on d.c_personal_id=ud.c_user_id\n" +
                "join t_option_item as status_item \n" +
                " ON d.c_evaluate_status = status_item.value\n" +
                " AND status_item.entityname = 'Clothing_evaluate_data' \n" +
                "AND status_item.fieldname = 'evaluate_status'\n" +
                "where  d.isdeleted=0 and \n" +
                " d.c_evaluate_status=1   and c.equip_catalogid='%s' and d.c_equip_assets_id='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,catalogId,assetsid));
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
     * 评价审核
     */
    public Map<String, Object> queryEvaluateScore(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        Object statusInfo = params.get("status");
        String assetsId =(String) params.get("catalogId");
        String equipname =(String) params.get("equipname");
        int pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;


        String sql=" select DISTINCT  c.equip_catalogid,c.c_thumbnail,status_item.\"label\" AS status,\n" +
                " d.c_evaluate_time,d.c_personal_id , \n" +
                " d.c_total_score,d.c_distribution_details_id, \n" +
                " d.c_model_id,ud.c_user_name,c.c_catalogue_name\n" +
                " from t_clothing_evaluate_data as d  \n" +
                " join t_clothing_evaluate_model_scope as s on s.c_model_id =d.c_model_id\n" +
                " join t_equip_catalog  as c on c.equip_catalogid =ANY(string_to_array(s.c_equip_catalog_id, ',')) \n" +
                " left join t_user_details as ud on d.c_personal_id=ud.c_user_id\n" +
                " join t_option_item as status_item \n" +
                " ON d.c_evaluate_status = status_item.value \n" +
                "  AND status_item.entityname = 'Clothing_evaluate_data' \n" +
                " AND status_item.fieldname = 'evaluate_status' and d.c_evaluate_time is not null " +
                "where 1=1 ";
        if(statusInfo!=null && !statusInfo.equals("")){
            sql+=" and d.c_evaluate_status ='"+statusInfo+"'";
        }
        if(assetsId!=null && !assetsId.isEmpty()){
            sql+=" and c.equip_catalogid='"+assetsId+"'";
        }
        if(equipname!=null && !equipname.isEmpty()){
            sql += " AND c.c_display_name LIKE '%" + equipname + "%'";
        }
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + " and d.isdeleted=0) AS temp";
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        int total = countList != null && !countList.isEmpty() ?
                Integer.parseInt(countList.get(0).get("total").toString()) : 0;
        sql += " and d.isdeleted=0 LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        result.put("data",mapList);
        result.put("total",total);
        result.put("code",200);
        result.put("msg","success");
        return result;
    }

    /**
     * 装备评价查询列表
     * @param equipcatalogid
     * @return
     */
    public List<Map<String, Object>> queryEquipcatalog(String equipcatalogid) {
        String sql="SELECT c.equip_catalogid,COALESCE(parent_catalog.c_display_name) AS parent_name,\n" +
                "c.c_thumbnail,c.c_display_name,c.c_whole_code,i.\"label\" AS state_label\n" +
                "FROM t_equip_catalog AS c LEFT JOIN \n" +
                "t_equip_catalog AS parent_catalog \n" +
                "ON c.c_parent_id = parent_catalog.equip_catalogid\n" +
                "LEFT JOIN t_option_item i ON c.c_state = i.value AND i.entityname = 'Equip_catalog' \n" +
                "AND i.fieldname = 'state' WHERE c.isdeleted = 0 AND c.c_selectable = 1 " +
                "and c.equip_catalogid='%s' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,equipcatalogid));
        return mapList;
    }

    /**
     * 查询评价项、分数
     * @param equipcatalogid
     * @return
     */
    public List<Map<String, Object>> queryModel(String equipcatalogid) {
        String sql="SELECT \n" +
                "MAX(main.equip_catalog_ids) as equip_catalog_ids,\n" +
                " MAX(main.equip_names) as equip_names, " +
                "  MAX(main.model_id) AS model_id,\n" +
                "  MAX(main.c_model_name) AS c_model_name,\n" +
                "  MAX(main.model_classify) AS model_classify,\n" +
                "  jsonb_agg(DISTINCT \n" +
                "    jsonb_build_object(\n" +
                "      'target_id', main.target_id,\n" +
                "      'target_name', main.target_name,\n" +
                "      'target_classify', main.target_classify,\n" +
                "      'tags_name', tag_sub.tags_name,\n" +
                "      'tags_id', tag_sub.tags_id,\n" +
                "      'if_comment', main.if_comment,  \n" +
                "      'if_file', main.if_file          \n" +
                "    )\n" +
                "  ) AS indicators,\n" +
                "  jsonb_agg(DISTINCT \n" +
                "    jsonb_build_object(\n" +
                "      'level_name', main.c_level_name,\n" +
                "      'score_range', CONCAT(ROUND(main.score_lower, 1), '-', ROUND(main.score_upper, 1))\n" +
                "    )\n" +
                "  ) AS level_ranges\n" +
                "FROM (\n" +
                "  SELECT \n" +
                "    m.clothing_evaluate_modelid AS model_id,\n" +
                " STRING_AGG(DISTINCT e.equip_catalogid, ',') AS equip_catalog_ids, \n" +
                "            STRING_AGG(DISTINCT e.c_catalogue_name, ',') AS equip_names, " +
                "    m.c_model_name,\n" +
                "    classify_item.\"label\" AS model_classify, \n" +
                "    tt.clothing_evaluate_targetid AS target_id,\n" +
                "    tt.c_target_name AS target_name,          \n" +
                "    tt.c_target_classify AS target_classify,  \n" +
                "    l.c_level_name,                           \n" +
                "    l.c_score_lower AS score_lower,        \n" +
                "    l.c_score_upper AS score_upper,        \n" +
                "    ta.c_if_comment AS if_comment,           \n" +
                "    ta.c_if_file AS if_file                   \n" +
                "  FROM \n" +
                "    t_clothing_evaluate_model AS m\n" +
                "  JOIN t_clothing_evaluate_model_scope AS s \n" +
                "    ON s.c_model_id = m.clothing_evaluate_modelid\n" +
                "  JOIN t_equip_catalog AS e \n" +
                "    ON e.equip_catalogid = ANY(string_to_array(s.c_equip_catalog_id, ','))\n" +
                "  JOIN t_clothing_evaluate_model_level AS l \n" +
                "    ON l.c_model_id = m.clothing_evaluate_modelid \n" +
                "    AND l.isdeleted = 0\n" +
                "  JOIN t_clothing_evaluate_model_target AS ta \n" +
                "    ON ta.c_model_id = m.clothing_evaluate_modelid \n" +
                "    AND ta.isdeleted = 0\n" +
                "  JOIN t_clothing_evaluate_target AS tt \n" +
                "    ON ta.c_target_id = tt.clothing_evaluate_targetid\n" +
                "  JOIN t_option_item AS classify_item \n" +
                "    ON m.c_model_classify = classify_item.value \n" +
                "    AND classify_item.entityname = 'Clothing_evaluate_model' \n" +
                "    AND classify_item.fieldname = 'model_classify'\n" +
                "  WHERE \n" +
                "    1=1 and %s\n" +
                "  GROUP BY \n" +
                "    m.clothing_evaluate_modelid,\n" +
                "    m.c_model_name,\n" +
                "    classify_item.\"label\",\n" +
                "    tt.clothing_evaluate_targetid,\n" +
                "    tt.c_target_name,\n" +
                "    tt.c_target_classify,\n" +
                "    l.c_level_name,\n" +
                "    l.c_score_lower,\n" +
                "    l.c_score_upper,\n" +
                "    ta.c_if_comment,\n" +
                "    ta.c_if_file\n" +
                ") AS main\n" +
                "LEFT JOIN (\n" +
                "  SELECT \n" +
                "    ta.c_target_id,\n" +
                "    STRING_AGG(DISTINCT g.c_tags_name, ',') AS tags_name, \n" +
                "    STRING_AGG(DISTINCT g.clothing_evaluate_tagsid::TEXT, ',') AS tags_id \n" +
                "  FROM \n" +
                "    t_clothing_evaluate_model_target AS ta\n" +
                "  JOIN t_clothing_evaluate_tags AS g \n" +
                "    ON g.clothing_evaluate_tagsid = ANY(string_to_array(ta.c_tags_id, ','))\n" +
                "  GROUP BY \n" +
                "    ta.c_target_id\n" +
                ") AS tag_sub \n" +
                "  ON main.target_id = tag_sub.c_target_id\n" +
                "GROUP BY \n" +
                "  main.model_id ";
        if (ObjectUtil.isNotEmpty(equipcatalogid)) {
            sql = String.format(sql, " e.equip_catalogid = '" + equipcatalogid + "'");
        }else {
            sql = String.format(sql, " 1=1");
        }
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 添加数据评价分数表与被装评价分数明细表
     * @param scoreparams
     * @return
     */
    public List<Map<String, Object>> createEvaluateScore(Map<String, Object> scoreparams) throws ParseException {

        String modelId =(String) scoreparams.get("model_id");
        String personId =(String) scoreparams.get("personal_id");
        String equipcatalogid =(String) scoreparams.get("equipcatalogid");
        String equipAssetsId = (String)scoreparams.get("equip_assets_id");
        String overallDescribe = (String) scoreparams.get("overall_describe"); // 汇总的描述
        String overallPicture = (String) scoreparams.get("overall_picture"); // 汇总的图片（JSON字符串）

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
        String sql="  select d.*,e.c_catalogue_name from t_clothing_evaluate_data as d \n" +
                "                join t_clothing_evaluate_model_scope as s on d.c_model_id =s.c_model_id \n" +
                "                join t_equip_catalog AS e \n" +
                "    ON e.equip_catalogid = ANY(string_to_array(s.c_equip_catalog_id, ','))\n" +
                "                where  d.c_equip_assets_id = '%s' order by createdon desc ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, equipAssetsId));
        if(mapList.isEmpty()){
            EntityRecord entityRecord= crudService.newRecord("Clothing_evaluate_data");
            entityRecord.setFieldValue("equip_assets_id",equipcatalogid);
            entityRecord.setFieldValue("model_id",modelId);
            entityRecord.setFieldValue("personal_id",personId);
            entityRecord.setFieldValue("evaluate_time",new Date());
            entityRecord.setFieldValue("personal_id", personId);
            entityRecord.setFieldValue("evaluate_describe",overallDescribe);
            entityRecord.setFieldValue("evaluate_picture",overallPicture);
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
            mainEntity.setFieldValue("equip_assets_id", equipcatalogid);
            mainEntity.setFieldValue("evaluate_describe", overallDescribe);
            mainEntity.setFieldValue("evaluate_picture", overallPicture);
            crudService.updateRecord(mainEntity);
        }
        // 第二遍遍历：处理子表记录
        for (int i = 0; i < list.size(); i++) {
            JSONObject item = list.getJSONObject(i);
            BigDecimal score = parseScore(item.get("total_score"));
            String evaluateDescribe = item.getString("evaluate_describe");
            JSONArray evaluatePictureArray = new JSONArray(); // 初始化空数组

            try {
                Object pictureObj = item.get("evaluate_picture");

                // 直接处理为JSONArray
                if (pictureObj instanceof JSONArray) {
                    evaluatePictureArray = (JSONArray) pictureObj;
                }
                // 处理字符串格式的数组
                else if (pictureObj instanceof String) {
                    String pictureStr = ((String) pictureObj).trim();

                    // 处理可能的JSON字符串格式
                    if (pictureStr.startsWith("[") && pictureStr.endsWith("]")) {
                        evaluatePictureArray = JSONArray.parseArray(pictureStr);
                    }
                    // 处理纯URL字符串（单个URL）
                    else if (!pictureStr.isEmpty()) {
                        JSONObject imgObj = new JSONObject();
                        imgObj.put("name", "图片");
                        imgObj.put("url", pictureStr);
                        evaluatePictureArray.add(imgObj);
                    }
                }

                // 统一转换为对象数组格式
                JSONArray normalizedArray = new JSONArray();
                for (int j = 0; j < evaluatePictureArray.size(); j++) {
                    Object elem = evaluatePictureArray.get(j);

                    // 已经是对象格式，直接使用
                    if (elem instanceof JSONObject) {
                        JSONObject obj = (JSONObject) elem;
                        // 确保必要字段存在
                        if (!obj.containsKey("name")) {
                            obj.put("name", "图片" + (j + 1));
                        }
                        if (!obj.containsKey("url") && obj.containsKey("path")) {
                            // 兼容不同字段名
                            obj.put("url", obj.getString("path"));
                        }
                        normalizedArray.add(obj);
                    }
                    // 处理字符串格式
                    else if (elem instanceof String) {
                        JSONObject imgObj = new JSONObject();
                        imgObj.put("name", "图片" + (j + 1));
                        imgObj.put("url", elem.toString().trim());
                        normalizedArray.add(imgObj);
                    }
                }
                evaluatePictureArray = normalizedArray;

            } catch (Exception e) {
                System.err.println("图片处理失败，使用空数组. 错误: " + e.getMessage());
                evaluatePictureArray = new JSONArray();
            }

            String evaluatePicture = evaluatePictureArray.toJSONString();
            String targetId = item.getString("target_id");
            // 处理标签列表
            JSONArray tagsArray = item.getJSONArray("tags_id");
            String tagsId = "";
            if (tagsArray != null && !tagsArray.isEmpty()) {
                StringBuilder tagNames = new StringBuilder();
                for (int j = 0; j < tagsArray.size(); j++) {
                    Object tagObj = tagsArray.get(j);
                    if (tagObj instanceof JSONObject && ((JSONObject) tagObj).getBooleanValue("status")) {
                        tagNames.append(((JSONObject) tagObj).getString("tags_id"));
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

}
