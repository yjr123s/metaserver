package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.ClothingBudgetSql;
import cn.granitech.web.constant.ClothingPlanSql;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.websocket.WebSocketHandlerMessage;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.stringtemplate.v4.ST;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 被装预算业务处理
 */
@Service
public class TransferredToTheBudgetService extends BaseService {
    @Resource
    private CrudService crudService;
    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    CallerContext callerContext;

    @Resource
    private ClothingPlanService clothingPlanService;


    //查询所有预算批次
    public Map<String, Object> queryBudgetBatch(Boolean isStartDateBetweenEndDate) {
        String filter=null;
        if (isStartDateBetweenEndDate){//只查询当前时间在开始时间和结束时间范围内的批次
            LocalDate now=LocalDate.now();
            filter=String.format("start_date <= '%s' AND end_date >= '%s'", now,now);
        }
        Map<String, Object> resultMap = new HashMap<>();
        List<EntityRecord> realApplicationForOccupancy = crudService.queryListRecord(
                "Clothing_budget_batch",
                filter,
                null, null, null, "clothing_budget_batchId", "batch_name"
        );
        resultMap.put("resultData", realApplicationForOccupancy);
        return resultMap;
    }

    //查询指定单位下的着装和气候 首发年份
    public Map<String, Object> queryDressAndClimateAndDate(String unitId) {
        Map<String, Object> resultMap = new HashMap<>();
        List<Map<String, Object>> firstReleaseDateResult = new ArrayList<>();
        // 查询最早的首发日期
        Map<String, Object> minDataMap = crudService.queryMapBySql(ClothingBudgetSql.queryFirstReleaseDateSql(unitId));
        if (CollectionUtil.isNotEmpty(minDataMap)) {
            LocalDate releaseYear = DataProcessingUtil.conversionLocalDate(minDataMap.get("release_year"));
            if (releaseYear != null) {
                resultMap.put("minDate", releaseYear);
                Integer minYear = releaseYear.getYear();
                // 获取当前年份
                int currentYear = LocalDate.now().getYear();
                // 计算从最早首发日期到当前年份的所有年份
                if (minYear != null && minYear > 0 && minYear <= currentYear) {
                    for (int year = minYear; year <= currentYear; year++) {
                        Map<String, Object> yearMap = new HashMap<>();
                        yearMap.put("release_year", year);
                        // 可以根据需要添加其他字段
                        firstReleaseDateResult.add(yearMap);
                    }
                }
            }
        }
        EntityRecord entityRecord = crudService.queryById(ID.valueOf(unitId), "climate_type");
        // 将结果封装到返回的 Map 中
        resultMap.put("unitMap", entityRecord);
        resultMap.put("firstReleaseDateResult", firstReleaseDateResult);


        return resultMap;
    }

    //查询所有 被装号型分类
    public List<EntityRecord> queryAllClothingSize() {
        List<EntityRecord> realApplicationForOccupancy = crudService.queryListRecord(
                "Clothing_size_category",
                null,
                null, null, null, "clothing_size_categoryId", "category_name"

        );
        return realApplicationForOccupancy;
    }

    //通过被装好型分类id查询品类
    public List<EntityRecord> queryCategoryBySizeTypeById(String sizeTypeId) {
        List<EntityRecord> realApplicationForOccupancy = crudService.queryListRecord(
                "Clothing_category_directory",
                String.format(" category_type_id = '%s' ", sizeTypeId),
                null, null, null, "clothing_category_directoryId", "directory_name"

        );
        return realApplicationForOccupancy;
    }

    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy");





    //通用计算年度预算方法
    public List<Map<String, Object>> calculateTheAnnualBudget(String unitId, List<Map<String, Object>> budgetStandardResult, boolean isSupplyStandard) {
        // 获取当前年份
        LocalDate nowDate = LocalDate.now();
        // 查询需要计算的总人数
        List<Map<String, Object>> sumClothingPeopleResult = crudService.queryListBySql(
                ClothingBudgetSql.querySumClothingPeopleSql(unitId)
        );
        List<Map<String, Object>> preTreatmentData = new ArrayList<>();
        for (Map<String, Object> sumClothingPeople : sumClothingPeopleResult) {
            LocalDate releaseYear = DataProcessingUtil.conversionLocalDate(sumClothingPeople.get("release_year"));//首发年份
            Integer isHighPolice = (Integer) sumClothingPeople.get("c_is_high_police");//是否是高警
            Integer gender = (Integer) sumClothingPeople.get("c_gender");//性别
            Long totalLong = (Long) sumClothingPeople.get("total");//总数
            Integer total = totalLong.intValue();
            Integer clothingCategory = (Integer) sumClothingPeople.get("c_clothing_classification");//着装
            Optional<Map<String, Object>> optionalMap = budgetStandardResult.stream()
                    .filter(map -> clothingCategory.equals(map.get("c_clothing_category")))
                    .findFirst();
            // 如果找到了对应的预算标准
            if (optionalMap.isPresent()) {
                Map<String, Object> budgetMap = optionalMap.get();
                Integer cCycleYears = (Integer) budgetMap.get("c_cycle_years");//周期月
                Integer cFirstDelayYears = (Integer) budgetMap.get("c_first_delay_years");//首发延迟（月）
                LocalDate startDate = DataProcessingUtil.conversionLocalDate(budgetMap.get("c_start_date"));//批次开始时间
                LocalDate endDate = DataProcessingUtil.conversionLocalDate(budgetMap.get("c_end_date"));//批次结束时间
                if (cFirstDelayYears != 0) {
                    releaseYear = releaseYear.plusMonths(cFirstDelayYears);
                    sumClothingPeople.put("release_year", releaseYear);//实际发放的日期
                }
                //判断首发日期是否在预算标准批次范围之内
                Integer numberOfPieces = 0;
                if (isSupplyStandard || isDateInRange(releaseYear, startDate, endDate)) {
                    numberOfPieces = DataProcessingUtil.calculateAnnualUniforms
                            (gender, nowDate.isEqual(releaseYear), isHighPolice, total, budgetMap);
                }
                sumClothingPeople.put("numberOfPieces", numberOfPieces);
                //判断当前这个日期是否 达到了周期  如果达到了周期需要在进行一个计算
                List<Map<String, Object>> map = checkAndAddCycle(gender, isHighPolice, total, budgetMap, releaseYear, cCycleYears, startDate, endDate, isSupplyStandard);
                if (CollectionUtil.isNotEmpty(map)) {
                    preTreatmentData.addAll(map);
                }
            }
        }
        sumClothingPeopleResult.addAll(preTreatmentData);
        //处理计算过的数据
        List<Map<String, Object>> collect = sumClothingPeopleResult.stream()
                .collect(Collectors.groupingBy(
                        item -> {
                            // 提取 release_year 并格式化为 yyyy
                            LocalDate releaseYear = DataProcessingUtil.conversionLocalDate(item.get("release_year"));
                            String year = releaseYear.format(dateTimeFormatter);
                            // 提取 c_clothing_classification
                            Integer clothingClassification = (Integer) item.get("c_clothing_classification");

                            // 构造复合键
                            return year + "_" + clothingClassification;
                        },
                        Collectors.summingInt(item -> {
                            if (item.get("numberOfPieces") != null) {
                                return ((Number) item.get("numberOfPieces")).intValue();
                            }
                            return 0;
                        }) // 累加 numberOfPieces
                ))
                .entrySet().stream() // 将分组结果转换为流
                .map(entry -> {
                    String[] parts = entry.getKey().split("_"); // 分解复合键
                    String year = parts[0];
                    String clothingClassification = parts[1];
                    int totalNumberOfPieces = entry.getValue();

                    // 构造新的 Map，并保留分组的键值对
                    Map<String, Object> newItem = new HashMap<>();
                    newItem.put("release_year", year); // 保留年份
                    newItem.put("c_clothing_classification", clothingClassification); // 保留服装分类
                    newItem.put("totalNumberOfPieces", totalNumberOfPieces); // 添加总计
                    return newItem;
                })
                .collect(Collectors.toList());


        return collect;
    }

