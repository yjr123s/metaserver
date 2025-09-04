package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.ListQueryResult;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @Description:被装管理接口
 * @Author: hxf
 * @Date: 2025/4/30 15:24
 * @Version: 1.0
 */

@Service
public class ClothingService extends BaseService {

    @Autowired
    CrudService crudService;

    @Autowired
    CallerContext callerContext;

    @Transactional
    public ListQueryResult getDistributionStatistics(Map<String, Object> dataMap) {
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int offset = (pageNo - 1) * pageSize;
        // 查询单位下的 品种名称、单位、合计、换发、着装变化、补发、增发、新警
        // 获取品类下的数量 换发（发放数量）apply_num/着装变化/补发re_num/增发add_num
        String sql = "select cdd.c_category_id,ccd.c_directory_name as directory_name,ccd.c_unit,COALESCE(SUM(cdd.c_apply_num), 0) as apply_num,COALESCE(SUM(cdd.c_re_num), 0) as re_num," +
                "COALESCE(SUM(cdd.c_add_num), 0) as add_num,0 as clothing_change,COALESCE(SUM(cdd.c_apply_num), 0) + COALESCE(SUM(cdd.c_re_num), 0) + COALESCE(SUM(cdd.c_add_num), 0) AS total_num " +
                "from t_clothing_distribution_details cdd " +
                "left join t_clothing_budget_batch cbb on cdd.c_batch_id = cbb.clothing_budget_batchid " +
                "left join t_clothing_category_directory ccd on ccd.clothing_category_directoryid = cdd.c_category_id " +
                "left join t_clothing_user cu on cu.clothing_userid = cdd.c_personal_id " +
                "left join t_user_details ud on ud.user_detailsid = cu.c_user_detail " +
                "where cdd.isdeleted = 0 and ccd.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 ";
        String sqlCount = "select count(1) as total from (select cdd.c_category_id,ccd.c_directory_name as directory_name,ccd.c_unit,COALESCE(SUM(cdd.c_apply_num), 0) as apply_num,COALESCE(SUM(cdd.c_re_num), 0) as re_num," +
                "COALESCE(SUM(cdd.c_add_num), 0) as add_num,0 as clothing_change,COALESCE(SUM(cdd.c_apply_num), 0) + COALESCE(SUM(cdd.c_re_num), 0) + COALESCE(SUM(cdd.c_add_num), 0) AS total_num " +
                "from t_clothing_distribution_details cdd " +
                "left join t_clothing_budget_batch cbb on cdd.c_batch_id = cbb.clothing_budget_batchid " +
                "left join t_clothing_category_directory ccd on ccd.clothing_category_directoryid = cdd.c_category_id " +
                "left join t_clothing_user cu on cu.clothing_userid = cdd.c_personal_id " +
                "left join t_user_details ud on ud.user_detailsid = cu.c_user_detail " +
                "where cdd.isdeleted = 0 and ccd.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 ";
        if (dataMap.get("unitId") != null && dataMap.get("unitId") != "") {
            sql += "and cdd.c_unit_id = '" + dataMap.get("unitId").toString() + "' ";
            sqlCount += "and cdd.c_unit_id = '" + dataMap.get("unitId").toString() + "' ";
        }
        if (dataMap.get("planBatch") != null && dataMap.get("planBatch") != "") {
            sql += "and cdd.c_batch_id = '" + dataMap.get("planBatch").toString() + "' ";
            sqlCount += "and cdd.c_batch_id = '" + dataMap.get("planBatch").toString() + "' ";
        }
        if (dataMap.get("fundsEstablishment") != null && dataMap.get("fundsEstablishment") != "") {
            sql += "and ud.c_funds_establishment = '" + dataMap.get("fundsEstablishment").toString() + "' ";
            sqlCount += "and ud.c_funds_establishment = '" + dataMap.get("fundsEstablishment").toString() + "' ";
        }
        // 不含未发放结束：结束时间<当前时间
        if (dataMap.get("ifContainUnfinished").toString() == "false") {
            sql += "and cbb.c_end_date::date <= CURRENT_DATE ";
            sqlCount += "and cbb.c_end_date::date <= CURRENT_DATE ";
        }
        sql += "group by cdd.c_category_id,ccd.c_directory_name,ccd.c_unit";
        sqlCount += "group by cdd.c_category_id,ccd.c_directory_name,ccd.c_unit) a";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql + " limit " + pageSize + " offset" + offset);
        Map<String, Object> countMap = crudService.queryMapBySql(sqlCount);
        for (Map<String, Object> data : dataList) {
            String categoryId = data.get("c_category_id").toString();
            String newPoliceSql = "select count(1) as new_police_num from t_user_details ud " +
                    "left join t_clothing_user cu on cu.c_user_detail = ud.user_detailsid " +
                    "left join t_clothing_distribution_details cdd on cu.clothing_userid = cdd.c_personal_id " +
                    "left join t_clothing_budget_batch cbb on cdd.c_batch_id = cbb.clothing_budget_batchid  " +
                    "where cdd.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 " +
                    "and ud.c_first_release_date >= cbb.c_start_date and ud.c_first_release_date <= cbb.c_end_date " +
                    "and cdd.c_category_id = '" + categoryId + "' ";
            if (dataMap.get("unitId") != null && dataMap.get("unitId") != "") {
                sql += "and cdd.c_unit_id = '" + dataMap.get("unitId").toString() + "' ";
            }
            if (dataMap.get("planBatch") != null && dataMap.get("planBatch") != "") {
                sql += "and cdd.c_batch_id = '" + dataMap.get("planBatch").toString() + "' ";
            }
            if (dataMap.get("fundsEstablishment") != null && dataMap.get("fundsEstablishment") != "") {
                sql += "and ud.c_funds_establishment = '" + dataMap.get("fundsEstablishment").toString() + "' ";
            }
            // 不含未发放结束：结束时间<当前时间
            if (dataMap.get("ifContainUnfinished").toString() == "false") {
                sql += "and cbb.c_end_date::date <= CURRENT_DATE ";
            }
            Map<String, Object> map = crudService.queryMapBySql(newPoliceSql);
            if (map != null) {
                data.put("new_police_num", map.get("new_police_num"));
            }
            Integer total_num = Integer.parseInt(data.get("apply_num").toString())
                    + Integer.parseInt(data.get("clothing_change").toString())
                    + Integer.parseInt(data.get("re_num").toString())
                    + Integer.parseInt(data.get("add_num").toString())
                    + Integer.parseInt(data.get("new_police_num").toString());
            data.put("total_num", total_num);
        }
        Pagination pagination = new Pagination();
        ListQueryResult queryResult = new ListQueryResult();
        pagination.setPageSize(pageSize);
        pagination.setPageNo(pageNo);
        pagination.setTotal(ObjectUtil.isNotEmpty(countMap)?Integer.parseInt(countMap.get("total").toString()):0);
        queryResult.setPagination(pagination);
        queryResult.setDataList(dataList);
        return queryResult;
    }

    @Transactional
    public List<Map<String, Object>> getFundsEstablishment() {
        String sql = "select value,\"label\" from t_option_item where entityname = 'User_details' and fieldname = 'funds_establishment'";
        return crudService.queryListBySql(sql);
    }


    @Transactional
    public List<Map<String, Object>> addCarryForward(Map<String, Object> map) throws ParseException {
        // 结转年度 库存年度 仓库id
        EntityRecord inOutRecord = newRecord("Clothing_in_out");
        inOutRecord.setFieldValue("current_year", map.get("currentYear"));// 库存
        inOutRecord.setFieldValue("transfer_year", map.get("transferYear"));// 结转
        inOutRecord.setFieldValue("creator_id", callerContext.getCallerId());// 制单人
        inOutRecord.setFieldValue("category", Integer.parseInt(map.get("category").toString()));// 单据类型
        inOutRecord.setFieldValue("state", 2);// 状态标识
        inOutRecord.setFieldValue("oper_time", Timestamp.valueOf(LocalDateTime.now()));// 业务日期
        inOutRecord.setFieldValue("serial_code", "JZ" + DateUtil.format(new Date(), "yyyyMMddHHmmss"));// 订单编号
        crudService.createRecord(inOutRecord);
        List<Map<String, Object>> inventoryMapList = (List<Map<String, Object>>) map.get("inventoryList");
        if (ObjectUtil.isNotEmpty(inventoryMapList)) {
            for (Map<String, Object> inventoryMap : inventoryMapList) {
                EntityRecord inOutDetailRecord = newRecord("Clothing_in_out_details");
                inOutDetailRecord.setFieldValue("mdClothing_in_outId", inOutRecord.getFieldValue("clothing_in_outId"));
                Map<String, String> catecoryMap = (Map<String, String>) inventoryMap.get("category_id");
                inOutDetailRecord.setFieldValue("category_id", catecoryMap.get("id"));// 品类 名称
                Map<String, String> warehouseCategoryMap = (Map<String, String>) inventoryMap.get("clothing_warehouse_category_id");
                inOutDetailRecord.setFieldValue("clothing_warehouse_category_id", warehouseCategoryMap.get("id"));// 品类关联
                Map<String, String> sizeTypeMap = (Map<String, String>) inventoryMap.get("size_type_id");
                inOutDetailRecord.setFieldValue("size_type_id", ObjectUtil.isNotEmpty(sizeTypeMap) ? sizeTypeMap.get("id") : null);// 号型
                inOutDetailRecord.setFieldValue("oper_number", Integer.parseInt(inventoryMap.get("current_quantity").toString()));// 数量
                Map<String, String> warehouseMap = (Map<String, String>) inventoryMap.get("warehouse_id");
                inOutDetailRecord.setFieldValue("warehouse_id", warehouseMap.get("id"));// 仓库
                inOutDetailRecord.setFieldValue("state", 1);// 状态标识
                crudService.create(inOutDetailRecord);// 入库单明细
            }
        }

        return null;
    }

    @Transactional
    public Map<String, Object> getQueryReissue(Map<String, Object> dataMap) {
        Map<String, Object> result = new HashMap<>();
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int offset = (pageNo - 1) * pageSize;
        // 查询单位/批次下的 品种名称、单位、数量
        String sql = "select cpr.c_cateory_id as category_id,ccd.c_directory_name as directory_name,ccd.c_unit,count(1) as total_num from t_clothing_personnel_resend cpr " +
                "left join t_clothing_budget_batch cbb on cpr.c_budget_batch_id = cbb.clothing_budget_batchid " +
                "left join t_clothing_category_directory ccd on ccd.clothing_category_directoryid = cpr.c_cateory_id " +
                "left join t_clothing_user cu on cu.clothing_userid = cpr.c_personal_id " +
                "left join t_user_details ud on ud.user_detailsid = cu.c_user_detail " +
                "where cpr.isdeleted = 0 and ccd.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 ";
        String sqlCount = "select count(1) as total from t_clothing_personnel_resend cpr " +
                "left join t_clothing_budget_batch cbb on cpr.c_budget_batch_id = cbb.clothing_budget_batchid " +
                "left join t_clothing_category_directory ccd on ccd.clothing_category_directoryid = cpr.c_cateory_id " +
                "left join t_clothing_user cu on cu.clothing_userid = cpr.c_personal_id " +
                "left join t_user_details ud on ud.user_detailsid = cu.c_user_detail " +
                "where cpr.isdeleted = 0 and ccd.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 ";
        if (dataMap.get("unitId") != null && dataMap.get("unitId") != "") {
            sql += "and cpr.c_unit_id = '"+dataMap.get("unitId").toString()+"' ";
            sqlCount += "and cpr.c_unit_id = '"+dataMap.get("unitId").toString()+"' ";
        }
        if (dataMap.get("batchId") != null && dataMap.get("batchId") != "") {
            sql += "and cpr.c_budget_batch_id = '"+dataMap.get("batchId").toString()+"' ";
            sqlCount += "and cpr.c_budget_batch_id = '"+dataMap.get("batchId").toString()+"' ";
        }
        sql += "group by cpr.c_cateory_id,ccd.c_directory_name,ccd.c_unit limit " + pageSize + " offset " + offset;
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String, Object> totalMap = crudService.queryMapBySql(sqlCount);
        int total = Optional.ofNullable(totalMap)
                .map(o -> (Long) o.get("total"))
                .orElse(0L).intValue();
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("total", total);
        // 如果起始索引超出数据范围，返回空列表
        if (offset >= total) {
            result.put("dataList", null);
            return result;
        }
        result.put("dataList", dataList);
        return result;
    }

    @Transactional
    public Map<String, Object> getQueryReissueDetails(Map<String, Object> dataMap) {
        Map<String, Object> result = new HashMap<>();
        int pageSize = Integer.parseInt(dataMap.get("pageSize").toString());
        int pageNo = Integer.parseInt(dataMap.get("pageNo").toString());
        int offset = (pageNo - 1) * pageSize;
        // 查询单位/批次下的 品种名称、单位、数量
        String sql = "select ud.c_user_name as user_name,ud.c_identity_card as identity_card, oi.\"label\" as clothing_classification,cpr.c_re_num as re_num  " +
                "from t_clothing_personnel_resend cpr   " +
                "left join t_clothing_user cu on cu.clothing_userid = cpr.c_personal_id  " +
                "left join t_user_details ud on ud.user_detailsid = cu.c_user_detail  " +
                "left join t_option_item oi on oi.value = ud.c_clothing_classification  " +
                "where cpr.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 " +
                "and oi.entityname = 'User_details' and oi.fieldname = 'clothing_classification' ";
        String sqlCount = "select count(1) as total from t_clothing_personnel_resend cpr " +
                "left join t_clothing_user cu on cu.clothing_userid = cpr.c_personal_id  " +
                "left join t_user_details ud on ud.user_detailsid = cu.c_user_detail  " +
                "left join t_option_item oi on oi.value = ud.c_clothing_classification  " +
                "where cpr.isdeleted = 0 and cu.isdeleted = 0 and ud.isdeleted = 0 " +
                "and oi.entityname = 'User_details' and oi.fieldname = 'clothing_classification' ";
        if (dataMap.get("unitId") != null && dataMap.get("unitId") != "") {
            sql += "and cpr.c_unit_id = '"+dataMap.get("unitId").toString()+"' ";
            sqlCount += "and cpr.c_unit_id = '"+dataMap.get("unitId").toString()+"' ";
        }
        if (dataMap.get("batchId") != null && dataMap.get("batchId") != "") {
            sql += "and cpr.c_budget_batch_id = '"+dataMap.get("batchId").toString()+"' ";
            sqlCount += "and cpr.c_budget_batch_id = '"+dataMap.get("batchId").toString()+"' ";
        }
        if (dataMap.get("categoryId") != null && dataMap.get("categoryId") != "") {
            sql += "and cpr.c_cateory_id = '"+dataMap.get("categoryId").toString()+"' ";
            sqlCount += "and cpr.c_cateory_id = '"+dataMap.get("categoryId").toString()+"' ";
        }
        sql += " limit " + pageSize + " offset " + offset;
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String, Object> totalMap = crudService.queryMapBySql(sqlCount);
        int total = Optional.ofNullable(totalMap)
                .map(o -> (Long) o.get("total"))
                .orElse(0L).intValue();
        result.put("pageSize", pageSize);
        result.put("pageNo", pageNo);
        result.put("total", total);
        // 如果起始索引超出数据范围，返回空列表
        if (offset >= total) {
            result.put("dataList", null);
            return result;
        }
        result.put("dataList", dataList);
        return result;
    }
    @Transactional
    public Map<String, Object> getInventoryDistribution(Map<String, Object> map) throws Exception  {
        List<Map<String, Object>> result = new ArrayList<>();

        Integer year = Integer.parseInt(map.get("year").toString());
        String warehouseId = map.get("warehouseId") == "" ? null : map.get("warehouseId").toString();
        String categoryId = map.get("categoryId") == "" ? null : map.get("categoryId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");

        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("FROM\n" +
                "  t_clothing_inventory\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  AND c_current_year = '" + year +"'\n");
        if (warehouseId != null) {
            baseSQL.append(" AND c_warehouse_id = '").append(warehouseId).append("'\n");
        }
        if (categoryId != null) {
            baseSQL.append(" AND c_category_id = '").append(categoryId).append("'\n");
        }
        // 1. 查询符合条件的库存列表
        String inventorySql = "SELECT\n" +
                "  *\n" +
                baseSQL +
                " LIMIT %d OFFSET %d" ;
        String countSQL = "SELECT COUNT(*) " + baseSQL;

        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(inventorySql, pageSize, (pageNum - 1) * pageSize));
        for (Map<String, Object> inventoryMap : dataMaps) {
                String currentCategoryId = inventoryMap.get("c_category_id").toString();
                String currentWarehouseId = inventoryMap.get("c_warehouse_id").toString();
                Integer currentYear = Integer.parseInt(inventoryMap.get("c_current_year").toString());

                // 2. 查询该库存的出入库明细（一次性查出）
                String detailsSql = "SELECT * FROM t_clothing_in_out_details " +
                        "WHERE isdeleted = 0 " +
                        "AND c_warehouse_id = '%s' " +
                        "AND c_category_id = '%s' " +
                        "AND c_current_year = '%s'";

                List<Map<String, Object>> detailsList = crudService.queryListBySql(
                        String.format(detailsSql,
                        currentWarehouseId,
                        currentCategoryId,
                        currentYear)
                );

                int outNum = 0;
                int inNum = 0;

                for (Map<String, Object> detail : detailsList) {
                    ID inOutId = ID.valueOf(detail.get("mdClothing_in_outId").toString());
                    EntityRecord inOutRecord = crudService.queryOneRecord("Clothing_in_out",String.format("clothing_in_outId = '%s' and state > 2",inOutId),null,null);

                    Integer category = null;
                    try {
                        category = Integer.parseInt(inOutRecord.getFieldValue("category").toString());
                    } catch (Exception ignored) {}

                    String operNumberStr = detail.get("c_oper_number").toString();
                    int operNumber = 0;
                    try {
                        operNumber = Integer.parseInt(operNumberStr);
                    } catch (Exception ignored) {}

                    if (category != null && operNumber > 0) {
                        if (category == 2 || category == 5 || category == 3 || category == 4) {
                            outNum += operNumber;
                        }
                    }
                }

                // 构建返回数据
                Map<String, Object> dataMap = new HashMap<>();
                Map<String, Object> inOutDetailsMap = new HashMap<>();
                EntityRecord warehouseRecord = crudService.queryById(ID.valueOf(inventoryMap.get("c_warehouse_id")));
                inOutDetailsMap.put("start_quantity", inventoryMap.get("c_start_quantity"));
                inOutDetailsMap.put("end_quantity", inventoryMap.get("c_end_quantity"));
                inOutDetailsMap.put("warehouseName", warehouseRecord.getFieldValue("warehouse_name"));
                inOutDetailsMap.put("outNum", outNum);
                inNum = Integer.parseInt(inventoryMap.get("c_end_quantity").toString())  + outNum - Integer.parseInt(inventoryMap.get("c_start_quantity").toString());
                inOutDetailsMap.put("inNum",inNum);
                EntityRecord categoryRecord = crudService.queryById(ID.valueOf(currentCategoryId));
                dataMap.put("category", categoryRecord.getFieldValue("directory_name"));
                dataMap.put(warehouseRecord.getFieldValue("warehouse_name"), inOutDetailsMap);
                result.add(dataMap);

            }
        Map<String, Object> resultMap = new HashMap<>();
        List<Object> warehouseList = new ArrayList<>();
        if (warehouseId == null) {
            List<EntityRecord> warehouseRecordList = crudService.queryListRecord("Clothing_warehouse", String.format("current_year = '%s'", year), null, null, null, null);
            warehouseList = warehouseRecordList.stream()
                    .map(item -> item.getFieldValue("warehouse_name"))
                    .collect(Collectors.toList());
        }else {
            EntityRecord warehouseRecode = crudService.queryById(ID.valueOf(warehouseId));
            warehouseList.add(warehouseRecode.getFieldValue("warehouse_name"));
        }
        resultMap.put("total", 0);
        if (CollUtil.isNotEmpty(countMap)){
            Long count = (Long) countMap.get("count");
            resultMap.put("total", count);
        }

        resultMap.put("result",result);
        resultMap.put("warehouseList",warehouseList);
        return resultMap;
    }
}
