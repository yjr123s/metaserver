package cn.granitech.business.service.entity;

import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ClothingCategoryChangeService extends BaseService {

    @Autowired
    private CrudService crudService;
    @Autowired
    private CallerContext callerContext;
    @Autowired
    private OptionManagerService optionManagerService;

    @Transactional
    public void newPoliceAdd(Map<String, Object> map) {
        List<Map<String, Object>> newPoliceList = (List<Map<String, Object>>) map.get("newPoliceList");// 新警人数比例
        if (ObjectUtil.isEmpty(newPoliceList)) {
            return;
        }
        List<Map<String, Object>> clothingList = (List<Map<String, Object>>) map.get("clothingList");// 着装分类
        if (ObjectUtil.isEmpty(clothingList)) {
            return;
        }
        List<Integer> categoryList = (List<Integer>) map.get("categoryList");// 着装分类范围
        Integer newNum = Integer.parseInt(map.get("newNum").toString());// 新警人数
        Integer newPromotedManNum = Integer.parseInt(map.get("newPromotedManNum").toString());// 新升男高
        Integer newPromotedWomanNum = Integer.parseInt(map.get("newPromotedWomanNum").toString());// 新升女高
        Integer categoryNum = Integer.parseInt(map.get("categoryNum").toString());// 着装变动人数
        Integer rankManNum = Integer.parseInt(map.get("rankManNum").toString());// 晋升男
        Integer rankWomanNum = Integer.parseInt(map.get("rankWomanNum").toString());// 晋升女
        String batchId = map.get("batchId").toString();
        String countSql = "SELECT\n" +
                "  count(*)\n" +
                "FROM\n" +
                "  t_clothing_category_changes\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  AND c_batch_id = '" + batchId + "'\n" +
                "  AND isdeleted = 0";
        Map<String, Object> batchMap = crudService.queryMapBySql(countSql);
        if (!batchMap.get("count").toString().equals(0)) {
            List<EntityRecord> changesRecordList = crudService.queryListRecord("Clothing_category_changes", String.format(" batch_id = '%s'", batchId), null, null, null);
            changesRecordList.forEach(item -> {
                crudService.delete(item.id());
            });
            List<EntityRecord> infoRecordList = crudService.queryListRecord("Clothing_category_changes_info", String.format("change_id = '%s'", batchId), null, null, null);
            infoRecordList.forEach(item -> {
                crudService.delete(item.id());
            });
            List<EntityRecord> strengthRecordList = crudService.queryListRecord("Clothing_budget_strength", String.format("batch_id = '%s'", batchId), null, null, null);
            strengthRecordList.forEach(item -> {
                crudService.delete(item.id());
            });
        }
        EntityRecord record = newRecord("Clothing_category_changes");
        record.setFieldValue("new_num", newNum);
        record.setFieldValue("new_promoted_man_num", newPromotedManNum);
        record.setFieldValue("new_promoted_woman_num", newPromotedWomanNum);
        record.setFieldValue("rank_man_num", rankManNum);
        record.setFieldValue("rank_woman_num", rankWomanNum);
        record.setFieldValue("category_num", categoryNum);
        record.setFieldValue("batch_id", batchId);
        crudService.create(record);
        // 用户详情
        String userID = callerContext.getCallerId();
        System.out.println("userId:" + userID);
        String userSql = "SELECT\n" +
                "  unit.c_climate_type AS climate\n" +
                "FROM\n" +
                "  t_user_details details\n" +
                "  LEFT JOIN t_unit unit ON details.c_unit_id = unit.unitid where details.c_user_id = '" + userID + "'\n" +
                "  and  details.isdeleted = 0" +
                "  and  unit.isdeleted = 0";
        Map<String, Object> climateMap = crudService.queryMapBySql(userSql);// 气候类型climate
        Integer promotedManNum = newPromotedManNum;
        Integer promotedWomanNum = newPromotedWomanNum;
        for (Integer code : categoryList) {
            Integer amount = 0;
            EntityRecord strengthRecord = newRecord("Clothing_budget_strength");// 预算实力
            // 新警人数比例
            Integer manNewCount = 0;
            Integer womanNewCount = 0;
            for (Map<String, Object> newPoliceMap : newPoliceList) {
                Map<String, Object> clothing = (Map<String, Object>) newPoliceMap.get("clothing");
                if (clothing.get("code").equals(code)) {// 着装分类是否一样,不一样跳出循环
                    double ratio = Double.parseDouble(newPoliceMap.get("ratio").toString().replace("%", "")) / 100;// 新警比例
                    if (newPoliceMap.get("sex").equals(1)) {
                        manNewCount = (int) Math.round(newNum * ratio);
                        amount = amount + manNewCount;
                        strengthRecord.setFieldValue("male_new_standard", manNewCount);// 新警男人数
                    } else if (newPoliceMap.get("sex").equals(2)) {
                        womanNewCount = (int) Math.round(newNum * ratio);
                        amount = amount + womanNewCount;
                        strengthRecord.setFieldValue("female_new_standard", womanNewCount);// 新警女人数
                    }

                }
            }
            EntityRecord changesInfoRecord = newRecord("Clothing_category_changes_info");// 着装变动详细
            if (manNewCount != 0 || womanNewCount != 0) {
                changesInfoRecord.setFieldValue("man_num", manNewCount);
                changesInfoRecord.setFieldValue("woman_num", womanNewCount);
                changesInfoRecord.setFieldValue("climate_zone", climateMap.get("climate"));
                changesInfoRecord.setFieldValue("change_id", batchId);
                changesInfoRecord.setFieldValue("is_high", false);
                changesInfoRecord.setFieldValue("clothing_category", code);
                changesInfoRecord.setFieldValue("original_clothing_category", code);
                crudService.createRecord(changesInfoRecord);
                changesInfoRecord = newRecord("Clothing_category_changes_info");
            }

            // 着装变动人数比例
            Integer manNum = 0;// 着装变动后男一致人数
            Integer womanNum = 0;// 着装变动后女一致人数
            Integer manNumCount = 0;// 着装变动一致男
            Integer womanNumCount = 0;// 着装变动一致女
            List<OptionModel> optionModelList = optionManagerService.getOptionList("User_details", "clothing_classification");
            for (Map<String, Object> clothingMap : clothingList) {
                Map<String, Object> categoryMap = new HashMap<>();
                Integer clothingCode = 0;
                for (OptionModel optionModel : optionModelList) {
                    if (optionModel.getLabel().equals(clothingMap.get("newValue").toString())) {
                        clothingCode = optionModel.getValue();
                    }
                }
                // 新高警的比例怎么算
                if (clothingCode == code) {
                    if (clothingMap.get("sex").equals(1)) {
                        manNum = Integer.parseInt(clothingMap.get("num").toString()) + manNum;
                        double ratio = (double) manNum / Integer.parseInt(clothingMap.get("amountNum").toString());// 重新计算比例
                        String ratioStr = String.format("%.2f", ratio);
                        ratio = Double.parseDouble(ratioStr);
                        Integer manCount = (int) Math.round(newPromotedManNum * ratio);// 新升高警人数男
                        strengthRecord.setFieldValue("male_senior_standard", manCount);
                        promotedManNum = promotedManNum - manCount;
                        amount = amount + manCount;
                        manNumCount = manCount;
                    } else if (clothingMap.get("sex").equals(2)) {
                        womanNum = Integer.parseInt(clothingMap.get("num").toString()) + womanNum;
                        double ratio = (double) womanNum / Integer.parseInt(clothingMap.get("amountNum").toString());// 重新计算比例
                        String ratioStr = String.format("%.2f", ratio);
                        ratio = Double.parseDouble(ratioStr);
                        Integer womanCount = (int) Math.round(newPromotedWomanNum * ratio);// 新升高警人数女
                        strengthRecord.setFieldValue("female_senior_standard", womanCount);
                        promotedWomanNum = promotedWomanNum - womanCount;
                        amount = amount + womanCount;
                        womanNumCount = womanCount;
                    }
                    for (Map<String, Object> clothingMap1 : clothingList) {
                        if (clothingMap.get("oldValue").equals(clothingMap1.get("oldValue"))) {
                            if (clothingMap.get("sex").equals(1)) {
                                double ratio = Double.parseDouble(clothingMap.get("ratio").toString().replace("%", "")) / 100;
                                manNumCount = (int) Math.round(categoryNum * ratio);
                            } else if (clothingMap.get("sex").equals(2)) {
                                double ratio = Double.parseDouble(clothingMap.get("ratio").toString().replace("%", "")) / 100;
                                womanNumCount = (int) Math.round(categoryNum * ratio);
                            }
                            changesInfoRecord.setFieldValue("man_num", manNumCount);
                            changesInfoRecord.setFieldValue("woman_num", womanNumCount);
                            changesInfoRecord.setFieldValue("clothing_category", code);
                            for (OptionModel optionModel : optionModelList) {
                                if (optionModel.getLabel().equals(clothingMap.get("oldValue").toString())) {
                                    changesInfoRecord.setFieldValue("original_clothing_category", optionModel.getValue());
                                }
                            }
                        }
                    }
                    categoryMap.put("clothing", clothingMap.get("oldValue"));
                    categoryMap.put("manNumCount", manNumCount);
                    categoryMap.put("manNumCount", womanNumCount);
                }
            }
            if (ObjectUtil.isNotEmpty(changesInfoRecord.getFieldValue("man_num"))) {
                changesInfoRecord.setFieldValue("change_id", batchId);
                changesInfoRecord.setFieldValue("climate_zone", climateMap.get("climate"));
                changesInfoRecord.setFieldValue("is_high", true);
                crudService.createRecord(changesInfoRecord);
                changesInfoRecord = newRecord("Clothing_category_changes_info");
            }
            if (ObjectUtil.isEmpty(strengthRecord.getFieldValue("male_senior_standard")) || ObjectUtil.isEmpty(strengthRecord.getFieldValue("female_senior_standard"))) {
                if (ObjectUtil.isEmpty(strengthRecord.getFieldValue("male_senior_standard"))) {
                    strengthRecord.setFieldValue("male_senior_standard", 0);
                    promotedManNum = promotedManNum - promotedManNum;

                }
                if (ObjectUtil.isEmpty(strengthRecord.getFieldValue("female_senior_standard"))) {
                    strengthRecord.setFieldValue("female_senior_standard", 0);
                    promotedWomanNum = promotedWomanNum - promotedWomanNum;
                }
            }
            String directorySql = "SELECT DISTINCT(c_directory_id) as directory FROM  t_clothing_supply_standard where c_clothing_category =" + code;
            List<Map<String, Object>> directoryList = crudService.queryListBySql(directorySql);
            String detailSql = "SELECT\n" +
                    "  user_details.c_gender AS gender,\n" +
                    "  COUNT(user_details.c_gender),\n" +
                    "  user_details.c_clothing_classification as clothing\n" +
                    "FROM\n" +
                    "  t_clothing_distribution_details details\n" +
                    "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                    "  LEFT JOIN t_user_details user_details ON user_details.user_detailsid = clothing_user.c_user_detail\n" +
                    "WHERE\n" +
                    "  details.c_batch_id = '" + batchId + "'\n" +
                    "  AND details.isdeleted = 0\n" +
                    "GROUP BY\n" +
                    "  user_details.c_gender,user_details.c_clothing_classification";
            List<Map<String, Object>> detailList = crudService.queryListBySql(detailSql);
            // Integer detailMan = 0;
            // Integer detailWoman = 0;
            strengthRecord.setFieldValue("male_standard", 0);
            strengthRecord.setFieldValue("female_standard", 0);
            for (Map<String, Object> detailMap : detailList) {
                if (detailMap.get("clothing").equals(code)) {
                    if (detailMap.get("gender").equals(1)) {
                        strengthRecord.setFieldValue("male_standard", Integer.parseInt(detailMap.get("count").toString()));
                        amount += Integer.parseInt(detailMap.get("count").toString());
                        // detailMan = Integer.parseInt(detailMap.get("count").toString());
                    }
                    if (detailMap.get("gender").equals(1)) {
                        strengthRecord.setFieldValue("female_standard", Integer.parseInt(detailMap.get("count").toString()));
                        amount += Integer.parseInt(detailMap.get("count").toString());
                        // detailWoman = Integer.parseInt(detailMap.get("count").toString());
                    }
                }
            }

            // 一般变动人员
            // if (detailMan != 0 || detailWoman != 0) {
            //     changesInfoRecord.setFieldValue("man_num", detailMan);
            //     changesInfoRecord.setFieldValue("woman_num", detailWoman);
            //     changesInfoRecord.setFieldValue("climate_zone", climateMap.get("climate"));
            //     changesInfoRecord.setFieldValue("change_id", batchId);
            //     changesInfoRecord.setFieldValue("is_high", false);
            //     changesInfoRecord.setFieldValue("clothing_category", code);
            //     changesInfoRecord.setFieldValue("original_clothing_category", code);
            //     crudService.createRecord(changesInfoRecord);
            // }

            if (ObjectUtil.isEmpty(strengthRecord.getFieldValue("male_new_standard")) || ObjectUtil.isEmpty(strengthRecord.getFieldValue("female_new_standard"))) {
                if (ObjectUtil.isEmpty(strengthRecord.getFieldValue("male_new_standard"))) {
                    strengthRecord.setFieldValue("male_new_standard", 0);
                }
                if (ObjectUtil.isEmpty(strengthRecord.getFieldValue("female_new_standard"))) {
                    strengthRecord.setFieldValue("female_new_standard", 0);
                }
            }
            strengthRecord.setFieldValue("batch_id", batchId);// 批次id
            strengthRecord.setFieldValue("climate_zone", climateMap.get("climate"));// 气候区
            strengthRecord.setFieldValue("clothing_category", code);// 着装分类
            strengthRecord.setFieldValue("amount_standard", amount);// 合计
            if (amount != 0) {
                if (ObjectUtil.isNotEmpty(directoryList)) {
                    for (Map<String, Object> directoryMap : directoryList) {
                        EntityRecord entityRecord = deepCopy(strengthRecord);
                        entityRecord.setFieldValue("category_id", directoryMap.get("directory"));
                        crudService.createRecord(entityRecord);
                        //todo 第二次循环已经携带id,怎么处理?
                    }
                }

            }
        }
    }
    /**
     * 对 EntityRecord 对象进行深度拷贝
     * @param original 原始记录对象
     * @return 拷贝后的实体记录对象
     */
    public EntityRecord deepCopy(EntityRecord original) {
        EntityRecord copy = newRecord("Clothing_budget_strength");

        // 显式复制所有已知字段
        copy.setFieldValue("male_new_standard", original.getFieldValue("male_new_standard"));
        copy.setFieldValue("female_new_standard", original.getFieldValue("female_new_standard"));
        copy.setFieldValue("male_senior_standard", original.getFieldValue("male_senior_standard"));
        copy.setFieldValue("female_senior_standard", original.getFieldValue("female_senior_standard"));
        copy.setFieldValue("male_standard", original.getFieldValue("male_standard"));
        copy.setFieldValue("female_standard", original.getFieldValue("female_standard"));
        copy.setFieldValue("batch_id", original.getFieldValue("batch_id"));
        copy.setFieldValue("climate_zone", original.getFieldValue("climate_zone"));
        copy.setFieldValue("clothing_category", original.getFieldValue("clothing_category"));
        copy.setFieldValue("amount_standard", original.getFieldValue("amount_standard"));

        return copy;
    }
    @Transactional
    public List<Map<String, Object>> getDetails(Map<String, Object> map) {
        String batchId = map.get("batchId").toString();
        Integer category = DataProcessingUtil.parseInteger(map.get("category"));
        List<Map<String, Object>> list = new ArrayList<>();
        String standardSql = "SELECT\n" +
                "  directory.clothing_category_directoryid AS directoryid,\n" +
                "  directory.c_directory_name AS directory_name,\n" +
                "  directory.c_unit AS unit,\n" +
                "  directory.c_purchase_price as price,\n" +
                "  standard.c_clothing_category AS caregory,\n" +
                "  standard.c_male_standard AS male_standard,\n" +
                "  standard.c_female_standard AS female_standard,\n" +
                "  standard.c_male_senior_standard AS male_senior_standard,\n" +
                "  standard.c_female_senior_standard AS female_senior_standard,\n" +
                "  standard.c_male_new_standard AS male_new_standard,\n" +
                "  standard.c_female_new_standard AS female_new_standard,\n" +
                "  standard.c_male_new_senior_standard AS male_new_senior_standard,\n" +
                "  standard.c_female_new_senior_standard AS female_new_senior_standard\n" +
                "FROM\n" +
                "  t_clothing_supply_standard standard\n" +
                "  LEFT JOIN t_clothing_category_directory directory ON directory.clothing_category_directoryid = standard.c_directory_id\n" +
                "  WHERE standard.c_clothing_category = " + category + "\n" +
                "AND standard.isdeleted =  0 ";// 查询着装分类下品类供应标准
        List<Map<String, Object>> standardMapList = crudService.queryListBySql(standardSql);// 着装分类下的供应标准
        String directorSql = ObjectUtil.isNotEmpty(map.get("directorId")) ? "AND c_category_id = '" + map.get("directorId").toString() + "'" : "";
        String strengthSql = "SELECT\n" +
                "  *\n" +
                "FROM\n" +
                "  t_clothing_budget_strength\n" +
                "WHERE\n" +
                "  c_batch_id = '" + batchId + "'\n" +
                "  AND c_clothing_category = " + category + "\n" +
                "  AND isdeleted = 0\n" +
                directorSql;
        List<Map<String, Object>> strengthMapList = crudService.queryListBySql(strengthSql);// 查询预算实力
        if (ObjectUtil.isNotEmpty(strengthMapList)){
            for (Map<String,Object> strengthMap : strengthMapList){
                Integer maleStandard = strengthMap != null ? Integer.parseInt(strengthMap.get("c_male_standard").toString()) : 0;// 男警人数
                Integer femaleStandard = strengthMap != null ? Integer.parseInt(strengthMap.get("c_female_standard").toString()) : 0;// 女警人数
                Integer maleSeniorStandard = strengthMap != null ? Integer.parseInt(strengthMap.get("c_male_senior_standard").toString()) : 0;// 男高警
                Integer femaleSeniorStandard = strengthMap != null ? Integer.parseInt(strengthMap.get("c_female_senior_standard").toString()) : 0;// 女高警
                Integer maleNewStandard = strengthMap != null ? Integer.parseInt(strengthMap.get("c_male_new_standard").toString()) : 0;// 男新
                Integer femaleNewStandard = strengthMap != null ? Integer.parseInt(strengthMap.get("c_female_new_standard").toString()) : 0;// 女新
                String changesSql = "SELECT\n" +
                        " SUM(c_man_num) as man_num,\n" +
                        "  SUM(c_woman_num) as woman_num " +
                        "FROM\n" +
                        "  t_clothing_category_changes_info\n" +
                        "WHERE\n" +
                        "  c_change_id = '" + batchId + "'\n" +
                        "  AND c_clothing_category = " + category;
                Map<String, Object> changesMap = crudService.queryMapBySql(changesSql);
                int changesManCount = changesMap.get("man_num") != null ? Integer.parseInt(changesMap.get("man_num").toString()) : 0;
                int changesWomanCount = changesMap.get("woman_num") != null ? Integer.parseInt(changesMap.get("woman_num").toString()) : 0;
                for (Map<String, Object> standardMap : standardMapList) {
                    if (!strengthMap.get("c_category_id").toString().equals(standardMap.get("directoryid").toString())){
                        continue;
                    }
                    if (ObjectUtil.isNotEmpty(map.get("directoryId"))){
                        if (!(map.get("directoryId").toString()).equals(standardMap.get("directoryid").toString())){
                            continue;
                        }
                    }
                    Map<String, Object> dataMap = new HashMap<>();
                    int quantity = 0;
                    int amount = 0;
                    dataMap.put("directoryName", standardMap.get("directory_name"));
                    dataMap.put("unit", standardMap.get("unit"));
                    Map<String, Integer> itemMap = new HashMap<>();
                    quantity = (maleStandard * Integer.parseInt(standardMap.get("male_standard").toString())) +
                            (femaleStandard * Integer.parseInt(standardMap.get("female_standard").toString()));
                    amount += quantity;
                    itemMap.put("num", maleStandard + femaleStandard);// 一般换发人数
                    itemMap.put("quantity", quantity);
                    dataMap.put("general", itemMap);
                    itemMap = new HashMap<>();
                    quantity = (maleNewStandard * Integer.parseInt(standardMap.get("male_new_standard").toString())) +
                            (femaleNewStandard * Integer.parseInt(standardMap.get("female_new_standard").toString()));
                    amount += quantity;
                    itemMap.put("num", maleNewStandard + femaleNewStandard);// 新警应发
                    itemMap.put("quantity", quantity);
                    dataMap.put("new", itemMap);
                    itemMap = new HashMap<>();
                    String seniorSql = "SELECT\n" +
                            "  *\n" +
                            "FROM\n" +
                            "  t_clothing_category_changes_info\n" +
                            "WHERE\n" +
                            "  c_clothing_category = " + category +"\n"+
                            "  AND c_is_high = 0\n" +
                            "  and isdeleted = 0\n" +
                            "  AND  c_change_id =  '" + batchId + "'";
                    List<Map<String,Object>> seniorMapList = crudService.queryListBySql(seniorSql);
                    int seniorMan  = 0;
                    int seniorWoman = 0;
                    for (Map<String,Object> seniorMap : seniorMapList){
                        seniorMan = Integer.parseInt(seniorMap.get("c_man_num").toString());
                        seniorWoman = Integer.parseInt(seniorMap.get("c_woman_num").toString());
                    }
                    quantity = (seniorMan * Integer.parseInt(standardMap.get("male_senior_standard").toString())) +
                            (seniorWoman * Integer.parseInt(standardMap.get("female_senior_standard").toString()));
                    amount += quantity;
                    itemMap.put("num", seniorMan + seniorWoman);// 高警换发
                    itemMap.put("quantity", quantity);
                    dataMap.put("senior", itemMap);
                    itemMap = new HashMap<>();

                    quantity = (changesManCount * Integer.parseInt(standardMap.get("male_standard").toString())) +
                            (changesWomanCount * Integer.parseInt(standardMap.get("female_standard").toString()));
                    itemMap.put("num", changesManCount + changesWomanCount);
                    itemMap.put("quantity", quantity);
                    dataMap.put("changes", itemMap);
                    amount += quantity;
                    itemMap = new HashMap<>();
                    String increaseSql = "SELECT\n" +
                            " COUNT(user_details.c_gender) as num,\n" +
                            "  SUM(details.c_add_num) as addNum\n" +
                            "FROM\n" +
                            "  t_clothing_distribution_details details\n" +
                            "  LEFT JOIN t_clothing_user clothing_user ON details.c_personal_id = clothing_user.clothing_userid\n" +
                            "  LEFT JOIN t_user_details user_details on clothing_user.c_user_detail = user_details.user_detailsid\n" +
                            "WHERE\n" +
                            "  details.c_batch_id = '" + batchId + "'\n" +
                            "   AND details.c_category_id = '" + standardMap.get("directoryid").toString() + "'\n" +
                            "  AND user_details.c_clothing_classification = \n" + category +
                            "   AND details.c_add_num IS NOT NULL \n" +
                            "  AND details.isdeleted = 0 ";
                    Map<String, Object> increaseMap = crudService.queryMapBySql(increaseSql);
                    if (ObjectUtil.isNotEmpty(increaseMap) && !increaseMap.get("num").toString().equals(0)) {
                        itemMap.put("num", Integer.parseInt(increaseMap.get("num").toString()));
                        itemMap.put("quantity", increaseMap.get("addNum") != null ? Integer.parseInt(increaseMap.get("addNum").toString()) : 0);
                        amount = amount + (increaseMap.get("addNum") != null ? Integer.parseInt(increaseMap.get("addNum").toString()) : 0);
                        dataMap.put("increase", itemMap);
                    }
                    dataMap.put("amount", amount);// 数量
                    dataMap.put("price", standardMap.get("price"));// 金额
                    BigDecimal price = new BigDecimal(standardMap.get("price").toString()).multiply(BigDecimal.valueOf(amount));
                    dataMap.put("amountPrice", price);// 总金额
                    if (amount == 0) {
                        continue;
                    }
                    list.add(dataMap);
                }
            }
        }
        return list;
    }
}
