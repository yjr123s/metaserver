package cn.granitech.util.person;

import cn.granitech.business.service.CrudService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.RedisUtil;
import cn.granitech.util.SpringHelper;
import cn.granitech.util.constant.CompareOperator;
import cn.granitech.util.person.entity.ComplyWithDataVO;
import cn.granitech.util.person.entity.EarlyWarningInformation;
import cn.granitech.util.person.entity.WarningRule;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.NotificationTypeEnum;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.pojo.FormQueryResult;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 预警助手
 */
@Component
public class EarlyWarningHelper {
    private final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private CrudService crudService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CallerContext callerContext;

    public static final String WARNING_PERSON="warningPerson";
    public static final String WARNING_UNIT="warningUnit";
    public static final String WARNING_LEVEL="warning_level";
    public static final String PRIMARY_KEY="primary_key";

    /**
     * 新增预警消息
     * @param earlyWarningInformation
     */
    @Transactional
    public void addEarlyWarningMessage(EarlyWarningInformation earlyWarningInformation){
        ID unitId = earlyWarningInformation.getUnitId();
        List<ID> persions = earlyWarningInformation.getPersions();
        //存储预警记录
        EntityRecord warningManagementRecord = crudService.newRecord("Warning_management");
        warningManagementRecord.setFieldValue("warning_level", earlyWarningInformation.getWarningLevel());//预警级别
        warningManagementRecord.setFieldValue("early_warning_status",2);//预警状态
        warningManagementRecord.setFieldValue("persion",persions);//负责人
        warningManagementRecord.setFieldValue("whether_to_pop_up",earlyWarningInformation.getWhetherToPopUp());//是否弹窗
        warningManagementRecord.setFieldValue("pop_up_title",earlyWarningInformation.getPopUpTitle());//弹窗标题
        warningManagementRecord.setFieldValue("pop_up_content",earlyWarningInformation.getPopUpContent());//弹窗内容
        warningManagementRecord.setFieldValue("early_warning_module",earlyWarningInformation.getEarlyWarningModule());//模块名称
        warningManagementRecord.setFieldValue("warning_color",earlyWarningInformation.getWarningColor());//预警颜色
        if (unitId!=null){
            warningManagementRecord.setFieldValue("unit",unitId);//预警单位
        }
        FormQueryResult warningManagement = crudService.saveRecord("Warning_management", null, warningManagementRecord);
        ID warningManagementID = warningManagement.getFormData().id();
        //存储消息
        for (ID persionID: persions) {
            HashMap<String, Object> dataMap = new HashMap<>();
            dataMap.put("toUser", persionID);//接收人
            dataMap.put("unit" ,earlyWarningInformation.getUnitId());//负责单位
            dataMap.put("relatedRecord", earlyWarningInformation.getRelatedNews());//相关消息ID
            dataMap.put("type", NotificationTypeEnum.TODO_MSG.getType());//类型
            dataMap.put("message", earlyWarningInformation.getPopUpContent());
            dataMap.put("unread", true);//是否未读
            dataMap.put("fromUser", callerContext.getCallerId());
            dataMap.put("warning_level", earlyWarningInformation.getWarningLevel());//预警级别
            dataMap.put("early_warning_management", warningManagementID);//预警管理ID
            dataMap.put("warning_color", earlyWarningInformation.getWarningColor());//预警颜色
            dataMap.put("whether_to_pop_up",earlyWarningInformation.getWhetherToPopUp());//是否弹窗
            dataMap.put("whether_to_process", false);//是否处理
            dataMap.put("pop_up_title", earlyWarningInformation.getPopUpTitle());//弹窗标题
            dataMap.put("early_warning_module", earlyWarningInformation.getEarlyWarningModule());//模块名称
            crudService.saveOrUpdateRecord(SystemEntities.Notification, null, dataMap);
            //清除接收人的消息数量缓存
            redisUtil.remove(RedisKeyEnum.NOTIFICATION_COUNT.getKey(persionID.getId()));
        }



    }

