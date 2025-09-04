package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PersonalapplyService extends BaseService {
    @Autowired
    CrudService crudService;

    /**
     * 申报状况查询
     * @return
     */
    public Map<String, Object> queryPersonalapplyList(Integer pageNo, Integer pageSize) {
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;

        List<Map<String, Object>> ret_list = new ArrayList<>();
        String deptSql = "select distinct a.c_unit_id,b.c_unit_name from t_clothing_distribution_dept as a " +
                "join t_unit as b on a.c_unit_id=b.unitid ";
        List<Map<String, Object>> departments = crudService.queryListBySql(deptSql);

        // 计算当前页需要显示的部门起始和结束位置
        int startDept = offset;
        int endDept = offset + pageSize;
        int deptCount = 0;

        // 当前页实际显示的部门数量（即总记录数）
        int totalRecords = 0;

        for (Map<String, Object> department : departments) {
            // 跳过不在当前页范围内的部门
            if (deptCount < startDept) {
                deptCount++;
                continue;
            }
            if (deptCount >= endDept) {
                break;
            }

            String deptId = (String) department.get("c_unit_id");
            ID dept_id = new ID(deptId);
            Object cUnitName = department.get("c_unit_name");

            // 构建统计部门信息的SQL（移除LIMIT和OFFSET，因为我们只需要统计每个部门的总数）
            String sql = String.format(
                    "SELECT " +
                            "COUNT(p.clothing_distributionpersonnelid) AS total, " +
                            "SUM(CASE WHEN p.c_status_info = 4 THEN 1 ELSE 0 END) AS reported " +
                            "FROM t_clothing_distributionpersonnel p " +
                            "LEFT JOIN t_clothing_distribution_details d ON p.clothing_distributionpersonnelid = d.c_personal_id " +
                            "WHERE p.c_unit_id = '%s'",
                    dept_id
            );

            List<Map<String, Object>> mapList = crudService.queryListBySql(sql);

            if (!mapList.isEmpty()) {
                Map<String, Object> map = mapList.get(0);
                Number totalObj = (Number) map.get("total");//总人数
                Number reportedObj = (Number) map.get("reported");//已上报人数

                int total = totalObj != null ? totalObj.intValue() : 0;
                int reported = reportedObj != null ? reportedObj.intValue() : 0;
                int unreported = total - reported;//未上报人数

                // 计算上报占比（保留两位小数）
                double ratio = 0.0;
                if (total > 0) {
                    ratio = Math.round(reported * 10000.0 / total) / 100.0; // 精确四舍五入
                }
                DecimalFormat df = new DecimalFormat("0.00%");
                String ratioPercent = df.format(ratio / 100);

                Map<String, Object> result = new LinkedHashMap<>();
                result.put("unitName", cUnitName);
                result.put("total", total);//总人数
                result.put("reported", reported);//已上报人数
                result.put("unreported", unreported);//未上报人数
                result.put("reportRatio", ratioPercent);//上报占比
                ret_list.add(result);

                // 每添加一个部门记录，总记录数加1
                totalRecords++;
            }
            deptCount++;
        }

        // 计算分页信息（基于实际显示的部门数量）
        int totalPages = (int) Math.ceil((double) departments.size() / pageSize);

        // 返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", ret_list);            // 当前页数据
        resultMap.put("total", totalRecords);       // 总记录数（等于当前页显示的部门数量）
        resultMap.put("pageSize", pageSize);        // 每页大小
        resultMap.put("pageNo", pageNo);            // 当前页码
        resultMap.put("totalPages", totalPages);    // 总页数
        return resultMap;
    }

    public Map<String, Object> getApplyStatusList(String unitId, String batchId, Integer pageNo, Integer pageSize) {
        String initSql = "WITH combined_persons AS (\n" +
                "    -- 民警\n" +
                "    SELECT \n" +
                "        dd.c_unit_id,\n" +
                "        dd.c_planned_batch_id,\n" +
                "        dd.c_personal_id AS person_id,\n" +
                "        cu.c_user_name,\n" +
                "        dd.c_police_type,\n" +
                "        dd.c_status_info\n" +
                "    FROM \n" +
                "        t_clothing_distribution_details dd\n" +
                "    JOIN \n" +
                "        t_clothing_user cu ON dd.c_personal_id = cu.clothing_userid\n" +
                "    WHERE \n" +
                "        dd.c_personal_id IS NOT NULL and dd.isdeleted = 0 and cu.isdeleted = 0\n" +
                "    \n" +
                "    UNION ALL\n" +
                "    \n" +
                "    -- 辅警\n" +
                "    SELECT \n" +
                "        dd.c_unit_id,\n" +
                "        dd.c_planned_batch_id,\n" +
                "        dd.c_auxiliarypo_lice AS person_id,\n" +
                "        ca.c_auxiliary,\n" +
                "        dd.c_police_type,\n" +
                "        dd.c_status_info\n" +
                "    FROM \n" +
                "        t_clothing_distribution_details dd\n" +
                "    JOIN \n" +
                "        t_clothing_auxiliary ca ON dd.c_auxiliarypo_lice = ca.clothing_auxiliaryid \n" +
                "    WHERE \n" +
                "        dd.c_auxiliarypo_lice IS NOT NULL and dd.isdeleted = 0 and ca.isdeleted = 0\n" +
                ")";
        StringBuilder sql = new StringBuilder(initSql);
        StringBuilder sqlCount = new StringBuilder(initSql);
        sql.append("SELECT \n" +
                "\tu.unitid as unit_id,\n" +
                "    u.c_unit_name AS unitName,\n" +
                "    COUNT(cp.person_id) AS total,\n" +
                "    SUM(CASE WHEN cp.c_status_info = '4' THEN 1 ELSE 0 END) AS reported,\n" +
                "    SUM(CASE WHEN cp.c_status_info != '4' THEN 1 ELSE 0 END) AS unreported,\n" +
                "    ROUND(\n" +
                "        COUNT(DISTINCT CASE WHEN cp.c_status_info = '4' THEN cp.person_id END) * 100.0 / \n" +
                "        NULLIF(COUNT(cp.person_id), 0), \n" +
                "        2\n" +
                "    ) AS reportRatio " +
                "FROM \n" +
                "    combined_persons cp\n" +
                "JOIN \n" +
                "    t_unit u ON cp.c_unit_id = u.unitid \n" +
                "where 1=1 ");
        sqlCount.append("SELECT \n" +
                "\tcount(distinct u.unitid) as total \n" +
                "FROM \n" +
                "    combined_persons cp\n" +
                "JOIN \n" +
                "    t_unit u ON cp.c_unit_id = u.unitid \n" +
                "where 1=1 ");
        String unitSql = "and u.unitid = '%s' ";
        String batchIdSql = "and cp.c_planned_batch_id = '%s' ";
        if (ObjectUtil.isNotEmpty(unitId)) {
            sql.append(String.format(unitSql, unitId));
            sqlCount.append(String.format(unitSql, unitId));
        }
        if (ObjectUtil.isNotEmpty(batchId)) {
            sql.append(String.format(batchIdSql, batchId));
            sqlCount.append(String.format(batchIdSql, batchId));
        }
        sql.append("GROUP BY \n" +
                "    u.c_unit_name, u.unitid \n" +
                "ORDER BY \n" +
                "    reportRatio DESC ");
        int limit = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        int offset = (pageNo == null || pageNo <= 0) ? 0 : (pageNo - 1) * limit;
        sql.append("LIMIT ").append(limit).append(" OFFSET ").append(offset).append(";");
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql.toString());
        Map<String, Object> dataMap = crudService.queryMapBySql(sqlCount.toString());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", dataList);
        resultMap.put("total", dataMap.get("total"));
        resultMap.put("pageSize", pageSize);
        resultMap.put("pageNo", pageNo);
        return resultMap;
    }

    /**
     * 申购填报列表查询
     * @return
     */
    public Map<String, Object> queryPersonalDetails(String batchId,String unitId,Integer pageNo,Integer pageSize){
        Map<String, Object> result = new HashMap<>();
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;
        String batchsql ="";
        String unitsql="";
        if(batchId!=null && !batchId.isEmpty()){
            batchsql+=" and cd.c_planned_batch_id='"+batchId+"'";
        }
        if(unitId!=null && !unitId.isEmpty()){
            unitsql+=" and cd.c_unit_id='"+unitId+"'";
        }
        String sql = "SELECT DISTINCT " +
                "pd.clothing_userid, " +
                "ud.c_user_name AS username, " +
                "gender_item.\"label\" as gender, " +
                "class_item.\"label\" as clothingclass, " +
                "funds_item.\"label\" as funds, " +
                "ud.c_identity_card as idcard, " +
                "ud.c_police_number as policenumber, " +
                "ud.c_first_release_date as firstdate " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details'  " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details' " +
                "AND funds_item.fieldname = 'funds_establishment' " +
                "WHERE cd.isdeleted = 0  " +
                batchsql + " " +unitsql + " ";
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
     * 发放人员查看发放明细查询
     * @param clothing_userid
     * @return
     */
    public List<Map<String, Object>> queryDistributionDetails(String clothing_userid) {
        String sql = "SELECT DISTINCT ON (d.c_category_id) " +
                "d.c_unit_id as unitId, " +
                "d.c_category_id as categoryId, " +
                "d.c_personal_id as personalId, " +
                "d.c_batch_id as batchId, " +
                "d.c_re_num as reNum, " +
                "d.c_en_num as enNum, " +
                "d.c_apply_num AS applyNum, " +
                "d.c_add_num AS addNum, " +
                "b.c_batch_name as batchName, " +
                "c.c_directory_name as directoryName, " +
                "ud.c_user_name as userName, " +
                "u.c_unit_name as unitname " +
                "FROM t_clothing_distribution_details d " +
                "JOIN t_clothing_budget_batch b ON d.c_batch_id = b.clothing_budget_batchid " +
                "JOIN t_clothing_category_directory c ON d.c_category_id = c.clothing_category_directoryid " +
                "JOIN t_unit u ON d.c_unit_id = u.unitid " +
                "JOIN " +
                "t_clothing_user pd ON d.c_personal_id  = pd.clothing_userid " +
                "JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "WHERE d.c_personal_id = '%s' and d.isdeleted = 0 ";
        return crudService.queryListBySql(String.format(sql, clothing_userid));
    }

    /**
     * 未填报人员查询
     * @param status_info
     * @return
     */
    public Map<String, Object> queryStatusinfo(String unitId, String batchId, String status_info, Integer pageNo, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;


        // 1. 构建基础SQL（不带分页）
        String baseSql = "SELECT DISTINCT " +
                "ud.c_user_name AS username, " +
                "u.c_unit_name, " +
                "cd.c_status_info, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as clothingclass, " +
                "ud.c_first_release_date AS firstdate, " +
                "funds_item.\"label\" as funds " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "JOIN t_unit u ON cd.c_unit_id = u.unitid " +
                "LEFT join t_clothing_distribution_dept dp on cd.c_planned_batch_id =dp.c_planned_batch_id  " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details' " +
                "AND funds_item.fieldname = 'funds_establishment' " +
                "WHERE cd.c_status_info ='"+status_info+"' AND cd.isdeleted = 0";
        if (ObjectUtil.isNotEmpty(unitId)) {
            baseSql += String.format(" AND u.unitid = '%s'", unitId);
        }
        if (ObjectUtil.isNotEmpty(batchId)) {
            baseSql += String.format(" AND cd.c_planned_batch_id = '%s'", batchId);
        }

        // 2. 分页查询SQL
        String pageSql = baseSql + " LIMIT "+pageSize+" OFFSET " + offset;
        List<Map<String, Object>> mapList = crudService.queryListBySql(pageSql);

        // 3. 总条数查询SQL（与分页查询使用相同的DISTINCT逻辑）
        String countSql = "SELECT COUNT(*) AS total FROM (" + baseSql + ") AS subquery";
        String formattedCountSql = String.format(countSql, status_info, unitId, batchId);
        Map<String, Object> countResult = crudService.queryMapBySql(formattedCountSql);
        int total = ((Number) countResult.getOrDefault("total", 0)).intValue();

        // 4. 构建分页结果
        result.put("list", mapList);
        result.put("total", total);
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    /**
     * 单位列表查询
     * @return
     */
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

    // 根据选中单位过滤未填报人员查询
    public Map<String, Object> getFilteredData(String unitId,Integer pageNo,Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;

        String sql = "SELECT DISTINCT " +
                "ud.c_user_name AS username, " +
                "u.c_unit_name, " +
                "cd.c_status_info, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as clothingclass, " +
                "ud.c_first_release_date AS firstdate, " +
                "funds_item.\"label\" as funds " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "JOIN t_unit u ON cd.c_unit_id = u.unitid " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details' " +
                "AND funds_item.fieldname = 'funds_establishment' " +
                "WHERE cd.c_status_info =1 AND cd.isdeleted = 0 and cd.c_unit_id= '%s' " +
                " LIMIT " + pageSize + " OFFSET " + offset ;
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, unitId));
        String countsql="select count(*) as total from (" + sql + ") as subquery ";
        List<Map<String, Object>> mapLists = crudService.queryListBySql(String.format(countsql,unitId));
        int totals = mapLists.isEmpty() ? 0 : Integer.parseInt(mapLists.get(0).get("total").toString());
        result.put("total", totals);
        result.put("mapList", mapList);
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
        result.put("pages", (int) Math.ceil((double) totals / pageSize));
        return result;
    }

    /**
     * 批次列表查询
     * @return
     */
    public List<Map<String, Object>> getPlanBatch() {
        String sql="select clothing_plan_batchid as planbatchid,c_batch_name as batchname,c_plan_year as planyear,c_batch_type as batchtype from t_clothing_plan_batch ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    // 新增方法，用于获取指定单位的数据申报状况
    public Map<String, Object> queryPersonalapplyListByUnitId(String unitId,Integer pageNo,Integer pageSize) {
        List<Map<String, Object>> ret_list = new ArrayList<>();
        Map<String, Object> results = new HashMap<>();
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;

        // 2. 查询分页数据
        String pageSql = "SELECT " +
                "u.c_unit_name AS unitName, " +
                "COUNT(p.clothing_distributionpersonnelid) AS total, " +
                "SUM(CASE WHEN p.c_status_info = 4 THEN 1 ELSE 0 END) AS reported " +
                "FROM t_clothing_distributionpersonnel p " +
                "LEFT JOIN t_clothing_distribution_details d ON p.clothing_distributionpersonnelid = d.c_personal_id " +
                "LEFT JOIN t_unit u ON p.c_unit_id = u.unitid " +
                "WHERE p.c_unit_id = '%s' " +
                "GROUP BY u.c_unit_name " +
                " LIMIT " +pageSize + " OFFSET " + offset ;

        List<Map<String, Object>> mapLists = crudService.queryListBySql(
                String.format(pageSql, unitId)
        );

        String countSql="select count(*) as total from (" + pageSql + ") as subquery";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(countSql,unitId));
        int totals = mapList.isEmpty() ? 0 : Integer.parseInt(mapList.get(0).get("total").toString());
        results.put("total", totals);

        for (Map<String, Object> map : mapLists) {
            // 计算总人数、已上报人数、未上报人数和上报占比
            Number totalObj = (Number) map.get("total");
            Number reportedObj = (Number) map.get("reported");

            int total = totalObj != null ? totalObj.intValue() : 0;
            int reported = reportedObj != null ? reportedObj.intValue() : 0;
            int unreported = total - reported;

            // 计算上报占比
            double ratio = 0.0;
            if (total > 0) {
                ratio = Math.round(reported * 10000.0 / total) / 100.0;
            }
            DecimalFormat df = new DecimalFormat("0.00%");
            String ratioPercent = df.format(ratio / 100);

            // 构建结果
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("unitName", map.get("unitName"));
            result.put("total", total);
            result.put("reported", reported);
            result.put("unreported", unreported);
            result.put("reportRatio", ratioPercent);
            ret_list.add(result);
        }

        results.put("mapList", mapLists);
        results.put("pageNo", pageNo);
        results.put("pageSize", pageSize);
        results.put("pages", (int) Math.ceil((double) totals / pageSize));
        return results;
    }

    /**
     * 单位id查询民警申购填报
     * @param unitId
     * @return
     */
    /*public Map<String, Object> queryPersonalDetailsBuUnitId(String unitId,Integer pageNo,Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;

        String sql = "SELECT DISTINCT " +
                "pd.clothing_userid, " +
                "ud.c_user_name AS username, " +
                "gender_item.\"label\" as gender, " +
                "class_item.\"label\" as classification, " +
                "funds_item.\"label\" as funds, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "ud.c_first_release_date AS firstdate " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                " LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details'  " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details'  " +
                "AND funds_item.fieldname = 'funds_establishment'" +
                "WHERE cd.c_unit_id = '%s' and cd.isdeleted = 0 ";
        String countSql="select count(*) as total from (" + sql + ") as subquery";
        // 获取总记录数
        int total = 0;
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(countSql,unitId));
        total = Integer.parseInt(mapList.get(0).get("total").toString());
        result.put("total", total);
        String pageSql = sql + " LIMIT %d OFFSET %d";
        List<Map<String, Object>> mapList1 = crudService.queryListBySql(
                String.format(pageSql, unitId, pageSize, offset) // 正确顺序：先 unitId，再 pageSize，最后 offset
        );
        result.put("mapList", mapList1);
        return result;
    }
*/
    /**
     * 检验人员填报金额查询
     * @return
     */
    public Map<String, Object> queryPersonalFunds(String unitId, String batchId, Integer pageNo,Integer pageSize){
        Map<String, Object> result = new HashMap<>();
        // 参数默认值处理
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int offset = (pageNo - 1) * pageSize;

        List<Map<String, Object>> ret_list = new ArrayList<>();
        String sql="SELECT DISTINCT " +
                "pd.clothing_userid, " +
                "ud.c_user_name AS username, " +
                "u.c_unit_name, " +
                "s.c_standard_amount as standardamount, " +
                "s.c_additional_amount as additionalamount, " +
                "s.c_overdraft_amount as overdraftamount, " +
                "distributionpersonnel_item.\"label\" statusinfo, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as clothingclass, " +
                "funds_item.\"label\" as funds, " +
                "(COALESCE(SUM(cat.c_purchase_price * dd.c_apply_num) OVER(PARTITION BY pd.clothing_userid), 0)) as orderamount, " +
                "(COALESCE(s.c_standard_amount, 0) + COALESCE(s.c_additional_amount, 0)) as useramount, " +
                "(COALESCE(s.c_standard_amount, 0) + COALESCE(s.c_additional_amount, 0) - COALESCE(SUM(cat.c_purchase_price * dd.c_apply_num) over(), 0)) as balanceamount " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "LEFT JOIN t_unit u ON cd.c_unit_id = u.unitid " +
                "LEFT join t_clothing_plan_fund_standards s on cd.c_batch_id=s.c_plan_batch_id " +
                "LEFT JOIN t_clothing_distribution_details dd ON cd.clothing_distributionpersonnelid = dd.c_personal_id " +
                "LEFT JOIN t_clothing_category_directory cat ON dd.c_category_id = cat.clothing_category_directoryid " +
                "LEFT join t_clothing_distribution_dept dp on cd.c_planned_batch_id=dp.c_planned_batch_id " +
                "LEFT JOIN " +
                "t_option_item AS distributionpersonnel_item " +
                "ON cd.c_status_info = distributionpersonnel_item.value " +
                "AND distributionpersonnel_item.entityname = 'Clothing_distributionpersonnel' " +
                "AND distributionpersonnel_item.fieldname = 'status_info'" +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details'  " +
                "AND funds_item.fieldname = 'funds_establishment'" +
                "where cd.isdeleted=0 ";
        if (ObjectUtil.isNotEmpty(unitId)) {
            sql += String.format(" and cd.c_unit_id ='%s'", unitId);
        }
        if (ObjectUtil.isNotEmpty(batchId)) {
            sql += String.format(" and cd.c_planned_batch_id ='%s'", batchId);
        }
        // 2. 分页查询SQL
        String pageSql = sql + " LIMIT %d OFFSET %d";
        String formattedPageSql = String.format(pageSql, pageSize, offset);
        List<Map<String, Object>> mapList = crudService.queryListBySql(formattedPageSql);

        DecimalFormat df = new DecimalFormat("#,##0.00");
        for (Map<String, Object> map : mapList) {
            Number standardAmount = (Number) map.get("standardamount");
            Number additionalAmount = (Number) map.get("additionalamount");
            Number overdraftAmount = (Number) map.get("overdraftamount");
            Number orderAmount = (Number) map.get("orderamount");
            Number userAmount = (Number) map.get("useramount");
            Number balanceAmount = (Number) map.get("balanceamount");
            // 格式化并处理可能的 null 值
            map.put("standardamount", standardAmount != null ? df.format(standardAmount) : "0.00");//标准金额
            map.put("additionalamount", additionalAmount != null ? df.format(additionalAmount) : "0.00");//追加金额
            map.put("overdraftamount", overdraftAmount != null ? df.format(overdraftAmount) : "0.00");//透支金额
            map.put("orderamount", orderAmount != null ? df.format(orderAmount) : "0.00");//订单金额
            map.put("useramount", userAmount != null ? df.format(userAmount) : "0.00");//已使用金额
            map.put("balanceamount", balanceAmount != null ? df.format(balanceAmount) : "0.00");//结余金额
            ret_list.add(map);
        }
        // 4. 总条数查询SQL（与分页查询使用相同的DISTINCT逻辑）
        String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ") AS subquery";
        Map<String, Object> countResult = crudService.queryMapBySql(String.format(countSql, unitId, batchId));
        int total = ((Number) countResult.getOrDefault("total", 0)).intValue();

        // 5. 构建分页结果
        result.put("list", mapList);
        result.put("total", total);
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    /**
     * 单位id过滤检验人员填报金额数据
     * @param unitid
     * @return
     */
    public List<Map<String, Object>> queryPersonalFundsByUnitid(String unitid){
        List<Map<String, Object>> ret_list = new ArrayList<>();
        String sql ="SELECT DISTINCT on(username) " +
                "pd.clothing_userid, " +
                "ud.c_user_name AS username, " +
                "u.c_unit_name, " +
                "s.c_standard_amount as standardamount, " +
                "s.c_additional_amount as additionalamount, " +
                "s.c_overdraft_amount as overdraftamount, " +
                "dp.c_planned_batch_id, " +
                "distributionpersonnel_item.\"label\" statusinfo, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as clothingclass, " +
                "funds_item.\"label\" as funds, " +
                "(COALESCE(SUM(cat.c_purchase_price * dd.c_apply_num) OVER(PARTITION BY pd.clothing_userid), 0)) as orderamount, " +
                "(COALESCE(s.c_standard_amount, 0) + COALESCE(s.c_additional_amount, 0)) as useramount, " +
                "(COALESCE(s.c_standard_amount, 0) + COALESCE(s.c_additional_amount, 0) - COALESCE(SUM(cat.c_purchase_price * dd.c_apply_num) over(), 0)) as balanceamount " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "LEFT JOIN t_unit u ON cd.c_unit_id = u.unitid " +
                "LEFT join t_clothing_plan_fund_standards s on cd.c_batch_id=s.c_plan_batch_id " +
                "LEFT JOIN t_clothing_distribution_details dd ON cd.clothing_distributionpersonnelid = dd.c_personal_id " +
                "LEFT JOIN t_clothing_category_directory cat ON dd.c_category_id = cat.clothing_category_directoryid " +
                "LEFT join t_clothing_distribution_dept dp on cd.c_planned_batch_id =dp.c_planned_batch_id  " +
                "LEFT JOIN " +
                "t_option_item AS distributionpersonnel_item " +
                "ON cd.c_status_info = distributionpersonnel_item.value " +
                "AND distributionpersonnel_item.entityname = 'Clothing_distributionpersonnel' " +
                "AND distributionpersonnel_item.fieldname = 'status_info' " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details'  " +
                "AND funds_item.fieldname = 'funds_establishment' " +
                "WHERE cd.c_unit_id ='%s' and cd.isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, unitid));
        DecimalFormat df = new DecimalFormat("#,##0.00");
        for (Map<String, Object> map : mapList) {
            Number standardAmount = (Number) map.get("standardamount");
            Number additionalAmount = (Number) map.get("additionalamount");
            Number overdraftAmount = (Number) map.get("overdraftamount");
            Number orderAmount = (Number) map.get("orderamount");
            Number userAmount = (Number) map.get("useramount");
            Number balanceAmount = (Number) map.get("balanceamount");
            // 格式化并处理可能的 null 值
            map.put("standardamount", standardAmount != null ? df.format(standardAmount) : "0.00");//标准金额
            map.put("additionalamount", additionalAmount != null ? df.format(additionalAmount) : "0.00");//追加金额
            map.put("overdraftamount", overdraftAmount != null ? df.format(overdraftAmount) : "0.00");//透支金额
            map.put("orderamount", orderAmount != null ? df.format(orderAmount) : "0.00");//订单金额
            map.put("useramount", userAmount != null ? df.format(userAmount) : "0.00");//已使用金额
            map.put("balanceamount", balanceAmount != null ? df.format(balanceAmount) : "0.00");//结余金额
            ret_list.add(map);
        }
        return ret_list;
    }

    /**
     * 批次id过滤检验人员填报金额数据
     * @param batchid
     * @return
     */
    public List<Map<String, Object>> queryPersonalFundsByBatchid(String batchid){
        List<Map<String, Object>> ret_list = new ArrayList<>();
        String sql ="SELECT DISTINCT " +
                "pd.clothing_userid, " +
                "ud.c_user_name AS username, " +
                "u.c_unit_name, " +
                "s.c_standard_amount as standardamount, " +
                "s.c_additional_amount as additionalamount, " +
                "s.c_overdraft_amount as overdraftamount, " +
                "dp.c_planned_batch_id, " +
                "distributionpersonnel_item.\"label\" statusinfo, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as clothingclass, " +
                "funds_item.\"label\" as funds, " +
                "(COALESCE(SUM(cat.c_purchase_price * dd.c_apply_num) OVER(PARTITION BY pd.clothing_userid), 0)) as orderamount, " +
                "(COALESCE(s.c_standard_amount, 0) + COALESCE(s.c_additional_amount, 0)) as useramount, " +
                "(COALESCE(s.c_standard_amount, 0) + COALESCE(s.c_additional_amount, 0) - COALESCE(SUM(cat.c_purchase_price * dd.c_apply_num) over(), 0)) as balanceamount " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "LEFT JOIN t_unit u ON cd.c_unit_id = u.unitid " +
                "LEFT join t_clothing_plan_fund_standards s on cd.c_planned_batch_id=s.c_plan_batch_id " +
                "LEFT JOIN t_clothing_distribution_details dd ON cd.clothing_distributionpersonnelid = dd.c_personal_id " +
                "LEFT JOIN t_clothing_category_directory cat ON dd.c_category_id = cat.clothing_category_directoryid " +
                "LEFT join t_clothing_distribution_dept dp on cd.c_planned_batch_id=dp.c_planned_batch_id " +
                "LEFT JOIN " +
                "t_option_item AS distributionpersonnel_item " +
                "ON cd.c_status_info = distributionpersonnel_item.value " +
                "AND distributionpersonnel_item.entityname = 'Clothing_distributionpersonnel' " +
                "AND distributionpersonnel_item.fieldname = 'status_info' " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details'  " +
                "AND funds_item.fieldname = 'funds_establishment' " +
                "WHERE cd.c_planned_batch_id ='%s' and cd.isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, batchid));
        DecimalFormat df = new DecimalFormat("#,##0.00");
        for (Map<String, Object> map : mapList) {
            Number standardAmount = (Number) map.get("standardamount");
            Number additionalAmount = (Number) map.get("additionalamount");
            Number overdraftAmount = (Number) map.get("overdraftamount");
            Number orderAmount = (Number) map.get("orderamount");
            Number userAmount = (Number) map.get("useramount");
            Number balanceAmount = (Number) map.get("balanceamount");
            // 格式化并处理可能的 null 值
            map.put("standardamount", standardAmount != null ? df.format(standardAmount) : "0.00");//标准金额
            map.put("additionalamount", additionalAmount != null ? df.format(additionalAmount) : "0.00");//追加金额
            map.put("overdraftamount", overdraftAmount != null ? df.format(overdraftAmount) : "0.00");//透支金额
            map.put("orderamount", orderAmount != null ? df.format(orderAmount) : "0.00");//订单金额
            map.put("useramount", userAmount != null ? df.format(userAmount) : "0.00");//已使用金额
            map.put("balanceamount", balanceAmount != null ? df.format(balanceAmount) : "0.00");//结余金额
            ret_list.add(map);
        }
        return ret_list;
    }

    /**
     * 批次id过滤未填报人员数据
     * @param batchid
     * @return
     */
    public List<Map<String, Object>> queryStatusinfoByBatchid(String batchid) {
        String sql = "SELECT DISTINCT " +
                "ud.c_user_name AS username, " +
                "u.c_unit_name, " +
                "cd.c_status_info, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as clothingclass, " +
                "ud.c_first_release_date AS firstdate, " +
                "funds_item.\"label\" as funds " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "JOIN t_unit u ON cd.c_unit_id = u.unitid " +
                "LEFT join t_clothing_distribution_dept dp on cd.c_planned_batch_id =dp.c_planned_batch_id  " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details'  " +
                "AND funds_item.fieldname = 'funds_establishment'" +
                "where cd.c_status_info =1 and cd.c_planned_batch_id ='%s' and cd.isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,batchid));
        System.out.println("mapList:" + mapList);
        return mapList;
    }

    /**
     * 批次id过滤申报状况数据
     * @param batchid
     * @return
     */
    public List<Map<String, Object>> queryPersonalapplyListByBatchid(String batchid) {
        List<Map<String, Object>> ret_list = new ArrayList<>();
        String deptSql = "select distinct a.c_unit_id,b.c_unit_name from t_clothing_distribution_dept as a " +
                "join t_unit as b on a.c_unit_id=b.unitid ";
        List<Map<String, Object>> departments = crudService.queryListBySql(deptSql);
        for (Map<String, Object> department : departments) {
            String deptId = (String) department.get("c_unit_id");
            ID dept_id = new ID(deptId);

            Object cUnitName = department.get("c_unit_name");
            String sql = " SELECT " +
                    "COUNT(p.clothing_distributionpersonnelid) AS total, " +
                    "SUM(CASE WHEN p.c_status_info = 4 THEN 1 ELSE 0 END) AS reported " +
                    "FROM t_clothing_distributionpersonnel p " +
                    "LEFT JOIN t_clothing_distribution_details d ON p.clothing_distributionpersonnelid = d.c_personal_id " +
                    "LEFT join t_clothing_distribution_dept dp on p.c_planned_batch_id=dp.c_planned_batch_id " +
                    "WHERE p.c_unit_id ='%s' AND p.c_planned_batch_id='%s' and p.isdeleted=0 ";
            List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql, dept_id,batchid));
            Map<String, Object> map = mapList.get(0);
            Number totalObj = (Number) map.get("total");//总人数
            Number reportedObj = (Number) map.get("reported");//已上报人数

            int total = totalObj != null ? totalObj.intValue() : 0;
            System.out.println("total:" + total);
            int reported = reportedObj != null ? reportedObj.intValue() : 0;
            System.out.println("reported:" + reported);
            int unreported = total - reported;//未上报人数
            System.out.println("unreported:" + unreported);
            // 计算上报占比（保留两位小数）
            double ratio = 0.0;
            if (total > 0) {
                ratio = Math.round(reported * 10000.0 / total) / 100.0; // 精确四舍五入
            }
            DecimalFormat df = new DecimalFormat("0.00%");
            String ratioPercent = df.format(ratio / 100);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("unitName", cUnitName);
            result.put("total", total);//总人数
            result.put("reported", reported);//已上报人数
            result.put("unreported", unreported);//未上报人数
            result.put("reportRatio", ratioPercent);//上报占比
            ret_list.add(result);
        }
        return ret_list;
    }

    /**
     * 批次id查询过滤申购填报数据
     * @param batchid
     * @return
     */
    /*public List<Map<String, Object>> queryPersonalDetailsByBatchId(String batchid){
        String sql = "SELECT DISTINCT " +
                "pd.clothing_userid, " +
                "ud.c_user_name AS username, " +
                "gender_item.\"label\" as gender, " +
                "ud.c_identity_card AS idcard, " +
                "ud.c_police_number AS policenumber, " +
                "class_item.\"label\" as classification, " +
                "ud.c_first_release_date AS firstdate, " +
                "funds_item.\"label\" as funds " +
                "FROM " +
                "t_clothing_distributionpersonnel cd " +
                "LEFT JOIN " +
                "t_clothing_user pd ON cd.c_user_id = pd.clothing_userid " +
                "LEFT JOIN " +
                "t_user_details ud ON pd.c_user_detail = ud.user_detailsid " +
                "LEFT join t_clothing_distribution_dept dp on cd.c_planned_batch_id=dp.c_planned_batch_id " +
                "LEFT JOIN " +
                "t_option_item AS gender_item " +
                "ON ud.c_gender = gender_item.value " +
                "AND gender_item.entityname = 'User_details' " +
                "AND gender_item.fieldname = 'gender' " +
                "LEFT JOIN " +
                "t_option_item AS class_item " +
                "ON ud.c_clothing_classification = class_item.value " +
                "AND class_item.entityname = 'User_details' " +
                "AND class_item.fieldname = 'clothing_classification' " +
                "LEFT JOIN " +
                "t_option_item AS funds_item " +
                "ON ud.c_clothing_classification = funds_item.value " +
                "AND funds_item.entityname = 'User_details' " +
                "AND funds_item.fieldname = 'funds_establishment'" +
                "WHERE cd.c_planned_batch_id='%s' and cd.isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(String.format(sql,batchid));
        return mapList;
    }*/
}
