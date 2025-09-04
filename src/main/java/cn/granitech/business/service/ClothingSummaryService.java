package cn.granitech.business.service;


import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClothingSummaryService {


    @Autowired
    CrudService crudService;

    /**
     * @Description 处理被装收发存汇总统计业务实现
     * @param year 查询年度
     * @param warehouseId 仓库id
     * @param isApprove 是否含未提交
     * @Author jqp
     * @Date 2025年5月14日14:04:48
     * @lastModifiedDate 2025年5月14日14:04:53
     * @return 品类目录数据（包含收发存数量）
     */
    public List<Map<String, Object>> getSendReciveStoreSummary(String year,String warehouseId,Boolean isApprove) {


        TimeInterval timer = DateUtil.timer();
        //====================查询这些仓库的所有该年度的库存明细================================
        String getInventroySQL = "SELECT * from t_clothing_inventory where isdeleted = 0 AND c_current_year = '%s'";
        if(StrUtil.isNotBlank(warehouseId)){//有仓库筛选id
            getInventroySQL = getInventroySQL + " AND c_warehouse_id = '%s'";
        }
        timer.start("2");
        List<Map<String, Object>> inventroyList;
        if(StrUtil.isNotBlank(warehouseId)){
            inventroyList = crudService.queryListBySql(String.format(getInventroySQL, year,warehouseId));
        }else{
            inventroyList = crudService.queryListBySql(String.format(getInventroySQL, year));
        }
        System.err.println("仓库库存明细查询时间："+timer.intervalMs("2")+"ms");


        //==================================查询品类目录 获取品列目录的数据=============================
        String getCategorySQL = "SELECT * from t_clothing_category_directory where isdeleted = 0";
        timer.start("3");
        List<Map<String, Object>> categoryList = crudService.queryListBySql(getCategorySQL);
        System.err.println("品类目录查询时间："+timer.intervalMs("3")+"ms");
        //整理品类目录列表 key为主键id 值为该条id的数据
        Map<String, Map<String, Object>> clothingCategoryDirectoryid = categoryList.stream().collect(Collectors.toMap(key -> (String)key.get("clothing_category_directoryid"), value -> value));


        //==========================================查询出入库单的所有明细==================================
        String getInOutDetails = "SELECT * from t_clothing_in_out_details d where d.isdeleted = 0 AND d.c_current_year = '%s'";
        if(StrUtil.isNotBlank(warehouseId)){//有仓库筛选id
            //===========筛选只有明细的仓库id为筛选id 和 入库单中 调入仓库id为筛选id的入库单明细 ==============
            getInOutDetails = getInOutDetails + " AND (d.c_warehouse_id = '%s' OR EXISTS " +
                    "(SELECT clothing_in_outid from t_clothing_in_out io where io.clothing_in_outid = d.mdclothing_in_outid AND" +
                    " io.c_in_warehouse_id = '%s' ))";
        }
        //所有的入库单存明细
        timer.start("4");
        List<Map<String, Object>> inOutDetailsList;
        if(StrUtil.isNotBlank(warehouseId)){
            inOutDetailsList = crudService.queryListBySql(String.format(getInOutDetails, year,warehouseId,warehouseId,warehouseId));
        }else{
            inOutDetailsList = crudService.queryListBySql(String.format(getInOutDetails, year));
        }
        System.err.println("入库单明细查询时间："+timer.intervalMs("4")+"ms");

        if(inventroyList.isEmpty() && inOutDetailsList.isEmpty()){//如果库存明细和入库单明细都为空 直接返回空列表
            return new ArrayList<>();
        }

        if(!inOutDetailsList.isEmpty()){//入库单明细为空就不处理这部分了 直接处理库存的
            //==========================================入库单相关处理=====================================================

            //拿到所有的主从关联id 就是入库单id
            Set<String> mdclothingInOutids = inOutDetailsList.stream()
                    .map(item -> item.get("mdclothing_in_outid"))
                    .map(item -> "'" + item + "'").collect(Collectors.toSet());
            String getInOut = "SELECT * from t_clothing_in_out where isdeleted = 0 AND clothing_in_outid in (%s)";
            if(!isApprove){//状态大于2为仓库已审批 1 未提交 2仓库审批 3财务审批 4已完成
                getInOut = getInOut + " AND c_state > 2";
            }
            //所有关联的入库单
            timer.start("5");
            List<Map<String, Object>> inOutList = crudService.queryListBySql(String.format(getInOut, String.join(",", mdclothingInOutids)));
            System.err.println("入库单查询时间："+timer.intervalMs("5")+"ms");
            //整理后的入库单列表 key为id value为整行数据
            Map<String, Map<String, Object>> clothingInOut = inOutList.stream().collect(Collectors.toMap(key -> (String) key.get("clothing_in_outid"), value -> value));

            if(!isApprove){//把未审批的入库单明细过滤掉
                inOutDetailsList = inOutDetailsList.stream().filter(item -> clothingInOut.containsKey((String) item.get("mdclothing_in_outid"))).collect(Collectors.toList());
            }
            timer.start("6");
            //分类处理
            for (Map<String, Object> inOutDetails : inOutDetailsList) {
                //1.入库单 2.出库单 3.转账单 4.调号单 5.调动单 6.初始化 7.结转
                Map<String, Object> inOut = clothingInOut.get((String) inOutDetails.get("mdclothing_in_outid"));
                String cCategoryId = (String)inOutDetails.get("c_category_id");//品类id
                Integer cOperNumber = (Integer) inOutDetails.get("c_oper_number");//操作的数量
                //品类数据
                Map<String, Object> clothingCategoryMap = clothingCategoryDirectoryid.get(cCategoryId);
                if(ObjectUtil.isNull(clothingCategoryMap)){
                    continue;
                }
                if((Integer)inOut.get("c_category") == 1){//入库单
                    clothingCategoryMap.merge("收入数量", cOperNumber, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                }else if((Integer)inOut.get("c_category") == 2){//出库单
                    clothingCategoryMap.merge("发出数量", cOperNumber, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                }else if ((Integer)inOut.get("c_category") == 3 || (Integer)inOut.get("c_category") == 4){//转账调号单
                    if(cOperNumber>0){//正数为出库
                        clothingCategoryMap.merge("发出数量", Math.abs(cOperNumber), (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                    }else{//负数为入库
                        clothingCategoryMap.merge("收入数量", Math.abs(cOperNumber), (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                    }
                }else if((Integer)inOut.get("c_category") == 5){//调动单
                    //分两种情况讨论
                    if(StrUtil.isNotBlank(warehouseId)){//有仓库条件
                        //需要检查这个仓库是出的仓库还是入的仓库
                        String cInWarehouseId = (String) inOut.get("c_in_warehouse_id");//调入仓库
                        String cOutWarehouseId = (String) inOut.get("c_out_warehouse_id");//调出仓库
                        if(StrUtil.equals(cInWarehouseId,warehouseId)){//如果为调入仓库
                            clothingCategoryMap.merge("收入数量", cOperNumber, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                        }
                        if(StrUtil.equals(cOutWarehouseId,warehouseId)){//如果为调出仓库
                            clothingCategoryMap.merge("发出数量", Math.abs(cOperNumber), (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                        }
                    }else{//没仓库条件
                        clothingCategoryMap.merge("收入数量", cOperNumber, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                        clothingCategoryMap.merge("发出数量", cOperNumber, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
                    }
                }
            }
            System.err.println("分类处理入库单时间："+timer.intervalMs("6")+"ms");

        }



        timer.start("7");
        //遍历库存明细 将库存的信息 填充到品类目录上 最后返回品类目录就好了
        for (Map<String, Object> inventroy : inventroyList) {
            //品类id
            String cCategoryId = (String) inventroy.get("c_category_id");
            Integer cStartQuantity = (Integer) inventroy.get("c_start_quantity");//年初数量
            Integer cCurrentQuantity = (Integer) inventroy.get("c_current_quantity");//当前余额数量
            Integer cEndQuantity = (Integer) inventroy.get("c_end_quantity");//年底结存数量
            //品类数据
            Map<String, Object> clothingCategoryMap = clothingCategoryDirectoryid.get(cCategoryId);

            /*if(clothingCategoryMap.containsKey("年初数量")){
                clothingCategoryMap.put("年初数量",(Integer)clothingCategoryMap.get("年初数量")+cStartQuantity);
            }else{
                clothingCategoryMap.put("年初数量",cStartQuantity);
            }*/
            //merge等同于上面方法
            clothingCategoryMap.merge("年初数量", cStartQuantity, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
            clothingCategoryMap.merge("当前余额数量", cCurrentQuantity, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
            clothingCategoryMap.merge("年底结存数量", cEndQuantity, (oldVal, newVal) -> (Integer) oldVal + (Integer) newVal);
        }
        System.err.println("遍历库存时间："+timer.intervalMs("7")+"ms");


        List<Map<String, Object>> result;
        if(StrUtil.isNotBlank(warehouseId)){//有仓库筛选
            //筛选本仓库中 有库存明细的品类目录项
            result = clothingCategoryDirectoryid.values().stream().filter(item ->
                    item.containsKey("年初数量") && item.containsKey("当前余额数量") && item.containsKey("年底结存数量")
            ).collect(Collectors.toList());
        }else{
            result = new ArrayList<>(clothingCategoryDirectoryid.values());
        }


        return result;
    }




    /**
     * 根据计划批次和品类查询生产任务以及关联出入库数量
     * @param planBatchId 计划批次id
     * @param categoryId 品类id
     * @param pageNum 分页号
     * @param pageSize 分页大小
     * @Author jqp
     * @Date 2025年7月17日13:54:03
     * @return
     */
    public JSONObject getBatchInventory(String planBatchId, String categoryId, Integer pageNum, Integer pageSize) {
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("FROM\n" +
                "  t_clothing_contract_production ccp\n" +
                "  JOIN t_clothing_category_directory ccd ON ccp.c_category_id = ccd.clothing_category_directoryid\n" +
                "  JOIN t_clothing_enterprise_directory ced ON ccp.c_enterprise_id = ced.clothing_enterprise_directoryid\n" +
                "WHERE\n" +
                "  ccp.isdeleted = 0\n" +
                "  AND ccd.isdeleted = 0\n" +
                "  AND ced.isdeleted = 0");
        if (StrUtil.isNotBlank(planBatchId)) {
            baseSQL.append(String.format(" AND ccp.c_plan_batch_id = '%s'", planBatchId));
        }
        if (StrUtil.isNotBlank(categoryId)) {
            baseSQL.append(String.format(" AND ccp.c_category_id = '%s'", categoryId));
        }
        String countSQL = "SELECT COUNT(*) " + baseSQL;
        String SQL = "SELECT\n" +
                "  ccp.clothing_contract_productionid,\n" +
                "  ccp.c_compilation,\n" +
                "  ccp.c_category_id,\n" +
                "  ccd.c_directory_name,\n" +
                "  ccp.c_enterprise_id,\n" +
                "  ced.c_clothing_name,\n" +
                "  ccp.c_allocate_num\n" +
                baseSQL +
                " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        Long count = (Long) countMap.get("count");
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(SQL, pageSize, (pageNum - 1) * pageSize));
        LinkedHashMap<String, JSONObject> newDataMap = new LinkedHashMap<>();//LinkedMap防止排序丢失
        for (Map<String, Object> dataMap : dataMaps) {
            newDataMap.put((String) dataMap.get("clothing_contract_productionid"), JSONUtil.parseObj(dataMap));
        }
        //用生产任务查询入库出库明细 然后用明细来找对应的入库出库单来确定是出库还是入库

        //生产任务ids
        Set<String> clothing_contract_productionids = newDataMap.keySet();
        if (!clothing_contract_productionids.isEmpty()) {
            String inOutDetailsSQL = "SELECT\n" +
                    "  *\n" +
                    "FROM\n" +
                    "  t_clothing_in_out_details\n" +
                    "WHERE\n" +
                    "  isdeleted = 0\n" +
                    "  AND c_contract_productionid IN (%s)";
            String param = clothing_contract_productionids.stream().collect(Collectors.joining("','", "'", "'"));
            List<Map<String, Object>> maps = crudService.queryListBySql(String.format(inOutDetailsSQL, param));
            //出入库单明细
            Map<String, List<JSONObject>> inOutDetails = new HashMap<>();
            for (Map<String, Object> map : maps) {
                String mdclothingInOutid = (String) map.get("mdclothing_in_outid");
                if (inOutDetails.containsKey(mdclothingInOutid)) {
                    inOutDetails.get("mdclothing_in_outid").add(JSONUtil.parseObj(map));
                } else {
                    ArrayList<JSONObject> list = new ArrayList<>();
                    list.add(JSONUtil.parseObj(map));
                    inOutDetails.put(mdclothingInOutid, list);
                }
            }
            Set<String> inOUtIds = inOutDetails.keySet();
            if (!inOUtIds.isEmpty()) {//出入库单明细不为空
                String inOutsSQL = "SELECT\n" +
                        "  *\n" +
                        "FROM\n" +
                        "  t_clothing_in_out\n" +
                        "WHERE\n" +
                        "  isdeleted = 0\n" +
                        "  AND clothing_in_outid IN (%s)";
                String inOutIdParam = inOUtIds.stream().collect(Collectors.joining("','", "'", "'"));
                List<Map<String, Object>> maps1 = crudService.queryListBySql(String.format(inOutsSQL, inOutIdParam));
                for (Map<String, Object> stringObjectMap : maps1) {//标记明细是出库还是入库
                    String clothingInOutid = (String) stringObjectMap.get("clothing_in_outid");
                    for (JSONObject entries : inOutDetails.get(clothingInOutid)) {
                        entries.set("c_category", stringObjectMap.get("c_category"));
                    }
                }
                //遍历明细回填生产任务中出入库数量
                inOutDetails.forEach((key, value) -> {
                    value.forEach(item -> {
                        String cContractProductionid = item.getStr("c_contract_productionid");
                        Integer cCategory = item.getInt("c_category");
                        if (cCategory == 1) {//入库明细
                            newDataMap.get(cContractProductionid).set("inNum", item.get("c_oper_number"));
                        } else if (cCategory == 2) {//出库明细
                            newDataMap.get(cContractProductionid).set("outNum", item.get("c_oper_number"));
                        }
                    });
                });
            }
        }
        return new JSONObject().set("total", count).set("data", newDataMap.values());
    }
}
