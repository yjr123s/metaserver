package cn.granitech.business.service.entity;

import cn.granitech.business.service.CrudService;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 合同管理的业务
 *
 * @Author jiang
 * @Date 2025年7月2日14:26:15
 */
@Service
public class ContractInfoService {

    /**
     * 数据操作service,用于操作实体数据
     */
    @Autowired
    CrudService crudService;

    /**
     * 获取合同起草页面顶部统计数据
     *
     * @return
     * @Author jiang
     * @Date 2025年7月2日14:59:29
     * @lastEditDate 2025年7月9日17:57:51
     */
    public JSONObject getContractInfoTopData() {

        /* 状态对应value
            1	合同起草
            2	合同审核
            3	合同签订
            4	合同登记
            5	合同结算
            6	结算中
            7	合同验收
            8	合同关闭
            9	合同解除
            10	合同锁定
        */


        String SQL = "SELECT contract_infoid,c_total_amount,c_statuss FROM t_contract_info WHERE isdeleted = 0";
        List<Map<String, Object>> maps = crudService.queryListBySql(SQL);
        //所有都不记录状态为
        //合同关闭
        //合同解除
        //合同锁定
        //统计合同数量
        long contractCount = 0;
        //合同总金额
        BigDecimal contractPrice = BigDecimal.ZERO;
        //验收总金额
        BigDecimal contractYanShouPrice = BigDecimal.ZERO;
        //验收数量
        long contractYanShouCount = 0;
        //起草数量
        long contractQiCaotCount = 0;
        //审核数量
        long contractShenHetCount = 0;
        //签订数量
        long contractQianDingtCount = 0;
        //登记数量
        long contractDengJiCount = 0;
        //结算数量
        long contractJieSuanCount = 0;
        //结算中数量
        long contractJieSuanZhongCount = 0;
        //关闭数量
        long contractGuanBiCount = 0;
        //解除数量
        long contractJieChuCount = 0;
        //锁定数量
        long contractSuoDingtCount = 0;

        for (Map<String, Object> map : maps) {
            Integer c_statuss = (Integer) map.get("c_statuss");
            BigDecimal c_total_amount = map.get("c_total_amount") == null ? BigDecimal.ZERO : (BigDecimal) map.get("c_total_amount");
            if (c_statuss != 8 && c_statuss != 9 && c_statuss != 10) {//不为关闭 不为解除 不为锁定
                contractCount++;
                contractPrice = contractPrice.add(c_total_amount);
            }
            if (c_statuss == 7) {//验收
                contractYanShouCount++;
                contractYanShouPrice = contractYanShouPrice.add(c_total_amount);
            } else if (c_statuss == 1) {//起草
                contractQiCaotCount++;
            } else if (c_statuss == 2) {//审核
                contractShenHetCount++;
            } else if (c_statuss == 3) {//签订
                contractQianDingtCount++;
            } else if (c_statuss == 4) {//登记
                contractDengJiCount++;
            } else if (c_statuss == 5) {//结算
                contractJieSuanCount++;
            } else if (c_statuss == 6) {//结算中
                contractJieSuanZhongCount++;
            } else if (c_statuss == 8) {//关闭
                contractGuanBiCount++;
            } else if (c_statuss == 9) {//解除
                contractJieChuCount++;
            } else if (c_statuss == 10) {//锁定
                contractSuoDingtCount++;
            }
        }
        JSONObject result = new JSONObject();
        result.set("ContractInfoCount", contractCount);
        result.set("ContractInfoPrice", contractPrice);
        result.set("ContractInfoYanShouPrice", contractYanShouPrice);
        result.set("ContractInfoYanShouCount", contractYanShouCount);
        result.set("ContractInfoQiCaotCount", contractQiCaotCount);
        result.set("ContractInfoShenHetCount", contractShenHetCount);
        result.set("ContractInfoQianDingtCount", contractQianDingtCount);
        result.set("ContractInfoDengJiCount", contractDengJiCount);
        result.set("ContractInfoJieSuanCount", contractJieSuanCount);
        result.set("ContractInfoJieSuanZhongCount", contractJieSuanZhongCount);
        result.set("ContractInfoGuanBiCount", contractGuanBiCount);
        result.set("ContractInfoJieChuCount", contractJieChuCount);
        result.set("ContractInfoSuoDingtCount", contractSuoDingtCount);
        return result;
    }


