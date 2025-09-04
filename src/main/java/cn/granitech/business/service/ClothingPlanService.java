package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.constant.ClothingBudgetSql;
import cn.granitech.web.constant.ClothingPlanSql;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.websocket.WebSocketHandlerMessage;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.mysql.cj.exceptions.DataReadException;
import io.netty.handler.codec.serialization.ObjectEncoder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Indexed;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 被装计划业务处理
 */

@Service
public class ClothingPlanService extends BaseService {
    private final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private CrudService crudService;
    @Autowired
    private OptionManagerService optionManagerService;
    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    CallerContext callerContext;

    // 通过计划批次查询设置过一般标准的单位
    public List<Map<String, Object>> queryGeneralStandardUnitsHaveBeenSet(String plannedBatch) {

        List<Map<String, Object>> mapList = crudService.queryListBySql(ClothingPlanSql.generalStandardUnitsHaveBeenSetSql(plannedBatch));

        return mapList;
    }

    // 复制一般标准
    @Transactional
    public boolean copyTheGeneralStandard(Map<String, Object> condition) {

        String plannedBatch = String.valueOf(condition.get("plannedBatch"));// 计划批次
        String sourceUnit = String.valueOf(condition.get("sourceUnit"));// 源单位
        String targetUnit = String.valueOf(condition.get("targetUnit"));// 目标单位
        // 先查询出源单位计划批次下的所有标准
        List<EntityRecord> clothingPlanDistribute = crudService
                .queryListRecord("Clothing_plan_distribute", String.format("plan_batch_id = '%s' and unit_id= '%s'",
                        plannedBatch, sourceUnit), null, null, null, null);
        for (EntityRecord entityRecord : clothingPlanDistribute) {
            entityRecord.setFieldValue("clothing_plan_distributeId", null);// 主键
            entityRecord.setFieldValue("createdOn", null);
            entityRecord.setFieldValue("createdBy", null);
            entityRecord.setFieldValue("modifiedOn", null);
            entityRecord.setFieldValue("modifiedBy", null);
            entityRecord.setFieldValue("ownerUser", null);
            entityRecord.setFieldValue("ownerDepartment", null);
            entityRecord.setFieldValue("unit_id", targetUnit);
            // 添加
            crudService.saveRecord("Clothing_plan_distribute", null, entityRecord);
        }
        return true;

    }

    @Transactional
    // 删除指定单位计划批次下所有的一般标准
    public boolean removeGeneralStandard(Map<String, Object> condition) {

        String generalStandardId = String.valueOf(condition.get("plannedBatch"));
        String[] generalStandardIds = generalStandardId.split(",");
        for (String generalStandard : generalStandardIds) {
            crudService.delete(ID.valueOf(generalStandard));
        }
        return true;

    }
    //删除发放明细
    private void removeDistributionDetails(String unitId,String plannedBatch){
        String detailsFilterSql= String.format("unit_id ='%s' and planned_batch_id ='%s'", unitId, plannedBatch);
        List<EntityRecord> Clothing_distribution_details = crudService.queryListRecord("Clothing_distribution_details"
                ,detailsFilterSql, null, null, null, "clothing_distribution_detailsId");
        for (EntityRecord record : Clothing_distribution_details) {
            crudService.deleteRecord(ID.valueOf(record.getFieldValue("clothing_distribution_detailsId")));
        }
    }
    //删除发放人员
    private void removeIssuingPersonnel(String personnelFilterSql){
        //删除被装发放人员
        List<EntityRecord> Clothing_distributionpersonnel = crudService.queryListRecord("Clothing_distributionpersonnel"
                ,personnelFilterSql, null, null, null, "clothing_distributionpersonnelId");
        for (EntityRecord record : Clothing_distributionpersonnel) {
            super.deleteRecord(ID.valueOf(record.getFieldValue("clothing_distributionpersonnelId")));
        }
    }

    /**
     * 删除发放人员和发放明细
     * @param unitId
     * @param batchId
     * @param status
     */
    public Boolean removePersonnelAndDetails(String unitId,String batchId,Integer status,Integer category){
        //删除发放人员
        Boolean perRes=removeIssuingPersonnel(unitId,batchId,status,category);
        //删除发放明细
        Boolean detRes=removeDistributionDetails(unitId,batchId,status,category);
        return perRes || detRes;
    }
    //删除发放明细
    private Boolean removeDistributionDetails(String unitId,String batchId,Integer status,Integer category){
        String detailsFilterSql;
        if (category==1){//预算
            detailsFilterSql=String.format("unit_id ='%s' and batch_id ='%s'", unitId, batchId);
        }else{//计划
            detailsFilterSql=String.format("unit_id ='%s' and planned_batch_id ='%s'", unitId, batchId);
        }
        List<EntityRecord> clothingDistributionDetails = crudService.queryListRecord("Clothing_distribution_details"
                ,detailsFilterSql, null, null, null, "clothing_distribution_detailsId");
        if (!CollectionUtil.isEmpty(clothingDistributionDetails)){
            if (status==2 ){//覆盖
                for (EntityRecord record : clothingDistributionDetails) {
                    crudService.deleteRecord(ID.valueOf(record.getFieldValue("clothing_distribution_detailsId")));
                }
                return false;
            }else{//跳过
                return true;
            }
        }
        return false;
    }
    //删除发放人员
    private Boolean removeIssuingPersonnel(String unitId,String batchId,Integer status,Integer category){
        String personnelFilterSql;
        if (category==1){//预算
            personnelFilterSql=String.format("unit_id ='%s' and batch_id ='%s'", unitId, batchId);
        }else{//计划
            personnelFilterSql=String.format("unit_id ='%s' and planned_batch_id ='%s'", unitId, batchId);
        }
        //删除被装发放人员
        List<EntityRecord> clothingDistributionpersonnel = crudService.queryListRecord("Clothing_distributionpersonnel"
                ,personnelFilterSql, null, null, null, "clothing_distributionpersonnelId");
        if (!CollectionUtils.isEmpty(clothingDistributionpersonnel)){
            if (status==2 ){//覆盖
                for (EntityRecord record : clothingDistributionpersonnel) {
                    super.deleteRecord(ID.valueOf(record.getFieldValue("clothing_distributionpersonnelId")));
                }
                return false;
            }else {//跳过
                return true;
            }
        }
        return false;
    }

    /**
     * 获取符合的着装变动人员 及其品类
     * @param batchSpecialStandards
     * @param batchStartDate
     * @return
     */
    public Map<String,List<Map<String,Object>>> getChangesInDress(List<Map<String, Object>> batchSpecialStandards,LocalDate batchStartDate,
                                            Map<String,List<Map<String, Object>>> userToLastDistributionListMap,String unitId){
        if (CollectionUtils.isEmpty(batchSpecialStandards) || CollectionUtils.isEmpty(userToLastDistributionListMap)) return new HashMap<>();
        String dressCodes = batchSpecialStandards.stream()
                .map(item -> DataProcessingUtil.parseInteger(item.get("c_clothing_category")))
                .filter(Objects::nonNull) // 过滤掉 null
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        if (StringUtils.isBlank(dressCodes)){
            return new HashMap<>();
        }
        //着装变动人员
        List<Map<String, Object>> dressCodesPersonnelList = crudService.queryListBySql(ClothingPlanSql.queryDressCodeChangesPersonnelSql(unitId, dressCodes));
        //符合着装变动的人员及其品种
        Map<String,List<Map<String,Object>>> meetDressChangePersonnel=new HashMap<>();
        for (Map<String,Object> dress :dressCodesPersonnelList){
            Date createdon = (Date)dress.get("createdon");//着装变动时间
            String cUserId = String.valueOf(dress.get("c_user_id"));//用户id
            //获取当前人员的末次发放品种
            List<Map<String, Object>> distributionList = userToLastDistributionListMap.get(cUserId);
            for(Map<String,Object> distribution:distributionList){
                LocalDate lastReleaseDate = DataProcessingUtil.conversionLocalDate(
                        distribution.get("c_end_release_year")
                );
                if (lastReleaseDate != null) {
                    LocalDate alarmLocalDate = DataProcessingUtil.toLocalDate(createdon);
                    if (DataProcessingUtil.isDateInRange(alarmLocalDate, lastReleaseDate, batchStartDate)) {
                        meetDressChangePersonnel.computeIfAbsent(cUserId, k -> new ArrayList<>()).add(distribution);
                    }
                }
            }

        }
        return meetDressChangePersonnel;

    }

    /**
     * 排除警变人员
     *
     * @param unitId
     * @param policeType
     * @param batchStartDate
     * @param excludedMap
     * @return
     */
    public void exclusionPoliceAndPoliceOfficers(
            String unitId,
            Integer policeType,Map<String, List<Map<String, Object>>> userToLastDistributionListMap,
            LocalDate batchStartDate, List<Map<String, Object>> excludedMap) {
            // 3. 查询警变人员
            String filter = String.format("unit_id = '%s'", unitId);
            List<EntityRecord> entityRecords = crudService.queryListRecord(
                    "Rank_update",
                    filter,
                    null, null, null,
                    "user_id,personnel_id,auxiliarypo_lice,createdOn"
            );

            // 4. 处理警变人员数据
            for (EntityRecord entityRecord : entityRecords) {
                ID userId = entityRecord.getFieldValue("user_id");
                Date alarmTime = entityRecord.getFieldValue("createdOn");
                String userIdStr = userId.getId();
                List<Map<String, Object>> lastDistributions = userToLastDistributionListMap.get(userIdStr);

                if (!CollectionUtils.isEmpty(lastDistributions)) {
                    for (Map<String, Object> distribution : lastDistributions) {
                        LocalDate lastReleaseDate = DataProcessingUtil.conversionLocalDate(
                                distribution.get("c_end_release_year")
                        );

                        if (lastReleaseDate != null) {
                            LocalDate alarmLocalDate = DataProcessingUtil.toLocalDate(alarmTime);
                            if (DataProcessingUtil.isDateInRange(alarmLocalDate, lastReleaseDate, batchStartDate)) {
                                String varietyId = (String) distribution.get("c_category_id");
                                if (varietyId != null) {
                                    ID personnelId = entityRecord.getFieldValue("personnel_id");//民警
                                    ID auxiliarypoLice = entityRecord.getFieldValue("auxiliarypo_lice");//辅警
                                    //添加到排除人员品种集合中
                                    Map<String,Object> excluded =new HashMap<>();
                                    excluded.put("c_personnel_id", policeType==1?personnelId.getId():auxiliarypoLice.getId());
                                    excluded.put("c_category_id", varietyId);
                                    excluded.put("is_processing", false);
                                    excludedMap.add(excluded);
                                }
                            }
                        }
                    }
                }
            }
    }
    /**
     * 更改需要计算单位的状态
     * @param batchId
     * @param unitIds
     * @return
     */
    public List<EntityRecord> updateUnitOfCalculationStatus(String batchId,List<String> unitIds,Integer category){
        List<EntityRecord> unitsToBeCalculated=new ArrayList<>();
        String unitFilter = unitIds.stream().map(item -> "'" + item + "'").collect(Collectors.joining(","));
        String filter=String.format("unitId in (%s)",unitFilter);
        //判断当前计算的单位是否是代管单位 如果是代管单位 不需要进行计算
        List<EntityRecord> unitRecord = crudService.queryListRecord("Unit", filter, null, null, null, "unitId", "custody_mark");
        String newUnitFilter = unitRecord.stream().filter(item -> item.getFieldValue("custody_mark")==null || !((Boolean)item.getFieldValue("custody_mark")))
                .map(item -> "'" + ((item.id().getId())) + "'").collect(Collectors.joining(","));
        String batchField="budget_batch";
        if (category==2){
            batchField="planned_batch_id";
        }

        String distributionDeptFilter=String.format(batchField+" = '%s' and unit_id in (%s) and category= %d ", batchId, newUnitFilter,category);
        List<EntityRecord> entityRecords=super.queryListRecord("Clothing_distribution_dept",
                distributionDeptFilter
                , null, null, null,null);
        for (String unitId : unitIds){
            Optional<EntityRecord> distributionDeptRecord = entityRecords.stream()
                    .filter(item -> unitId.equals(((ID) item.getFieldValue("unit_id")).getId())).findFirst();
            EntityRecord entityRecord;
            if (distributionDeptRecord.isPresent()){
                entityRecord = distributionDeptRecord.get();
                entityRecord.setFieldValue("status_info",4);
                crudService.updateRecord(entityRecord);
            }else{
                // 存储发放部门
                Map<String, Object> distributionDepartment = new HashMap<>();
                distributionDepartment.put("status_info", 4); // 1未上报 2已上报 3再改 4计算中 5计算失败 6计算完成
                distributionDepartment.put(batchField, batchId);
                distributionDepartment.put("unit_id", unitId);
                distributionDepartment.put("category", category);
                FormQueryResult clothingDistributionDept = crudService.saveRecord("Clothing_distribution_dept", "", distributionDepartment);
                entityRecord=clothingDistributionDept.getFormData();
            }
            unitsToBeCalculated.add(entityRecord);
        }
        return unitsToBeCalculated;
    }

