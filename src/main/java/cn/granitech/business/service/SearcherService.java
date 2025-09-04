package cn.granitech.business.service;

import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.ContractItem;
import cn.granitech.web.pojo.ContractQuery;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class SearcherService {

    @Autowired
    private CrudService crudService;

    public List<ContractItem> search(ContractQuery query) {

//        存储数据
        List<ContractItem> result = new ArrayList<>();

        // 初始化 SQL 和参数列表
        StringBuilder sql = new StringBuilder("SELECT manufacturer_name, contract_date, product_name, " +
                                              "contract_quantity, delivery_quantity, storage_quantity, additional_field " +
                                              "FROM contract_item WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // 动态添加查询条件
        if (query.getManufacturer() != null && !query.getManufacturer().isEmpty()) {
            sql.append(" AND manufacturer_name LIKE ?");
            params.add("%" + query.getManufacturer() + "%");
        }

        if (query.getProduct() != null && !query.getProduct().isEmpty()) {
            sql.append(" AND product_name LIKE ?");
            params.add("%" + query.getProduct() + "%");
        }

        if (query.getStartDate() != null && query.getEndDate() != null) {
            sql.append(" AND contract_date BETWEEN ? AND ?");
            params.add(query.getStartDate());
            params.add(query.getEndDate());
        }

        String url = "jdbc:postgresql://39.98.107.23:7868/lowcode_psls";
        String user = "postgres"; // 替换为实际用户名
        String password = "admin!1231qaz"; // 替换为实际密码
        try (Connection conn = DriverManager.getConnection(url, user, password)  /* 获取数据库连接 */
                /* 获取数据库连接 */;
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            // 设置参数
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            // 执行查询
            ResultSet rs = pstmt.executeQuery();

            // 处理结果集
            while (rs.next()) {
                ContractItem item = new ContractItem();
                item.setManufacturerName(rs.getString("manufacturer_name"));
                item.setContractDate(rs.getString("contract_date"));
                item.setProductName(rs.getString("product_name"));
                item.setContractQuantity(rs.getInt("contract_quantity"));
                item.setDeliveryQuantity(rs.getInt("delivery_quantity"));
                item.setStorageQuantity(rs.getInt("storage_quantity"));
                result.add(item);
            }
            // 关闭查询结果集
            rs.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public List<Map<String, Object>> getDepartmentTree() {
            // 构建 SQL 查询语句
            String sql = "SELECT c_responsible_person\n" +
                         "FROM t_clothing_enterprise_directory;\n";
            //执行sql
        Map<String, Object> lastYearThisMonthMap = crudService.queryMapBySql(sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : lastYearThisMonthMap.entrySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", entry.getKey());
            map.put("name", entry.getValue());
            map.put("children", null);
            resultList.add(map);
        }
        return resultList;
        }
        public List<Map<String, Object>> getProductName() {
        String query = "SELECT c_abbreviation\n" +
                       "FROM   t_clothing_category_directory";
        //执行sql
            Map<String, Object> lastYearThisMonthMap = crudService.queryMapBySql(query);
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Map.Entry<String, Object> entry : lastYearThisMonthMap.entrySet()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", entry.getKey());
                map.put("name", entry.getValue());
                map.put("children", null);
                resultList.add(map);
            }
            return resultList;



    }

    public List<Map<String, Object>> getContractDate() {
        String query = "SELECT c_contract_date\n" +
                     "FROM   t_clothing_contract_directory";
        Map<String, Object> lastYearThisMonthMap = crudService.queryMapBySql(query);
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : lastYearThisMonthMap.entrySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", entry.getKey());
            map.put("name", entry.getValue());
            map.put("children", null);
            resultList.add(map);
        }
        return resultList;

    }


    /**
     * 根据批次id查询发放明细筛选品类
     * @param planBatchId 批次id
     * @Author:jqp
     * @Date:2025年6月15日18:19:50
     * @return
     */
    public List<String> getCategoryByPlanBatchId(String planBatchId){
        String SQL = "SELECT\n" +
                "  c_category_id\n" +
                "FROM\n" +
                "  t_clothing_distribution_details\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  AND c_planned_batch_id = '%s'\n" +
                "GROUP BY\n" +
                "  c_category_id";
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, planBatchId));
        List<String> cCategoryId = maps.stream().map(item -> (String)item.get("c_category_id")).collect(Collectors.toList());
        return cCategoryId;
    }

    /**
     * 根据批次id和品类id筛选单位
     * @param planBatchId 批次id
     * @param categoryId 品类id
     * @Author:jqp
     * @Date:2025年6月15日18:19:45
     * @return
     */
    public JSONObject getUnitByCategoryIdAndPlanBatchId(String planBatchId, String categoryId){
        String SQL = "SELECT\n" +
                "  cdd.c_unit_id,\n" +
                "  SUM(cdd.c_apply_num) AS c_apply_num,\n" +
                "  SUM(cdd.c_add_num) AS c_add_num,\n" +
                "  SUM(cdd.c_en_num) AS c_en_num,\n" +
                "  SUM(cdd.c_re_num) AS c_re_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details cdd\n" +
                "WHERE\n" +
                "  cdd.isdeleted = 0\n" +
                "  AND cdd.c_status_info = 4\n" +
                "  AND cdd.c_planned_batch_id = '%s'\n" +
                "  AND cdd.c_category_id = '%s'\n" +
                "  AND EXISTS (SELECT 1 FROM t_clothing_distributionpersonnel cd WHERE cd.c_unit_id = cdd.c_unit_id AND cd.isdeleted = 0 AND cd.c_status_info = 4)\n" +
                "  AND EXISTS (SELECT 1 FROM t_clothing_distribution_dept cddept WHERE cddept.c_unit_id = cdd.c_unit_id AND cddept.isdeleted = 0 AND cddept.c_status_info = 2)\n" +
                "GROUP BY\n" +
                "  cdd.c_unit_id";
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, planBatchId, categoryId));
        List<String> cUnitId = maps.stream().map(item -> (String) item.get("c_unit_id")).collect(Collectors.toList());
        Map<String, Long> collect = maps.stream().collect(Collectors.toMap(
                key -> (String) key.get("c_unit_id"),
                value -> {
                    Long cApplyNum = value.get("c_apply_num") ==null? 0:(Long)value.get("c_apply_num") ;//发放数量
                    Long cAddNum = value.get("c_add_num") == null ? 0 : (Long) value.get("c_add_num");//增发数量
                    Long cEnNum = value.get("c_en_num") == null ? 0 : (Long) value.get("c_en_num");//强制数量
                    Long cReNum = value.get("c_re_num") == null ? 0 : (Long) value.get("c_re_num");//补发数量
                    return cApplyNum + cAddNum + cEnNum + cReNum;
                }
        ));

        return new JSONObject().set("unitIdList", cUnitId).set("unitIdMap", collect);
    }

    /**
     * 自定义创建被装合同登记 被装合同登记明细 被装号型明细
     * @param entity 住实体名字
     * @param requestBody 表单Data
     * @Author:jqp
     * @Date:2025年6月20日15:34:56
     * @return
     */
    @Transactional
    public String createContractRegistration(String entity,Map<String,Object> requestBody){
        PluginService pluginService = ContextAwareHolder.loadContextAware().getBean(PluginService.class);
        TriggerService triggerService = pluginService.getTriggerService();
        JSONObject bodyJson = JSONUtil.parseObj(requestBody);
        EntityRecord entityRecord = crudService.newRecord(entity);
        String yyyyMMdd = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        entityRecord.setFieldValue("contract_code", StrUtil.isNotBlank(bodyJson.getStr("contract_code"))?bodyJson.getStr("contract_code"):"BZHT"+yyyyMMdd);
        entityRecord.setFieldValue("year_contract_info",bodyJson.getStr("year_contract_info"));
        entityRecord.setFieldValue("signing_date",DateUtil.parse(bodyJson.getStr("signing_date"),"yyyy-MM-dd"));
        entityRecord.setFieldValue("expiry_date",DateUtil.parse(bodyJson.getStr("expiry_date"),"yyyy-MM-dd"));
        entityRecord.setFieldValue("enterprise_id",bodyJson.getJSONObject("enterprise_id").getStr("id"));
        entityRecord.setFieldValue("type_info",bodyJson.getInt("type_info"));
        entityRecord.setFieldValue("contract_amount", bodyJson.getBigDecimal("contract_amount"));
        entityRecord.setFieldValue("clothing_amount",bodyJson.getBigDecimal("clothing_amount"));
        entityRecord.setFieldValue("shipping_fees",bodyJson.getBigDecimal("shipping_fees"));
        entityRecord.setFieldValue("shipping_fee",bodyJson.getBigDecimal("shipping_fee"));
        if (bodyJson.getJSONArray("attachment")!=null) {
            entityRecord.setFieldValue("attachment",bodyJson.getJSONArray("attachment").toString());
        }
        entityRecord.setFieldValue("introduction",bodyJson.getStr("introduction"));
        entityRecord.setFieldValue("remark",bodyJson.getStr("remark"));
        entityRecord.setFieldValue("is_paid",bodyJson.getBool("is_paid"));
        ID Clothing_contract_info_id = crudService.createRecord(entityRecord);
        JSONArray clothingContractDetails = bodyJson.getJSONArray("Clothing_contract_details");

        for (int i = 0; i < clothingContractDetails.size(); i++) {//这是合同明细
            JSONObject clothingContractDetail = clothingContractDetails.getJSONObject(i);
            EntityRecord detailsEntity = crudService.newRecord("Clothing_contract_details");
            detailsEntity.setFieldValue("category_id",clothingContractDetail.getJSONObject("category_id").getStr("id"));
            detailsEntity.setFieldValue("num",clothingContractDetail.getInt("num"));
            detailsEntity.setFieldValue("price",clothingContractDetail.getBigDecimal("price"));
            detailsEntity.setFieldValue("total_price",clothingContractDetail.getBigDecimal("total_price"));
            detailsEntity.setFieldValue("mdClothing_contract_infoId",Clothing_contract_info_id);
            if(clothingContractDetail.containsKey("production_task_id")){
                detailsEntity.setFieldValue("production_task_id",clothingContractDetail.getJSONObject("production_task_id").getStr("id"));
            }
            ID detailsId = crudService.createRecord(detailsEntity);//创建

            if (triggerService != null) {
                triggerService.executeTrigger(TriggerWhenEnum.CREATE, detailsId, triggerService.getTriggerLock());
            }
            if("".equals(clothingContractDetail.getStr("input106864"))){
                continue;
            }
            JSONArray sizeDetails = clothingContractDetail.getJSONArray("input106864");
            for (int j = 0; j < sizeDetails.size(); j++) {//号型明细
                JSONObject sizeDetail = sizeDetails.getJSONObject(j);
                EntityRecord sizeDetailsEntity = crudService.newRecord("Clothing_contract_size_details");
                sizeDetailsEntity.setFieldValue("category_info_id",sizeDetail.getStr("clothing_common_sizesId"));
                //还有一个数量
                sizeDetailsEntity.setFieldValue("num",sizeDetail.getInt("num")==null?0:sizeDetail.getInt("num"));
                sizeDetailsEntity.setFieldValue("detail_id",detailsId);
                crudService.createRecord(sizeDetailsEntity);//创建
            }
        }
        //合同内明细创建完毕后执行触发器
        if (triggerService != null) {
            triggerService.executeTrigger(TriggerWhenEnum.CREATE, Clothing_contract_info_id, triggerService.getTriggerLock());
        }
        return "success";
    }



}