    /**
     * 获取合同年份统计
     * @return
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    public Collection<JSONObject> getContractByYear() {
        String SQL = "SELECT\n" +
                "  ci.contract_infoid,\n" +//合同id'
                "  ci.createdon,\n" +//合同创建时间
                "  ci.c_statuss,\n" +//合同状态
                "  ci.c_total_amount,\n" +//合同总金额
                "  csa.contract_settle_acceptanceid,\n" +//结算验收id
                "  csa.c_amount,\n" +//结算验收金额
                "  csa.c_acceptance\n" +//验收状态
                "FROM\n" +
                "  t_contract_info ci\n" +
                "  LEFT JOIN t_contract_settle_plan csp ON ci.contract_infoid = csp.c_contract AND csp.isdeleted = 0\n" +
                "  LEFT JOIN t_contract_settle_acceptance csa ON csp.contract_settle_planid = csa.c_plan_id AND csa.isdeleted = 0\n" +
                "WHERE\n" +
                "  ci.isdeleted = 0\n" +
                "  AND ci.c_is_master = 1";

        List<Map<String, Object>> maps = crudService.queryListBySql(SQL);

        Map<String,TreeNode<String>> contractMap = new HashMap<>();//合同
        Map<String,TreeNode<String>> contractSettleMap = new HashMap<>();//验收
        for (Map<String, Object> map : maps) {
            String contractInfoid = (String)map.get("contract_infoid");
            Date createdon = (Date)map.get("createdon");
            Integer c_statuss = (Integer)map.get("c_statuss");
            BigDecimal c_total_amount = (BigDecimal)map.get("c_total_amount");
            String contract_settle_acceptanceid = (String) map.get("contract_settle_acceptanceid");
            BigDecimal c_amount = (BigDecimal)map.get("c_amount");
            Integer c_acceptance = (Integer)map.get("c_acceptance");
            //存放合同节点
            if(!contractMap.containsKey(contractInfoid)){
                JSONObject set = new JSONObject().set("createdon", createdon).set("c_statuss", c_statuss).set("c_total_amount", c_total_amount);
                contractMap.put(contractInfoid,new TreeNode<String>().setId(contractInfoid).setWeight(0).setExtra(set));
            }
            //存放结算验收节点
            if(StrUtil.isNotBlank(contract_settle_acceptanceid)){
                JSONObject set = new JSONObject().set("c_amount", c_amount).set("c_acceptance", c_acceptance);
                contractSettleMap.put(contract_settle_acceptanceid,new TreeNode<String>().setId(contract_settle_acceptanceid).setParentId(contractInfoid).setWeight(0).setExtra(set));
            }

        }
        List<TreeNode<String>> nodeList = new ArrayList<>();
        nodeList.addAll(contractMap.values());
        nodeList.addAll(contractSettleMap.values());
        //整理后的树结构
        /*
         * 合同
         *   |——结算验收
         * */
        List<Tree<String>> build = TreeUtil.build(nodeList, null);
        Map<String,JSONObject> result = new HashMap<>();

