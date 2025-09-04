package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ConsumablesService {
    @Autowired
    private CrudService crudService;

    public Map<String, Object> getConsumables(Map<String, Object> dataMap) {
        Map<String, Object> result= new HashMap<>();
        String filter = "";
        if (ObjectUtil.isNotEmpty(dataMap.get("userId"))) {
            filter += String.format(" and h.c_applicant = '%s'", dataMap.get("userId"));
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("unitId"))) {
            String unitId = String.format("departmentId = '%s'", dataMap.get("unitId"));
            List<EntityRecord> entityRecords = crudService.queryListRecord("User", unitId, null, null, null);
            List<String> ids = entityRecords.stream()
                    .map(record -> record.id().getId()) // 获取 String 类型的 id
                    .filter(id -> id != null && !id.isEmpty()) // 过滤空值（如果需要）
                    .collect(Collectors.toList());
            if (!ids.isEmpty()) {
                filter += String.format(" and h.c_applicant in ('%s')", String.join("','", ids));
            }
        }
        if (ObjectUtil.isNotEmpty(dataMap.get("allTime"))){
            List<String> allTime =(List<String> ) dataMap.get("allTime");
            String startTime = allTime.get(0);
            String endTime = allTime.get(1);
            filter += String.format(" and h.c_oper_time between '%s' and '%s'", startTime, endTime);
        }
        String sort = "ORDER BY c_oper_time desc";
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int fromIndex = (pageNo-1) * pageSize;
        String sql ="select h.c_applicant,h.c_oper_time,item.c_oper_number,item.c_all_price,item.c_unit_price,item.c_material_id from t_Consumable_out_head h join t_Consumable_out_item item on h.consumable_out_headid=item.mdConsumable_out_headId where item.isdeleted=0 and h.isdeleted=0  ";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql+filter+sort+String.format(" limit %d OFFSET %d",pageSize, fromIndex));
        sql="SELECT COUNT(*) AS total " +
                " FROM t_Consumable_out_head h " +
                " JOIN t_Consumable_out_item item ON h.consumable_out_headid = item.mdConsumable_out_headId " +
                " WHERE item.isdeleted = 0 AND h.isdeleted = 0 ";
        List<Map<String, Object>> total = crudService.queryListBySql(sql+filter);
        result.put("total", total.get(0).get("total"));
        for (Map<String, Object> map : maps){
            String applicant = map.get("c_applicant")!= null?map.get("c_applicant").toString():null;
            if (applicant != null){
                EntityRecord user = crudService.queryById(new ID(applicant));
                if (ObjectUtil.isEmpty(user)){
                    continue;
                }
                map.put("applicantName", user.getName());
                ID  departmentId = user.getFieldValue("departmentId");
                if (ObjectUtil.isEmpty(departmentId)){
                    continue;
                }
                String  departmentName = crudService.queryById(departmentId).getName();
                map.put("departmentName", departmentName);
            }
            String materialId = map.get("c_material_id")!= null?map.get("c_material_id").toString():null;
            if (materialId != null){
                EntityRecord material = crudService.queryById(new ID(materialId));
                map.put("categoryName", material.getFieldValue("m_name"));
            }
        }
        result.put("dataList", maps);
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
        return result;

    }


    /**
     * 获取商品分类
     * @return 商品分类的树形结构列表
     */
    public List<Map<String, Object>> getTreeCategory() {
        List<Map<String, Object>> treeCategory = new ArrayList<>();
        List<EntityRecord> entityRecords = crudService.queryListRecord("Consumable_material_category", null, null, null, null);
        for (EntityRecord entityRecord : entityRecords){
            Map<String, Object> map = new HashMap<>();
            map.put("id", entityRecord.id().getId());
            map.put("name", entityRecord.getName());
            map.put("parentId", entityRecord.getFieldValue("parent_id"));
            map.put("sort", entityRecord.getFieldValue("sort"));
            map.put("children", new ArrayList<>());
            treeCategory.add(map);
        }
        // 对初始列表按 sort 字段排序
        treeCategory.sort(Comparator.comparingInt(item -> (int) item.getOrDefault("sort", 0)));
        return convertToTree(treeCategory, "id", "parentId");
    }

    public Map<String, Object> getConsumablesList(Map<String, Object> dataMap) {
        // 定义查询条件
        StringBuilder filter = new StringBuilder();
        // 定义分页参数
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int fromIndex = (pageNo-1) * pageSize;
        // 定义排序字段
        String orderBy = "";
        // 定义sql
        String sql = "";
        // 判断分类
        if (ObjectUtil.isNotEmpty(dataMap.get("categoryIds"))){
            List<String> categoryIds =  (List<String>) dataMap.get("categoryIds");
            filter.append(String.format(" and c_category in ('%s')", String.join("','", categoryIds)));
        }

        // 定义返回值
        Map<String, Object> result = new HashMap<>();
        // 返回数据
        result.put("data", new ArrayList<>());
        result.put("total", 0);
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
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
                // 对子节点按 sort 字段排序
                children.sort(Comparator.comparingInt(item -> (int) item.getOrDefault("sort", 0)));
                List<Map<String, Object>> subChildren = buildTree(childrenMap, children, idKey);
                parentNode.put("children", subChildren);
            }
            result.add(parentNode);
        }
        return result;
    }


}