    /**
     * 数据ID
     * @param relatedNews
     * 修改预警状态
     */
    @Transactional
    public void updateEarlyWarningMessage(ID relatedNews){
        //修改消息表状态
        String filter=String.format("relatedRecord = '%s' and whether_to_process=0", relatedNews.getId());
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.Notification, filter, null, null, null, null);
        if (!CollectionUtils.isEmpty(entityRecords)){
            entityRecords.forEach(entityRecord -> {
                entityRecord.setFieldValue("whether_to_process",true);
                entityRecord.setFieldValue("unread",true);
                crudService.updateRecord(entityRecord);
            });
            //修改预警表状态
            ID earlyWarningManagement = entityRecords.get(0).getFieldValue("early_warning_management");
            EntityRecord entityRecord = crudService.queryById(earlyWarningManagement, null);
            entityRecord.setFieldValue("early_warning_status",1);
            crudService.updateRecord(entityRecord);
        }
    }
    /**
     * 根据所属预警类型查询定义好的预警规则
     */
    public WarningRule getEarlyWarningRule(Integer affiliationWarning) {
        // 查询预警规则配置
        Map<String, Object> resultMap = crudService.queryMapBySql(queryEarlyWarningRulesSql(affiliationWarning));
        if (CollectionUtils.isEmpty(resultMap)) return null;

        // 构建基础信息
        String cWarningTitle = String.valueOf(resultMap.get("c_warning_title"));
        String warningMessageDefinitionId = String.valueOf(resultMap.get("warning_message_definitionid"));
        WarningRule warningRule = new WarningRule();
        warningRule.setWarningTitle(cWarningTitle);
        warningRule.setWarningMessageDefinitionId(warningMessageDefinitionId);
        // 处理预警等级与规则
        List<WarningRule.WarningLevel> warningLevels = new ArrayList<>();

        String levelsJson = String.valueOf(resultMap.get("levels"));
        JSONArray levelsArray = JSON.parseArray(levelsJson);

        if (!CollectionUtils.isEmpty(levelsArray)) {
            for (Object levelObj : levelsArray) {
                JSONObject levelJsonObject = (JSONObject) levelObj;

                WarningRule.WarningLevel warningLevel = new WarningRule.WarningLevel();

                // 设置预警等级和条件
                Integer cConditions = DataProcessingUtil.parseInteger(levelJsonObject.get("c_conditions"));
                Integer cWarningLevel = DataProcessingUtil.parseInteger(levelJsonObject.get("c_warning_level"));
                String cWarningContent = String.valueOf(levelJsonObject.get("c_warning_content"));
                Integer cWhetherToPopUp = DataProcessingUtil.parseInteger(levelJsonObject.get("c_whether_to_pop_up"));
                warningLevel.setLevel(cWarningLevel);
                warningLevel.setConditions(cConditions);
                warningLevel.setWarningContent(cWarningContent);
                warningLevel.setWhetherToPopUp(cWhetherToPopUp==1);
                // 解析该等级下的所有规则
                JSONArray rulesArray = levelJsonObject.getJSONArray("rules");
                List<WarningRule.WarningLevel.WarningRules> warningRulesList = new ArrayList<>();

                if (!CollectionUtils.isEmpty(rulesArray)) {
                    for (Object ruleObj : rulesArray) {
                        JSONObject ruleJson = (JSONObject) ruleObj;

                        Integer cRuleType = DataProcessingUtil.parseInteger(ruleJson.get("c_rule_type"));
                        String cRulesValue = String.valueOf(ruleJson.get("c_rules_value"));
                        String cOperator = String.valueOf(ruleJson.get("c_operator"));

                        WarningRule.WarningLevel.WarningRules warningRules = new WarningRule.WarningLevel.WarningRules();
                        warningRules.setRulesType(cRuleType);
                        warningRules.setRulesValue(cRulesValue);
                        warningRules.setOperator(cOperator);

                        warningRulesList.add(warningRules);
                    }
                }

                // 设置规则到等级对象
                warningLevel.setWarningRules(warningRulesList);
                warningLevels.add(warningLevel); // 添加等级到列表
            }
        }
        // 将等级列表设置到预警规则中
        warningRule.setWarningLevels(warningLevels);
        //查询预警发送人员
        String filter=String.format("entityName = 'Warning_message_definition' and fieldName = 'warning_person' " +
                " and objectId = '%s' ", warningMessageDefinitionId);
        List<EntityRecord> entityRecords = crudService.queryListRecord(SystemEntities.ReferenceListMap, filter, null, null, null, "toId");
        System.out.println(entityRecords);
        List<ID> toIds = entityRecords.stream().map(item -> (ID) item.getFieldValue("toId"))
                .collect(Collectors.toList());
        warningRule.setWarningPerson(toIds);
        return warningRule;
    }

    /**
     * 获取sql
     * @param conditions
     * @param fieldMap 字段map 键为字段 值为规则类型
     * @param warningRules
     * @return
     */
    private String getRulesSql(Integer conditions, Map<String, Integer> fieldMap, List<WarningRule.WarningLevel.WarningRules> warningRules) {
        if (warningRules == null || warningRules.isEmpty()) {
            return null; // 或者抛出异常，表示没有规则无法生成SQL
        }
        StringBuilder sqlBuilder = new StringBuilder();
        for (WarningRule.WarningLevel.WarningRules rule : warningRules) {
            Integer rulesType = rule.getRulesType(); // 规则类型
            String rulesValue = rule.getRulesValue(); // 规则值
            Integer operator = DataProcessingUtil.parseInteger(rule.getOperator()); // 运算符

            for (Map.Entry<String, Integer> entry : fieldMap.entrySet()) {
                String fieldName = entry.getKey(); // 字段名
                Integer fieldType = entry.getValue(); // 字段规则类型

                // 检查字段规则类型是否匹配当前规则类型
                if (fieldType.equals(rulesType)) {
                    // 根据规则类型构造不同的SQL片段
                    String conditionPart = "";
                    switch (rulesType) {
                        case 1: // 日期类型
                            Integer days = DataProcessingUtil.parseInteger(rulesValue);
                            conditionPart = handlerDateRules(fieldName, days, operator);
                            break;
                        case 2: // 数量
                            Integer rulesIntegerValue = DataProcessingUtil.parseInteger(rulesValue);
                            conditionPart = handlerNumberRules(fieldName, rulesIntegerValue, operator);
                            break;
                        case 3: // 浮点
                            BigDecimal rulesBigDecimalValue = DataProcessingUtil.stringToBigDecimal(rulesValue);
                            conditionPart = handlerNumberRules(fieldName, rulesBigDecimalValue, operator);
                            break;
                        default:
                            throw new RuntimeException("未知规则类型" + rulesType);
                    }
                    sqlBuilder.append(conditionPart);
                    if (StringUtils.isNotBlank(conditionPart) && fieldMap.size()>1) {
                        sqlBuilder.append(conditions == 1 ? " OR " : " AND ");
                    }
                    break;
                }
            }
        }
        if (StringUtils.isNotBlank(sqlBuilder.toString())){
            return "(" + sqlBuilder.toString() + ")";
        }
        return null;
    }
    //查询符合所有预警规则的数据
    public ComplyWithDataVO queryComplyWithData(WarningRule warningRule,Map<String, Integer> fieldMap
                                                        ,String tableName,String primaryKey,String filter,
                                                String selectField){
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("WITH rules AS (\n");
        //定义map存储等级对应的规则数据
        Map<String,WarningRule.WarningLevel> levelMap=new HashMap<>();
        boolean first = true;
        for (WarningRule.WarningLevel level : warningRule.getWarningLevels()) {
            // 获取规则SQL条件
            String condition = getRulesSql(level.getConditions(), fieldMap, level.getWarningRules());

            if (StringUtils.isNotBlank(condition)) { // 确保条件不为空
                if (!first) {
                    sqlBuilder.append("UNION ALL\n");
                }
                String finalLevel="level"+level.getLevel();
                // 拼接单个等级的查询
                sqlBuilder
                        .append(" SELECT '")
                        .append(finalLevel)  // 假设 getLevel() 返回预警等级标识符
                        .append("' AS "+WARNING_LEVEL+",  "+primaryKey+" AS  "+PRIMARY_KEY+"\n");
                if (StringUtils.isNotBlank(selectField)) {
                    sqlBuilder.append(",").append(selectField).append("\n");
                }
                sqlBuilder.append(" FROM ").append(tableName).append(" ")
                        .append(" WHERE ").append(" isdeleted = 0 ");
                //判断是否定义了规则
                if (StringUtils.isNotBlank(condition)){
                    sqlBuilder.append(" AND ").append(condition).append("\n");
                }
                //判断是否有自定义sql
                if (StringUtils.isNotBlank(filter)){
                    sqlBuilder.append(" AND ").append(filter).append("\n");
                }
                first = false;
                levelMap.put(finalLevel,level);
            }
        }

        sqlBuilder.append(")\nSELECT * FROM rules ORDER BY warning_level;");
        //查询
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(sqlBuilder.toString());
        ComplyWithDataVO complyWithDataVO=new ComplyWithDataVO();
        complyWithDataVO.setWithData(resultListMap);
        complyWithDataVO.setLevelMap(levelMap);
        return complyWithDataVO;
    }
    //发送预警方法
    public void sendEarlyWarning(WarningRule warningRule,ComplyWithDataVO complyWithDataVO,String moduleName){
        List<Map<String, Object>> warningData = complyWithDataVO.getWithData();
        Map<String, WarningRule.WarningLevel> levelMap = complyWithDataVO.getLevelMap();
        if (CollectionUtils.isEmpty(warningData)) {
            //没有符合预警条件的数据
            return;
        }
        String warningTitle = warningRule.getWarningTitle();//预警标题
        List<ID> warningPerson = warningRule.getWarningPerson();//预警负责人
        for (Map<String, Object> resultMap : warningData) {
            List<ID> newWarningPerson=new ArrayList<>();
            if (!CollectionUtils.isEmpty(warningPerson)) {
                newWarningPerson.addAll(warningPerson);
            }
            Object dateWarningPerson = resultMap.get(WARNING_PERSON);//预警负责人
            Object dateWarningUnit = resultMap.get(WARNING_UNIT);//预警负责单位
            //判断是否自定义了预警负责人
            if (!ObjectUtils.isEmpty(dateWarningPerson)){
                List<ID> person = (List<ID>) dateWarningPerson;
                newWarningPerson.addAll(person);
            }

            String warningLevel = String.valueOf(resultMap.get(WARNING_LEVEL));//预警等级
            WarningRule.WarningLevel resultWarningLevel = levelMap.get(warningLevel);
            //封装预警消息
            EarlyWarningInformation earlyWarningInformation=new EarlyWarningInformation();
            earlyWarningInformation.setEarlyWarningModule(moduleName);//模块
            earlyWarningInformation.setWarningLevel(resultWarningLevel.getLevel());//预警级别
            earlyWarningInformation.setPersions(newWarningPerson);//负责人员
            earlyWarningInformation.setWhetherToPopUp(resultWarningLevel.getWhetherToPopUp());//是否弹窗
            earlyWarningInformation.setPopUpContent(resultWarningLevel.getWarningContent());//消息内容
            earlyWarningInformation.setPopUpTitle(warningTitle);//预警标题
            earlyWarningInformation.setRelatedNews(ID.valueOf(resultMap.get(PRIMARY_KEY)));//数据Id
            if (!ObjectUtils.isEmpty(dateWarningUnit)){
                ID unit=(ID)dateWarningUnit;
                earlyWarningInformation.setUnitId(unit);
            }
            //保存预警信息
            addEarlyWarningMessage(earlyWarningInformation);
        }
    }


    /**
     * 处理数量规则
     * @param fieldName
     * @param rulesIntegerValue
     * @param operator
     * @return
     */
    private String handlerNumberRules(String fieldName, Number rulesIntegerValue, Integer operator) {
        return String.format("%s %s %d", fieldName, CompareOperator.fromCode(operator).getSymbol(), rulesIntegerValue);
    }

    /**
     * 处理日期规则
     * @param operator
     * @return
     */
    private String handlerDateRules(String fieldName,Integer day,Integer operator){
        if (Objects.equals(CompareOperator.GREATER_THAN.getCode(), operator)){
            return fieldName+"::date = CURRENT_DATE + INTERVAL '"+day+" days'";
        }else if (Objects.equals(CompareOperator.LESS_THAN.getCode(), operator)){
            return fieldName+"::date = CURRENT_DATE - INTERVAL '"+day+" days'";
        } else if (Objects.equals(CompareOperator.EQUAL_TO.getCode(), operator)) {
            if (day==0){//当天
                return fieldName+"::date = CURRENT_DATE";
            }else{
                LocalDate currentDate = LocalDate.now();
                LocalDate targetDate = currentDate.withDayOfMonth(1).plusDays(day - 1);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                return fieldName + " = '" + targetDate.format(formatter) + "'";
            }
        }
        return null;
    }

    /**
     * 查询预警规则sql
     * @param affiliationWarning
     * @return
     */
    private String queryEarlyWarningRulesSql(Integer affiliationWarning){
        return String.format("SELECT\n" +
                "    def.warning_message_definitionid,\n" +
                "    def.c_warning_title,\n" +
                "    def.c_affiliation_warning,\n" +
                "    def.c_whether_to_enable,\n" +
                "    \n" +
                "    jsonb_agg(\n" +
                "        DISTINCT jsonb_build_object(\n" +
                "            'warning_level_rulesid', level_rules.warning_level_rulesid,\n" +
                "            'c_warning_level', level_rules.c_warning_level,\n" +
                "            'c_conditions', level_rules.c_conditions,\n" +
                "            'c_warning_content', level_rules.c_warning_content,\n" +
                "            'c_whether_to_pop_up', level_rules.c_whether_to_pop_up,\n" +
                "            'rules', (\n" +
                "                SELECT jsonb_agg(\n" +
                "                    jsonb_build_object(\n" +
                "                        'c_rule_type', rule.c_rule_type,\n" +
                "                        'c_rules_value', rule.c_rules_value,\n" +
                "                        'c_operator', rule.c_operator\n" +
                "                    )\n" +
                "                )\n" +
                "                FROM t_warning_rule rule\n" +
                "                WHERE rule.mdwarning_level_rulesid = level_rules.warning_level_rulesid\n" +
                "\t\t\t\t\t\t\t\tand rule.isdeleted=0\n" +
                "            )\n" +
                "        )\n" +
                "    ) FILTER (WHERE level_rules.warning_level_rulesid IS NOT NULL) AS levels\n" +
                "FROM\n" +
                "    t_warning_message_definition def\n" +
                "LEFT JOIN\n" +
                "    t_warning_level_rules level_rules\n" +
                "    ON level_rules.c_warning_message = def.warning_message_definitionid\n" +
                "    AND level_rules.isdeleted = 0\n" +
                "WHERE\n" +
                "    def.c_affiliation_warning = %d\n" +
                "    AND def.c_whether_to_enable = 1\n" +
                "\t\tand def.isdeleted=0\n" +
                "GROUP BY\n" +
                "    def.warning_message_definitionid,\n" +
                "    def.c_warning_title,\n" +
                "    def.c_affiliation_warning,\n" +
                "    def.c_whether_to_enable;",affiliationWarning);
    }


}
