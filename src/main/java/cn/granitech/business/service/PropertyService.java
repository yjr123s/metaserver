package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PropertyService extends BaseService {
    @Autowired
    CrudService crudService;

    /**
     * 报修记录明细
     * @return
     */
    public Map<String, Object> queryRepairDetail(Map<String, Object> params) {
        // 提取分页参数，设置默认值
        int pageNum = params.containsKey("pageNum") ? Integer.parseInt(params.get("pageNum").toString()) : 1;
        int pageSize = params.containsKey("pageSize") ? Integer.parseInt(params.get("pageSize").toString()) : 10;
        int offset = (pageNum - 1) * pageSize;
        // 从参数Map中获取查询条件
        String startDate = (String) params.get("startDate");
        String endDate = (String) params.get("endDate");
        Object statusObj = params.get("status");
        String status=statusObj != null ? statusObj.toString() : null;
        String departmentid = (String) params.get("departmentid");
        String sql="select distinct a.c_user_id,u.userid,u.departmentId,u.userName,d.departmentname,a.createdon ,a.c_order_number,a.c_user_phone, " +
                "a.c_address,a.c_cost_amount,a.c_repair_user_phone ,a.c_fee_status ,a.approvalstatus, " +
                "status_item.\"label\" AS c_status " +
                "from t_property_repair_apply as a " +
                "join t_user as u on  a.c_user_id=u.userId " +
                "join t_department as d on u.departmentid =d.departmentId " +
                "join t_option_item as status_item " +
                "ON a.c_status = status_item.value " +
                "AND status_item.entityname = 'Property_repair_apply' " +
                "AND status_item.fieldname = 'status'" +
                "where 1=1 ";
        if(startDate!=null&&!startDate.equals("")){
            sql+=" and a.createdon>='"+startDate+"'";
        }
        if(endDate!=null&&!endDate.equals("")){
            sql+=" and a.createdon<'"+endDate+"'";
        }
        if(status!=null&&!status.equals("")){
            sql+=" and a.c_status= "+status+" ";
        }
        if(departmentid!=null&&!departmentid.equals("")){
            sql+=" and u.departmentid='"+departmentid+"'";
        }
        String baseSql = sql + " and a.isdeleted=0 order by a.createdon desc ";
        // 查询总记录数
        String countSql = "SELECT COUNT(*) FROM (" + baseSql + ") AS subquery";
        List<Map<String, Object>> mapList1 = crudService.queryListBySql(countSql);
        int total = mapList1.isEmpty() ? 0 : Integer.parseInt(mapList1.get(0).values().iterator().next().toString());
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(baseSql + " limit " +  pageSize + " OFFSET " + offset));
        // 封装分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        result.put("list", mapList);
        return result;
    }

    /**
     * 部门列表查询
     */
    public List<Map<String, Object>> queryDepartmentList() {
        String sql="select d.departmentid,d.parentdepartmentid,d.departmentname from t_department as d order by d.parentdepartmentid,d.departmentid ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        Map<String, List<Map<String, Object>>> c_parent_unitidToChildren = mapList.stream()
                .collect(Collectors.groupingBy(
                        node ->{
                            String parentdepartmentid = (String) node.get("parentdepartmentid");
                            return parentdepartmentid != null ? parentdepartmentid : "0";
                        },
                        HashMap::new,
                        Collectors.toList()
                ));

        List<Map<String, Object>> rootNodes = mapList.stream()
                .filter(node -> node.get("parentdepartmentid") == null)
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
        String departmentid = (String) node.get("departmentid");
        // 获取当前节点的子节点
        List<Map<String, Object>> children = c_parent_unitidToChildren.get(departmentid);
        if (children != null && !children.isEmpty()) {
            node.put("children", children);
            // 递归处理每个子节点
            children.forEach(child -> buildTree(child, c_parent_unitidToChildren));
        }
    }
}
