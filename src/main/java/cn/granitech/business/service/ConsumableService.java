package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ConsumableService {
    @Autowired
    private CrudService crudService;
    @Autowired
    CallerContext callerContext;

    @Transactional
    public Map<String, Object> getConsumable() {
        String departmentId = callerContext.getDepartmentId();
        String sql = "SELECT\n" +// 查询消耗品前十消耗量(领用总数量)
                "  c_m_name,\n" +
                "  c_total_outbound_quantity\n" +
                "FROM\n" +
                "  t_consumable_management\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "ORDER BY\n" +
                "  c_total_outbound_quantity DESC\n" +
                "  LIMIT 10 OFFSET 0  ";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        String countSql = "SELECT\n" +
                "  consumable_type.c_category_name,\n" +
                "  COUNT(consumable.c_category)\n" +
                "FROM\n" +
                "  t_consumable_management consumable\n" +
                "  JOIN t_consumable_material_category consumable_type ON consumable.c_category = consumable_type.consumable_material_categoryid\n" +
                "WHERE\n" +
                "  consumable.isdeleted = 0\n" +
                "  AND consumable_type.isdeleted = 0\n" +
                "GROUP BY\n" +
                "  consumable_type.c_category_name";
        List<Map<String, Object>> countList = crudService.queryListBySql(countSql);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put("dataList",dataList);
        resultMap.put("countList",countList);
        return resultMap;
    }

    /**
     * 消耗品项目物品管理的数据查询
     *
     * @param projectName
     */
    //如果只存在查询操作，那么写这个可以优化查询
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getConsumableProject(String projectName) {
        //判断projectName是否为空，为空的话，就不带上搜索条件
        StringBuilder sql =
                new StringBuilder("select consumable_projectid consumableprojectid,c_project_name c from t_consumable_project where isdeleted=0");
        if (StringUtils.isNotEmpty(projectName)) {
            sql.append(String.format(" and c_project_name like '%s'", "%" + projectName + "%"));
        }
        List<Map<String, Object>> maps = crudService.queryListBySql(sql.toString());
        return maps;
    }

    /**
     * 根据项目查询消耗品名称，规格，单位，入库和出库数量，价格（单价），金额（为数量*价格）
     *
     * @param map
     * @return
     */
    //如果只存在查询操作，那么写这个可以优化查询
    @Transactional(readOnly = true)
    public  Map<String, Object> getConsumableProjectStatistics(Map<String, Object> map) {
        if(map==null){
            map=new HashMap<>();
        }
        //map中有项目id：projectid，消耗品名称：mname，分页：pageNo和pageSize
        //判断pageNo和pageSize是否为空，为空的话，默认pageNo=1和pageSize=20
        //统计数据的总条数
        String totalSql = "select count(0) total\n" +
                "from t_consumable_project_headin_item \n" +
                "where isdeleted=0";
        Map<String, Object> pagination = crudService.queryMapBySql(totalSql);

        if (ObjectUtils.isEmpty(map.get("pageNo"))) {
            map.put("pageNo", 1);
        }
        if (ObjectUtils.isEmpty(map.get("pageSize"))) {
            map.put("pageSize", 20);
        }


        StringBuilder sql = new StringBuilder("select  a.projectid aprojectid,b.projectid bprojectid, a.mname,tunit.c_d_name dname,a.specification, a.inopernumber,b.toutopernumber,a.inunitprice,b.toutunitprice ,a.opertime,\n" +
                "a.inallprice,b.toutallprice\n" +
                "from (\n" +
                "select tin.c_oper_time opertime, tin.c_project_id projectid,tinitem.c_material_id,tcm.c_m_name mname,tinitem.c_specification specification,tinitem.c_unit_id inunitid,\n" +
                "tinitem.c_oper_number inopernumber,tinitem.c_unit_price inunitprice,tinitem.c_all_price inallprice\n" +
                "from t_consumable_project_headin tin left join \n" +
                "t_consumable_project_headin_item tinitem \n" +
                "on tin.consumable_project_headinid=tinitem.mdconsumable_project_headinid\n" +
                "left join t_consumable_management tcm \n" +
                "on tinitem.c_material_id=tcm.consumable_managementid\n" +
                "where tin.isdeleted=0 and tinitem.isdeleted=0 and tcm.isdeleted=0\n" +
                ") a left join (\n" +
                "select tout.c_project_id projectid,toutitem.c_material_id,tcm.c_m_name mname,toutitem.c_specification specification,toutitem.c_unit_id toutunitid,\n" +
                "toutitem.c_oper_number toutopernumber,toutitem.c_unit_price toutunitprice,toutitem.c_all_price toutallprice\n" +
                "from t_consumable_project_headout tout left join \n" +
                "t_consumable_project_out_item toutitem \n" +
                "on tout.consumable_project_headoutid=toutitem.mdconsumable_project_headoutid\n" +
                "left join t_consumable_management tcm \n" +
                "on toutitem.c_material_id=tcm.consumable_managementid\n" +
                "where tout.isdeleted=0 and toutitem.isdeleted=0 and tcm.isdeleted=0\n" +
                ") b \n" +
                "on a.projectid=b.projectid and a.c_material_id=b.c_material_id\n" +
                "left join t_consumable_unit tunit \n" +
                "on a.inunitid=tunit.consumable_unitid\n" +
                "where tunit.isdeleted=0  ");
        //判断是否存在项目id
        Object projectid = map.get("projectid");
        if (ObjectUtils.isNotEmpty(projectid)) {
            sql.append(String.format("and a.projectid='%s'", projectid));

        }
        //判断是否存在消耗品名称
        Object mname = map.get("mname");
        if (ObjectUtils.isNotEmpty(mname)) {

            sql.append(String.format(" and a.mname like '%s'", "%" + mname + "%"));
        }

        Integer pageNo = Integer.valueOf(map.get("pageNo") + "");
        Integer pageSize = Integer.valueOf(map.get("pageSize") + "");

        sql.append(" order by a.opertime desc limit " + pageSize + " offset " + (pageNo - 1) * pageSize);

        List<Map<String, Object>> mapList = crudService.queryListBySql(sql.toString());
        pagination.put("pageNo", pageNo);
        pagination.put("pageSize", pageSize);
        Map<String,Object> result = new HashMap<>();
        result.put("dataList",mapList);
        result.put("pagination",pagination);
        return result;

    }

    /**
     * 消耗品分类
     * @return
     */
    public List<Map<String, Object>> selectCateory() {
        String sql="select * from t_consumable_material_category where isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 消耗品类型
     * @return
     */
    public List<Map<String, Object>> selectCateoryType() {
        String sql="select * from t_option_item where entityname='Consumable_management' and fieldname='type' ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    /**
     * 消耗品
     * @return
     */
    public List<Map<String, Object>> selectconsumable() {
        String sql="select * from t_consumable_management where isdeleted=0 ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        return mapList;
    }

    private String getStringParam(Map<String, Object> dataMap, String key) {
        Object value = dataMap.get(key);
        return value != null ? value.toString() : null;
    }
    public List<Map<String, Object>> selectConsumableCategory(Map<String, Object> dataMap) {
        // 从参数中提取筛选条件
        String categoryId = getStringParam(dataMap, "consumable_material_categoryid"); // 分类ID
        String name = getStringParam(dataMap, "name"); // 消耗品名称（模糊查询）
        String typeId = getStringParam(dataMap, "c_ctype_id"); // 类型ID
        String startPrice = getStringParam(dataMap, "start_price"); // 价格下限
        String endPrice = getStringParam(dataMap, "end_price"); // 价格上限

        // 构建查询条件
        StringBuilder conditions = new StringBuilder();
        List<Object> params = new ArrayList<>(); // 用于参数化查询的参数列表

        // 分类ID条件
        if (ObjectUtil.isNotEmpty(categoryId) && !"null".equals(categoryId)) {
            conditions.append(String.format(" AND c.c_category = '%s'",categoryId));
        }

        // 类型ID条件
        if (ObjectUtil.isNotEmpty(typeId) && !"null".equals(typeId)) {
            conditions.append(String.format(" AND c.c_type = '%s'",typeId));
        }

        // 名称模糊查询
        if (ObjectUtil.isNotEmpty(name)) {
            conditions.append(String.format(" AND c.c_m_name  LIKE '%%%s%%'", name));
        }

        // 价格范围条件（需同时存在上下限）
        if (ObjectUtil.isNotEmpty(startPrice) && ObjectUtil.isNotEmpty(endPrice)) {
            conditions.append(String.format(" AND c.c_unit_price BETWEEN '%s' AND '%s'",startPrice,endPrice));
        }

        String sql = String.format("SELECT \n" +
                        "                   c.consumable_managementid  AS id,\n" +
                        "                   c.c_m_name AS name, \n" +
                        "                  c.c_m_code,\n" +
                        "                  c.c_type AS typeId,\n" +
                        "                  i.\"label\" as typename,\n" +
                        "                  c.c_photo, \n" +
                        "                  c.c_unit,\n" +
                        "                   u.c_unit_name ,\n" +
                        "                  c.c_inventory_quantity  AS stock, \n" +
                        "                   c.c_unit_price ,\n" +
                        "                    c.c_specification,\n" +
                        "                   c.c_category,\n" +
                        "                  mc.c_category_name,\n" +
                        "                  h.c_belong_to_month\n" +
                        "                  FROM t_consumable_management c \n" +
                        "                  left join t_consumable_request_item as it on c.consumable_managementid=it.c_material_id \n" +
                        "                  left join t_consumable_request_head as h on it.mdconsumable_request_headid =h.consumable_request_headid \n" +
                        "                 LEFT JOIN t_option_item as i on c.c_type=i.value\n" +
                        "                  and entityname='Consumable_management' and fieldname='type'\n" +
                        "                   left join t_unit as u on c.c_unit=u.unitid\n" +
                        "                   left join t_consumable_material_category as mc on c.c_category=mc.consumable_material_categoryid\n" +
                        "                   WHERE c.isdeleted = 0  and mc.isdeleted=0 %s ",
                conditions.toString());

        return crudService.queryListBySql(sql);
    }

    public int SaveToCart(Map<String, Object> dataMap) {
        String headId=dataMap.get("headId").toString();
        String consumableId = dataMap.get("id").toString();
        Object stock = dataMap.get("stock");
        Object specification = dataMap.get("c_specification");
        Object unitPrice1 = dataMap.get("c_unit_price");
        Object cUnit = dataMap.get("c_unit");

        String filter = String.format(
                "mdConsumable_request_headId='%s' and material_id='%s'",
                headId,
                consumableId
        );

        // 查询是否已存在记录
        EntityRecord entityRecord = crudService.queryOneRecord(
                "Consumable_request_item",
                filter,
                null,
                null,
                null
        );

        // 转换unitPrice1为BigDecimal的通用方法
        BigDecimal unitPrice = convertToBigDecimal(unitPrice1);
        BigDecimal stockValue = convertToBigDecimal(stock);

        if (ObjectUtil.isNotEmpty(entityRecord)) {
            // 获取字段值（可能是Integer或BigDecimal）
            Object operNumberObj = entityRecord.getFieldValue("oper_number");
            int currentOperNumber;

            // 先判断实际类型，再进行转换
            if (operNumberObj instanceof BigDecimal) {
                currentOperNumber = ((BigDecimal) operNumberObj).intValue();
            } else if (operNumberObj instanceof Integer) {
                currentOperNumber = (Integer) operNumberObj;
            } else {
                throw new IllegalArgumentException("不支持的oper_number类型: " + operNumberObj.getClass().getName());
            }

            // 设置oper_number（保持原类型）
            if (operNumberObj instanceof BigDecimal) {
                entityRecord.setFieldValue("oper_number", BigDecimal.valueOf(currentOperNumber + 1));
            } else {
                entityRecord.setFieldValue("oper_number", currentOperNumber + 1);
            }

            // 计算总价
            if (unitPrice != null) {
                BigDecimal allPrice = unitPrice.multiply(BigDecimal.valueOf(currentOperNumber + 1));
                entityRecord.setFieldValue("all_price", allPrice);
            }

            crudService.updateRecord(entityRecord);
            String countFilter = String.format("mdConsumable_request_headId='%s'", headId);
            List<EntityRecord> records = crudService.queryListRecord(
                    "Consumable_request_item",
                    countFilter,
                    null,
                    null,
                    null
            );
            return records.size();

        } else {
            EntityRecord newRecord = crudService.newRecord("Consumable_request_item");
            newRecord.setFieldValue("mdConsumable_request_headId",headId);
            newRecord.setFieldValue("material_id", consumableId);          // 商品 ID
            newRecord.setFieldValue("oper_number", BigDecimal.valueOf(1));
            newRecord.setFieldValue("unit_price", unitPrice);  // 使用转换后的BigDecimal
            BigDecimal allPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);
            newRecord.setFieldValue("all_price", allPrice);
            newRecord.setFieldValue("specification", specification);
            newRecord.setFieldValue("store_num", stockValue);
            newRecord.setFieldValue("unit_id", cUnit);
            crudService.create(newRecord);

            return 1;
        }
    }

    private BigDecimal convertToBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        } else if (value instanceof Integer) {
            return BigDecimal.valueOf((Integer) value);
        } else if (value instanceof Double) {
            return BigDecimal.valueOf((Double) value);
        } else if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无效的价格格式: " + value);
            }
        } else {
            throw new IllegalArgumentException("不支持的价格类型: " + value.getClass().getName());
        }
    }

    public List<Map<String, Object>> queryCart(String consumable_request_headId) {
//        String departmentId = callerContext.getDepartmentId();

        String sql = "select i.*,h.c_belong_to_month,h.c_whether_excess,h.c_is_special_item,m.c_m_name,it.\"label\",c.c_category_name from t_consumable_request_item as i \n" +
                " left join t_consumable_request_head as h on i.mdconsumable_request_headid=h.consumable_request_headid\n" +
                "                    left join t_consumable_management as m on i.c_material_id=m.consumable_managementid\n" +
                "                    left join t_consumable_material_category as c on m.c_category=c.consumable_material_categoryid\n" +
                "                    left join t_option_item as it on m.c_type=it.value and entityname='Consumable_management' and fieldname='type'\n" +
                "                    where i.isdeleted=0 and h.c_status=1 and h.isdeleted=0 and m.isdeleted=0 and c.isdeleted=0 and i.mdconsumable_request_headid='"+consumable_request_headId+"' order by  h.createdon desc ";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);
        //判断消耗品是否消耗过快
        for (Map<String, Object> map : mapList) {
            String materialId = map.get("c_material_id").toString();
            String sql1="select c_consumption_cycle\n" +
                    "from t_consumable_management\n" +
                    "where isdeleted=0\n" +
                    "  and consumable_managementid='%s'\n" +
                    "  and c_consumption_cycle is not null\n" +
                    "  and c_consumption_cycle!=0";
            Map<String, Object> map1 = crudService.queryMapBySql(String.format(sql1, materialId));
            if (CollUtil.isEmpty(map1)){
                map.put("isItConsumedTooQuickly",0);
            }else {
                Integer consumptionCycle = Integer.valueOf(map1.get("c_consumption_cycle").toString());
                //获取当前时间和当前时间减去consumptionCycle天的时间的字符串格式是yyyy-MM-dd
                LocalDate now = LocalDate.now();
                LocalDate before = now.minusDays(consumptionCycle);
                String beforeStr = before.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                String nowStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                String sql2="select count(*) as count\n" +
                        "from t_consumable_request_item tcri\n" +
                        "inner join t_consumable_request_head tcrh\n" +
                        "  on tcrh.consumable_request_headid = tcri.mdconsumable_request_headid\n" +
                        "where tcri.isdeleted = 0\n" +
                        "  and tcrh.isdeleted = 0\n" +
                        "  and tcrh.c_belong_to_month between '%s' and '%s'\n" +
                        "  and tcrh.c_status != 1\n" +
                        "  and tcri.c_material_id = '%s'";
                Map<String, Object> map2 = crudService.queryMapBySql(String.format(sql2, beforeStr,nowStr, materialId));
                if (CollUtil.isEmpty(map2)&&"0".equals(map2.get("count").toString())){
                    map.put("isItConsumedTooQuickly",0);
                }else {
                    map.put("isItConsumedTooQuickly",1);
                }
            }
        }
        return mapList;
    }

    /**
     * 获取部门额度
     * @return
     */
    public Map<String, Object> getDeptLimitAmount() {
        String deptId = callerContext.getDepartmentId();
        String sql = "select td.c_limit_amount as tdlimitAmount,\n" +
                "       tcdl.c_limit_amount as tcdlimitAmount\n" +
                "from t_department td\n" +
                "left join t_consumable_depot_limitamount tcdl on tcdl.c_depot = td.departmentid\n" +
                "where td.isdeleted=0 and tcdl.isdeleted=0 and td.departmentid='%s'";
        Map<String, Object> map = crudService.queryMapBySql(String.format(sql, deptId));
        if (CollUtil.isEmpty( map)){
            map = new HashMap<>();
        }
        BigDecimal tdlimitAmount = map.get("tdlimitAmount") == null ? BigDecimal.ZERO : new BigDecimal(map.get("tdlimitAmount").toString());
        BigDecimal tcdlimitAmount = map.get("tcdlimitAmount") == null ? BigDecimal.ZERO : new BigDecimal(map.get("tcdlimitAmount").toString());
        BigDecimal costAmount = tcdlimitAmount.subtract(tdlimitAmount);
        map.put("costAmount", costAmount);
        map.put("month", LocalDate.now().getMonthValue());
        //获取当前时间到月底的天数
        int remainDays = LocalDate.now().lengthOfMonth() - LocalDate.now().getDayOfMonth();
        map.put("remainDays", remainDays);
        return map;
    }

    /**
     * 提交购物车
     * @param dataMap
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public void submitShoppingCart(Map<String, Object> dataMap) {
        if (CollUtil.isEmpty(dataMap)) {
            throw new RuntimeException("参数异常");
        }
        //是否有特殊物品
        Boolean isSpecialItem = (Boolean) dataMap.get("is_special_item");
        //未提交商品数据
        List<String> noSubmitGoodsList = dataMap.get("noSubmitGoodsList") == null ? null : (List<String>) dataMap.get("noSubmitGoodsList");
        //提交商品总金额
        BigDecimal SubmitGoodsAmount = new BigDecimal(dataMap.get("SubmitGoodsAmount").toString());
        //是否超额
        Boolean whetherExcess = (Boolean) dataMap.get("whether_excess");
        //部门额度
        BigDecimal limitAmount = new BigDecimal(dataMap.get("limitAmount").toString());
        //部门额度ID
        ID deptId = callerContext.getDepartmentID();
        //申领ID
        ID headId = new ID(dataMap.get("mdconsumable_request_headid").toString());

        //修改申领订单状态
        EntityRecord consumable_request_head = crudService.newRecord("Consumable_request_head");
        consumable_request_head.setFieldValue("is_special_item", isSpecialItem);
        consumable_request_head.setFieldValue("whether_excess", whetherExcess);
        consumable_request_head.setFieldValue("total_material_cost", SubmitGoodsAmount);
        consumable_request_head.setFieldValue("status", 2);
        crudService.saveOrUpdateRecord(headId, consumable_request_head);

        //处理未选择商品 为期创建新的申领单

        //未提交商品总金额
        BigDecimal noSubmitGoodsAmount = new BigDecimal(dataMap.get("noSubmitGoodsAmount").toString());
        EntityRecord old_consumable_request_head = crudService.queryById(headId);
        EntityRecord new_consumable_request_head = crudService.newRecord("Consumable_request_head");
        new_consumable_request_head.setFieldValue("applicant", old_consumable_request_head.getFieldValue("applicant"));
        new_consumable_request_head.setFieldValue("dept_id", old_consumable_request_head.getFieldValue("dept_id"));
        new_consumable_request_head.setFieldValue("whether_excess", false);
        new_consumable_request_head.setFieldValue("is_special_item", false);
        new_consumable_request_head.setFieldValue("whether_summary", false);
        new_consumable_request_head.setFieldValue("status", 1);
        new_consumable_request_head.setFieldValue("consumable_request_headId", null);
        new_consumable_request_head.setFieldValue("total_material_cost", noSubmitGoodsAmount);
        //生成申请单编号
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String formattedDate = LocalDate.now().format(dateTimeFormatter);
        String sql1="SELECT autoid\n" +
                "FROM t_consumable_request_head\n" +
                "ORDER BY createdon DESC  \n" +
                "LIMIT 1";
        Map<String, Object> map = crudService.queryMapBySql(sql1);
        Long autoid = Long.valueOf(map.get("autoid").toString())+1;
        String serialNo = "SLD" + formattedDate + "0"+ autoid;
        new_consumable_request_head.setFieldValue("serial_no", serialNo);
        new_consumable_request_head.setFieldValue("belong_to_month", new Date());
        new_consumable_request_head.setFieldValue("application_time", new Date());
        ID id = crudService.saveOrUpdateRecord(null, new_consumable_request_head);
        if (CollUtil.isNotEmpty(noSubmitGoodsList)){
            //修改剩余商品的绑定关系
            for (String goodsId : noSubmitGoodsList) {
                EntityRecord entityRecord = crudService.newRecord("Consumable_request_item");
                entityRecord.setFieldValue("mdConsumable_request_headId", id);
                crudService.saveOrUpdateRecord(new ID(goodsId), entityRecord);
            }
        }
        //扣款
        BigDecimal deductAmount = limitAmount.subtract(SubmitGoodsAmount);
        EntityRecord Consumable_depot_LimitAmount = crudService.newRecord("Department");
        Consumable_depot_LimitAmount.setFieldValue("limit_amount", deductAmount);
        crudService.saveOrUpdateRecord(deptId, Consumable_depot_LimitAmount);
    }

    /**
     * 购物车商品数量处理
     * @param dataMap
     */
    public void quantityProcessing(Map<String, Object> dataMap) {
        if (CollUtil.isEmpty(dataMap)){
            throw new RuntimeException("参数异常");
        }
        String consumable_request_itemId = dataMap.get("consumable_request_itemId").toString();
        BigDecimal oper_number = new BigDecimal(dataMap.get("oper_number").toString());
        BigDecimal unit_price = new BigDecimal(dataMap.get("unit_price").toString());
        BigDecimal all_price = oper_number.multiply(unit_price);
        EntityRecord entityRecord = crudService.newRecord("Consumable_request_item");
        entityRecord.setFieldValue("oper_number", oper_number);
        entityRecord.setFieldValue("all_price", all_price);
        crudService.saveOrUpdateRecord(new ID(consumable_request_itemId), entityRecord);
    }

    /**
     * 判断商品是否消耗过快
     * @param id
     * @return
     */
    public Object isItConsumedTooQuickly(String id) {
        Map<String, Object> map = new HashMap<>();
        String sql1="select c_consumption_cycle\n" +
                "from t_consumable_management\n" +
                "where isdeleted=0\n" +
                "  and consumable_managementid='%s'\n" +
                "  and c_consumption_cycle is not null\n" +
                "  and c_consumption_cycle!=0";
        Map<String, Object> map1 = crudService.queryMapBySql(String.format(sql1, id));
        if (CollUtil.isEmpty(map1)){
            map.put("isItConsumedTooQuickly",0);
        }else {
            Integer consumptionCycle = Integer.valueOf(map1.get("c_consumption_cycle").toString());
            //获取当前时间和当前时间减去consumptionCycle天的时间的字符串格式是yyyy-MM-dd
            LocalDate now = LocalDate.now();
            LocalDate before = now.minusDays(consumptionCycle);
            String beforeStr = before.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String nowStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String sql2="select count(*) as count\n" +
                    "from t_consumable_request_item tcri\n" +
                    "inner join t_consumable_request_head tcrh\n" +
                    "  on tcrh.consumable_request_headid = tcri.mdconsumable_request_headid\n" +
                    "where tcri.isdeleted = 0\n" +
                    "  and tcrh.isdeleted = 0\n" +
                    "  and tcrh.c_belong_to_month between '%s' and '%s'\n" +
                    "  and tcrh.c_status != 1\n" +
                    "  and tcri.c_material_id = '%s'";
            Map<String, Object> map2 = crudService.queryMapBySql(String.format(sql2, beforeStr,nowStr, id));
            if (CollUtil.isEmpty(map2)&&"0".equals(map2.get("count").toString())){
                map.put("isItConsumedTooQuickly",0);
            }else {
                map.put("isItConsumedTooQuickly",1);
            }
        }
        return map;
    }
}