    @Transactional
    // 计划计算
    public Object clothingPlanService(Map<String, Object> condition) throws Exception {
        try {

            ID userId = callerContext.getCallerID();
            //获取请求id 用来匹配websocket
            String requestId = (String) condition.get("requestId");
            // 计划批次
            String plannedBatch = String.valueOf(condition.get("plannedBatch"));
            //统筹发放状态
            Integer status = DataProcessingUtil.parseInteger(condition.get("status"));//1跳过 2覆盖
            // 单位
            List<String> unitIds = (List<String>)condition.get("unitId");
            //先查询当前选择的批次
            EntityRecord plannedBatchRecord = super.queryRecordById(ID.valueOf(plannedBatch));
            //批量更新计算单位状态
            List<EntityRecord> entityRecords = updateUnitOfCalculationStatus(plannedBatch, unitIds, 2);

            String callerID = callerContext.getCallerId();
            String departmentID = callerContext.getDepartmentId();

            //首发申领开始日
            LocalDate firstIssueStart = DataProcessingUtil.conversionLocalDate(plannedBatchRecord.getFieldValue("first_issue_start"));
            //首发申领结束日
            LocalDate firstIssueEnd = DataProcessingUtil.conversionLocalDate(plannedBatchRecord.getFieldValue("first_issue_end"));
            //发送进度的维度 true以人员维度 false以单位维度
            int unitTotal = entityRecords.size();
            boolean dimension=unitTotal==1;
            CompletableFuture.runAsync(() -> {

                //批次开始日期
                LocalDate startDate = DataProcessingUtil.conversionLocalDate(plannedBatchRecord.getFieldValue("start_date"));
                //批次结束日期
                LocalDate endDate = DataProcessingUtil.conversionLocalDate(plannedBatchRecord.getFieldValue("end_date"));

                // 批次类型 1 统筹管理 2 个人申领
                Integer batchType = plannedBatchRecord.getFieldValue("batch_type");
                //警种 1民警 2辅警
                Integer policeType = plannedBatchRecord.getFieldValue("police_type");
                //经费人员
                String fundingStaff = plannedBatchRecord.getFieldValue("funding_staff");
                String fundingStaffFilter;
                if (StringUtils.isNotBlank(fundingStaff)){
                    JSONArray fundingStaffArray = JSONArray.parseArray(fundingStaff);
                    List<JSONObject> list = fundingStaffArray.toJavaList(JSONObject.class);
                    fundingStaffFilter = list.stream()
                            .map(item -> item.getInteger("value").toString())
                            .collect(Collectors.joining(","));
                } else {
                    fundingStaffFilter = null;
                }
                //用来判断processed是否累加过
                boolean isAccumulation=false;
                int processed=0;
                for (EntityRecord entityRecord : entityRecords){
                    // 定义一个Map用来判断 用户的品种已经被赋值过
                    List<Map<String, Object>> excludedMap = new ArrayList<>();
                    try {
                            if (!dimension){
                                //以单位维度发送计算进度
                                WebSocketHandlerMessage.sendCalculationProgress(processed, unitTotal, 1, requestId, ID.valueOf(callerID),true);
                            }
                            ID unitIdRecord=entityRecord.getFieldValue("unit_id");
                            String unitId=unitIdRecord.getId();
                            // 查询末次发放数据
                            List<Map<String, Object>> lastDistributionPersonnel = crudService.queryListBySql(
                                    ClothingPlanSql.queryLastMethodPersonnelSql(unitId, policeType)
                            );
                            //构建以用户id分组数据
                            Map<String, List<Map<String, Object>>> userToLastDistributionListMap = lastDistributionPersonnel.stream()
                                    .filter(map -> map.containsKey("c_user_id"))
                                    .collect(Collectors.groupingBy(
                                            map -> String.valueOf(map.get("c_user_id")),
                                            Collectors.mapping(map -> map, Collectors.toList())
                                    ));
                            //是否警变设定不发
                            Boolean prohibitPoliceRankIssue = plannedBatchRecord.getFieldValue("prohibit_police_rank_issue");
                            if (prohibitPoliceRankIssue != null && prohibitPoliceRankIssue) {

                                //查询符合警变人员及其它的品种
                                exclusionPoliceAndPoliceOfficers(unitId,policeType,userToLastDistributionListMap,startDate,excludedMap);
                            }
                            //查询个人特殊经费标准
                            List<Map<String, Object>> personalSpecialFunds = crudService.queryListBySql(ClothingPlanSql.queryPersonalSpecialFundsSql(unitId, plannedBatch, policeType));
                            //这里直接一次性把当前单位上级以及上级的上级等 所有的批次下的经费标准全部查询出来
                            List<Map<String, Object>> generateRecursiveParentIdChain = crudService.queryListBySql(ClothingPlanSql.queryGenerateRecursiveParentIdChainSql(unitId));
                            String generateRecursiveParentIdChainIds=generateRecursiveParentIdChain.stream().map(item->"'"+item.get("current_unit_id")+"'")
                                    .collect(Collectors.joining(","));
                            // 查询单位批次所有的被装经费标准
                            String filter = String.format("plan_batch_id = '%s' and unit_id in (%s)", plannedBatch, generateRecursiveParentIdChainIds);
                            List<EntityRecord> clothingPlanFundStandards = super.queryListRecord("Clothing_plan_fund_standards", filter, null, null, null);
                            //把经费标准按照单位分组
                            Map<String, List<EntityRecord>> clothingPlanFundStandardsGroupByUnitId = clothingPlanFundStandards.stream()
                                    .collect(Collectors.groupingBy(item -> ((ID) item.getFieldValue("unit_id")).getId()));
                            LinkedHashMap<String,List<EntityRecord>> clothingPlanFundStandardsGroupByUnitIdSort =new LinkedHashMap<>();
                            for (Map<String,Object> stringObjectMap :generateRecursiveParentIdChain){
                                String currentUnitId=(String)stringObjectMap.get("current_unit_id");
                                List<EntityRecord> standardsRecords = clothingPlanFundStandardsGroupByUnitId.get(currentUnitId);
                                if (!CollectionUtils.isEmpty(standardsRecords)){
                                    clothingPlanFundStandardsGroupByUnitIdSort.put(currentUnitId,standardsRecords);
                                }
                            }
                            String personnelFilterSql= String.format("unit_id ='%s' and planned_batch_id ='%s'", unitId, plannedBatch);
                            // 查询补发人员
                            List<Map<String, Object>> reissuedPersonnel = super.queryListBySql(ClothingPlanSql.queryReissueStandardSql(unitId, plannedBatch));
                            // 被装强制申领
                            List<Map<String, Object>> clothingPlanApply = super.queryListBySql(ClothingPlanSql.mandatoryApplicationSql(unitId, plannedBatch));
                            //个人申领处理逻辑
                            if (batchType==2){
                                // 1保留个人申购 2清除个人申购
                                Integer individualSubscription = DataProcessingUtil.parseInteger(condition.get("individualSubscription"));
                                String clothingDistributionpersonnelid =null;
                                if (individualSubscription == 1) {
                                    List<Map<String, Object>> distributionPeoples = crudService.queryListBySql(ClothingPlanSql.queryDistributionPersonnel(plannedBatch));
                                    if (!CollectionUtils.isEmpty(distributionPeoples)){
                                        clothingDistributionpersonnelid = distributionPeoples.stream()
                                                .map(item -> "'" + item.get("person_id") + "'")
                                                .collect(Collectors.joining(","));
                                    }
                                    //拼接sql 排除明细中有的人员
                                    if (StringUtils.isNotBlank(clothingDistributionpersonnelid)){
                                        personnelFilterSql+=String.format(" and "+(policeType==1?"user_id":"auxiliarypo_lice")+" not in (%s)", clothingDistributionpersonnelid);
                                    }
                                }else{//清除个人申购

                                    //删除发放明细
                                    removeDistributionDetails(unitId, plannedBatch);
                                }
                                //删除发放人员
                                removeIssuingPersonnel(personnelFilterSql);
                                // 个人申领
                                Integer totalPersonnel =saveIndividualApplication(dimension,requestId,userId,clothingDistributionpersonnelid, unitId, plannedBatch,
                                        clothingPlanFundStandardsGroupByUnitIdSort, callerID, departmentID,policeType,firstIssueStart,firstIssueEnd,
                                        fundingStaffFilter,reissuedPersonnel,clothingPlanApply,personalSpecialFunds,excludedMap);
                                entityRecord.setFieldValue("status_info", 1); //未上报
                                super.updateRecord(entityRecord);
                                //以单位维度发送计算进度
                                if (!dimension){
                                    processed++;
                                    WebSocketHandlerMessage.sendCalculationProgress(processed, unitTotal, 1, requestId, ID.valueOf(callerID),true);
                                    isAccumulation=true;
                                }else{
                                    WebSocketHandlerMessage.sendCalculationProgress(totalPersonnel, totalPersonnel, 4, requestId, ID.valueOf(callerID),false);
                                }
                            }else{//统筹发放逻辑

                                // 查询需要计算的被装人员 并排除不发人员 和退休人员 和批次的首发申领日和首发结束日 和批次设定的经费人员 和警变人员
                                List<Map<String, Object>> computingStaffRequired = super.queryListBySql(
                                        ClothingPlanSql.queryPersonnelExcludeNotToSendRetirementSql(
                                                null, unitId, plannedBatch, true,policeType,firstIssueStart,firstIssueEnd,fundingStaffFilter));
                                int totalPersonnel = computingStaffRequired.size();
                                if (dimension){
                                    WebSocketHandlerMessage.sendCalculationProgress(processed, totalPersonnel, 1, requestId, ID.valueOf(callerID),false);
                                }
                                //处理原有的发放人员和发放明细
                                if (removePersonnelAndDetails(unitId,plannedBatch,status,2)){//返回true证明该批次下单位已经有计算过的数据 并且选择了跳过
                                    continue;
                                }
                                // 计算类型 1首发年度 2末次发放
                                Integer calculationType = DataProcessingUtil.parseInteger(condition.get("calculationType"));

                                // 查询参照
                                List<Map<String, Object>> referenceStandardAll = super.queryListBySql(ClothingPlanSql.queryPlannedBatchCorrespondingReferenceSql(plannedBatch, unitId));
                                // 总
                                List<String> categoryIds = referenceStandardAll.stream()
                                        .map(item -> (String) item.get("c_category_id"))
                                        .filter(Objects::nonNull) // 过滤掉 null 值
                                        .collect(Collectors.toCollection(HashSet::new))
                                        .stream()
                                        .collect(Collectors.toList());
                                // 查询一般标准 排除参照
                                List<Map<String, Object>> generalCriteria = super.queryListBySql(ClothingPlanSql.queryGeneralCriteriaSql(plannedBatch, unitId, categoryIds));
                                referenceStandardAll.addAll(generalCriteria);
                                // 查询个人特殊标准
                                List<Map<String, Object>> personalSpecialWhiteStandard = super.queryListBySql(ClothingPlanSql.queryIndividualSpecialStandards(unitId, plannedBatch,policeType));

                                // 查询批量特殊标准
                                List<Map<String, Object>> batchSpecialStandards = super.queryListBySql(ClothingPlanSql.querySpecialBatchStandardsSql(unitId, plannedBatch));
                                //按品种进行分组
                                Map<String, List<Map<String, Object>>> batchSpecialStandardsGroupByCategory = batchSpecialStandards.stream()
                                        .collect(Collectors.groupingBy(item -> (String) item.get("c_category_id")));


                                //获取符合着装变动人员及其品种
                                Map<String, List<Map<String, Object>>> changesInDress = getChangesInDress(batchSpecialStandards, startDate, userToLastDistributionListMap, unitId);


                                // 先添加个人特殊标准
                                Map<String, Map<String, Object>> personalSpecialCategories = saveIndividualSpecialStandards(
                                        excludedMap,
                                        personalSpecialWhiteStandard,
                                        reissuedPersonnel,
                                        clothingPlanApply,
                                        callerID,
                                        departmentID,
                                        unitId,
                                        plannedBatch,
                                        policeType);


                                // 遍历人员信息
                                for (Map<String, Object> personnel : computingStaffRequired) {
                                    List<Map<String, Object>> newReferenceStandardAll = new ArrayList<>();
                                    String cUserId =String.valueOf(personnel.get("c_user_id"));
                                    Integer cFundsEstablishment = DataProcessingUtil.parseInteger(personnel.get("c_funds_establishment"));//经费编制
                                    Integer personnelGender = DataProcessingUtil.parseInteger(personnel.get("c_gender")); // 人员性别 //1男 2女
                                    String clothingUserid=policeType==1?String.valueOf(personnel.get("clothing_userid"))
                                            : String.valueOf(personnel.get("clothing_auxiliaryid"));
                                    Integer cClothingClassification = DataProcessingUtil.parseInteger(personnel.get("c_clothing_classification")); // 用户着装
                                    Integer cIsHighPolice = DataProcessingUtil.parseInteger(personnel.get("c_is_high_police")); // 是否是高警 0否1是
                                    String cPoliceRankLevel = String.valueOf(personnel.get("c_police_rank_level"));// 警衔id
                                    BigDecimal totalAmountClaimedByPersonnel = BigDecimal.ZERO;// 人员总申领金额
                                    // 首发日期
                                    LocalDate cFirstReleaseDate = DataProcessingUtil.conversionLocalDate(personnel.get("c_first_release_date"));
                                    // 首发年份
                                    int firstYear = cFirstReleaseDate.getYear();
                                    // 取出当前强制申领人员所有品类
                                    List<Map<String, Object>> mandatoryApplication = mandatoryStandardFiltering(null, clothingPlanApply, cIsHighPolice, personnelGender, firstYear, cClothingClassification);
                                    // 批量特殊标准
                                    for (String key:batchSpecialStandardsGroupByCategory.keySet()){
                                        List<Map<String, Object>> batchSpecialStandard = batchSpecialStandardsGroupByCategory.get(key);
                                        //遍历当前品种下所有的标准 取当前人员符合条件最多的一个 如果条件一样多取创建时间最近的一条
                                        for (Map<String, Object> specialStandards : batchSpecialStandard){
                                            Integer cCompilation = DataProcessingUtil.parseInteger(specialStandards.get("c_compilation"));// 经费编制
                                       /*     BigDecimal cApplyPrice = (BigDecimal) specialStandards.get("c_apply_price");// 申购价格*/
                                            String standardCategoryId = String.valueOf(specialStandards.get("c_category_id"));// 品种
                                            Integer cIsDressChange = DataProcessingUtil.parseInteger(specialStandards.get("c_is_dress_change"));// 是否着装变动 1是 2否
                                            Integer cClothingCategory1 = (Integer) specialStandards.get("c_clthing_category");// 着装分类
                                            String cRankName = String.valueOf(specialStandards.get("c_rank_name"));// 警衔名称
                                            String clothingPoliceRankid = String.valueOf(specialStandards.get("clothing_police_rankid"));// 警衔id
                                            LocalDate cFirstIssueYear = DataProcessingUtil.conversionLocalDate(specialStandards.get("c_first_issue_year"));// 首发年度

                                            Integer eligibleQuantity=0;//符合条件数量
                                            //判断首发年度
                                            if (cFirstIssueYear!=null && !(firstYear ==  cFirstIssueYear.getYear())){
                                                batchSpecialStandard.remove(batchSpecialStandard);
                                                continue;
                                            }
                                            //判断着装变动人员
                                            if (cIsDressChange!=null && cIsDressChange==1){
                                                List<Map<String, Object>> mapList = changesInDress.get(cUserId);
                                                //如果当前人员没有末次发放标准 不用进行处理
                                                if (!CollectionUtils.isEmpty(mapList)){
                                                    boolean cCategoryId = mapList.stream().anyMatch(item -> item.get("c_category_id").equals(standardCategoryId));
                                                    if (cCategoryId){
                                                        batchSpecialStandard.remove(batchSpecialStandard);
                                                        continue;
                                                    }
                                                }
                                            }
                                            // 判断经费编制
                                            if (cCompilation!=null && cCompilation.equals(cFundsEstablishment)) {
                                                eligibleQuantity++;
                                            }

                                            Integer gender = (Integer) specialStandards.get("c_gender"); // 1全部 2男 3女
                                            // 性别过滤
                                            if ((gender!=null  && gender != 1) && (
                                                    (gender == 2 && personnelGender == 1) ||
                                                    (gender == 3 && personnelGender == 2))) {
                                                eligibleQuantity++;
                                            }
                                            // 判断警衔
                                            if (StringUtils.isNotBlank(clothingPoliceRankid) && !"全部".equals(cRankName) && (cPoliceRankLevel.equals(clothingPoliceRankid))) {
                                                eligibleQuantity++;
                                            }
                                            //判断着装
                                            if (cClothingCategory1!=null && cClothingCategory1.equals(cClothingClassification)) {
                                                eligibleQuantity++;
                                            }
                                            specialStandards.put("eligibleQuantity",eligibleQuantity);
                                        }
                                        //取出符合条件最多的一条 如果条件同样多 则取最新的
                                        Optional<Map<String, Object>> bestStandardOpt = batchSpecialStandard.stream()
                                                .filter(item->ObjectUtil.isNotEmpty(item.get("eligibleQuantity")))
                                                .max((item1, item2) -> {
                                                    Integer eligibleQuantity1 = (Integer) item1.get("eligibleQuantity");
                                                    Integer eligibleQuantity2 = (Integer) item2.get("eligibleQuantity");

                                                    // 1. 先比较符合条件的数量：数量越多，优先级越高
                                                    if (!eligibleQuantity1.equals(eligibleQuantity2)) {
                                                        return eligibleQuantity1.compareTo(eligibleQuantity2);
                                                    }
                                                    // 2. 数量相同，比较创建时间：时间越新越好（即时间更大的优先）
                                                    LocalDateTime createdon1 = DataProcessingUtil.toLocalDateTime(item1.get("createdon"));
                                                    LocalDateTime createdon2 = DataProcessingUtil.toLocalDateTime(item2.get("createdon"));
                                                    return createdon2.compareTo(createdon1);
                                                });
                                        if (bestStandardOpt.isPresent()){
                                            Map<String, Object> specialStandards = bestStandardOpt.get();
                                            BigDecimal cApplyPrice = (BigDecimal) specialStandards.get("c_apply_price");// 申购价格
                                            String standardCategoryId = String.valueOf(specialStandards.get("c_category_id"));// 品种
                                            Integer cClothingCategory1 = (Integer) specialStandards.get("c_clothing_category");// 着装分类
                                            // 执行到这里说明没有被排除，进行保存操作
                                            Integer cIssueQuantity = (Integer) specialStandards.get("c_issue_quantity"); // 发放数量
                                            Integer cAdditionalQuantity = (Integer) specialStandards.get("c_additional_quantity"); // 增发数量
                                            // 添加
                                            boolean isAdd = save(cApplyPrice,excludedMap,false, clothingUserid, unitId, plannedBatch, cIssueQuantity, cAdditionalQuantity, 0,
                                                    0, standardCategoryId, callerID, departmentID,policeType);
                                            // 判断计算过
                                            if (!isAdd) {
                                                // 计算该品种申领金额
                                                cApplyPrice = Optional.ofNullable(cApplyPrice).orElse(BigDecimal.ZERO);
                                                int quantity = (cIssueQuantity != null ? cIssueQuantity : 0)
                                                        + (cAdditionalQuantity != null ? cAdditionalQuantity : 0);
                                                BigDecimal multiply = cApplyPrice.multiply(BigDecimal.valueOf(quantity));
                                                totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
                                            }
                                            // 对一般标准进行过滤
                                            for (Map<String, Object> refer : referenceStandardAll) {
                                                Integer c_clothing_category = DataProcessingUtil.parseInteger(refer.get("c_clothing_category"));// 着装
                                                String c_category_id = String.valueOf(refer.get("c_category_id"));// 品类id
                                                if (!(standardCategoryId.equals(c_category_id) && (cClothingCategory1==null || cClothingCategory1.equals(c_clothing_category)))) {
                                                    // 重新赋值新的一般标准 已过虑特殊标准
                                                    newReferenceStandardAll.add(refer);
                                                }
                                            }
                                        }
                                    }

                                    newReferenceStandardAll = newReferenceStandardAll.size() <= 0 ? referenceStandardAll : newReferenceStandardAll;
                                    // 一般标准
                                    for (Map<String, Object> referenceStandard : newReferenceStandardAll) {
                                        BigDecimal cApplyPrice = (BigDecimal) referenceStandard.get("c_apply_price");// 申购价格
                                        String c_category_id = String.valueOf(referenceStandard.get("c_category_id"));// 品类
                                        Integer cClothingCategory = (Integer) referenceStandard.get("c_clothing_category"); // 着装分类
                                        Integer cReMandatoryQuantity = (Integer) referenceStandard.get("c_re_mandatory_quantity"); // 着装变化补差
                                        // 开始计算 判断今年是否需要换发
                                        Integer cCycleYears = (Integer) referenceStandard.get("c_cycle_months"); // 周期(月)
                                        if (cClothingCategory==null || cClothingCategory.equals(cClothingClassification)) {
                                            boolean isWithinRange = !cFirstReleaseDate.isBefore(startDate) && !cFirstReleaseDate.isAfter(endDate);
                                            // 如果是新警不需要判断周期
                                            Integer quantityToBeSent = 0;
                                            if (isWithinRange) {
                                                quantityToBeSent = DataProcessingUtil.getPlanNewStandard(personnelGender, cIsHighPolice, referenceStandard);
                                            } else {
                                                Integer cFirstDelayYears = (Integer) referenceStandard.get("c_first_delay_months"); // 首发延期(月)

                                                if (cFirstDelayYears != null) {
                                                    cFirstReleaseDate = cFirstReleaseDate.plusMonths(cFirstDelayYears);
                                                }
                                                if (cCycleYears != 0) {
                                                    //如果选择里末次发放计算 这里取出当前人员末次发放对应标准中的品种 的末次发放时间
                                                    if (calculationType==2){//末次发放
                                                        //取出当前用户所有品类的末次发放
                                                        List<Map<String,Object>> lastDistributionList = userToLastDistributionListMap.get(cUserId);
                                                        if(CollectionUtils.isEmpty(lastDistributionList)){
                                                            break;
                                                        }
                                                        //过滤找到对应的品种
                                                        Optional<Map<String, Object>> lastDistributionOptional = lastDistributionList.stream().
                                                                filter(item -> item.get("c_category_id").equals(c_category_id)).findFirst();
                                                        if (!lastDistributionOptional.isPresent()){
                                                            continue;
                                                        }
                                                        cFirstReleaseDate=DataProcessingUtil.conversionLocalDate(lastDistributionOptional.get().get("c_end_release_year"));
                                                    }
                                                    if (cFirstReleaseDate == null && !DataProcessingUtil.canReachCurrentYear(cFirstReleaseDate, cCycleYears)) {
                                                        // 今年不需要换发
                                                        continue;
                                                    }
                                                }
                                                // isHighPolice 是否是高警（0否，1是）
                                                // 获取应发的数量
                                                quantityToBeSent = DataProcessingUtil.getPlanStandard(personnelGender, cIsHighPolice, referenceStandard);
                                            }
                                            //判断当前人员的品种是否补差 如果当前人员没有末次发放时间 直接就算补差
                                            List<Map<String, Object>> mapList = changesInDress.get(cUserId);
                                            //如果当前人员没有末次发放标准 不用进行处理
                                            int replenishment=0;
                                            if (CollectionUtils.isEmpty(mapList)){
                                                replenishment=cReMandatoryQuantity;
                                            }else{
                                                boolean cCategoryId = mapList.stream().anyMatch(item -> item.get("c_category_id").equals(c_category_id));
                                                if (cCategoryId){
                                                    replenishment=cReMandatoryQuantity;
                                                }
                                            }
                                            boolean isAdd = save(cApplyPrice,excludedMap,false, clothingUserid, unitId, plannedBatch, quantityToBeSent, 0, 0, replenishment, c_category_id, callerID, departmentID,policeType);
                                            // 计算该品种申领金额
                                            if (!isAdd) {
                                                cApplyPrice = Optional.ofNullable(cApplyPrice).orElse(BigDecimal.ZERO);
                                                quantityToBeSent = quantityToBeSent == null ? 0 : quantityToBeSent;
                                                BigDecimal multiply = cApplyPrice.multiply(BigDecimal.valueOf(quantityToBeSent));
                                                totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
                                            }
                                        }
                                    }

                                    Map<String, Object> map = personalSpecialCategories.get(clothingUserid);
                                    if (map != null) {
                                        totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add((BigDecimal) map.get("claimAmount"));
                                    }
                                    // 个人总的申领金额         //强制 补发处理
                                    BigDecimal totalClaimAmount = saveOrUpdateCompulsoryAndReissue(excludedMap,totalAmountClaimedByPersonnel, mandatoryApplication,
                                            reissuedPersonnel, clothingUserid, unitId, plannedBatch, callerID, departmentID,policeType,personnelGender,cIsHighPolice,cClothingClassification);
                                    if (totalClaimAmount.compareTo(BigDecimal.ZERO)==1){
                                        BigDecimal overdraftAmount = BigDecimal.ZERO;// 透支额度
                                        BigDecimal issuedAmount = BigDecimal.ZERO;// 发放金额
                                        Optional<Map<String, Object>> specialPersonalExpenses = getSpecialePrsonalExpenses(personalSpecialFunds, policeType, firstYear, clothingUserid);
                                        if (specialPersonalExpenses.isPresent()){
                                            Map<String, Object> personalExpenses = specialPersonalExpenses.get();
                                            overdraftAmount = DataProcessingUtil.toBigDecimal(personalExpenses.get("c_overdraft_amount"),BigDecimal.ZERO);// 透支额度
                                            BigDecimal additional_amount = DataProcessingUtil.toBigDecimal(personalExpenses.get("c_additional_amount"),BigDecimal.ZERO);// 追加额度
                                            BigDecimal standard_amount = DataProcessingUtil.toBigDecimal(personalExpenses.get("c_standard_amount"),BigDecimal.ZERO);// 标准额度
                                            // 计算发放金额
                                            issuedAmount = additional_amount.add(standard_amount);
                                        }else{
                                            Optional<EntityRecord> fundingStandards;
                                            // 这里循环查询经费标准
                                            for (String key:clothingPlanFundStandardsGroupByUnitIdSort.keySet()) {
                                                List<EntityRecord> standardsRecords = clothingPlanFundStandardsGroupByUnitIdSort.get(key);
                                                fundingStandards = filterFundingCriteria(standardsRecords, cFundsEstablishment,
                                                        personnelGender, cIsHighPolice, cClothingClassification, firstYear);
                                                if (fundingStandards.isPresent()){
                                                    // 拿出对应的经费标准
                                                    EntityRecord fundingStandardsRecord = fundingStandards.get();
                                                    overdraftAmount = DataProcessingUtil.toBigDecimal(fundingStandardsRecord.getFieldValue("overdraft_amount"), BigDecimal.ZERO);// 透支额度
                                                    BigDecimal additional_amount = DataProcessingUtil.toBigDecimal(fundingStandardsRecord.getFieldValue("additional_amount"), BigDecimal.ZERO);// 追加额度
                                                    BigDecimal standard_amount = DataProcessingUtil.toBigDecimal(fundingStandardsRecord.getFieldValue("standard_amount"), BigDecimal.ZERO);// 标准额度
                                                    // 计算发放金额
                                                    issuedAmount = additional_amount.add(standard_amount);
                                                    break;
                                                }
                                            }
                                        }
                                        // 添加发放个人
                                        saveIssuingPersonnel(clothingUserid, unitId, plannedBatch, totalClaimAmount, issuedAmount, overdraftAmount, callerID, departmentID,policeType,2);
                                    }
                                    //以人员维度发送计算进度 每5人发送一次计算进度
                                    if (dimension){
                                        processed++;
                                        isAccumulation=true;
                                        if (processed%5==0){
                                            WebSocketHandlerMessage.sendCalculationProgress(processed, totalPersonnel, 1, requestId, ID.valueOf(callerID),false);
                                        }
                                    }
                                }
                                entityRecord.setFieldValue("status_info", 1); // 未上报
                                super.updateRecord(entityRecord);
                                //以单位维度发送计算进度
                                if (!dimension){
                                    processed++;
                                    WebSocketHandlerMessage.sendCalculationProgress(processed, unitTotal, 1, requestId, ID.valueOf(callerID),true);
                                    isAccumulation=true;
                                }else{
                                    WebSocketHandlerMessage.sendCalculationProgress(totalPersonnel, totalPersonnel, 4, requestId, ID.valueOf(callerID),false);
                                }
                            }

                    } catch (Exception e) {
                        e.printStackTrace();
                        entityRecord.setFieldValue("status_info", 5); // 计算失败
                        super.updateRecord(entityRecord);
                        if (!isAccumulation) processed++;
                        WebSocketHandlerMessage.sendCalculationProgress(processed, unitTotal, 2, requestId, ID.valueOf(callerID),!dimension);
                    }finally {
                        excludedMap.clear();
                        isAccumulation=false;
                    }

                }
                //以单位维度发送计算进度
                if (!dimension){
                    WebSocketHandlerMessage.sendCalculationProgress(unitTotal, unitTotal, 4, requestId, ID.valueOf(callerID),true);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception();
        }
        return null;
    }

    /**
     * 获取个人特殊经费标准
     * @param personalSpecialFunds
     * @param policeType
     * @param firstYear
     * @param clothingUserid
     * @return
     */
    public Optional<Map<String,Object>> getSpecialePrsonalExpenses(List<Map<String, Object>> personalSpecialFunds,Integer policeType,
                                            Integer firstYear,String clothingUserid){
        //判断当前用户是否设置了个人特殊经费标准
        return personalSpecialFunds.stream().filter(item -> {
            String personalSpecialId = policeType == 1 ? String.valueOf(item.get("c_personal_id"))
                    : String.valueOf(item.get("c_auxiliarypo_lice"));
            LocalDate startYearDate = DataProcessingUtil.conversionLocalDate(item.get("c_start_year")); // 开始年度
            int startYear = startYearDate != null ? startYearDate.getYear() : 0;
            LocalDate endYearDate = DataProcessingUtil.conversionLocalDate(item.get("c_end_year")); // 结束年度
            int endYear = endYearDate != null ? endYearDate.getYear() : 0;
            boolean yearMatch = startYear != 0 && endYear != 0 &&
                    startYear <= firstYear && firstYear <= endYear;
            return yearMatch && personalSpecialId.equals(clothingUserid);
        }).findFirst();
    }
    // 个人申领添加方法 reissuedPersonnel补发人员  clothingPlanApply强制人员
    public Integer saveIndividualApplication(boolean dimension,String requestId, ID userId, String clothingDistributionpersonnelid, String unitId, String plannedBatch,
                                             LinkedHashMap<String,List<EntityRecord>> clothingPlanFundStandardsGroupByUnitIdSort, String callerID, String departmentID,
                                          Integer policeType, LocalDate firstIssueStart, LocalDate firstIssueEnd, String fundingStaffFilter,
                                           List<Map<String, Object>> reissuedPersonnel, List<Map<String, Object>> clothingPlanApply,
                                            List<Map<String, Object>> personalSpecialFunds  , List<Map<String, Object>> excludedMap) {

        // 查询需要计算的被装人员 并排除不发人员 和退休人员
        List<Map<String, Object>> computingStaffRequired = super.queryListBySql(ClothingPlanSql
                .queryPersonnelExcludeNotToSendRetirementSql(clothingDistributionpersonnelid, unitId, plannedBatch, false,
                        policeType, firstIssueStart, firstIssueEnd,fundingStaffFilter));
        int totalPersonnel = computingStaffRequired.size();
        int processed = 0;
        if (dimension){
            WebSocketHandlerMessage.sendCalculationProgress(processed, totalPersonnel, 1, requestId, ID.valueOf(callerID),false);
        }
        for (Map<String, Object> personnel : computingStaffRequired) {
            Integer cFundsEstablishment = DataProcessingUtil.parseInteger(personnel.get("c_funds_establishment"));
            Integer personnelGender = DataProcessingUtil.parseInteger(personnel.get("c_gender")); // 人员性别 //1男 2女
            String clothingUserid = String.valueOf(personnel.get("clothing_userid")); // 被装人员id
            Integer cClothingClassification = DataProcessingUtil.parseInteger(personnel.get("c_clothing_classification")); // 用户着装
            Integer cIsHighPolice = DataProcessingUtil.parseInteger(personnel.get("c_is_high_police")); // 是否是高警 0否1是
            // 首发日期
            LocalDate cFirstReleaseDate = DataProcessingUtil.conversionLocalDate(personnel.get("c_first_release_date"));
            // 首发年份
            int firstYear = cFirstReleaseDate.getYear();
            //查询个人特殊经费标准
            Optional<Map<String, Object>> specialePrsonalExpenses = getSpecialePrsonalExpenses(personalSpecialFunds, policeType, firstYear, clothingUserid);
            BigDecimal overdraftAmount = BigDecimal.ZERO;// 透支额度
            BigDecimal issuedAmount = BigDecimal.ZERO;// 发放金额
            if (specialePrsonalExpenses.isPresent()){
                Map<String, Object> personalExpenses = specialePrsonalExpenses.get();
                overdraftAmount = DataProcessingUtil.toBigDecimal(personalExpenses.get("c_overdraft_amount"),BigDecimal.ZERO);// 透支额度
                BigDecimal additional_amount = DataProcessingUtil.toBigDecimal(personalExpenses.get("c_additional_amount"),BigDecimal.ZERO);// 追加额度
                BigDecimal standard_amount = DataProcessingUtil.toBigDecimal(personalExpenses.get("c_standard_amount"),BigDecimal.ZERO);// 标准额度
                // 计算发放金额
                issuedAmount = additional_amount.add(standard_amount);
            }else{
                // 查询经费标准
                for (String key:clothingPlanFundStandardsGroupByUnitIdSort.keySet()) {
                    List<EntityRecord> entityRecords = clothingPlanFundStandardsGroupByUnitIdSort.get(key);
                    Optional<EntityRecord> fundingStandards = filterFundingCriteria(entityRecords, cFundsEstablishment, personnelGender, cIsHighPolice, cClothingClassification, firstYear);
                    if (fundingStandards.isPresent()) {
                        // 拿出对应的经费标准
                        EntityRecord fundingStandardsRecord = fundingStandards.get();
                        overdraftAmount = fundingStandardsRecord.getFieldValue("overdraft_amount");// 透支额度
                        BigDecimal additional_amount = fundingStandardsRecord.getFieldValue("additional_amount");// 追加额度
                        BigDecimal standard_amount = fundingStandardsRecord.getFieldValue("standard_amount");// 标准额度
                        // 计算发放金额
                        issuedAmount = additional_amount.add(standard_amount);
                        break;
                    }
                }


            }
            // 取出当前强制申领人员所有品类
            List<Map<String, Object>> mandatoryApplication = mandatoryStandardFiltering(null, clothingPlanApply, cIsHighPolice, personnelGender, firstYear, cClothingClassification);
            //添加补发和增发的发放明细
            BigDecimal totalAmountClaimedByPersonnel = saveOrUpdateCompulsoryAndReissue(excludedMap, BigDecimal.ZERO, mandatoryApplication,
                    reissuedPersonnel, clothingUserid, unitId, plannedBatch, callerID, departmentID, policeType,personnelGender,cIsHighPolice,cClothingClassification);
            // 添加发放个人
            saveIssuingPersonnel(clothingUserid, unitId, plannedBatch, totalAmountClaimedByPersonnel, issuedAmount, overdraftAmount, callerID, departmentID,policeType,1);
            if(dimension){
                processed++;
                if (processed % 5 == 0){
                    WebSocketHandlerMessage.sendCalculationProgress(processed, totalPersonnel, 1, requestId, ID.valueOf(callerID),false);
                }

            }
        }
        return totalPersonnel;
    }

    // 强制补发添加方法
    public BigDecimal saveOrUpdateCompulsoryAndReissue( List<Map<String, Object>> excludedMap,BigDecimal totalAmountClaimedByPersonnel,
                                                        List<Map<String, Object>> mandatoryApplication,
                                                        List<Map<String, Object>> reissuedPersonnel, String clothingUserid,
                                                        String unitId, String plannedBatch, String callerID, String departmentID,
                                                        Integer policeType,Integer gender,Integer isHighPolice,Integer cClothingClassification) {
        // 人员补发标准
        // 取出当前补发人员所有品类
        List<Map<String, Object>> matchedItems = reissuedPersonnel.stream()
                .filter(item ->{
                    String matchedClothingUserid=policeType==1?String.valueOf(item.get("c_personal_id")):
                            String.valueOf(item.get("c_auxiliarypo_lice"));
                    boolean isUserId=matchedClothingUserid.equals(clothingUserid);
                    boolean isClothingCategory  =item.get("c_clothing_category") == null ||
                            String.valueOf(item.get("c_clothing_category")).equals(cClothingClassification);
                    return isUserId&&isClothingCategory;
                })
                .collect(Collectors.toList());
        for (Map<String, Object> entityRecord1 : mandatoryApplication) {// 强制
            String category_id = String.valueOf(entityRecord1.get("c_category_id"));
            Integer applyNum = DataProcessingUtil.parseInteger(entityRecord1.get("c_num"));
            BigDecimal cApplyPrice = (BigDecimal) entityRecord1.get("c_apply_price");// 申领单价
            //如果当前设置的数量是0跳过不做操作
            if(applyNum==null || applyNum==0){
                continue;
            }
            // 判断当前人员品类是否已经添加过 如果添加过就进行修改如果没有就新增
            List<Map<String, Object>> collect = excludedMap.stream()
                    .filter(item -> item.get("c_category_id").equals(category_id)
                            && item.get("c_personnel_id").equals(clothingUserid)
                    ).collect(Collectors.toList());

            if (collect.isEmpty()) {
                // 没有添加过进行新增
                save(cApplyPrice,excludedMap,false, clothingUserid, unitId, plannedBatch, 0, 0, applyNum, 0, category_id, callerID, departmentID,policeType);
                BigDecimal multiply = cApplyPrice.multiply(BigDecimal.valueOf(applyNum));
                totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
            } else {
                Map<String, Object> map = collect.get(0);
                // 排除特殊人员 和个人申购
                Boolean isProcessing = (Boolean) map.get("is_processing");
                if (!isProcessing) {
                    // 修改
                    String filter = String.format("planned_batch_id = '%s' and unit_id ='%s' and category_id='%s' and personal_id= '%s'", plannedBatch, unitId, category_id, clothingUserid);
                    EntityRecord entityRecord2 = super.queryOneRecord("Clothing_distribution_details", filter, null, null, null);
                    //重新赋值申购价格
                    BigDecimal claimAmount = entityRecord2.getFieldValue("claim_amount");
                    BigDecimal totalPrice = calculateTheClaimedAmount(0, applyNum, 0, 0, cApplyPrice);
                    entityRecord2.setFieldValue("claim_amount", claimAmount.add(totalPrice));
                    entityRecord2.setFieldValue("en_num", applyNum);
                    entityRecord2.setFieldValue("modifiedOn", new Date());
                    entityRecord2.setFieldValue("modifiedBy", callerID);
                    super.pm.update(entityRecord2);
                    BigDecimal multiply = cApplyPrice.multiply(BigDecimal.valueOf(applyNum));
                    totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
                }

            }
        }

        for (Map<String, Object> matched : matchedItems) {// 补发
            //拿出当前人员应发的数量
            Integer applyNum =DataProcessingUtil.getReissuePlanStandard(gender, isHighPolice, matched);
            /*DataProcessingUtil.parseInteger(matched.get("c_apply_num"));*/
            String categoryId = String.valueOf(matched.get("c_category_id"));
            BigDecimal cApplyPrice = (BigDecimal) matched.get("c_apply_price");// 申领单价
            //如果当前设置的数量是0跳过不做操作
            if(applyNum==null || applyNum==0){
                continue;
            }
            // 判断当前人员品类是否已经添加过 如果添加过就进行修改如果没有就新增
            List<Map<String, Object>> collect = excludedMap.stream()
                    .filter(item -> item.get("c_category_id").equals(categoryId)
                            && item.get("c_personnel_id").equals(clothingUserid)
                    ).collect(Collectors.toList());
            if (collect.isEmpty()) {
                // 没有添加过进行新增
                save(cApplyPrice,excludedMap,false, clothingUserid, unitId, plannedBatch, 0, 0, 0, applyNum, categoryId, callerID, departmentID,policeType);
                BigDecimal multiply = cApplyPrice.multiply(BigDecimal.valueOf(applyNum));
                totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
            } else {
                Map<String, Object> map = collect.get(0);
                // 排除特殊人员 和个人申购
                Boolean isProcessing = (Boolean) map.get("is_processing");
                if (!isProcessing) {
                    // 修改
                    String filter = String.format("planned_batch_id = '%s' and unit_id ='%s' and category_id='%s' and personal_id= '%s'", plannedBatch, unitId, categoryId, clothingUserid);
                    EntityRecord entityRecord1 = super.queryOneRecord("Clothing_distribution_details", filter, null, null, null);
                    //重新赋值申购价格
                    BigDecimal claimAmount = entityRecord1.getFieldValue("claim_amount");
                    BigDecimal totalPrice = calculateTheClaimedAmount(0,0,0,applyNum, cApplyPrice);
                    entityRecord1.setFieldValue("claim_amount", claimAmount.add(totalPrice));
                    entityRecord1.setFieldValue("re_num", applyNum);
                    entityRecord1.setFieldValue("modifiedOn", new Date());
                    entityRecord1.setFieldValue("modifiedBy", callerID);
                    super.pm.update(entityRecord1);
                    BigDecimal multiply = cApplyPrice.multiply(BigDecimal.valueOf(applyNum));
                    totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
                }
            }
        }
        return totalAmountClaimedByPersonnel;
    }

    // 强制过滤方法
    public List<Map<String, Object>> mandatoryStandardFiltering(
            String categoryId,
            List<Map<String, Object>> clothingPlanApply,
            Integer cIsHighPolice,
            Integer personnelGender,
            Integer firstYear,
            Integer cClothingClassification) {

        return clothingPlanApply.stream()
                .filter(apply -> {
                    Integer clothingCategory = DataProcessingUtil.parseInteger(apply.get("c_clothing_category"));
                    Integer gender = DataProcessingUtil.parseInteger(apply.get("c_gender"));
                    Integer isHigh = DataProcessingUtil.parseInteger(apply.get("c_is_high"));

                    boolean isHighMatch = isHigh ==null || (cIsHighPolice == 0 && isHigh == 2) || (cIsHighPolice == 1 && isHigh == 1);

                    boolean genderMatch =gender==null || (gender == 1) ||
                            (gender == 2 && personnelGender == 1) ||
                            (gender == 3 && personnelGender == 2);

                    boolean clothingCategoryMatch=clothingCategory==null || clothingCategory.equals(cClothingClassification);
                    Integer startYear = DataProcessingUtil.parseInteger(apply.get("c_start_year"));
                    Integer endYear = DataProcessingUtil.parseInteger(apply.get("c_end_year"));
                    boolean yearMatch = startYear != null && endYear != null &&
                            startYear <= firstYear && firstYear <= endYear;
                    String categoryId1 = String.valueOf(apply.get("c_category_id"));
                    boolean categoryMatch = categoryId == null || categoryId.equals(categoryId1);


                    return categoryMatch && yearMatch && isHighMatch && genderMatch && clothingCategoryMatch;
                })
                .collect(Collectors.toList());
    }

    // 添加明细方法
    public boolean save(BigDecimal cApplyPrice,List<Map<String, Object>> excludedMap,boolean processing, String clothingUserid, String unitId, String plannedBatch, Integer cAdditionalQuantity, Integer cIssueQuantity,
                        Integer mandatoryQuantity, Integer reissuedQuantity, String standardCategoryId, String callerID, String departmentID,Integer policeType) {
        // 判断四个字段是否都为 null 或 0（即：是否都不需要保存）
        boolean allZeroOrNull = (cAdditionalQuantity == null || cAdditionalQuantity == 0)
                && (cIssueQuantity == null || cIssueQuantity == 0)
                && (mandatoryQuantity == null || mandatoryQuantity == 0)
                && (reissuedQuantity == null || reissuedQuantity == 0);

        // 如果全部是 null 或 0，则直接返回
        if (allZeroOrNull) {
            return true;
        }
        //申领价格
        BigDecimal claimPrice = calculateTheClaimedAmount(cAdditionalQuantity, mandatoryQuantity, cIssueQuantity, reissuedQuantity, cApplyPrice);
        Map<String, Object> detailsInfo = new HashMap<>();
        detailsInfo.put("apply_num", cAdditionalQuantity);// 发放数量
        detailsInfo.put("add_num", cIssueQuantity);// 增发数量
        detailsInfo.put("en_num", mandatoryQuantity);// 强制数量
        detailsInfo.put("re_num", reissuedQuantity);// 补发数量
        detailsInfo.put("claim_amount", claimPrice);//申领金额
        detailsInfo.put("personal_id", clothingUserid);
        detailsInfo.put("category_id", standardCategoryId);
        detailsInfo.put("batch_id", plannedBatch);
        detailsInfo.put("unit_id", unitId);
        detailsInfo.put("callerID", callerID);
        detailsInfo.put("departmentID", departmentID);
        detailsInfo.put("policeType", policeType);
        return saveReleaseDetails(excludedMap,processing, detailsInfo);
    }

    // 个人特殊标准添加
    public Map<String, Map<String, Object>> saveIndividualSpecialStandards(
            List<Map<String, Object>> excludedMap,
            List<Map<String, Object>> personalSpecialList,
            List<Map<String, Object>> reissuedPersonnel,
            List<Map<String, Object>> clothingPlanApply,
            String callerID,
            String departmentID,
            String unitId,
            String batchId, Integer policeType) {
        Map<String, Map<String, Object>> specialStandards = new HashMap<>();
        for (Map<String, Object> personnel : personalSpecialList) {
            Integer cIssueQuantity = DataProcessingUtil.parseInteger(personnel.get("c_issue_quantity"));// 发放数量
            Integer cAdditionalQuantity = DataProcessingUtil.parseInteger(personnel.get("c_additional_quantity"));// 增发数量
            Integer personnelGender = (Integer) personnel.get("c_gender"); // 人员性别 //1男 2女
            String clothingUserid = String.valueOf(personnel.get("clothing_userid")); //被装人员;
            Integer cClothingClassification = (Integer) personnel.get("c_clothing_classification"); // 用户着装
            Integer cIsHighPolice = (Integer) personnel.get("c_is_high_police"); // 是否是高警 0否1是
            String cCategoryId = String.valueOf(personnel.get("c_category_id"));// 品类id
            LocalDate cFirstReleaseDate = DataProcessingUtil.conversionLocalDate(personnel.get("c_first_release_date"));
            int firstYear = cFirstReleaseDate != null ? cFirstReleaseDate.getYear() : 0;
            int reissueNum = 0; // 使用基本类型代替AtomicReference，因为这里不需要跨线程同步
            Integer compulsoryNum = 0;

            // 人员补发标准
            Optional<Map<String, Object>> result = reissuedPersonnel.stream()
                    .filter(item -> Objects.toString(item.get("c_personal_id"), "").equals(clothingUserid)
                            && Objects.toString(item.get("c_clothing_category"), "").equals(String.valueOf(cClothingClassification))
                            && Objects.toString(item.get("c_category_id"), "").equals(cCategoryId))
                    .findFirst();

            if (result.isPresent()) {
                Map<String, Object> map = result.get();
                reissueNum = DataProcessingUtil.parseInteger(map.get("c_apply_num"));
            }

            List<Map<String, Object>> mandatoryApplication = mandatoryStandardFiltering(cCategoryId, clothingPlanApply, cIsHighPolice, personnelGender, firstYear, cClothingClassification);
            if (CollectionUtil.isNotEmpty(mandatoryApplication)) {
                Map<String, Object> entityRecord = mandatoryApplication.get(0);
                compulsoryNum = DataProcessingUtil.parseInteger(entityRecord.get("c_num"));
            }
            BigDecimal cPurchasePrice = (BigDecimal) personnel.get("c_apply_price");// 申购价格
            save(cPurchasePrice,excludedMap,true, clothingUserid, unitId, batchId, cIssueQuantity, cAdditionalQuantity, compulsoryNum, reissueNum, cCategoryId, callerID, departmentID,policeType);
            int totalQuantityIssued = (cIssueQuantity != null ? cIssueQuantity : 0)
                    + (cAdditionalQuantity != null ? cAdditionalQuantity : 0)
                    + compulsoryNum
                    + reissueNum;

            BigDecimal sumMoney = cPurchasePrice.multiply(new BigDecimal(totalQuantityIssued));
            Map<String, Object> map = specialStandards.get(clothingUserid);
            if (map == null) {
                map = new HashMap<>(personnel);
                map.put("claimAmount", sumMoney);
                specialStandards.put(clothingUserid, map);
            } else {
                BigDecimal claimAmount = (BigDecimal) map.get("claimAmount");
                map.put("claimAmount", claimAmount.add(sumMoney));
                specialStandards.put(clothingUserid, map);
            }


        }
        return specialStandards;

    }

    /**
     * 计算发放明细申领金额方法
     * @param distributionQuantity 发放数量
     * @param mandatoryQuantity 强制数量
     * @param additionalIssuanceQuantity 增发数量
     * @param reissueQuantity 补发数量
     * @param price 单价
     * @return 申领总金额（BigDecimal，保留与price相同的小数位，使用默认舍入模式）
     */
    private BigDecimal calculateTheClaimedAmount(Integer distributionQuantity,
                                                 Integer mandatoryQuantity,
                                                 Integer additionalIssuanceQuantity,
                                                 Integer reissueQuantity,
                                                 BigDecimal price) {
        int distQty = distributionQuantity != null ? distributionQuantity : 0;
        int mandQty = mandatoryQuantity != null ? mandatoryQuantity : 0;
        int addQty = additionalIssuanceQuantity != null ? additionalIssuanceQuantity : 0;
        int reissueQty = reissueQuantity != null ? reissueQuantity : 0;
        int totalQuantity = distQty + mandQty + addQty + reissueQty;
        if (price == null || totalQuantity == 0) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(totalQuantity));
    }


    /**
     * 过滤符合的经费标准
     * 优先取：金额总和最大，若金额相同，则取创建时间最新的
     */
    public Optional<EntityRecord> filterFundingCriteria(List<EntityRecord> clothingPlanFundStandards, Integer cFundsEstablishment,
                                                        Integer personnelGender, Integer cIsHighPolice, Integer cClothingClassification, Integer firstYear) {
        return clothingPlanFundStandards.stream()
                .filter(item -> {
                    Integer compilation = DataProcessingUtil.parseInteger(item.getFieldValue("compilation")); // 经费编制
                    Integer gender = DataProcessingUtil.parseInteger(item.getFieldValue("sex")); // 1全部 2男 3女
                    Integer isHigh = DataProcessingUtil.parseInteger(item.getFieldValue("is_high")); // 是否高警 1全部 2是 3否
                    Integer clothingCategory = DataProcessingUtil.parseInteger(item.getFieldValue("clothing_category")); // 着装分类

                    LocalDate startYearDate = DataProcessingUtil.conversionLocalDate(item.getFieldValue("start_year")); // 开始年度
                    int startYear = startYearDate != null ? startYearDate.getYear() : 0;
                    LocalDate endYearDate = DataProcessingUtil.conversionLocalDate(item.getFieldValue("end_year")); // 结束年度
                    int endYear = endYearDate != null ? endYearDate.getYear() : 0;

                    // 判断逻辑
                    boolean isCompilation = compilation == null || cFundsEstablishment.equals(compilation);
                    boolean isGenderMatch = gender == null || (gender == 1) ||
                            (gender == 2 && personnelGender == 1) ||
                            (gender == 3 && personnelGender == 2);
                    boolean isHighMatch = isHigh == null || (isHigh == 1) ||
                            (isHigh == 2 && cIsHighPolice == 1) ||
                            (isHigh == 3 && cIsHighPolice == 0);
                    boolean isClothingCategory = clothingCategory == null || clothingCategory.equals(cClothingClassification);
                    boolean yearMatch = startYear != 0 && endYear != 0 &&
                            startYear <= firstYear && firstYear <= endYear;

                    return isCompilation && isGenderMatch && isHighMatch && isClothingCategory && yearMatch;
                })
                .max((item1, item2) -> {
                    // 比较：标准金额 + 追加金额
                    BigDecimal total1 = DataProcessingUtil.toBigDecimal(item1.getFieldValue("standard_amount"), BigDecimal.ZERO)
                            .add(DataProcessingUtil.toBigDecimal(item1.getFieldValue("additional_amount"), BigDecimal.ZERO));
                    BigDecimal total2 = DataProcessingUtil.toBigDecimal(item2.getFieldValue("standard_amount"), BigDecimal.ZERO)
                            .add(DataProcessingUtil.toBigDecimal(item2.getFieldValue("additional_amount"), BigDecimal.ZERO));
                    int amountCompare = total1.compareTo(total2);

                    if (amountCompare != 0) {
                        return amountCompare; // 金额大的优先
                    }

                    // 金额相同，比较创建时间：越新（越大）的优先
                    LocalDateTime time1 = DataProcessingUtil.toLocalDateTime(item1.getFieldValue("createdOn"));
                    LocalDateTime time2 = DataProcessingUtil.toLocalDateTime(item2.getFieldValue("createdOn"));
                    if (time1 == null && time2 == null) return 0;
                    if (time1 == null) return -1;
                    if (time2 == null) return 1;
                    return time2.compareTo(time1);
                });
    }
    // 添加发放明细
    public boolean saveReleaseDetails( List<Map<String, Object>> excludedMap,boolean processing, Map<String, Object> detailsInfo) {
        String clothingUserid = String.valueOf(detailsInfo.get("personal_id"));
        String departmentID = String.valueOf(detailsInfo.get("departmentID"));
        String callerID = String.valueOf(detailsInfo.get("callerID"));
        String categoryId = String.valueOf(detailsInfo.get("category_id"));
        List<Map<String, Object>> collect = excludedMap.stream().filter(item -> item.get("c_category_id").equals(categoryId)
                && item.get("c_personnel_id").equals(clothingUserid)).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(collect)) {
            return true;
        }
        excludedMap.add(new HashMap<String, Object>() {{
            put("c_personnel_id", clothingUserid);
            put("c_category_id", categoryId);
            put("is_processing", processing);
        }});
        Integer policeType = DataProcessingUtil.parseInteger(detailsInfo.get("policeType"));
        // 查询对应的号型
        EntityRecord distributionDetails = super.newRecord("Clothing_distribution_details");

        // 发放明细
        distributionDetails.setFieldValue("re_num", detailsInfo.get("re_num"));// 补发数量
        distributionDetails.setFieldValue("en_num", detailsInfo.get("en_num"));// 强制数量
        distributionDetails.setFieldValue("apply_num", detailsInfo.get("apply_num"));
        distributionDetails.setFieldValue("category", 2);// 被装计划
        if (policeType==1){
            distributionDetails.setFieldValue("personal_id", clothingUserid);//民警
        }else{
            distributionDetails.setFieldValue("auxiliarypo_lice", clothingUserid);//辅警
        }
        distributionDetails.setFieldValue("police_type", policeType);//警种
        distributionDetails.setFieldValue("status_info", 2);// 默认状态 已提交
        distributionDetails.setFieldValue("category_id", categoryId);
        distributionDetails.setFieldValue("planned_batch_id", detailsInfo.get("batch_id"));
        distributionDetails.setFieldValue("unit_id", detailsInfo.get("unit_id"));
        distributionDetails.setFieldValue("add_num", detailsInfo.get("add_num"));
        distributionDetails.setFieldValue("claim_amount", detailsInfo.get("claim_amount"));//申领金额

        try {
            // 先判断当前品种是否分号
            Map<String, Object> sizeType = super.queryMapBySql(ClothingBudgetSql.querySizeClassification(categoryId));
            if (sizeType != null) {
                Integer cTopBottomNumbering = DataProcessingUtil.parseInteger(sizeType.get("c_top_bottom_numbering"));// 0否 1是
                if (cTopBottomNumbering == 0) { // 如果不分号 直接查询号型信息
                    // 查询对应的号型
                    String clothingSizeCategoryid = String.valueOf(sizeType.get("clothing_size_categoryid"));
                    String filter = String.format("personnel_id = '%s' and cateory_up = '%s'", clothingUserid, clothingSizeCategoryid);
                    EntityRecord entityRecord = super.queryOneRecord("Clothing_size_info", filter, null, null, "category_info_id");
                    distributionDetails.setFieldValue("category_info_up_id",ID.valueOf( entityRecord.getFieldValue("category_info_id")));// 上装号型值
                } else if (cTopBottomNumbering == 1) {// 如果分号
                    String cTopSizeCategory = String.valueOf(sizeType.get("c_top_siz"));// 上装号型分类
                    String cBottomSizeCategory = String.valueOf(sizeType.get("c_bottom_size_cae_categorytegory"));// 下装号型分类
                    // 构建查询条件
                    String filter = String.format("personnel_id = '%s' and cateory_up in('%s')", clothingUserid, cTopSizeCategory + "," + cBottomSizeCategory);
                    List<EntityRecord> entityRecordList = super.queryListRecord("Clothing_size_info", filter, null, null, null, "cateory_up,category_info_id");
                    for (EntityRecord entityRecord : entityRecordList) {
                        String category = String.valueOf(entityRecord.getFieldValue("category"));
                        if (category.equals(cTopSizeCategory)) {// 上装
                            distributionDetails.setFieldValue("category_info_up_id", entityRecord.getFieldValue("category_info_id"));// 上装号型值
                        } else if (category.equals(cBottomSizeCategory)) {// 下装
                            distributionDetails.setFieldValue("category_info_down_id", entityRecord.getFieldValue("category_info_id"));// 下装号型值
                        }
                    }
                }
            }
        }catch (Exception e){
            log.error("号型赋值失败");
        }
        // 系统字段
        distributionDetails.setFieldValue("createdOn", new Date());
        distributionDetails.setFieldValue("createdBy", callerID);
        distributionDetails.setFieldValue("modifiedOn", new Date());
        distributionDetails.setFieldValue("modifiedBy", callerID);
        distributionDetails.setFieldValue("ownerUser", callerID);
        distributionDetails.setFieldValue("ownerDepartment", departmentID);

        super.pm.insert(distributionDetails);
        return false;
    }

    // 添加发放人员
    public void saveIssuingPersonnel(String clothingUserid, String unitId, String batchId, BigDecimal applyAmount,
                                     BigDecimal totalAmount, BigDecimal overdraftAmount, String callerId, String departmentId,
                                     Integer policeType,Integer statusInfo) {
        EntityRecord distributionpersonnel = super.newRecord("Clothing_distributionpersonnel");
        // 发放人员
        if (policeType==1){
            distributionpersonnel.setFieldValue("user_id", clothingUserid);
           //民警人员
        }else{
            distributionpersonnel.setFieldValue("auxiliarypo_lice", clothingUserid);//辅警人员
        }
        distributionpersonnel.setFieldValue("sys_user_id", callerId);
        distributionpersonnel.setFieldValue("unit_id", unitId);
        distributionpersonnel.setFieldValue("police_type", policeType);//警种
        distributionpersonnel.setFieldValue("planned_batch_id", batchId);
        distributionpersonnel.setFieldValue("category", 2);// 被装计划
        distributionpersonnel.setFieldValue("apply_amount", applyAmount);//申领金额
        distributionpersonnel.setFieldValue("total_amount", totalAmount);//发放金额
        distributionpersonnel.setFieldValue("overdraft_amount", overdraftAmount);//透支额度
        distributionpersonnel.setFieldValue("status_info", statusInfo); //状态 个人申领默认未提交 统筹发放默认已提交
        // 系统字段
        distributionpersonnel.setFieldValue("createdOn", new Date());
        distributionpersonnel.setFieldValue("createdBy", callerId);
        distributionpersonnel.setFieldValue("modifiedOn", new Date());
        distributionpersonnel.setFieldValue("modifiedBy", callerId);
        distributionpersonnel.setFieldValue("ownerUser", callerId);
        distributionpersonnel.setFieldValue("ownerDepartment", departmentId);
        super.pm.insert(distributionpersonnel);
    }


    @Transactional
    public Map<String, Object> getUnitVarietyPlan(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 计划批次id
        String fund = map.get("fund") == "" ? null : map.get("fund").toString();
        String unitId = map.get("unitId") == "" ? null : map.get("unitId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String fundSql = "";
        if (fund != null) {
            fundSql = "AND user_details.c_funds_establishment = " + fund + "\n";
        }
        String unitIdSql = "";
        if (unitId != null) {
            unitIdSql = "AND details.c_unit_id = '" + unitId + "'\n";
        }
        String sql = "SELECT\n" +
                "  COALESCE(SUM(details.c_add_num),0) AS add_num, --增发数量\n" +
                "  SUM(details.c_apply_num) AS apply_num, --发放数量\n" +
                "  COALESCE(SUM(details.c_re_num),0) AS re_num,--补发数量\n" +
                "  details.c_unit_id AS unit_id,--单位id\n" +
                "  user_details.c_funds_establishment AS funds_establishment,--经费编制\n" +
                "  details.c_planned_batch_id AS batch_id,--计划批次\n" +
                "  directory.c_directory_name AS directory_name,--品种名称\n" +
                "  directory.clothing_category_directoryid AS directory_id,--品种id\n" +
                "  directory.c_budget_price AS price,--单价\n" +
                "  user_details.c_first_release_date AS first_date,--首发日期\n" +
                "  batch.c_start_date AS start_date, --批次开始日期\n" +
                "  personnel_history.c_update_type AS update_type, --变更类型\n" +
                "  personnel_history.c_update_date AS update_date --变更类型\n" +
                "FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON directory.clothing_category_directoryid = details.c_category_id\n" +
                "  LEFT JOIN t_clothing_plan_batch batch ON batch.clothing_plan_batchid = details.c_planned_batch_id\n" +
                "  LEFT JOIN t_user  ON t_user.userId = user_details.c_user_id\n" +
                "  LEFT JOIN t_clothing_personnel_history personnel_history ON personnel_history.c_update_by = t_user.userId\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND user_details.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '" + batchId + "'\n" +
                fundSql +
                unitIdSql +
                "GROUP BY\n" +
                "  details.c_unit_id,\n" +
                "  details.c_planned_batch_id,\n" +
                "  directory.c_directory_name,\n" +
                "  directory.c_budget_price,\n" +
                "  user_details.c_first_release_date,\n" +
                "  batch.c_start_date,\n" +
                "  directory.clothing_category_directoryid,\n" +
                "  user_details.c_funds_establishment,\n" +
                "  personnel_history.c_update_type,\n" +
                "  personnel_history.c_update_date";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String, List<Map<String, Object>>> directoryMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Map<String, Object> data : dataList) {
            String firstDate = data.get("first_date").toString();
            String startDate = data.get("start_date").toString();
            LocalDate first = LocalDate.parse(firstDate, formatter);
            LocalDate start = LocalDate.parse(startDate, formatter);
            boolean isNew = false;
            boolean isUpdate = false;
            if (first.getYear() == start.getYear() && first.isBefore(start)) {// 新警
                isNew = true;
            } else if (ObjectUtil.isNotEmpty(data.get("update_date"))) {
                String updateDate = data.get("update_date").toString();
                LocalDate update = LocalDate.parse(updateDate, formatter);
                if (data.get("update_type").equals(1) && update.getYear() == start.getYear()) {// 着装变动
                    isUpdate = true;
                }
            }
            data.put("isNew", isNew);
            data.put("isUpdate", isUpdate);
            if (directoryMap.containsKey(data.get("directory_id").toString())) {
                directoryMap.get(data.get("directory_id").toString()).add(data);
            } else {
                List<Map<String, Object>> list = new ArrayList<>();
                list.add(data);
                directoryMap.put(data.get("directory_id").toString(), list);
            }
        }
        List<String> directoryIdList = dataList.stream().map(item -> item.get("directory_id").toString()).distinct().collect(Collectors.toList());
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (String directoryId : directoryIdList) {
            List<Map<String, Object>> list = directoryMap.get(directoryId);
            // 新警数量
            Integer newAddNum = list.stream()
                    .filter(item -> (Boolean) item.get("isNew"))
                    .mapToInt(item -> Integer.parseInt(item.get("add_num").toString()))
                    .sum();
            Integer newReNum = list.stream()
                    .filter(item -> (Boolean) item.get("isNew"))
                    .mapToInt(item -> Integer.parseInt(item.get("re_num").toString()))
                    .reduce(0, Integer::sum);
            Integer newApplyNum = list.stream()
                    .filter(item -> (Boolean) item.get("isNew"))
                    .mapToInt(item -> Integer.parseInt(item.get("apply_num").toString()))
                    .reduce(0, Integer::sum);
            Integer newCount = newApplyNum + newAddNum + newReNum;
            // 着装变动人员数量
            Integer updateAddNum = list.stream()
                    .filter(item -> (Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("add_num").toString()))
                    .reduce(0, Integer::sum);
            Integer updateReNum = list.stream()
                    .filter(item -> (Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("re_num").toString()))
                    .reduce(0, Integer::sum);
            Integer updateApplyNum = list.stream()
                    .filter(item -> (Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("apply_num").toString()))
                    .reduce(0, Integer::sum);
            Integer updateCount = updateReNum + updateApplyNum + updateAddNum;
            Integer applyNum = list.stream()
                    .filter(item -> !(Boolean) item.get("isNew"))
                    .filter(item -> !(Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("apply_num").toString()))
                    .reduce(0, Integer::sum);
            Integer reNum = list.stream()
                    .filter(item -> !(Boolean) item.get("isNew"))
                    .filter(item -> !(Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("re_num").toString()))
                    .reduce(0, Integer::sum);
            Integer addNum = list.stream()
                    .filter(item -> !(Boolean) item.get("isNew"))
                    .filter(item -> !(Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("add_num").toString()))
                    .reduce(0, Integer::sum);
            Map<String, Object> resultMap = new HashMap<>();
            Integer amount = newCount + updateCount + addNum + applyNum + reNum;
            EntityRecord record = crudService.queryById(ID.valueOf(directoryId));
            BigDecimal amountPrice = BigDecimal.valueOf(amount).multiply(new BigDecimal(record.getFieldValue("budget_price").toString()));
            resultMap.put("directoryName", record.getFieldValue("directory_name"));
            resultMap.put("price", record.getFieldValue("budget_price"));
            resultMap.put("amountPrice", amountPrice);
            resultMap.put("amount", amount);
            resultMap.put("newCount", newCount);
            resultMap.put("updateCount", updateCount);
            resultMap.put("reNum", reNum);
            resultMap.put("addNum", addNum);
            resultMap.put("applyNum", applyNum);
            resultList.add(resultMap);
        }
        //根据pageNo和pageSize计算出起始索引和结束索引
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, resultList.size());
        Map<String, Object> returnMap = new HashMap<>();
        returnMap.put("total", 0);
        //截取resultList
        if (CollUtil.isNotEmpty(resultList)) {
            Integer total = resultList.size();
            returnMap.put("total", total);
            resultList = resultList.subList(startIndex, endIndex);
        }
        returnMap.put("data", resultList);
        return returnMap;
    }