    // 判断日期是否在范围内
    private boolean isDateInRange(LocalDate targetDate, LocalDate startDate, LocalDate endDate) {
        return !targetDate.isBefore(startDate) && !targetDate.isAfter(endDate);
    }

    /**
     * 检查是否达到周期，并使用循环处理
     *
     * @param releaseYear      起始日期
     * @param cCycleYears      周期（以月为单位）
     * @param isSupplyStandard
     * @return 最终的结果 Map，包含所有符合条件的周期信息
     */
    private List<Map<String, Object>> checkAndAddCycle(int gender, int isHighPolice, int total, Map<String, Object> budgetMap,
                                                       LocalDate releaseYear, int cCycleYears, LocalDate startDate, LocalDate endDate, boolean isSupplyStandard) {
        List<Map<String, Object>> resultList = new ArrayList<>(); // 用于存储所有周期的结果
        LocalDate currentDate = LocalDate.now();
        LocalDate plusMonth = releaseYear;
        //如果周期是0
        if (cCycleYears == 0) {
            return null;
        }
        // 循环处理每个周期
        while (true) {
            // 加上周期后的日期
            plusMonth = plusMonth.plusMonths(cCycleYears);

            // 增加完周期的日期大于当前日期 直接结束
            if (plusMonth.isAfter(currentDate)) {
                break;
            }
            //未达到当前日期
            if (!isSupplyStandard && plusMonth.isAfter(endDate)) {
                break;
            }
            // 检查日期是否在范围内
            if (!isSupplyStandard && !isDateInRange(plusMonth, startDate, endDate)) {
                continue; // 如果不在范围内，跳过当前周期
            }

            // 计算年度制服数量
            Integer numberOfPieces = DataProcessingUtil.calculateAnnualUniforms
                    (gender, false, isHighPolice, total, budgetMap);

            // 添加当前周期的结果
            Map<String, Object> currentResult = new HashMap<>();
            currentResult.put("release_year", plusMonth); // 年份
            currentResult.put("numberOfPieces", numberOfPieces); // 件数
            currentResult.put("c_clothing_classification", budgetMap.get("c_clothing_category")); // 着装分类
            resultList.add(currentResult);
        }

        return resultList;
    }







    //查询供应标准
    public Map<String, Object> querySupplyStandard(Map<String, Object> condition) {
        Map<String, Object> resultMap = new HashMap<>();
        // 提取并转换参数
        String climateZone = String.valueOf(condition.get("climate_zone"));
        String clothingCategory = String.valueOf(condition.get("clothing_category"));
        String directoryId = (String) condition.get("directory_id");
        Integer pageNo = DataProcessingUtil.parseInteger(condition.get("pageNo"));
        Integer pageSize = DataProcessingUtil.parseInteger(condition.get("pageSize"));
        // 调用 SQL 构建方法
        String[] sqls = ClothingBudgetSql.querySupplyStandardSqlWithCount(climateZone, clothingCategory, directoryId, pageNo, pageSize);

        // 执行查询
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(sqls[1]);
        if (CollectionUtil.isEmpty(resultListMap)) {
            return null;
        }
        //查询总数量
        Map<String, Object> totalMap = crudService.queryMapBySql(sqls[0]);
        resultMap.put("total", totalMap);
        resultMap.put("resultListMap", resultListMap);
        return resultMap;
    }
    //查询预算标准
    public Map<String, Object> queryBudgetStandards(Map<String, Object> condition) {
        Map<String, Object> resultMap = new HashMap<>();
        // 提取并转换参数
        String batchId = String.valueOf(condition.get("batch_id"));
        String clothingCategory = String.valueOf(condition.get("clothing_category"));
        String directoryId = (String) condition.get("directory_id");
        Integer pageNo = DataProcessingUtil.parseInteger(condition.get("pageNo"));
        Integer pageSize = DataProcessingUtil.parseInteger(condition.get("pageSize"));
        // 调用 SQL 构建方法
        String[] sqls = ClothingPlanSql.querySupplyBudgetStandardSqlWithCount(batchId, clothingCategory, directoryId, pageNo, pageSize);

        // 执行查询
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(sqls[1]);
        if (CollectionUtil.isEmpty(resultListMap)) {
            return null;
        }
        //查询总数量
        Map<String, Object> totalMap = crudService.queryMapBySql(sqls[0]);
        resultMap.put("total", totalMap);
        resultMap.put("resultListMap", resultListMap);
        return resultMap;
    }




    //批量保存首发年度标准
    @Transactional
    public boolean batchSaveAnnualStandard(Map<String, Object> annualInformation) {
        String unitId = String.valueOf(annualInformation.get("unitId"));
        String batchId = String.valueOf(annualInformation.get("batchId"));
        String categoryId = String.valueOf(annualInformation.get("category_id"));//品类id
        Integer category = DataProcessingUtil.parseInteger(annualInformation.get("category"));//类别
        List<Map<String, Object>> annualList = (List<Map<String, Object>>) annualInformation.get("annualList");
        String standardIdFilter = annualList.stream()
                .map(item -> item.get("clothing_first_year_standardid"))
                .filter(Objects::nonNull)                    // 过滤 null 引用
                .map(String::valueOf)                        // 转为字符串（如果类型不确定）
                .filter(str -> !"null".equalsIgnoreCase(str)) // 过滤字符串 "null"
                .filter(str -> !str.trim().isEmpty())        // 可选：过滤空字符串或空白
                .map(str -> "'" + str + "'")                 // 加引号
                .collect(Collectors.joining(","));
        List<EntityRecord> clothingFirstYearInfoList=new ArrayList<>();
        if (StringUtils.isNotBlank(standardIdFilter)){
            //查询从表所有数据
            clothingFirstYearInfoList = crudService.queryListRecord("Clothing_first_year_info", String.format("mdClothing_first_year_standardId in (%s)", standardIdFilter), null, null, null, "clothing_first_year_infoId","mdClothing_first_year_standardId","years");

        }

        // 首先为每个条目添加额外信息
        for (Map<String, Object> item : annualList) {
            item.put("dept_id", unitId);
            if (category == 1) { // 预算批次
                item.put("batch_id", batchId);
            } else { // 计划批次
                item.put("planned_batch_id", batchId);
            }
            item.put("category_id", categoryId);
            item.put("category", category);
            item.put("status_identifier", 1);
        }

// 然后根据 "clothing_category" 和 "climate_zone" 对 annualList 进行分组
        Map<List<Object>, List<Map<String, Object>>> groupedAnnualList = annualList.stream()
                .collect(Collectors.groupingBy(item -> Arrays.asList(

                        item.get("clothing_category"),
                        item.get("climate_zone")
                )));

// 对每组数据进行处理
        List<EntityRecord> finalClothingFirstYearInfoList = clothingFirstYearInfoList;
        groupedAnnualList.forEach((key, group) -> {
            // 选择组中的第一个元素作为代表来保存主记录
            Map<String, Object> representativeItem = group.get(0);
            //判断是保存还是修改
            Object clothingFirstYearStandardid = representativeItem.get("clothing_first_year_standardid");
            ID mainId=crudService.saveOrUpdateRecord("Clothing_first_year_standard", clothingFirstYearStandardid==null?null:ID.valueOf(clothingFirstYearStandardid), representativeItem);
            // 处理组内的每一个子项
            for (Map<String, Object> item : group) {
                String releaseYear = String.valueOf(item.get("releaseYear"));
                //构建键
                String itemKey=mainId.getId()+"_"+releaseYear;
                Map<String, Object> detailsMap = new HashMap<>();
                detailsMap.put("mdClothing_first_year_standardId", mainId);
                detailsMap.put("years", releaseYear);
                detailsMap.put("num", item.get("num"));
                //判断是新增还是修改
                Optional<EntityRecord> first = finalClothingFirstYearInfoList.stream().filter(clothingFirstYearInfo -> {
                    ID mdClothingFirstYearStandardId = clothingFirstYearInfo.getFieldValue("mdClothing_first_year_standardId");//主从ID
                    String years = clothingFirstYearInfo.getFieldValue("years").toString();
                    return itemKey.equals(mdClothingFirstYearStandardId.getId() + "_" + years);
                }).findFirst();
                if (first.isPresent()){
                    EntityRecord entityRecord = first.get();
                    ID id = entityRecord.id();
                    crudService.saveOrUpdateRecord("Clothing_first_year_info", id,detailsMap);
                }else{
                    crudService.saveRecord("Clothing_first_year_info", "", detailsMap);
                }
            }
        });

        return true;
    }

