package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/unit")
public class UnitController {
    @Autowired
    private CrudService crudService;

    /**
     * @Description 查询单位树形数据
     * @Author 邢身达
     * @return
     */
    @RequestMapping(value = "/getUnitTree", method = RequestMethod.GET)
    public ResponseBean getUnitTree() {
        // 定义sql
        String sql = "select " +
                "unitid as id," +
                "c_unit_name as name," +
                "c_parent_id as parentId " +
                "from " +
                "t_unit " +
                "where isdeleted = 0";
        // 查询单位树形数据
        List<Map<String, Object>> unitList = crudService.queryListBySql(sql);
        // 定义单位树形数据
        List<Map<String, Object>> unitTree = new ArrayList<>();
        unitTree = convertToTree(unitList, "id", "parentId");
        return ResponseHelper.ok(unitTree);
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
                List<Map<String, Object>> subChildren = buildTree(childrenMap, children, idKey);
                parentNode.put("children", subChildren);
            }
            result.add(parentNode);
        }
        return result;
    }


}