    @Transactional
    public Map<String, Object> getUnitSizePlan(Map<String, Object> map) {
        String unitId = map.get("unitId").toString();// 单位id
        String batchId = map.get("batchId") == "" ? null : map.get("batchId").toString();// 计划批次id
        String fund = map.get("fund") == "" ? null : map.get("fund").toString();// 经费编制
        String startDate = map.get("startDate") == "" ? null : map.get("startDate").toString();// 开始日期
        String endDate = map.get("endDate") == "" ? null : map.get("endDate").toString();// 结束日期
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String fundSql = "";
        if (fund != null) {
            fundSql = "AND user_details.c_funds_establishment = " + fund + "\n";
        }
        String batchSql = "";
        if (batchId != null) {
            batchSql = "AND details.c_planned_batch_id = '" + batchId + "'\n";
        }
        String startDateSql = "";
        if (startDate != null) {
            startDateSql = "AND user_details.c_first_release_date > '" + startDate + "'\n";
        }
        String endDateSql = "";
        if (endDate != null) {
            endDateSql = "AND user_details.c_first_release_date <'" + endDate + "'\n";
        }
        String sql = "SELECT\n" +
                "  directory.c_directory_name AS directory_name, --品种名称\n" +
                "  category.c_category_details AS category_name, --上装号型\n" +
                "  SUM(details.c_apply_num) AS apply_num,\n" +
                "  COALESCE( SUM(details.c_re_num),0) AS re_num,\n" +
                "  COALESCE(SUM(details.c_add_num),0) AS add_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "  LEFT JOIN t_clothing_size_category_info category ON details.c_category_info_up_id = category.clothing_size_category_infoid\n" +
                "  OR details.c_category_info_down_id = category.clothing_size_category_infoid\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND category.isdeleted = 0\n" +
                "  AND details.c_unit_id = '" + unitId + "'\n" +
                fundSql +
                batchSql +
                startDateSql +
                endDateSql +
                "GROUP BY\n" +
                "  directory.c_directory_name, --品种名称\n" +
                "  category.c_category_details --上装号型";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        Map<String, Map<String, Object>> dataMap = new HashMap<>();
        for (Map<String, Object> data : dataList) {
            Map<String, Object> resultMap = new HashMap<>();
            Integer amount = Integer.parseInt(data.get("apply_num").toString()) + Integer.parseInt(data.get("re_num").toString()) + Integer.parseInt(data.get("add_num").toString());
            if (ObjectUtil.isNotEmpty(data.get("category_name"))) {
                resultMap.put(data.get("category_name").toString(), amount);
            } else {
                resultMap.put("数量", amount);
            }
            if (dataMap.containsKey(data.get("directory_name").toString())) {
                dataMap.get(data.get("directory_name").toString()).putAll(resultMap);
            } else {
                Map<String, Object> categoryMap = new HashMap<>();
                categoryMap.put(data.get("category_name").toString(), amount);
                dataMap.put(data.get("directory_name").toString(), categoryMap);
            }
        }
        List<String> directoryNameList = dataList.stream().map(item -> item.get("directory_name").toString()).distinct().collect(Collectors.toList());
        for (String name : directoryNameList) {
            Map<String, Object> resultMap = dataMap.get(name);
            resultMap.put("directoryName", name);
            resultList.add(resultMap);
        }
        List<String> categoryName = dataList.stream().map(item -> item.get("category_name").toString()).distinct().collect(Collectors.toList());
        categoryName.add(0, "数量");
        //根据pageNo和pageSize计算出起始索引和结束索引
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, resultList.size());
        Map<String, Object> returnMap = new HashMap<>();
        returnMap.put("total", 0);
        //截取resultList
        if (CollUtil.isNotEmpty(resultList)) {
            Integer total = resultList.size();
            returnMap.put("total", total);
            resultList = resultList.subList(startIndex, endIndex);
        }
        returnMap.put("result", resultList);
        returnMap.put("categoryList", categoryName);
        return returnMap;
    }


    @Transactional
    public Map<String, Object> getVarietyUnitPlan(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 计划批次id
        String fund = map.get("fund") == "" ? null : map.get("fund").toString();
        String directoryId = map.get("directoryId") == "" ? null : map.get("directoryId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String fundSql = "";
        if (fund != null) {
            fundSql = "AND user_details.c_funds_establishment = " + fund + "\n";
        }
        String directorySql = "";
        if (directoryId != null) {
            directorySql = "AND details.c_category_id = '" + directoryId + "'\n";
        }
        String sql = "SELECT\n" +
                "  COALESCE(SUM(details.c_add_num),0) AS add_num, --增发数量\n" +
                "  SUM(details.c_apply_num) AS apply_num, --发放数量\n" +
                "  COALESCE(SUM(details.c_re_num),0) AS re_num,--补发数量\n" +
                "  details.c_unit_id AS unit_id,--单位id\n" +
                "  user_details.c_funds_establishment AS funds_establishment,--经费编制\n" +
                "  details.c_planned_batch_id AS batch_id,--计划批次\n" +
                "  directory.c_directory_name AS directory_name,--品种名称\n" +
                "  directory.clothing_category_directoryid AS directory_id,--品种id\n" +
                "  directory.c_budget_price AS price,--单价\n" +
                "  user_details.c_first_release_date AS first_date,--首发日期\n" +
                "  batch.c_start_date AS start_date, --批次开始日期\n" +
                "  personnel_history.c_update_type AS update_type, --变更类型\n" +
                "  personnel_history.c_update_date AS update_date --变更类型\n" +
                "FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON directory.clothing_category_directoryid = details.c_category_id\n" +
                "  LEFT JOIN t_clothing_plan_batch batch ON batch.clothing_plan_batchid = details.c_planned_batch_id\n" +
                "  LEFT JOIN t_user  ON t_user.userId = user_details.c_user_id\n" +
                "  LEFT JOIN t_clothing_personnel_history personnel_history ON personnel_history.c_update_by = t_user.userId\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND user_details.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '" + batchId + "'\n" +
                fundSql +
                directorySql +
                "GROUP BY\n" +
                "  details.c_unit_id,\n" +
                "  details.c_planned_batch_id,\n" +
                "  directory.c_directory_name,\n" +
                "  directory.c_budget_price,\n" +
                "  user_details.c_first_release_date,\n" +
                "  batch.c_start_date,\n" +
                "  directory.clothing_category_directoryid,\n" +
                "  user_details.c_funds_establishment,\n" +
                "  personnel_history.c_update_type,\n" +
                "  personnel_history.c_update_date";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        Map<String, List<Map<String, Object>>> directoryMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Map<String, Object> data : dataList) {
            String firstDate = data.get("first_date").toString();
            String startDate = data.get("start_date").toString();
            LocalDate first = LocalDate.parse(firstDate, formatter);
            LocalDate start = LocalDate.parse(startDate, formatter);
            boolean isNew = false;
            boolean isUpdate = false;
            if (first.getYear() == start.getYear() && first.isBefore(start)) {// 新警
                isNew = true;
            } else if (ObjectUtil.isNotEmpty(data.get("update_date"))) {
                String updateDate = data.get("update_date").toString();
                LocalDate update = LocalDate.parse(updateDate, formatter);
                if (data.get("update_type").equals(1) && update.getYear() == start.getYear()) {// 着装变动
                    isUpdate = true;
                }
            }
            data.put("isNew", isNew);
            data.put("isUpdate", isUpdate);
            if (directoryMap.containsKey(data.get("unit_id").toString())) {
                directoryMap.get(data.get("unit_id").toString()).add(data);
            } else {
                List<Map<String, Object>> list = new ArrayList<>();
                list.add(data);
                directoryMap.put(data.get("unit_id").toString(), list);
            }
        }
        List<String> unitIdList = dataList.stream().map(item -> item.get("unit_id").toString()).distinct().collect(Collectors.toList());
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (String unitId : unitIdList) {
            List<Map<String, Object>> list = directoryMap.get(unitId);
            // 新警数量
            Integer newAddNum = list.stream()
                    .filter(item -> (Boolean) item.get("isNew"))
                    .mapToInt(item -> Integer.parseInt(item.get("add_num").toString()))
                    .sum();
            Integer newReNum = list.stream()
                    .filter(item -> (Boolean) item.get("isNew"))
                    .mapToInt(item -> Integer.parseInt(item.get("re_num").toString()))
                    .reduce(0, Integer::sum);
            Integer newApplyNum = list.stream()
                    .filter(item -> (Boolean) item.get("isNew"))
                    .mapToInt(item -> Integer.parseInt(item.get("apply_num").toString()))
                    .reduce(0, Integer::sum);
            Integer newCount = newApplyNum + newAddNum + newReNum;
            // 着装变动人员数量
            Integer updateAddNum = list.stream()
                    .filter(item -> (Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("add_num").toString()))
                    .reduce(0, Integer::sum);
            Integer updateReNum = list.stream()
                    .filter(item -> (Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("re_num").toString()))
                    .reduce(0, Integer::sum);
            Integer updateApplyNum = list.stream()
                    .filter(item -> (Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("apply_num").toString()))
                    .reduce(0, Integer::sum);
            Integer updateCount = updateReNum + updateApplyNum + updateAddNum;
            Integer applyNum = list.stream()
                    .filter(item -> !(Boolean) item.get("isNew"))
                    .filter(item -> !(Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("apply_num").toString()))
                    .reduce(0, Integer::sum);
            Integer reNum = list.stream()
                    .filter(item -> !(Boolean) item.get("isNew"))
                    .filter(item -> !(Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("re_num").toString()))
                    .reduce(0, Integer::sum);
            Integer addNum = list.stream()
                    .filter(item -> !(Boolean) item.get("isNew"))
                    .filter(item -> !(Boolean) item.get("isUpdate"))
                    .mapToInt(item -> Integer.parseInt(item.get("add_num").toString()))
                    .reduce(0, Integer::sum);
            Map<String, Object> resultMap = new HashMap<>();
            Integer amount = newCount + updateCount + addNum + applyNum + reNum;
            EntityRecord record = crudService.queryById(ID.valueOf(unitId));
            resultMap.put("unitName", record.getFieldValue("unit_name"));
            resultMap.put("amount", amount);
            resultMap.put("newCount", newCount);
            resultMap.put("updateCount", updateCount);
            resultMap.put("reNum", reNum);
            resultMap.put("addNum", addNum);
            resultMap.put("applyNum", applyNum);
            resultList.add(resultMap);
        }
        //根据pageNo和pageSize计算出起始索引和结束索引
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, resultList.size());
        Map<String, Object> returnMap = new HashMap<>();
        returnMap.put("total", 0);
        //截取resultList
        if (CollUtil.isNotEmpty(resultList)) {
            Integer total = resultList.size();
            returnMap.put("total", total);
            resultList = resultList.subList(startIndex, endIndex);
        }
        returnMap.put("data", resultList);
        return returnMap;
    }


    @Transactional
    public Map<String, Object> getSizeUnitPlan(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 计划批次
        String directoryId = map.get("directoryId") == "" ? null : map.get("directoryId").toString();// 单位
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String directorySql = "";
        if (directoryId != null) {
            directorySql = "AND details.c_directory_id = '" + directoryId + "'\n";
        }
        String sql = "SELECT\n" +
                "  directory.c_directory_name AS directory_name, --品种名称\n" +
                "  category.c_category_details AS category_name, --上装号型\n" +
                "  t_unit.c_unit_name AS unit_name, --单位名称\n" +
                "  SUM(details.c_apply_num) AS apply_num,\n" +
                "  COALESCE( SUM(details.c_re_num),0) AS re_num,\n" +
                "  COALESCE(SUM(details.c_add_num),0) AS add_num\n" +
                "FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "  LEFT JOIN t_clothing_size_category_info category ON details.c_category_info_up_id = category.clothing_size_category_infoid\n" +
                "  OR details.c_category_info_down_id = category.clothing_size_category_infoid\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_unit ON details.c_unit_id = t_unit.unitid\n" +
                "WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND category.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '" + batchId + "'\n" +
                directorySql +
                "GROUP BY\n" +
                "  directory.c_directory_name, --品种名称\n" +
                "  t_unit.c_unit_name, --单位名称\n" +
                "  category.c_category_details --上装号型";
        List<Map<String, Object>> dataList = crudService.queryListBySql(sql);
        List<Map<String, Object>> resultList = new ArrayList<>();
        Map<String, Map<String, Object>> dataMap = new HashMap<>();
        for (Map<String, Object> data : dataList) {
            Map<String, Object> resultMap = new HashMap<>();
            Integer amount = Integer.parseInt(data.get("apply_num").toString()) + Integer.parseInt(data.get("re_num").toString()) + Integer.parseInt(data.get("add_num").toString());
            if (ObjectUtil.isNotEmpty(data.get("category_name"))) {
                resultMap.put(data.get("category_name").toString(), amount);
            } else {
                resultMap.put("数量", amount);
            }
            if (dataMap.containsKey(data.get("unit_name").toString())) {
                dataMap.get(data.get("unit_name").toString()).putAll(resultMap);
            } else {
                Map<String, Object> categoryMap = new HashMap<>();
                categoryMap.put(data.get("category_name").toString(), amount);
                dataMap.put(data.get("unit_name").toString(), categoryMap);
            }
        }
        List<String> unitNameList = dataList.stream().map(item -> item.get("unit_name").toString()).distinct().collect(Collectors.toList());
        for (String name : unitNameList) {
            Map<String, Object> resultMap = dataMap.get(name);
            resultMap.put("unitName", name);
            resultList.add(resultMap);
        }
        List<String> categoryName = dataList.stream().map(item -> item.get("category_name").toString()).filter(item -> item != "").distinct().collect(Collectors.toList());
        categoryName.add(0, "数量");
        //根据pageNo和pageSize计算出起始索引和结束索引
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, resultList.size());
        Map<String, Object> returnMap = new HashMap<>();
        returnMap.put("total", 0);
        //截取resultList
        if (CollUtil.isNotEmpty(resultList) && endIndex > startIndex) {
            Integer total = resultList.size();
            returnMap.put("total", total);
            resultList = resultList.subList(startIndex, endIndex);
        }
        returnMap.put("result", resultList);
        returnMap.put("categoryList", categoryName);
        return returnMap;
    }

    @Transactional
    public Map<String, Object> getSignForReceipt(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();
        String unitId = map.get("unitId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String directoryId = map.get("directoryId") == "" ? null : map.get("directoryId").toString();

        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                "  t_unit.c_unit_name AS unit_name, --单位名称\n" +
                "  user_details.c_user_name AS user_name, --姓名\n" +
                "  user_details.c_clothing_classification AS clothing_classification, --着装分类\n" +
                "  user_details.c_first_release_date AS first_date, --首发日期\n" +
                "  directory.c_directory_name AS directory_name, --品种名称\n" +
                "  details.c_apply_num AS apply_num,\n" +
                "  details.c_re_num AS re_num,\n" +
                "  details.c_add_num AS add_num,\n" +
                "  category.c_category_details AS category_details" +
                "  FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "  LEFT JOIN t_clothing_size_category_info category ON details.c_category_info_up_id = category.clothing_size_category_infoid\n" +
                "  OR details.c_category_info_down_id = category.clothing_size_category_infoid\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_unit ON details.c_unit_id = t_unit.unitid\n" +
                "  WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND category.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND category.isdeleted = 0\n" +
                "  AND t_unit.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '" + batchId + "'\n" +
                "  AND details.c_unit_id = '" + unitId + "'\n");
        if (directoryId != null) {
            baseSQL.append("AND details.c_category_id = '").append(directoryId).append("'");
        }
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") as data";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        Map<Integer, String> classificationOptions = getOption("User_details", "clothing_classification");
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> data : dataMaps) {
            data.put("clothingClassification", classificationOptions.get(Integer.parseInt(data.get("clothing_classification").toString())));
            resultList.add(data);
        }
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", resultList);
            resultMap.put("total", 20);
            return resultMap;
        }
        Long count = (Long) countMap.get("count");
        resultMap.put("data", resultList);
        resultMap.put("total", count);
        return resultMap;
    }

    public Map<Integer, String> getOption(String entityName, String fieldName) {
        List<OptionModel> optionModelList = optionManagerService.getOptionList(entityName, fieldName);
        Map<Integer, String> optionMap = new HashMap<>();
        for (OptionModel optionModel : optionModelList) {
            optionMap.put(optionModel.getValue(), optionModel.getLabel());
        }
        return optionMap;
    }

    @Transactional
    public Map<String, Object> getMaterials(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();// 批次
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                " directory.clothing_category_directoryid AS directory_id,\n" +
                " directory.c_directory_name AS directory_name,\n" +
                " directory.c_budget_price AS price," +
                " directory.c_unit AS unit,\n" +
                " SUM(details.c_add_num) AS add_num,\n" +
                " SUM(details.c_re_num) AS re_num,\n" +
                " SUM(details.c_apply_num) AS apply_num,\n" +
                " directory.c_material_desc AS material_desc\n" +
                " FROM\n" +
                " t_clothing_distribution_details details\n" +
                " LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                " WHERE\n" +
                " details.isdeleted = 0\n" +
                " AND directory.isdeleted = 0\n" +
                " AND details.c_planned_batch_id = '" + batchId + "'\n" +
                " GROUP BY\n" +
                " directory.clothing_category_directoryid,\n" +
                " directory.c_directory_name,\n" +
                " directory.c_budget_price,\n" +
                " directory.c_material_desc,\n" +
                " directory.c_unit");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") as a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> data : dataMaps) {
            Map<String, Object> resultMap = new HashMap<>();
            Integer amount = (ObjectUtil.isNotEmpty(data.get("re_num"))?Integer.parseInt(data.get("re_num").toString()):0) +
                    (ObjectUtil.isNotEmpty(data.get("add_num"))?Integer.parseInt(data.get("add_num").toString()):0) +
                    (ObjectUtil.isNotEmpty(data.get("apply_num"))?Integer.parseInt(data.get("apply_num").toString()):0);
            BigDecimal amountPrice = BigDecimal.valueOf(amount).multiply(new BigDecimal(data.get("price").toString()));
            resultMap.put("directoryName", data.get("directory_name"));
            resultMap.put("amount", amount);
            resultMap.put("amountPrice", amountPrice);
            resultMap.put("unit", data.get("unit"));
            resultMap.put("material", data.get("material_desc"));
            resultList.add(resultMap);
        }
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", resultList);
            resultMap.put("total", 0);
            return resultMap;
        }
        resultMap.put("data", resultList);
        Long count = (Long) countMap.get("count");
        resultMap.put("total",count);
        return resultMap;
    }


    @Transactional
    public Map<String, Object> getFundsPlan(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                " t_unit.c_unit_name AS unit_name,\n" +
                " SUM(directory.c_budget_price) AS budget_price,\n" +
                " SUM(directory.c_apply_price) AS apply_price,\n" +
                " SUM(directory.c_purchase_price) AS purchase_price" +
                " FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "  LEFT JOIN t_unit ON details.c_unit_id = t_unit.unitid\n" +
                "  WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND t_unit.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '" + batchId + "'\n" +
                "  GROUP BY\n" +
                "  t_unit.c_unit_name");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") as a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", dataMaps);
            resultMap.put("total", 0);
            return resultMap;
        }
        resultMap.put("data", dataMaps);
        Long count = (Long) countMap.get("count");
        resultMap.put("total",count);
        return resultMap;
    }

    @Transactional
    public Map<String, Object> getUnitAnnual(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();
        String unitId = map.get("unitId") == "" ? null : map.get("unitId").toString();
        String clothingClassification = map.get("clothingClassification") == "" ? null : map.get("clothingClassification").toString();
        String fund = map.get("fund") == "" ? null : map.get("fund").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        String unitSql = "";
        String clothingClassificationSql = "";
        String fundSql = "";
        if (unitId != null) {
            unitSql = "and details.c_unit_id = '" + unitId + "'\n";
        }
        if (clothingClassification != null) {
            clothingClassificationSql = "and user_details.c_clothing_classification = " + clothingClassification + "\n";
        }

        if (fund != null) {
            fundSql = "AND user_details.c_funds_establishment = " + fund + "\n";
        }
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                "  directory.c_directory_name AS directory_name,\n" +
                "  directory.c_budget_price as budget_price,\n" +
                "  COUNT(details.c_personal_id) as personal_num,\n" +
                "  SUM(details.c_apply_num) AS apply_num,\n" +
                "  COALESCE( SUM(details.c_add_num),0) AS add_num,\n" +
                "  COALESCE( SUM(details.c_re_num),0) AS re_num" +
                "  FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON details.c_category_id = directory.clothing_category_directoryid\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_unit ON details.c_unit_id = t_unit.unitid\n" +
                "  WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND directory.isdeleted = 0\n" +
                "  AND t_unit.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '" + batchId + "'\n" +
                clothingClassificationSql +
                fundSql +
                unitSql +
                "GROUP BY\n" +
                "  directory.c_directory_name ,\n" +
                "  directory.c_budget_price");
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL +") as a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";
        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> data : dataMaps) {
            Integer amount = Integer.parseInt(data.get("apply_num").toString()) +
                    Integer.parseInt(data.get("add_num").toString()) +
                    Integer.parseInt(data.get("re_num").toString());
            BigDecimal amountPrice = BigDecimal.valueOf(amount).multiply(new BigDecimal(data.get("budget_price").toString()));
            data.put("amount", amount);
            data.put("amountPrice", amountPrice);
            resultList.add(data);
        }
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", resultList);
            resultMap.put("total", 0);
            return resultMap;
        }
        resultMap.put("data", resultList);
        Long count = (Long) countMap.get("count");
        resultMap.put("total",count);
        return resultMap;
    }
    @Transactional
    public Map<String, Object> getUserReduce(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();
        String unitId = map.get("unitId").toString();
        Integer pageSize = (Integer) map.get("pageSize");
        Integer pageNum = (Integer) map.get("pageNo");
        // 基础SQL部分
        StringBuilder baseSQL = new StringBuilder("SELECT\n" +
                "  unit.c_unit_name AS unit_name,\n" +
                "  unit.unitid,\n" +
                "  user_details.c_user_name AS user_name,\n" +
                "  user_details.c_gender AS gender,\n" +
                "  user_details.c_identity_card AS card,\n" +
                "  personnel_transfer.c_transfer_sub_type" +
                "  FROM\n" +
                "  t_clothing_distribution_details details\n" +
                "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_user_details user_details ON clothing_user.c_user_detail = user_details.user_detailsid\n" +
                "  LEFT JOIN t_clothing_personnel_transfer personnel_transfer ON personnel_transfer.c_personnel_id = clothing_user.clothing_userid\n" +
                "  LEFT JOIN t_unit unit ON unit.unitid = details.c_unit_id\n" +
                "  WHERE\n" +
                "  details.isdeleted = 0\n" +
                "  AND clothing_user.isdeleted = 0\n" +
                "  AND user_details.isdeleted = 0\n" +
                "  AND personnel_transfer.isdeleted = 0\n" +
                "  AND unit.isdeleted = 0\n" +
                "  AND details.c_planned_batch_id = '"+batchId +"'\n" +
                "  AND details.c_unit_id = '"+unitId +"'\n");
        if (map.get("startDate") != "" && map.get("endDate") != ""){
            baseSQL.append("AND personnel_transfer.c_transfer_out_date < '").append(map.get("endDate").toString()).append("'\n").append("  AND personnel_transfer.c_transfer_out_date > '").append(map.get("startDate").toString()).append("'");
        }
        String countSQL = "SELECT COUNT(1) FROM (" + baseSQL + ") as a";
        String sql = baseSQL + " LIMIT %d OFFSET %d";

        Map<String, Object> countMap = crudService.queryMapBySql(countSQL);//总条数
        List<Map<String, Object>> dataMaps = crudService.queryListBySql(String.format(sql, pageSize, (pageNum - 1) * pageSize));
        Map<String, Object> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(countMap)){
            resultMap.put("data", dataMaps);
            resultMap.put("total", 0);
            return resultMap;
        }
        resultMap.put("data", dataMaps);
        Long count = (Long) countMap.get("count");
        resultMap.put("total",count);
        return resultMap;
    }
    /**
     * 查询没有被添加到被装人员中的用户详情
     * @return
     */
    public List<String> queryUserDetailsExclusionClothing(){
        List<Map<String, Object>> mapList = crudService.queryListBySql(ClothingPlanSql.queryUserDetailsExclusionClothingSql());
        return mapList.stream().map(item->(String)item.get("user_detailsid"))
                .collect(Collectors.toList());
    }

    /**
     * 查询个人订单
     * @param batchId
     * @param status
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String,Object> queryIndividualOrders(String batchId,Integer status,Integer pageNo,Integer pageSize){
        ID callerID = callerContext.getCallerID();
        String filter=String.format("user_id = '%s'",callerID.getId());
        //查询判断当前用户是民警还是辅警
        EntityRecord clothingUserRecord = crudService.queryOneRecord("Clothing_user", filter, null, null, "clothing_userId");
        EntityRecord auxiliaryRecord = crudService.queryOneRecord("Clothing_auxiliary", filter, null, null, "clothing_auxiliaryId");
        Integer policeType;
        String clothingUserId;
        if (clothingUserRecord!=null){
            clothingUserId=clothingUserRecord.id().getId();
            policeType=1;
        }else if(auxiliaryRecord!=null){
            clothingUserId=auxiliaryRecord.id().getId();
            policeType=2;
        }else{
            return null;
        }
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(ClothingPlanSql.
                queryIndividualOrdersSql(policeType, status ,clothingUserId, batchId, pageNo, pageSize));
        Map<String,Object> resultMap=crudService.queryMapBySql(ClothingPlanSql
                .queryIndividualOrdersCountSql(policeType,status, clothingUserId, batchId));
        resultMap.put("resultListMap",resultListMap);
        return resultMap;
    }


}
