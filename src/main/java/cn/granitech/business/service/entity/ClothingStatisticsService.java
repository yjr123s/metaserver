package cn.granitech.business.service.entity;

import cn.granitech.business.query.CompatibleHelper;
import cn.granitech.business.service.BaseService;
import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.enumration.ClothingEntityEnum;
import cn.hutool.core.util.ObjectUtil;
import org.nutz.dao.entity.annotation.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClothingStatisticsService extends BaseService {

    @Autowired
    private CrudService crudService;

    @Autowired
    private OptionManagerService optionManagerService;

    @Transactional
    public List<Map<String, Object>> newPoliceStatistics(Map<String,Object> clothingMap) {
        Integer startDate = Integer.parseInt(clothingMap.get("startDate").toString());
        Integer endDate = Integer.parseInt(clothingMap.get("endDate").toString());
        List<Integer> clothingList = new ArrayList<>();
        if (clothingMap.get("clothingList") instanceof  List && ObjectUtil.isNotEmpty(clothingMap.get("clothingList"))){
            clothingList = (List<Integer>)clothingMap.get("clothingList");
        }
        List<Map<String, Object>> list = new ArrayList<>();
        LocalDate localDateStart = LocalDate.of(startDate, 1, 1);
        LocalDate localDateEnd = LocalDate.of(endDate + 1, 1, 1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dateStart = localDateStart.format(formatter);
        String dateEnd = localDateEnd.format(formatter);
        String clothing = clothingList.stream().map(Object::toString).collect(Collectors.joining(","));

        String sumSql = "SELECT\n" +
                "  count(*)\n" +
                "FROM\n" +
                "  t_user_details\n" +
                "WHERE\n" +
                "  c_increase_date > " + "'" + dateStart + "'\n" +
                "  AND c_increase_date < " + "'" + dateEnd + "'\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_clothing_classification IN ("+ clothing +")\n" +
                "  AND c_increase_date = c_first_release_date\n" ;
        Map<String, Object> numMap = crudService.queryMapBySql(sumSql);
        if (ObjectUtil.isEmpty(numMap.get("count"))) {
            return null;
        }
        Integer num = Integer.parseInt(numMap.get("count").toString());
        String sql = "SELECT\n" +
                "  c_clothing_classification as clothingName,\n" +
                "  c_gender as sex,\n" +
                "  COUNT(c_gender) as num\n" +
                "FROM\n" +
                "  t_user_details\n" +
                "WHERE\n" +
                "  c_increase_date > " + "'" + dateStart + "'\n" +
                "  AND c_increase_date < " + "'" + dateEnd + "'\n" +
                "  AND c_increase_date = c_first_release_date\n" +
                "  AND isdeleted = 0\n" +
                "  AND c_clothing_classification IN ("+ clothing +")\n"+
                "  GROUP BY c_clothing_classification,c_gender";
        System.out.println("测试" + sumSql + num);
        List<Map<String, Object>> dataMap = crudService.queryListBySql(CompatibleHelper.getCompatibleSql(sql));


        for (Map<String, Object> data : dataMap) {
            Integer i = Integer.parseInt( data.get("num").toString());
            double ratioDouble = ((double) i / num) * 100;
            String ratio = String.format("%.2f", ratioDouble ) + "%";
            Map<String,Object> entityEnum = ClothingEntityEnum.fromCode(Integer.parseInt( data.get("clothingName").toString()));
            Map<String, Object> map = new HashMap<>();
            map.put("clothing", entityEnum);//着装分类
            map.put("sex", (Integer)data.get("sex") );//性别 1 男 2 女
            map.put("num", data.get("num"));//人数
            map.put("ratio", ratio);//比例
            list.add(map);
        }
        return list;
    }

    @Transactional
    public List<Map<String, Object>> clothingStatistics(Map<String,Object> clothingMap) {
        Integer startDate = Integer.parseInt(clothingMap.get("startDate").toString());
        Integer endDate = Integer.parseInt(clothingMap.get("endDate").toString());
        List<Integer> clothingList = new ArrayList<>();
        Map<Integer, String> option = getOption("User_details", "clothing_classification");
        if (clothingMap.get("clothingList") instanceof  List && ObjectUtil.isNotEmpty(clothingMap.get("clothingList"))){
            clothingList = (List<Integer>)clothingMap.get("clothingList");
        }
        List<String> iList = new ArrayList<>();
        for (Integer i : clothingList){
            iList.add(option.get(i));
        }
        String clothing = iList.stream().map(Objects::toString).collect(Collectors.joining("','"));
        List<Map<String, Object>> list = new ArrayList<>();
        LocalDate localDateStart = LocalDate.of(startDate, 1, 1);
        LocalDate localDateEnd = LocalDate.of(endDate + 1, 1, 1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dateStart = localDateStart.format(formatter);
        String dateEnd = localDateEnd.format(formatter);

        String sumSql = "SELECT\n" +
                "    COUNT(*)\n" +
                "  FROM\n" +
                "    t_clothing_personnel_history personnel\n" +
                "    LEFT JOIN t_clothing_user clothing ON personnel.c_personnel_id = clothing.clothing_userId\n" +
                "    LEFT JOIN t_user_details details ON clothing.c_user_detail = details.user_detailsid\n" +
                "  WHERE\n" +
                "    personnel.isdeleted = 0\n" +
                "  AND personnel.c_update_type = 2\n" +
                "  AND personnel.c_update_date >" + "'" + dateStart + "'\n" +
                "  AND personnel.c_update_date < " + "'" + dateEnd + "'"+
                "  AND personnel.c_new_value IN ("+ "'"+clothing + "'"+")\n" ;
        Map<String, Object> numMap = crudService.queryMapBySql(sumSql);
        if (ObjectUtil.isEmpty(numMap.get("count"))) {
            return null;
        }
        String sql = "  SELECT\n" +
                "    personnel.c_old_value AS oldValue,\n" +
                "    personnel.c_new_value AS newValue,\n" +
                "    details.c_gender AS sex,\n" +
                "    COUNT(details.c_gender) AS num\n" +
                "  FROM\n" +
                "    t_clothing_personnel_history personnel\n" +
                "    LEFT JOIN t_clothing_user clothing ON personnel.c_personnel_id = clothing.clothing_userId  and clothing.isdeleted=0\n" +
                "    LEFT JOIN t_user_details details ON clothing.c_user_detail = details.user_detailsid and details.isdeleted=0\n" +
                "  WHERE\n" +
                "    personnel.isdeleted = 0\n" +
                "  AND personnel.c_update_type = 2\n" +
                "  AND personnel.c_update_date >" + "'" + dateStart + "'\n" +
                "  AND personnel.c_update_date < " + "'" + dateEnd + "'\n" +
                "  AND personnel.c_new_value IN ("+ "'"+clothing + "'"+")\n" +
                "  GROUP BY\n" +
                "    details.c_gender,\n" +
                "    personnel.c_old_value,\n" +
                "    personnel.c_new_value";
        Integer num = Integer.parseInt( numMap.get("count").toString());
        List<Map<String, Object>> dataMap = crudService.queryListBySql(CompatibleHelper.getCompatibleSql(sql));
        for (Map<String, Object> data : dataMap) {
            if(ObjectUtil.isNotEmpty(data.get("sex"))){
                Map<String, Object> map = new HashMap<>();
                Integer i = Integer.parseInt( data.get("num").toString());
                double ratioDouble = ((double) i / num) * 100;
                String ratio = String.format("%.2f", ratioDouble ) + "%";
                map.put("oldValue", data.get("oldValue"));
                map.put("newValue", data.get("newValue"));
                map.put("sex",  data.get("sex"));
                map.put("num", data.get("num"));
                map.put("amountNum", num);
                map.put("ratio", ratio);
                list.add(map);
            }
        }
        return list;
    }

    public Map<Integer,String> getOption(String entityName,String fieldName){
        List<OptionModel> optionModelList = optionManagerService.getOptionList(entityName, fieldName);
        Map<Integer,String> optionMap = new HashMap<>();
        for (OptionModel optionModel : optionModelList){
            optionMap.put(optionModel.getValue(),optionModel.getLabel());
        }
        return optionMap;
    }
}