    //计算年度
    public List<Map<String, Object>> queryAnnualBudget(Map<String, Object> condition) {
        Integer category=Integer.parseInt(String.valueOf(condition.get("category")));
        List<Map<String, Object>> budgetStandardResult=new ArrayList<>();
        if (category==1){
            // 查询预算标准
            budgetStandardResult = crudService.queryListBySql(
                    ClothingBudgetSql.queryBudgetStandardSql(
                            String.valueOf(condition.get("batchId")),
                            String.valueOf(condition.get("climateZones")),
                            String.valueOf(condition.get("categoryId")),
                            String.valueOf(condition.get("clothingCategories"))
                    )
            );
        }else{
            // 查询计划标准
            budgetStandardResult = crudService.queryListBySql(
                    ClothingPlanSql.queryPlanBudgetStandardSql(
                            String.valueOf(condition.get("batchId")),
                            String.valueOf(condition.get("unitId")),
                            String.valueOf(condition.get("categoryId")),
                            String.valueOf(condition.get("clothingCategories"))
                    )
            );
        }

        return generalComputingYear(condition, budgetStandardResult, false,category);
    }

    //通用计算年度方法
    public List<Map<String, Object>> generalComputingYear(Map<String, Object> condition, List<Map<String, Object>> budgetStandardResult, boolean isSupplyStandard,Integer category) {
        // 初始化结果列表

        List<Map<String, Object>> resultMapList = new ArrayList<>();


        // 如果没有找到预算标准，返回空列表
        if (budgetStandardResult == null || budgetStandardResult.isEmpty()) {
            return Collections.emptyList();
        }

        // 提前将预算标准按服装分类分组
        Map<Integer, Map<String, Object>> budgetMapByCategory = budgetStandardResult.stream()
                .collect(Collectors.toMap(
                        map -> ((Number) map.get("c_clothing_category")).intValue(),
                        map -> map
                ));

        // 获取着装代码
        String dressCodeString = String.valueOf(condition.get("clothingCategories"));
        String[] dressCodes = dressCodeString.split(",");
        // 获取最小日期
        LocalDate minDate = DataProcessingUtil.conversionLocalDate(condition.get("min_date"));
        // 遍历每个着装
        for (String dressCode : dressCodes) {
            // 当前日期
            LocalDate now = LocalDate.now();
            int dressCodeInt = Integer.parseInt(dressCode);

            // 查找匹配的预算标准
            Map<String, Object> budgetMap = budgetMapByCategory.get(dressCodeInt);
            if (budgetMap == null) {
                continue; // 没有找到对应的预算标准，跳过
            }
            int cCycleYears;
            int cFirstDelayYears;
            // 提取预算标准中的字段
            if (isSupplyStandard || category==1 ){
                //预算字段
                cCycleYears = getFieldValueAsInt(budgetMap, "c_cycle_years"); //周期
                cFirstDelayYears = getFieldValueAsInt(budgetMap, "c_first_delay_years");//首发延期
            }else{
                //计划字段
                cCycleYears = getFieldValueAsInt(budgetMap, "c_cycle_months"); //周期
                cFirstDelayYears = getFieldValueAsInt(budgetMap, "c_first_delay_months");//首发延期
            }
            Object maxValue = budgetMap.getOrDefault("max_value", 0);
            Integer clothingCategory = (Integer) budgetMap.get("c_clothing_category");//着装
            LocalDate startDate = DataProcessingUtil.conversionLocalDate(budgetMap.get("c_start_date"));
            LocalDate endDate = DataProcessingUtil.conversionLocalDate(budgetMap.get("c_end_date"));
            //代表全员换发
            if (cCycleYears == 0) {
                int minYear = minDate.getYear();
                int nowYear = LocalDate.now().getYear();

                // 假设 startDate 和 endDate 已经定义，并且是 LocalDate 类型
                int startYear = startDate.getYear();  // 开始日期的年份
                int endYear = endDate.getYear();      // 结束日期的年份

                // 添加当前周期的结果
                for (int i = minYear; i <= nowYear; i++) {
                    // 判断是否是供应标准
                    if (!isSupplyStandard) {
                        // 检查年份是否在 startYear 和 endYear 范围内
                        if (i < startYear || i > endYear) {
                            continue; // 如果不在范围内，跳过当前周期
                        }
                    }

                    // 创建每年的第一天
                    LocalDate firstDayOfYear = LocalDate.of(i, 1, 1);

                    addResult(resultMapList, firstDayOfYear, maxValue, clothingCategory);
                }
            }else{

                // 调整当前日期
                LocalDate currentCycleDate = cFirstDelayYears != 0 ? now.minusMonths(cFirstDelayYears) : now;
                if (isSupplyStandard || isDateInRange(currentCycleDate, startDate, endDate)) {
                    // 添加第一个周期的结果
                    addResult(resultMapList, currentCycleDate, maxValue, clothingCategory);
                }
                // 计算后续周期
                while (true) {
                    currentCycleDate = currentCycleDate.minusMonths(cCycleYears);

                    // 如果计算完的日期小于年度最小日期，结束循环
                    if (currentCycleDate.isBefore(minDate)) {
                        break;
                    }
                    //判断是否是供应标准
                    if (!isSupplyStandard) {
                        // 检查日期是否在范围内
                        if (!isDateInRange(currentCycleDate, startDate, endDate)) {
                            continue; // 如果不在范围内，跳过当前周期
                        }
                    }


                    // 添加当前周期的结果
                    addResult(resultMapList, currentCycleDate, maxValue, clothingCategory);
                }
            }

        }

        // 处理计算过的数据
        return aggregateResults(resultMapList);
    }

    /**
     * 添加结果到列表
     */
    private void addResult(List<Map<String, Object>> resultMapList, LocalDate releaseYear, Object maxValue, int clothingClassification) {
        Map<String, Object> result = new HashMap<>();
        result.put("release_year", releaseYear); // 年份
        result.put("numberOfPieces", maxValue); // 件数
        result.put("c_clothing_classification", clothingClassification); // 着装分类
        resultMapList.add(result);
    }

