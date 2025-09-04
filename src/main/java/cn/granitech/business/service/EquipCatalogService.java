package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.vo.TreeNodeVo;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.support.SimpleTriggerContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.tokens.Token;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class EquipCatalogService {
    @Autowired
    CrudService crudService;

    @Transactional
    public List getCatalog(String catalogName){
        String sql = "classification_type = 1\n";
        if (catalogName != "" && catalogName != null){
            sql += "and  catalogue_name like '%%"+catalogName+"%%'";
        }
        List<EntityRecord> dataList = crudService.queryListRecord("Equip_catalog", String.format(sql), null, null, null);
        Map<String, TreeNodeVo> dataMap = new HashMap<>();
        List<TreeNodeVo> treeList = new ArrayList<>();
        List<TreeNodeVo> tree = new ArrayList<>();
        dataList.forEach(item -> {
            TreeNodeVo node = new TreeNodeVo();
            node.setId(item.id().toString());
            node.setRecord(item);
            node.setParentId(ObjectUtil.isNotEmpty(item.getFieldValue("parent_id")) ? item.getFieldValue("parent_id").toString() : null);
            treeList.add(node);
            dataMap.put(item.id().toString(),node);
        });
        for (TreeNodeVo node : treeList) {
            String parentId = node.getParentId();
            if (parentId == null || parentId == "") {
                tree.add(node); // 顶级节点
            } else {
                TreeNodeVo parent = dataMap.get(parentId);
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(node);
                }
            }
        }
        return tree;
    }

    /**
     * 修改归档状态
     * @param equipProcurementRequestId
     * @return
     */
    public Boolean updateArchivingStatus(String equipProcurementRequestId){
        EntityRecord entityRecord = crudService.queryRecordById(ID.valueOf(equipProcurementRequestId));
        entityRecord.setFieldValue("request_status", 6);
        entityRecord.setFieldValue("archive_date", new Date());
        return crudService.updateRecord(entityRecord);
    }

    /**
     * 统计每个单位的装备采购申请状态
     * @param unitName
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String,Object> queryPurchasingStatus(String unitName, Integer pageNo, Integer pageSize){
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(
                queryPurchasingStatusSql(unitName,pageNo,pageSize));
        Map<String, Object> totalMap = crudService.queryMapBySql(queryPurchasingStatusTotalSql(unitName));
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("total",totalMap);
        resultMap.put("resultListMap",resultListMap);
        return resultMap;
    }

    /**
     * 查询单位的装备采购总记录数
     * @param unitName
     * @return
     */
    private String queryPurchasingStatusTotalSql(String unitName){
        String whereClause = "";
        if (StringUtils.isNotBlank(unitName)) {
            whereClause = String.format(
                    " AND unit.c_unit_name LIKE CONCAT('%%', '%s', '%%') ",
                    unitName
            );
        }
        return String.format("select count(DISTINCT unit.c_unit_name) as total from t_equip_procurement_request as request\n" +
                "INNER JOIN \n" +
                "    t_unit AS unit ON unit.unitid = request.c_unit_id AND unit.isdeleted = 0\n" +
                "WHERE \n" +
                "  request.isdeleted = 0 %s",whereClause);
    }

    //统计每个单位的装备采购申请状态sql
    private String queryPurchasingStatusSql(String unitName, Integer pageNo, Integer pageSize) {
        int offset = (pageNo - 1) * pageSize;
        String whereClause = "";
        if (StringUtils.isNotBlank(unitName)) {
            whereClause = String.format(
                    " AND unit.c_unit_name LIKE CONCAT('%%', '%s', '%%') ",
                    unitName
            );
        }
        // 最终 SQL 拼接
        return String.format(
                "SELECT " +
                        "    unit.c_unit_name,request.c_unit_id, " +
                        "    SUM(CASE WHEN request.c_request_status = 1 THEN 1 ELSE 0 END) AS draft, " +//草稿
                        "    SUM(CASE WHEN request.c_request_status = 2 THEN 1 ELSE 0 END) AS to_be_audited, " +//待审核
                        "    SUM(CASE WHEN request.c_request_status = 3 THEN 1 ELSE 0 END) AS has_approved, " +//已批准
                        "    SUM(CASE WHEN request.c_request_status = 4 THEN 1 ELSE 0 END) AS rejected, " +//驳回
                        "    SUM(CASE WHEN request.c_request_status = 5 THEN 1 ELSE 0 END) AS has_cancelled, " +//已取消
                        "    SUM(CASE WHEN request.c_request_status = 6 THEN 1 ELSE 0 END) AS  archived \n" +//已归档
                        "FROM " +
                        "    t_equip_procurement_request AS request " +
                        "INNER JOIN " +
                        "    t_unit AS unit ON unit.unitid = request.c_unit_id AND unit.isdeleted = 0 " +
                        "WHERE " +
                        "    request.isdeleted = 0 %s " +  // 插入动态 WHERE 条件
                        "GROUP BY " +
                        "    unit.c_unit_name,request.c_unit_id " +
                        "ORDER BY " +
                        "    unit.c_unit_name " +
                        "LIMIT %d OFFSET %d;",
                whereClause,
                pageSize,
                offset
        );
    }
}
