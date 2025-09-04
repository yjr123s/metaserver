package cn.granitech.business.service;


import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class LastdistributionService extends BaseService {

    @Autowired
    CrudService crudService;

    public List<Map<String, Object>> saveLastDistributionList(Map<String, Object> info_data) throws ParseException {
        // 1. 获取前端传递的模板数据
        Map<String, Object> templateData = (Map<String, Object>) info_data.get("templateData");

        // 2. 获取前端选择的单位ID（单个单位）
        List<String> unitIds = (List<String>) info_data.get("unitid");
        // 构建单位ID的SQL条件
        String unitIdsCondition = String.join("','", unitIds);

        // 3. 解析模板数据
        Map<String, Object> clothingCategoryMap = (Map<String, Object>) templateData.get("clothing_category");
        String clothingCategoryValue = clothingCategoryMap != null ?
                clothingCategoryMap.get("value").toString() : "";

        // 处理 sex
        Map<String, Object> sexMap = (Map<String, Object>) templateData.get("sex");
        String sexValue = sexMap != null ?
                sexMap.get("value").toString() : "";

        Object numObj = templateData.get("num");
        Integer num = numObj != null ? Integer.parseInt(numObj.toString()) : 0;

        // 解析 category_id 嵌套结构，获取 name（即 category_name）
        Map<String, Object> categoryIdMap = (Map<String, Object>) templateData.get("category_id");
        String categoryName = categoryIdMap != null ? categoryIdMap.get("name").toString() : "";
        String categoryId = categoryIdMap != null ? categoryIdMap.get("id").toString() : "";

        // 4. 解析日期（处理可能的字符串或 Date 对象）
        Date endReleaseYearDate = null;
        Object endReleaseYearObj = templateData.get("end_release_year");
        if (endReleaseYearObj instanceof Date) {
            endReleaseYearDate = (Date) endReleaseYearObj;
        } else if (endReleaseYearObj instanceof String) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            endReleaseYearDate = sdf.parse((String) endReleaseYearObj);
        }

        // 5. 查询符合条件的被装人员
        List<Map<String, Object>> resultList = new ArrayList<>();
        String targetSql = "SELECT DISTINCT " +
                "b.c_user_name as user_name, " +
                "a.clothing_userid as user_id, " +
                "b.c_clothing_classification as clothing_classification " +
                "FROM t_clothing_user AS a " +
                "JOIN t_user_details AS b ON a.c_user_detail = b.user_detailsid " +
                "WHERE b.c_gender = '%s' AND b.c_clothing_classification = '%s' " +
                "AND b.c_unit_id IN ('" + unitIdsCondition + "')";

        List<Map<String, Object>> userList = super.queryListBySql(String.format(targetSql, sexValue, clothingCategoryValue));

        // 6. 为每个人员创建发放记录
        for (Map<String, Object> user : userList) {
            try {
                EntityRecord distribution = crudService.newRecord("Clothing_last_distribution");
                distribution.setFieldValue("end_release_year", endReleaseYearDate);
                distribution.setFieldValue("num", num);
                distribution.setFieldValue("category_id", categoryId);
                distribution.setFieldValue("personnel_id", user.get("user_id"));
                distribution.setFieldValue("user_name", user.get("user_name"));
                // 设置 category_name
                distribution.setFieldValue("category_name", categoryName);
                distribution.setFieldValue("police_type",1);

                ID record = crudService.createRecord(distribution);

                // 添加成功结果
                Map<String, Object> result = new HashMap<>();
                result.put("recordId", record.toString());
                result.put("userName", user.get("user_name"));
                result.put("personnel_id", user.get("user_id"));
                result.put("category_id", categoryId);
                result.put("category", categoryName);
                result.put("code", 200);
                result.put("message", "创建发放记录成功");
                resultList.add(result);
            } catch (Exception e) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 500);
                result.put("message", "创建发放记录失败: " + e.getMessage());
                resultList.add(result);
            }
        }

        return resultList;
    }


    public List<Map<String, Object>> queryTreeList() {
        String sql ="SELECT unitid, c_unit_name, c_parent_id FROM t_unit ORDER BY c_parent_id, unitid";// 按父子关系排序
        List<Map<String,Object>> mapList = crudService.queryListBySql(sql);

         // 1. 按c_parent_id分组，建立快速查找关系
        Map<String, List<Map<String, Object>>> c_parent_unitidToChildren = mapList.stream()
                .collect(Collectors.groupingBy(
                        node ->{
                            String parentId = (String) node.get("c_parent_id");
                            return parentId != null ? parentId : "0";
                        },
                        HashMap::new,
                        Collectors.toList()
                ));

        List<Map<String, Object>> rootNodes = mapList.stream()
                .filter(node -> node.get("c_parent_id") == null)
                .collect(Collectors.toList());
        // 3. 递归构建树形结构
        rootNodes.forEach(root -> buildTree(root, c_parent_unitidToChildren));

        return rootNodes;
    }

    /**
     * 递归构建子树
     */
    private static void buildTree(Map<String, Object> node,
                                      Map<String, List<Map<String, Object>>> c_parent_unitidToChildren) {
        String unitid = (String) node.get("unitid");
        // 获取当前节点的子节点
        List<Map<String, Object>> children = c_parent_unitidToChildren.get(unitid);
        if (children != null && !children.isEmpty()) {
            node.put("children", children);
            // 递归处理每个子节点
            children.forEach(child -> buildTree(child, c_parent_unitidToChildren));
        }
    }

    /**
     * 末次发放多年人数统计
     * @param params
     * @return
     */
    public Map<String, Object> getYearlyDistributionSummary(Map<String, Object> params) {
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        Map<String, Object> result = new HashMap<>();

            String  unitId =(String) params.get("unitId");
        Object clothingTypeObj = params.get("clothingType");
        String clothingType = clothingTypeObj != null ? clothingTypeObj.toString() : null;
        Object fundingSourceObj = params.get("fundingSource");
        String fundingSource = fundingSourceObj != null ? fundingSourceObj.toString() : null;

        String sql="SELECT " +
                    "EXTRACT(YEAR FROM cld.c_end_release_year) AS release_year, " +
                    "COUNT(DISTINCT b.user_detailsid) AS total_people " +
                    "FROM t_clothing_user a " +
                    "JOIN t_user_details b ON a.c_user_detail = b.user_detailsid " +
                    "JOIN t_clothing_last_distribution cld ON b.c_user_id = cld.c_personnel_id " +
                    "where 1=1 ";
            if (unitId != null && !unitId.isEmpty()) {
                sql += "AND b.c_unit_id ='"+unitId+"'";
            }
            if (fundingSource != null && !fundingSource.toString().isEmpty()){
                sql += "AND b.c_funds_establishment ='"+fundingSource+"'";
            }
        if (clothingType != null && !clothingType.toString().isEmpty()) {
            sql += "AND b.c_clothing_classification ='"+clothingType+"'";
        }
        String baseSql=sql+" and a.isdeleted=0 and cld.isdeleted=0 GROUP BY EXTRACT(YEAR FROM cld.c_end_release_year) " +
                "ORDER BY release_year DESC ";
        // 查询总记录数
       String countSql = "SELECT COUNT(*)  FROM (" + baseSql + ") AS subquery";
        List<Map<String, Object>> mapList1 = crudService.queryListBySql(countSql);
        int total = mapList1.isEmpty() ? 0 : Integer.parseInt(mapList1.get(0).values().iterator().next().toString());
        // 应用分页参数到查询SQL
        String pagedSql = baseSql + " LIMIT " + pageSize + " OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(pagedSql));

        result.put("data", mapList);
        result.put("code", 200);
        result.put("message", "查询成功");
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

}