    /**
     * 数据聚合
     */
    private List<Map<String, Object>> aggregateResults(List<Map<String, Object>> resultMapList) {
        return resultMapList.stream()
                .collect(Collectors.groupingBy(
                        item -> {
                            // 提取 release_year 并格式化为 yyyy
                            LocalDate releaseYear = DataProcessingUtil.conversionLocalDate(item.get("release_year"));
                            String year = releaseYear.format(dateTimeFormatter);
                            // 提取 c_clothing_classification
                            Integer clothingClassification = (Integer) item.get("c_clothing_classification");

                            // 构造复合键
                            return year + "_" + clothingClassification;
                        },
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparingInt(item -> {
                                    if (item.get("numberOfPieces") != null) {
                                        return ((Number) item.get("numberOfPieces")).intValue();
                                    }
                                    return Integer.MIN_VALUE; // 如果值为 null，返回最小整数值以确保不影响最大值计算
                                })),
                                optional -> {
                                    if (optional.isPresent()) {
                                        Map<String, Object> maxItem = optional.get();
                                        return maxItem.get("numberOfPieces") != null
                                                ? ((Number) maxItem.get("numberOfPieces")).intValue()
                                                : 0; // 如果最大值项的 numberOfPieces 为 null，返回默认值 0
                                    }
                                    return 0; // 如果 Optional 为空，返回默认值 0
                                }
                        )
                ))
                .entrySet().stream() // 将分组结果转换为流
                .map(entry -> {
                    String[] parts = entry.getKey().split("_"); // 分解复合键
                    String year = parts[0];
                    Integer clothingClassification = Integer.valueOf(parts[1]); // 转换为整数
                    Integer totalNumberOfPieces = entry.getValue(); // 获取最大值

                    // 构造新的 Map，并保留分组的键值对
                    Map<String, Object> newItem = new HashMap<>();
                    newItem.put("release_year", year); // 保留年份
                    newItem.put("c_clothing_classification", clothingClassification); // 保留服装分类
                    newItem.put("totalNumberOfPieces", totalNumberOfPieces); // 添加总计
                    return newItem;
                })
                .collect(Collectors.toList());
    }

    /**
     * 安全地从 Map 中获取字段值为整数
     */
    private int getFieldValueAsInt(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0; // 默认值
    }

    //基本标准预算年度
    public List<Map<String, Object>> queryBasicStandardBudget(Map<String, Object> condition) {
        List<Map<String, Object>> budgetList = (List<Map<String, Object>>) condition.get("budgetList");
        //转换单位
        List<Map<String, Object>> newBudgetList = budgetList.stream().map(item -> {
            Integer cFirstDelayYears = (Integer) item.get("c_first_delay_years");
            Integer cCycleYears = (Integer) item.get("c_cycle_years");
            int firstDelayYears = cFirstDelayYears != null ? cFirstDelayYears : 0;
            int cycleYears = cCycleYears != null ? cCycleYears : 0;
            item.put("c_first_delay_years", firstDelayYears * 12);
            item.put("c_cycle_years", cycleYears * 12);
            //计算最大值
            Integer c_male_standard = (Integer) item.get("c_male_standard");
            Integer c_female_standard = (Integer) item.get("c_female_standard");
            Integer c_female_senior_standard = (Integer) item.get("c_female_senior_standard");
            Integer c_male_senior_standard = (Integer) item.get("c_male_senior_standard");
            Integer c_male_new_standard = (Integer) item.get("c_male_new_standard");
            Integer c_female_new_standard = (Integer) item.get("c_female_new_standard");
            Integer c_male_new_senior_standard = (Integer) item.get("c_male_new_senior_standard");
            Integer c_female_new_senior_standard = (Integer) item.get("c_female_new_senior_standard");
            Integer maxValue = Arrays.asList(c_male_standard, c_female_standard, c_female_senior_standard, c_male_new_standard,
                            c_female_new_senior_standard, c_male_new_senior_standard, c_male_senior_standard, c_female_new_standard)
                    .stream()
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo)
                    .orElse(null);
            item.put("max_value", maxValue);

            return item;
        }).collect(Collectors.toList());
        List<Map<String, Object>> mapList = generalComputingYear(condition, newBudgetList, true,null);
        return mapList;
    }

    //预算标准预算年度
    public List<Map<String, Object>> queryBudgetBasicStandardBudget(Map<String, Object> condition) {
        List<Map<String, Object>> budgetList = (List<Map<String, Object>>) condition.get("budgetList");
        //转换单位
        List<Map<String, Object>> newBudgetList = budgetList.stream().map(item -> {
            //计算最大值
            Integer c_male_standard = (Integer) item.get("c_male_standard");
            Integer c_female_standard = (Integer) item.get("c_female_standard");
            Integer c_female_senior_standard = (Integer) item.get("c_male_senior_standard");
            Integer c_male_senior_standard = (Integer) item.get("c_male_senior_standard");
            Integer c_male_new_standard = (Integer) item.get("c_female_senior_standard");
            Integer c_female_new_standard = (Integer) item.get("c_female_new_standard");
            Integer c_male_new_senior_standard = (Integer) item.get("c_male_new_standard");
            Integer c_female_new_senior_standard = (Integer) item.get("c_female_new_standard");
            Integer maxValue = Arrays.asList(c_male_standard, c_female_standard, c_female_senior_standard, c_male_new_standard,
                            c_female_new_senior_standard, c_male_new_senior_standard, c_male_senior_standard, c_female_new_standard)
                    .stream()
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo)
                    .orElse(null);
            item.put("max_value", maxValue);

            return item;
        }).collect(Collectors.toList());
        List<Map<String, Object>> mapList = generalComputingYear(condition, newBudgetList, false,1);
        return mapList;
    }




    //查询年度中指定单位的着装品类是否已经设置过
    public List<Map<String, Object>> queryAnnualIsSettings(Map<String, Object> condition) {
        List<Map<String, Object>> result = crudService.queryListBySql(ClothingBudgetSql.queryAnnualIsSettingsSql(
                String.valueOf(condition.get("batchId")),
                String.valueOf(condition.get("unitId")),
                String.valueOf(condition.get("clothingCategory")),
                String.valueOf(condition.get("categoryId")),
                String.valueOf(condition.get("year")),
                String.valueOf(condition.get("climateType")),
                Integer.parseInt(String.valueOf(condition.get("category")))));
        return result;
    }




    /*预算计算*/
    public Map<String, Object> budgetCalculation(Map<String, Object> condition) {
        try {

            //获取请求id 用来匹配websocket
            String requestId = (String) condition.get("requestId");
            List<String> unitIds = (List<String>)condition.get("unitId"); // 单位Id
            String batchId = String.valueOf(condition.get("batchId")); // 批次Id
            Integer status = DataProcessingUtil.parseInteger(condition.get("status"));//状态 1跳过 2覆盖
            Integer calculationMethod = Integer.parseInt(String.valueOf(condition.get("calculationMethod"))); // 计算方式 1末次发放 2首发时间
            //批量更新计算单位状态
            List<EntityRecord> entityRecords = clothingPlanService.updateUnitOfCalculationStatus(batchId, unitIds,1);
            String callerID = callerContext.getCallerId();
            String departmentID = callerContext.getDepartmentId();
            //发送进度的维度 true以人员维度 false以单位维度
            int unitTotal = entityRecords.size();
            boolean dimension=unitTotal==1;

            CompletableFuture.runAsync(() -> {
                //用来判断processed是否累加过
                boolean isAccumulation=false;
                int processed=0;
                //批量计算
                for (EntityRecord entityRecord:entityRecords){
                    ID unitIdRecord=entityRecord.getFieldValue("unit_id");
                    String unitId=unitIdRecord.getId();
                    //定义一个Map用来判断 用户的品种已经被赋值过
                    List<Map<String, Object>> excludedMap = new ArrayList<>();
                    try {
                        //查询批次的信息
                        EntityRecord batchInformation = super.queryRecordById(ID.valueOf(batchId));
                        //警种 1民警 2辅警
                        Integer policeType = batchInformation.getFieldValue("police_type");
                        String expenseControls = batchInformation.getFieldValue("expense_controls");//经费编制 注意是多选
                        String expenseControlFilter=null;
                        if (StringUtils.isNotBlank(expenseControls)){
                            String[] expenseControlArray = expenseControls.split(",");
                            expenseControlFilter = Arrays.stream(expenseControlArray)
                                    .map(s -> "'" + s + "'")
                                    .collect(Collectors.joining(","));
                        }
                        // 查询当前单位 下的被装人员 排除不发人员 而且符合当前批次设置的经费
                        List<Map<String, Object>> sumPersonnelList = super.queryListBySql(ClothingBudgetSql.queryPersonnelExcludeNotToSend(unitId, batchId,policeType,expenseControlFilter));
                        if (!dimension){
                            //以单位维度发送计算进度
                            WebSocketHandlerMessage.sendCalculationProgress(processed, unitTotal, 1, requestId, ID.valueOf(callerID),true);
                        }else {
                            if (dimension){
                                WebSocketHandlerMessage.sendCalculationProgress(processed, sumPersonnelList.size(), 1, requestId, ID.valueOf(callerID),false);
                            }
                        }

                        //处理原有的发放人员和发放明细
                        if (clothingPlanService.removePersonnelAndDetails(unitId,batchId,status,1)){//返回true证明该批次下单位已经有计算过的数据 并且选择了跳过
                            continue;
                        }

                        LocalDate startDate = DataProcessingUtil.conversionLocalDate(batchInformation.getFieldValue("start_date"));
                        LocalDate endDate = DataProcessingUtil.conversionLocalDate(batchInformation.getFieldValue("end_date"));

                        // 查询批量特殊标准
                        List<Map<String, Object>> batchSpecialStandards = super
                                .queryListBySql(ClothingBudgetSql.querySpecialBudgetStandards(unitId, batchId));

                        //按品种进行分组
                        Map<String, List<Map<String, Object>>> batchSpecialStandardsGroupByCategory = batchSpecialStandards.stream()
                                .collect(Collectors.groupingBy(item -> (String) item.get("c_category_id")));

                        // 查询个人特殊标准
                        List<Map<String, Object>> personalSpecialList = super.queryListBySql(ClothingBudgetSql.queryPersonalSpecialStandards(unitId, batchId,policeType));

                        // 查询参照 对应的标准  总
                        List<Map<String, Object>> referenceStandardList = super.queryListBySql(ClothingBudgetSql.queryDistributeReferenceStandardsSql(batchId,unitId));
                        List<String> categoryIds = referenceStandardList.stream()
                                .map(item -> (String) item.get("c_category_id"))
                                .filter(Objects::nonNull) // 过滤掉 null 值
                                .collect(Collectors.toCollection(HashSet::new))
                                .stream()
                                .collect(Collectors.toList());

                        // 查询批次对应的预算标准 并排除参照标准 排除特殊品类
                        List<Map<String, Object>> budgetStandardList = super.queryListBySql(ClothingBudgetSql.queryDefinitionOfBudgetStandards(batchId, categoryIds, unitId));
                        referenceStandardList.addAll(budgetStandardList);
                        //个人特殊添加
                        Map<String, Map<String, Object>> personalSpecialCategories = saveIndividualSpecialStandards(excludedMap,personalSpecialList, callerID, departmentID, unitId, batchId,policeType);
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
                        //查询当前单位着装变动的人员及其品类
                        Map<String, List<Map<String, Object>>> changesInDress = clothingPlanService.getChangesInDress(batchSpecialStandards, startDate, userToLastDistributionListMap, unitId);

                        for (Map<String, Object> personnel : sumPersonnelList) { // 个人信息

                            List<Map<String, Object>> newReferenceStandardAll = new ArrayList<>();
                            String cUserId = String.valueOf(personnel.get("c_user_id"));
                            Integer cFundsEstablishment = DataProcessingUtil.parseInteger(personnel.get("c_funds_establishment"));//经费编制
                            Integer personnelGender = (Integer) personnel.get("c_gender"); // 人员性别 //1男 2女
                            String cPoliceRankLevel = String.valueOf(personnel.get("c_police_rank_level"));//警衔id
                            String clothingUserid = String.valueOf(personnel.get("clothing_userid")); // 被装人员id
                            Integer cClothingClassification = (Integer) personnel.get("c_clothing_classification"); // 用户着装
                            Integer cIsHighPolice = (Integer) personnel.get("c_is_high_police"); // 是否是高警 0否1是
                            BigDecimal totalAmountClaimedByPersonnel=BigDecimal.ZERO;//人员总的预算金额
                            // 首发日期
                            LocalDate cFirstReleaseDate = DataProcessingUtil.conversionLocalDate(personnel.get("c_first_release_date"));
                            // 首发年份
                            int firstYear = cFirstReleaseDate.getYear();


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
                                        .filter(item-> ObjectUtil.isNotEmpty(item.get("eligibleQuantity")))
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
                                    BigDecimal budgetPrice = (BigDecimal) specialStandards.get("c_apply_price");// 申购价格
                                    String standardCategoryId = String.valueOf(specialStandards.get("c_category_id"));// 品种
                                    Integer cClothingCategory1 = (Integer) specialStandards.get("c_clothing_category");// 着装分类
                                    // 执行到这里说明没有被排除，进行保存操作
                                    Integer cIssueQuantity = (Integer) specialStandards.get("c_issue_quantity"); // 发放数量
                                    Integer cAdditionalQuantity = (Integer) specialStandards.get("c_additional_quantity"); // 增发数量
                                    // 添加
                                    boolean isAdd = save(excludedMap, clothingUserid, unitId, batchId, cIssueQuantity, cAdditionalQuantity, 0, 0, standardCategoryId, callerID, departmentID, policeType);
                                    if (!isAdd){
                                        //计算该品种预算 金额
                                        budgetPrice = Optional.ofNullable(budgetPrice).orElse(BigDecimal.ZERO);
                                        int quantity = (cIssueQuantity != null ? cIssueQuantity : 0)
                                                + (cAdditionalQuantity != null ? cAdditionalQuantity : 0);
                                        BigDecimal multiply = budgetPrice.multiply(BigDecimal.valueOf(quantity));
                                        totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);

                                    }
                                    // 对一般标准进行过滤
                                    for (Map<String, Object> refer : referenceStandardList) {
                                        Integer c_clothing_category = DataProcessingUtil.parseInteger(refer.get("c_clothing_category"));// 着装
                                        String c_category_id = String.valueOf(refer.get("c_category_id"));// 品类id
                                        if (!(standardCategoryId.equals(c_category_id) && (cClothingCategory1==null || cClothingCategory1.equals(c_clothing_category)))) {
                                            // 重新赋值新的一般标准 已过虑特殊标准
                                            newReferenceStandardAll.add(refer);
                                        }
                                    }
                                }
                            }
                            newReferenceStandardAll = newReferenceStandardAll.size() <= 0 ? referenceStandardList : newReferenceStandardAll;
                            //预算标准
                            for (Map<String, Object> referenceStandard : newReferenceStandardAll) {
                                String c_category_id = String.valueOf(referenceStandard.get("c_category_id"));
                                Integer cClothingCategory = (Integer) referenceStandard.get("c_clothing_category"); // 着装分类
                                // 开始计算 判断今年是否需要换发
                                Integer cCycleYears = (Integer) referenceStandard.get("c_cycle_years"); // 周期(月)
                                Integer cFirstDelayYears = (Integer) referenceStandard.get("c_first_delay_years"); // 首发延期(月)
                                BigDecimal budgetPrice =(BigDecimal)referenceStandard.get("c_budget_price");//预算金额
                                if (cClothingCategory==null || cClothingCategory.equals(cClothingClassification)) {
                                    boolean isWithinRange = !cFirstReleaseDate.isBefore(startDate) && !cFirstReleaseDate.isAfter(endDate);
                                    //如果是新警不需要判断周期
                                    Integer quantityToBeSent=0;
                                    if (isWithinRange){
                                        quantityToBeSent=DataProcessingUtil.getNewStandard(personnelGender, referenceStandard);
                                    }else{
                                        if (cFirstDelayYears != null) {
                                            cFirstReleaseDate = cFirstReleaseDate.plusMonths(cFirstDelayYears);
                                        }
                                        if (cCycleYears != 0) {
                                            //如果选择里末次发放计算 这里取出当前人员末次发放对应标准中的品种 的末次发放时间
                                            if (calculationMethod==1){//末次发放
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
                                        quantityToBeSent = DataProcessingUtil.getStandard(personnelGender, cIsHighPolice, referenceStandard);
                                    }

                                    // 判断是否是高警
                                    // isHighPolice 是否是高警（0否，1是）
                                    // 获取应发的数量
                                    boolean isAdd=save(excludedMap,clothingUserid, unitId, batchId, quantityToBeSent, 0, 0, 0, c_category_id, callerID, departmentID, policeType);
                                    if (!isAdd){
                                        //计算该品种预算 金额
                                        budgetPrice = Optional.ofNullable(budgetPrice).orElse(BigDecimal.ZERO);
                                        int quantity = quantityToBeSent != null ? quantityToBeSent : 0;
                                        BigDecimal multiply = budgetPrice.multiply(BigDecimal.valueOf(quantity));
                                        totalAmountClaimedByPersonnel = totalAmountClaimedByPersonnel.add(multiply);
                                    }

                                }

                            }
                            //计算总的申领金额
                            Map<String, Object> map = personalSpecialCategories.get(clothingUserid);
                            if (map != null) {
                                totalAmountClaimedByPersonnel=totalAmountClaimedByPersonnel.add((BigDecimal) map.get("claimAmount"));
                            }
                            if (totalAmountClaimedByPersonnel.compareTo(BigDecimal.ZERO)==1){

                                //添加发放人员
                                saveIssuingPersonnel(cUserId,clothingUserid, unitId, batchId, totalAmountClaimedByPersonnel,
                                        BigDecimal.ZERO,BigDecimal.ZERO , callerID, departmentID,policeType);
                            }
                            //以人员维度发送计算进度 每5人发送一次计算进度
                            if (dimension){
                                processed++;
                                isAccumulation=true;
                                if (processed%5==0){
                                    WebSocketHandlerMessage.sendCalculationProgress(processed, sumPersonnelList.size(), 1, requestId, ID.valueOf(callerID),false);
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
                            WebSocketHandlerMessage.sendCalculationProgress( sumPersonnelList.size(), sumPersonnelList.size(), 4, requestId, ID.valueOf(callerID),false);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        entityRecord.setFieldValue("status_info", 5); // 计算失败
                        super.updateRecord(entityRecord);
                        if (!isAccumulation) processed++;
                        WebSocketHandlerMessage.sendCalculationProgress(processed, unitTotal, 2, requestId, ID.valueOf(callerID),null);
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
        }
        return null;
    }

    //个人特殊标准添加
    public Map<String,Map<String,Object>> saveIndividualSpecialStandards(
            List<Map<String,Object>> excludedMap,
            List<Map<String,Object>> personalSpecialList,
            String callerID,
            String departmentID,
            String unitId,
            String batchId, Integer policeType) {
        Map<String,Map<String, Object>> specialStandards = new HashMap<>();
        for (Map<String, Object> personnel : personalSpecialList) {
            Integer cIssueQuantity = DataProcessingUtil.parseInteger(personnel.get("c_issue_quantity"));//发放数量
            Integer cAdditionalQuantity = DataProcessingUtil.parseInteger(personnel.get("c_additional_quantity"));//增发数量
            String clothingUserid = String.valueOf(personnel.get("clothing_userid")); // 被装人员id
            String cCategoryId = String.valueOf(personnel.get("c_category_id"));//品类id
            int totalQuantityIssued = (cIssueQuantity != null ? cIssueQuantity : 0)
                    + (cAdditionalQuantity != null ? cAdditionalQuantity : 0);
            BigDecimal cPurchasePrice = (BigDecimal)personnel.get("c_budget_price");//预算价格
            BigDecimal sumMoney = cPurchasePrice.multiply(new BigDecimal(totalQuantityIssued));
            Map<String, Object> map = specialStandards.get(clothingUserid);
            if (map==null){
                map=new HashMap<>(personnel);
                map.put("claimAmount",sumMoney);
                specialStandards.put(clothingUserid, map);
            }else{
                BigDecimal claimAmount = (BigDecimal)map.get("claimAmount");
                map.put("claimAmount", claimAmount.add(sumMoney));
                specialStandards.put(clothingUserid, map);
            }

            save(excludedMap,clothingUserid, unitId, batchId, cIssueQuantity, cAdditionalQuantity, 0, 0, cCategoryId, callerID, departmentID, policeType);
        }
        return specialStandards;

    }

    // 添加发放明细
    public boolean saveReleaseDetails(List<Map<String, Object>> excludedMap,Map<String, Object> detailsInfo) {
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
        }});
        EntityRecord distributionDetails = super.newRecord("Clothing_distribution_details");
        Integer policeType = DataProcessingUtil.parseInteger(detailsInfo.get("policeType"));
        //发放明细
        distributionDetails.setFieldValue("re_num", detailsInfo.get("re_num"));//补发数量
        distributionDetails.setFieldValue("en_num", detailsInfo.get("en_num"));//强制数量
        distributionDetails.setFieldValue("apply_num", detailsInfo.get("apply_num"));
        distributionDetails.setFieldValue("category", 1);//预算
        distributionDetails.setFieldValue("status_info", 2);//默认状态 已提交
        if (policeType==1){
            distributionDetails.setFieldValue("personal_id", clothingUserid);//民警
        }else{
            distributionDetails.setFieldValue("auxiliarypo_lice", clothingUserid);//辅警
        }
        distributionDetails.setFieldValue("police_type", policeType);//警种
        distributionDetails.setFieldValue("category_id", categoryId);
        distributionDetails.setFieldValue("batch_id", detailsInfo.get("batch_id"));
        distributionDetails.setFieldValue("unit_id", detailsInfo.get("unit_id"));
        distributionDetails.setFieldValue("add_num", detailsInfo.get("add_num"));
        //先判断当前品种是否分号
        Map<String, Object> sizeType = super.queryMapBySql(ClothingBudgetSql.querySizeClassification(categoryId));
        if (sizeType!=null){
            Integer cTopBottomNumbering = DataProcessingUtil.parseInteger(sizeType.get("c_top_bottom_numbering"));//0否 1是
            if (cTopBottomNumbering==0){ //如果不分号 直接查询好型信息
                //查询对应的号型
                String clothingSizeCategoryid =String.valueOf( sizeType.get("clothing_size_categoryid"));
                String filter=String.format("personnel_id = '%s' and cateory_up = '%s'", clothingUserid,clothingSizeCategoryid);
                EntityRecord entityRecord = super.queryOneRecord("Clothing_size_info", filter, null, null, "category_info_id");
                distributionDetails.setFieldValue("category_info_up_id", entityRecord==null?null:entityRecord.getFieldValue("category_info_id"));//上装号型值
            }else if(cTopBottomNumbering==1){//如果分号
                String cTopSizeCategory = String.valueOf(sizeType.get("c_top_size_category"));//上装号型分类
                String cBottomSizeCategory = String.valueOf(sizeType.get("c_bottom_size_category"));//下装号型分类
                //构建查询条件
                String filter=String.format("personnel_id = '%s' and cateory_up in('%s')", clothingUserid,cTopSizeCategory+","+cBottomSizeCategory);
                List<EntityRecord> entityRecordList = super.queryListRecord("Clothing_size_info", filter, null, null,null, "cateory_up,category_info_id");
                for (EntityRecord entityRecord : entityRecordList) {
                    String category = String.valueOf(entityRecord.getFieldValue("category"));
                    if (category.equals(cTopSizeCategory)){//上装
                        distributionDetails.setFieldValue("category_info_up_id", entityRecord.getFieldValue("category_info_id"));//上装号型值
                    }else if(category.equals(cBottomSizeCategory)){//下装
                        distributionDetails.setFieldValue("category_info_down_id", entityRecord.getFieldValue("category_info_id"));//下装号型值
                    }
                }
            }
        }

        //系统字段
        distributionDetails.setFieldValue("createdOn", new Date());
        distributionDetails.setFieldValue("createdBy",callerID);
        distributionDetails.setFieldValue("modifiedOn",new Date() );;
        distributionDetails.setFieldValue("modifiedBy", callerID);
        distributionDetails.setFieldValue("ownerUser",callerID );
        distributionDetails.setFieldValue("ownerDepartment",departmentID );

        super.pm.insert(distributionDetails);
        return false;
    }
    //查询所有单位
    public List<EntityRecord> queryAllUnits() {
        List<EntityRecord> entityRecords = crudService.queryListRecord("Unit", null, null, null, null, "unitId", "unit_name");
        return entityRecords;
    }


    //添加发放人员
    public void saveIssuingPersonnel(String userId,String clothingUserid, String unitId, String batchId, BigDecimal applyAmount,
                                     BigDecimal totalAmount, BigDecimal overdraftAmount, String callerId, String departmentId,
                                     Integer policeType){
        EntityRecord distributionpersonnel = super.newRecord("Clothing_distributionpersonnel");
        //发放人员
        if (policeType==1){
            distributionpersonnel.setFieldValue("user_id",clothingUserid);//民警
        }else{
            distributionpersonnel.setFieldValue("auxiliarypo_lice",clothingUserid);//辅警
        }
        distributionpersonnel.setFieldValue("sys_user_id",userId);
        distributionpersonnel.setFieldValue("police_type",policeType);
        distributionpersonnel.setFieldValue("unit_id",unitId);
        distributionpersonnel.setFieldValue("batch_id",batchId );
        distributionpersonnel.setFieldValue("category", 1);//预算
        distributionpersonnel.setFieldValue("apply_amount", applyAmount);
        distributionpersonnel.setFieldValue("total_amount", totalAmount);
        distributionpersonnel.setFieldValue("overdraft_amount", overdraftAmount);
        distributionpersonnel.setFieldValue("status_info", 2);//默认已提交
        //系统字段
        distributionpersonnel.setFieldValue("createdOn", new Date());
        distributionpersonnel.setFieldValue("createdBy",callerId);
        distributionpersonnel.setFieldValue("modifiedOn",new Date() );
        distributionpersonnel.setFieldValue("modifiedBy", callerId);
        distributionpersonnel.setFieldValue("ownerUser",callerId );
        distributionpersonnel.setFieldValue("ownerDepartment",departmentId );
        super.pm.insert(distributionpersonnel);
    }
    //添加明细方法
    public boolean save(List<Map<String, Object>> excludedMap,
            String clothingUserid, String unitId, String plannedBatch, Integer cAdditionalQuantity, Integer cIssueQuantity,
                     Integer mandatoryQuantity, Integer reissuedQuantity, String standardCategoryId, String callerID, String departmentID,
                     Integer policeType){
        // 判断四个字段是否都为 null 或 0（即：是否都不需要保存）
        boolean allZeroOrNull = (cAdditionalQuantity == null || cAdditionalQuantity == 0)
                && (cIssueQuantity == null || cIssueQuantity == 0)
                && (mandatoryQuantity == null || mandatoryQuantity == 0)
                && (reissuedQuantity == null || reissuedQuantity == 0);

        // 如果全部是 null 或 0，则直接返回
        if (allZeroOrNull) {
            return true;
        }
        Map<String, Object> detailsInfo = new HashMap<>();
        detailsInfo.put("apply_num", cAdditionalQuantity);//发放数量
        detailsInfo.put("add_num", cIssueQuantity);//增发数量
        detailsInfo.put("en_num", mandatoryQuantity);//强制数量
        detailsInfo.put("re_num", reissuedQuantity);//补发数量
        detailsInfo.put("personal_id", clothingUserid);
        detailsInfo.put("category_id", standardCategoryId);
        detailsInfo.put("batch_id", plannedBatch);
        detailsInfo.put("unit_id", unitId);
        detailsInfo.put("callerID", callerID);
        detailsInfo.put("departmentID", departmentID);
        detailsInfo.put("policeType", policeType);
        return saveReleaseDetails(excludedMap,detailsInfo);
    }


    /**
     * 批量添加一般发放标准
     * @param data
     * @return
     */
    @Transactional
    public Boolean batchSaveGeneralStandard(Map<String,Object> data){
        String planBatchId = String.valueOf(data.get("plan_batch_id"));//计划批次
        String planBatchName = String.valueOf(data.get("plan_batch_name"));//计划批次名称
        Integer status = DataProcessingUtil.parseInteger(data.get("status"));//类型 1跳过 2覆盖
        String unitId = String.valueOf(data.get("unit_id"));//单位
        List<Map<String,Object>> allBudgetData = (List<Map<String,Object>>)data.get("allBudgetData");//标准数据
        //查询当前批次单位下所有的标准
        String filter=String.format("plan_batch_id = '%s' and unit_id = '%s' ", planBatchId,unitId);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_plan_distribute", filter, null, null, null, null);
        if (CollectionUtil.isNotEmpty(entityRecords)){
           //先找到重复定义的标准
            Map<String,Set<?>> result=  obtainDuplicateGeneralStandards(unitId,allBudgetData, entityRecords);
            Set<EntityRecord> repeatEntityRecord = (Set<EntityRecord>) result.get("duplicateStandards");
            Set<String> keys = (Set<String>) result.get("keys");
            if (CollectionUtil.isNotEmpty(keys)){
                if (status==1){//跳过
                    for (Map<String,Object> budgetData : allBudgetData){
                        String categoryId = String.valueOf(budgetData.get("category_id"));
                        Integer clothingCategory = DataProcessingUtil.parseInteger(budgetData.get("clothing_category"));
                        String key = categoryId + "-" + unitId + "-" + clothingCategory;
                        if (keys.contains(key)) continue;
                        budgetData.put("plan_batch_id", planBatchId);//批次
                        budgetData.put("unit_id", unitId);//单位
                        budgetData.put("echo_content", planBatchName+"被装一般发放标准定义");//回显内容
                        budgetData.put("distribute_status", 1);
                        crudService.saveRecord("Clothing_plan_distribute", null, budgetData);
                    }

                }else if (status==2){//覆盖
                    for (EntityRecord entityRecord : repeatEntityRecord){
                        crudService.delete(entityRecord.id());
                    }
                    saveGeneralStandard(planBatchId, planBatchName,unitId, allBudgetData);
                }else{
                    return false;
                }
            }else{
                saveGeneralStandard(planBatchId, planBatchName,unitId, allBudgetData);
            }

        }else{
            //如果当前批次下没有定义过标准 直接进行添加就可以

            saveGeneralStandard(planBatchId, planBatchName,unitId, allBudgetData);
        }
        return true;
    }

    private void saveGeneralStandard(String planBatchId,String planBatchName,String unitId,List<Map<String,Object>> allBudgetData){
        //如果当前批次下没有定义过标准 直接进行添加就可以
        for (Map<String,Object> budgetData : allBudgetData){
            budgetData.put("plan_batch_id", planBatchId);//批次
            budgetData.put("unit_id", unitId);//单位
            budgetData.put("echo_content", planBatchName+"被装一般发放标准定义");//回显内容
            budgetData.put("distribute_status", 1);
            crudService.saveRecord("Clothing_plan_distribute", null, budgetData);
        }
    }

    private Map<String,Set<?>> obtainDuplicateGeneralStandards(String unitId,List<Map<String, Object>> allBudgetData, List<EntityRecord> entityRecords) {
        //预处理 allBudgetData，生成组合键的 Set
        Map<String,Set<?>> result=new HashMap<>();
        Set<String> budgetKeys = new HashSet<>();
        Set<String> keys=new HashSet<>();

        for (Map<String, Object> data : allBudgetData) {
            String categoryId = String.valueOf(data.get("category_id"));
            Integer clothingCategory = DataProcessingUtil.parseInteger(data.get("clothing_category"));
            String key = categoryId + "-" + unitId + "-" + clothingCategory;
            budgetKeys.add(key);
        }

        //检查组合键是否存在于预算数据中
        Set<EntityRecord> duplicateStandards = new HashSet<>();
        for (EntityRecord entityRecord : entityRecords) {
            ID entityCategoryId = entityRecord.getFieldValue("category_id");
            Integer entityClothingCategory = entityRecord.getFieldValue("clothing_category");
            ID entityUnitId = entityRecord.getFieldValue("unit_id");
            String key = entityCategoryId.getId() + "-" + entityUnitId.getId() + "-" + entityClothingCategory;
            if (budgetKeys.contains(key)) {
                keys.add(key);
                duplicateStandards.add(entityRecord);
            }
        }
        result.put("duplicateStandards",duplicateStandards);
        result.put("keys",keys);
        return result;
    }

    /**
     * 通过id删除对应记录
     * @param budgetStandardId
     * @return
     */
    public Boolean removeBudgetStandardById(ID budgetStandardId){
        String[] parts = budgetStandardId.getId().split("-");
        String code = parts[0];
        budgetStandardId.setEntityCode(Integer.parseInt(code));
        return crudService.deleteRecord(budgetStandardId);
    }

    /**
     * 修改预算标准
     * @param data
     * @return
     */
    public Boolean updateBudgetStandard(Map<String,Object> data){
        ID id = ID.valueOf(data.get("clothing_batch_standardId"));
        crudService.saveOrUpdateRecord("Clothing_batch_standard", id, data);
        return true;
    }

    /**
     * 修改一般发放标准
     * @param data
     * @return
     */
    public Boolean updateGeneralStandard(Map<String,Object> data){
        ID id = data.get("clothing_plan_distributeId")==null?null: ID.valueOf(data.get("clothing_plan_distributeId"));
        data.putIfAbsent("distribute_status",1);//已完成
        crudService.saveOrUpdateRecord("Clothing_plan_distribute", id, data);
        return true;
    }

    /**
     * 通过批次删除它下面所有的标准
     * @param batchId
     * @return
     */
    @Transactional
    public Boolean removeBudgetStandardByBatchId(ID batchId){
        String filter=String.format("batch_id = '%s'", batchId.getId());
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_batch_standard", filter, null, null, null, "clothing_batch_standardId");
        for (EntityRecord entityRecord:entityRecords){
            crudService.deleteRecord(entityRecord.id());
        }
        return true;
    }

    /**
     * 批量添加预算标准
     * @param data
     * @return
     */
    @Transactional
    public Boolean saveBudgetStandard(Map<String,Object> data){
        String budgetBatch = String.valueOf(data.get("budgetBatch"));//预算批次
        String budgetBatchName = String.valueOf(data.get("budgetBatchName"));//预算批次名称
        Integer status = DataProcessingUtil.parseInteger(data.get("status"));//类型 1跳过 2覆盖
        List<Map<String,Object>> allBudgetData = (List<Map<String,Object>>)data.get("allBudgetData");//标准数据
        //查询当前批次下所有的标准
        String filter=String.format("batch_id = '%s'", budgetBatch);
        List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_batch_standard", filter, null, null, null, null);
        if (CollectionUtil.isNotEmpty(entityRecords)){
            //先找到重复定义的标准
            Map<String,Set<?>> result=  obtainDuplicateStandards(allBudgetData, entityRecords);
            Set<EntityRecord> repeatEntityRecord = (Set<EntityRecord>) result.get("duplicateStandards");
            Set<String> keys = (Set<String>) result.get("keys");
            if (CollectionUtil.isNotEmpty(keys)){
                if (status==1){//跳过
                    for (Map<String,Object> budgetData : allBudgetData){
                        String categoryId = String.valueOf(budgetData.get("category_id"));
                        Integer clothingCategory = DataProcessingUtil.parseInteger(budgetData.get("clothing_category"));
                        Integer climateZone = DataProcessingUtil.parseInteger(budgetData.get("climate_zone"));
                        String key = categoryId + "-" + clothingCategory + "-" + climateZone;
                        if (keys.contains(key)) continue;
                        budgetData.put("batch_id", budgetBatch);//批次
                        budgetData.put("echo_content", budgetBatchName+"被装预算标准定义");//回显内容
                        crudService.saveRecord("Clothing_batch_standard", null, budgetData);
                    }

                }else if (status==2){//覆盖
                    for (EntityRecord entityRecord : repeatEntityRecord){
                        crudService.delete(entityRecord.id());
                    }
                    saveBudget(budgetBatch, budgetBatchName, allBudgetData);
                }else{
                    return false;
                }
            }else{
                saveBudget(budgetBatch, budgetBatchName, allBudgetData);
            }

        }else{
            //如果当前批次下没有定义过标准 直接进行添加就可以

            saveBudget(budgetBatch, budgetBatchName, allBudgetData);
        }
        return true;
    }

    private void saveBudget(String budgetBatch,String budgetBatchName,List<Map<String,Object>> allBudgetData){
        //如果当前批次下没有定义过标准 直接进行添加就可以
        for (Map<String,Object> budgetData : allBudgetData){
            budgetData.put("batch_id", budgetBatch);//批次
            budgetData.put("echo_content", budgetBatchName+"被装预算标准定义");//回显内容
            crudService.saveRecord("Clothing_batch_standard", null, budgetData);
        }
    }

    private Map<String,Set<?>> obtainDuplicateStandards(List<Map<String, Object>> allBudgetData, List<EntityRecord> entityRecords) {
        //预处理 allBudgetData，生成组合键的 Set
        Map<String,Set<?>> result=new HashMap<>();
        Set<String> budgetKeys = new HashSet<>();
        Set<String> keys=new HashSet<>();

        for (Map<String, Object> data : allBudgetData) {
            String categoryId = String.valueOf(data.get("category_id"));
            Integer clothingCategory = DataProcessingUtil.parseInteger(data.get("clothing_category"));
            Integer climateZone = DataProcessingUtil.parseInteger(data.get("climate_zone"));
            String key = categoryId + "-" + clothingCategory + "-" + climateZone;
            budgetKeys.add(key);
        }

        //检查组合键是否存在于预算数据中
        Set<EntityRecord> duplicateStandards = new HashSet<>();
        for (EntityRecord entityRecord : entityRecords) {
            ID entityCategoryId = entityRecord.getFieldValue("category_id");
            Integer entityClothingCategory = entityRecord.getFieldValue("clothing_category");
            Integer entityClimateZone = entityRecord.getFieldValue("climate_zone");
            String key = entityCategoryId.getId() + "-" + entityClothingCategory + "-" + entityClimateZone;
            if (budgetKeys.contains(key)) {
                keys.add(key);
                duplicateStandards.add(entityRecord);
            }
        }
        result.put("duplicateStandards",duplicateStandards);
        result.put("keys",keys);
        return result;
    }

    /**
     * 批量保存修改供应标准
     * @param supplyStandard
     * @return
     */
    @Transactional
    public Boolean batchSaveAndUpdateSupplyStandard(Map<String,Object> supplyStandard){
        Object categoryId = supplyStandard.get("category_id");
        List<Map<String,Object>> supplyStandardList = (List<Map<String,Object>>)supplyStandard.get("supplyStandardList");
        for (Map<String,Object> supplyStandardData : supplyStandardList){
            //判断是更新还是保存操作
            ID clothingSupplyStandardId = supplyStandardData.get("clothing_supply_standardId") == null?
                    null:ID.valueOf(supplyStandardData.get("clothing_supply_standardId"));
            supplyStandardData.putIfAbsent("directory_id",categoryId);
            crudService.saveOrUpdateRecord("Clothing_supply_standard", clothingSupplyStandardId, supplyStandardData);
        }
        return true;
    }

    /**
     * 查询指定单位的年度预算
     * @param unitId
     * @param batchId
     * @param categoryId
     * @param type
     * @return
     */
    public List<Map<String, Object>> queryAnnualBudgetStandard(String unitId,String batchId,String categoryId,Integer type){
        List<Map<String, Object>> annualStandardList = crudService.queryListBySql(
                ClothingBudgetSql.queryAnnualStandardSql(unitId, batchId, categoryId, type));
        return annualStandardList;
    }

    /**
     * 批量删除年度标准
     * @param data
     * @return
     */
    public Boolean removeAnnualBudgetStandard(Map<String,Object> data){
        String clothingFirstYearStandardId = String.valueOf(data.get("clothingFirstYearStandardId"));
        if (StringUtils.isNotBlank(clothingFirstYearStandardId)){
            //删除主表数据
            String[] clothingFirstYearStandardIds = clothingFirstYearStandardId.split(",");
            for (int i = 0; i <clothingFirstYearStandardIds.length; i++) {
                crudService.deleteRecord(ID.valueOf(clothingFirstYearStandardIds[i]));
            }
            String filterValue = Arrays.stream(clothingFirstYearStandardIds).map(item -> "'" + item + "'").collect(Collectors.joining(","));
            List<EntityRecord> entityRecords = crudService.queryListRecord("Clothing_first_year_info", String.format("mdClothing_first_year_standardId in (%s)", filterValue), null, null, null, "clothing_first_year_infoId");
            //删除从表数据
            for (EntityRecord entityRecord:entityRecords){
                crudService.deleteRecord(entityRecord.getFieldValue("clothing_first_year_infoId"));
            }
        }
        return true;
    }
}