        //遍历树统计
        for (Tree<String> contractInfoTree : build) {
            Date createdon = (Date) contractInfoTree.get("createdon");
            Integer c_statuss = (Integer) contractInfoTree.get("c_statuss");
            BigDecimal c_total_amount = (BigDecimal) contractInfoTree.get("c_total_amount");
            int year = DateUtil.year(createdon);
            BigDecimal paid = BigDecimal.ZERO;
            BigDecimal reimbursed = BigDecimal.ZERO;
            if(contractInfoTree.containsKey("children")){
                List<Tree<String>> children = (List<Tree<String>>) contractInfoTree.get("children");
                for (Tree<String> child : children) {
                    Integer c_acceptance = (Integer) child.get("c_acceptance");
                    BigDecimal c_amount = (BigDecimal) child.get("c_amount");
                    if(c_acceptance == 3){
                        reimbursed = reimbursed.add(c_amount);
                        paid = paid.add(c_amount);
                    }else{
                        paid = paid.add(c_amount);
                    }
                }
            }
            if(result.containsKey(String.valueOf(year))){
                JSONObject data = result.get(String.valueOf(year));
                data.set("paid",data.getBigDecimal("paid").add(paid));
                data.set("reimbursed",data.getBigDecimal("reimbursed").add(reimbursed));
                data.set("totalAmount",data.getBigDecimal("totalAmount").add(c_total_amount));
                commonUpdateData(data,c_statuss,c_total_amount);
            }else{
                JSONObject data = new JSONObject();
                data.set("year",String.valueOf(year));
                data.set("total",build.size());
                data.set("totalAmount",c_total_amount);
                data.set("paid",paid);
                data.set("reimbursed",reimbursed);
                data.set("qiCaoTotal",c_statuss == 1?1:0);
                data.set("qiCaoAmount",c_statuss == 1?c_total_amount:BigDecimal.ZERO);
                data.set("shenHeTotal",c_statuss == 2?1:0);
                data.set("shenHeAmount",c_statuss == 2?c_total_amount:BigDecimal.ZERO);
                data.set("qianDingTotal",c_statuss == 3?1:0);
                data.set("qianDingAmount",c_statuss == 3?c_total_amount:BigDecimal.ZERO);
                data.set("dengJiTotal",c_statuss == 4?1:0);
                data.set("dengJiAmount",c_statuss == 4?c_total_amount:BigDecimal.ZERO);
                data.set("jieSuanTotal",c_statuss == 5?1:0);
                data.set("jieSuanAmount",c_statuss == 5?c_total_amount:BigDecimal.ZERO);
                data.set("jieSuanZhongTotal",c_statuss == 6?1:0);
                data.set("jieSuanZhongAmount",c_statuss == 6?c_total_amount:BigDecimal.ZERO);
                data.set("yanShouTotal",c_statuss == 7?1:0);
                data.set("yanShouAmount",c_statuss == 7?c_total_amount:BigDecimal.ZERO);
                data.set("guanBiTotal",c_statuss == 8?1:0);
                data.set("guanBiAmount",c_statuss == 8?c_total_amount:BigDecimal.ZERO);
                data.set("jieChuTotal",c_statuss == 9?1:0);
                data.set("jieChuAmount",c_statuss == 9?c_total_amount:BigDecimal.ZERO);
                data.set("suoDingTotal",c_statuss == 10?1:0);
                data.set("suoDingAmount",c_statuss == 10?c_total_amount:BigDecimal.ZERO);
                result.put(String.valueOf(year),data);
            }
        }
        List<JSONObject> sortedList = result.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())  // 按照key(年份字符串)升序排序
                .map(Map.Entry::getValue)           // 提取value(JSONObject)
                .collect(Collectors.toList());      // 收集为List
        return sortedList;
    }

    /**
     * 获取单位内部合同统计
     * @param year 年份
     * @param unitId 内部单位id
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    public List<JSONObject> getContractByUnit(String year,String unitId){
        String SQL = "SELECT\n" +
                "  ci.contract_infoid,\n" +//合同id
                "  ci.createdon,\n" +//合同创建时间
                "  ci.c_statuss,\n" +//合同状态
                "  ci.c_total_amount,\n" +//合同金额
                "  cp.c_unit_id,\n" +//单位id 内部
                "  cp.c_party_name,\n" +//签约方名称
                "  csa.contract_settle_acceptanceid,\n" +//结算验收id
                "  csa.c_amount,\n" +//验收金额
                "  csa.c_acceptance\n" +//验收状态
                "FROM\n" +
                "  t_contract_info ci\n" +
                "  LEFT JOIN t_contract_party cp ON ci.contract_infoid = cp.mdcontract_infoid AND cp.isdeleted = 0\n" +
                "  LEFT JOIN t_contract_settle_plan csp ON ci.contract_infoid = csp.c_contract AND csp.isdeleted = 0\n" +
                "  LEFT JOIN t_contract_settle_acceptance csa ON csp.contract_settle_planid = csa.c_plan_id AND csa.isdeleted = 0\n" +
                "WHERE\n" +
                "  ci.isdeleted = 0\n" +
                "  AND ci.c_is_master = 1\n" +
                "  AND cp.c_is_internal = 1 \n" +
                "  AND EXTRACT(YEAR FROM ci.createdon) = %s";
        List<Map<String, Object>> maps;
        if(StrUtil.isNotBlank(unitId)){
            SQL = SQL+"\n  AND cp.c_unit_id = '%s'";
            maps = crudService.queryListBySql(String.format(SQL, year, unitId));
        }else{
            maps = crudService.queryListBySql(String.format(SQL, year));
        }
        if(maps.isEmpty()){
            return new ArrayList<>();
        }
        Map<String,Tree<String>> treeMaps = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String contractInfoid = (String)map.get("contract_infoid");
            Date createdon = (Date)map.get("createdon");
            Integer c_statuss = (Integer) map.get("c_statuss");
            BigDecimal c_total_amount = (BigDecimal) map.get("c_total_amount");
            String c_unit_id = (String) map.get("c_unit_id");
            String cPartyName = (String)map.get("c_party_name");
            String contract_settle_acceptanceid = (String) map.get("contract_settle_acceptanceid");
            BigDecimal c_amount = (BigDecimal)map.get("c_amount");
            Integer c_acceptance = (Integer)map.get("c_acceptance");
            //单位为树的第一级
            if(StrUtil.isNotBlank(c_unit_id) && !treeMaps.containsKey(c_unit_id)){
                Tree<String> stringTree = new Tree<String>().setId(c_unit_id).setName(cPartyName).setWeight(0);
                treeMaps.put(c_unit_id,stringTree);
            }
            //合同为第二级
            if(StrUtil.isNotBlank(contractInfoid) && !treeMaps.containsKey(contractInfoid)){
                Tree<String> stringTree = new Tree<String>().setId(contractInfoid).setParentId(c_unit_id).setWeight(1);
                stringTree.putExtra("createdon",createdon);
                stringTree.putExtra("c_statuss",c_statuss);
                stringTree.putExtra("c_total_amount",c_total_amount);
                treeMaps.put(contractInfoid,stringTree);
            }
            //验收为第三级
            if(StrUtil.isNotBlank(contract_settle_acceptanceid)){
                Tree<String> stringTree = new Tree<String>().setId(contract_settle_acceptanceid).setParentId(contractInfoid).setWeight(2);
                stringTree.putExtra("c_amount",c_amount);
                stringTree.putExtra("c_acceptance",c_acceptance);
                treeMaps.put(contract_settle_acceptanceid,stringTree);
            }
        }

        List<Tree<String>> build = TreeUtil.build(treeMaps, null);
        List<JSONObject> result = commonDataProcessing(build);
        return result;
    }

    /**
     * 获取单位外部合同统计
     * @param year 年份
     * @param partyId 外部单位id
     * @return
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    public List<JSONObject> getContractByParty(String year,String partyId){
        String SQL = "SELECT\n" +
                "  ci.contract_infoid,\n" +//合同id
                "  ci.createdon,\n" +//合同创建日期
                "  ci.c_statuss,\n" +//合同状态
                "  ci.c_total_amount,\n" +//合同金额
                "  cp.c_party_id,\n" +//单位外部
                "  cp.c_party_name,\n" +//单位名称
                "  csa.contract_settle_acceptanceid,\n" +//结算验收id
                "  csa.c_amount,\n" +//验收金额
                "  csa.c_acceptance\n" +//验收状态
                "FROM\n" +
                "  t_contract_info ci\n" +
                "  LEFT JOIN t_contract_party cp ON ci.contract_infoid = cp.mdcontract_infoid AND cp.isdeleted = 0\n" +
                "  LEFT JOIN t_contract_settle_plan csp ON ci.contract_infoid = csp.c_contract AND csp.isdeleted = 0\n" +
                "  LEFT JOIN t_contract_settle_acceptance csa ON csp.contract_settle_planid = csa.c_plan_id AND csa.isdeleted = 0\n" +
                "WHERE\n" +
                "  ci.isdeleted = 0\n" +
                "  AND ci.c_is_master = 1\n" +
                "  AND cp.c_is_internal = 2 \n" +
                "  AND EXTRACT(YEAR FROM ci.createdon) = %s";
        List<Map<String, Object>> maps;
        if(StrUtil.isNotBlank(partyId)){
            SQL = SQL+"\n  AND cp.c_party_id = '%s'";
            maps = crudService.queryListBySql(String.format(SQL, year, partyId));
        }else{
            maps = crudService.queryListBySql(String.format(SQL, year));
        }
        if(maps.isEmpty()){
            return new ArrayList<>();
        }
        Map<String,Tree<String>> treeMaps = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String contractInfoid = (String)map.get("contract_infoid");
            Date createdon = (Date)map.get("createdon");
            Integer c_statuss = (Integer) map.get("c_statuss");
            BigDecimal c_total_amount = (BigDecimal) map.get("c_total_amount");
            String c_party_id = (String) map.get("c_party_id");
            String cPartyName = (String)map.get("c_party_name");
            String contract_settle_acceptanceid = (String) map.get("contract_settle_acceptanceid");
            BigDecimal c_amount = (BigDecimal)map.get("c_amount");
            Integer c_acceptance = (Integer)map.get("c_acceptance");
            //单位为树的第一级
            if(StrUtil.isNotBlank(c_party_id) && !treeMaps.containsKey(c_party_id)){
                Tree<String> stringTree = new Tree<String>().setId(c_party_id).setName(cPartyName).setWeight(0);
                treeMaps.put(c_party_id,stringTree);
            }
            //合同为第二级
            if(StrUtil.isNotBlank(contractInfoid) && !treeMaps.containsKey(contractInfoid)){
                Tree<String> stringTree = new Tree<String>().setId(contractInfoid).setParentId(c_party_id).setWeight(1);
                stringTree.putExtra("createdon",createdon);
                stringTree.putExtra("c_statuss",c_statuss);
                stringTree.putExtra("c_total_amount",c_total_amount);
                treeMaps.put(contractInfoid,stringTree);
            }
            //验收为第三级
            if(StrUtil.isNotBlank(contract_settle_acceptanceid)){
                Tree<String> stringTree = new Tree<String>().setId(contract_settle_acceptanceid).setParentId(contractInfoid).setWeight(2);
                stringTree.putExtra("c_amount",c_amount);
                stringTree.putExtra("c_acceptance",c_acceptance);
                treeMaps.put(contract_settle_acceptanceid,stringTree);
            }
        }

        List<Tree<String>> build = TreeUtil.build(treeMaps, null);

        List<JSONObject> result = commonDataProcessing(build);
        return result;
    }


    /**
     * 公共数据处理
     * @param build 处理成树形的数据
     * @return
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    private List<JSONObject> commonDataProcessing(List<Tree<String>> build){
        List<JSONObject> result = new ArrayList<>();
        for (Tree<String> unitTree : build) {
            JSONObject data = new JSONObject();
            CharSequence name = unitTree.getName();
            data.set("name",name);
            data.set("paid",BigDecimal.ZERO);
            data.set("reimbursed",BigDecimal.ZERO);
            setCommonData(data);
            if(unitTree.containsKey("children")){
                List<Tree<String>> contractList = unitTree.getChildren();
                BigDecimal contractAmount = BigDecimal.ZERO;

                for (Tree<String> contractTree : contractList) {
                    BigDecimal c_total_amount = (BigDecimal) contractTree.get("c_total_amount");
                    contractAmount = contractAmount.add(c_total_amount);
                    if(contractTree.containsKey("children")){
                        List<Tree<String>> contractChildren = contractTree.getChildren();
                        for (Tree<String> contractChild : contractChildren) {
                            BigDecimal cAmount = (BigDecimal)contractChild.get("c_amount");
                            Integer c_acceptance = (Integer) contractChild.get("c_acceptance");
                            if(c_acceptance == 3){
                                data.set("reimbursed",data.getBigDecimal("reimbursed").add(cAmount));
                                data.set("paid",data.getBigDecimal("paid").add(cAmount));
                            }else{
                                data.set("paid",data.getBigDecimal("paid").add(cAmount));
                            }
                        }
                    }
                    Integer c_statuss = (Integer) contractTree.get("c_statuss");
                    BigDecimal cTotalAmount = (BigDecimal)contractTree.get("c_total_amount");
                    commonUpdateData(data,c_statuss,cTotalAmount);
                }
                data.set("total",contractList.size());
                data.set("totalAmount",contractAmount);
            }
            result.add(data);
        }
        return result;
    }

    /**
     * 初始化通用的数据
     * @param data 数据载体
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    private void setCommonData(JSONObject data){
        data.set("qiCaoTotal",0);
        data.set("qiCaoAmount",BigDecimal.ZERO);
        data.set("shenHeTotal",0);
        data.set("shenHeAmount",BigDecimal.ZERO);
        data.set("qianDingTotal",0);
        data.set("qianDingAmount",BigDecimal.ZERO);
        data.set("dengJiTotal",0);
        data.set("dengJiAmount",BigDecimal.ZERO);
        data.set("jieSuanTotal",0);
        data.set("jieSuanAmount",BigDecimal.ZERO);
        data.set("jieSuanZhongTotal",0);
        data.set("jieSuanZhongAmount",BigDecimal.ZERO);
        data.set("yanShouTotal",0);
        data.set("yanShouAmount",BigDecimal.ZERO);
        data.set("guanBiTotal",0);
        data.set("guanBiAmount",BigDecimal.ZERO);
        data.set("jieChuTotal",0);
        data.set("jieChuAmount",BigDecimal.ZERO);
        data.set("suoDingTotal",0);
        data.set("suoDingAmount",BigDecimal.ZERO);
    }

    /**
     * 通用处理状态累加
     * @param data 数据载体
     * @param c_statuss 合同状态
     * @param c_total_amount 合同金额
     * @Author jqp
     * @Date 2025年7月28日18:15:15
     * @lastEditDate 2025年7月28日18:15:18
     */
    private void commonUpdateData(JSONObject data,Integer c_statuss,BigDecimal c_total_amount){
        if(c_statuss == 1){
            data.set("qiCaoTotal",data.getInt("qiCaoTotal")+1);
            data.set("qiCaoAmount",data.getBigDecimal("qiCaoAmount").add(c_total_amount));
        }else if(c_statuss == 2){
            data.set("shenHeTotal",data.getInt("shenHeTotal")+1);
            data.set("shenHeAmount",data.getBigDecimal("shenHeAmount").add(c_total_amount));
        }else if(c_statuss == 3){
            data.set("qianDingTotal",data.getInt("qianDingTotal")+1);
            data.set("qianDingAmount",data.getBigDecimal("qianDingAmount").add(c_total_amount));
        }else if(c_statuss == 4){
            data.set("dengJiTotal",data.getInt("dengJiTotal")+1);
            data.set("dengJiAmount",data.getBigDecimal("dengJiAmount").add(c_total_amount));
        }else if(c_statuss == 5){
            data.set("jieSuanTotal",data.getInt("jieSuanTotal")+1);
            data.set("jieSuanAmount",data.getBigDecimal("jieSuanAmount").add(c_total_amount));
        }else if(c_statuss == 6){
            data.set("jieSuanZhongTotal",data.getInt("jieSuanZhongTotal")+1);
            data.set("jieSuanZhongAmount",data.getBigDecimal("jieSuanZhongAmount").add(c_total_amount));
        }else if(c_statuss == 7){
            data.set("yanShouTotal",data.getInt("yanShouTotal")+1);
            data.set("yanShouAmount",data.getBigDecimal("yanShouAmount").add(c_total_amount));
        }else if(c_statuss == 8){
            data.set("guanBiTotal",data.getInt("guanBiTotal")+1);
            data.set("guanBiAmount",data.getBigDecimal("guanBiAmount").add(c_total_amount));
        }else if(c_statuss == 9){
            data.set("jieChuTotal",data.getInt("jieChuTotal")+1);
            data.set("jieChuAmount",data.getBigDecimal("jieChuAmount").add(c_total_amount));
        }else if(c_statuss == 10){
            data.set("suoDingTotal",data.getInt("suoDingTotal")+1);
            data.set("suoDingAmount",data.getBigDecimal("suoDingAmount").add(c_total_amount));
        }
    }


}
