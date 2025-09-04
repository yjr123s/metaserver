package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.OptionManagerService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 各个表单上面的统计
 */
@RestController
@RequestMapping("/reform")
public class ReformController {
    @Autowired
    private CrudService crudService;
    @Autowired
    OptionManagerService optionManagerService;

    /**
     * 输改人员信息表单
     * @return
     */
    @GetMapping("/select")
    public ResponseBean<List<Map<String,Object>>> select() {
        String sql ="SELECT c_police_source ,count(*) value from t_user_details where isdeleted=0 "
                + "and c_police_source is not null group by c_police_source";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        List<OptionModel> optionList = optionManagerService.getOptionList("User_details", "police_source");
        Map<Integer, String> optionMap = optionList.stream()
                .collect(Collectors.toMap(
                        OptionModel::getValue,
                        OptionModel::getLabel,
                        (existing, replacement) -> existing // 或者 (existing, replacement) -> replacement
                ));
        for (Map<String, Object> map : maps){
            map.put("label", optionMap.get(Integer.parseInt(map.get("c_police_source").toString())));
        }
        for (Map.Entry<Integer, String> entry : optionMap.entrySet()) {
            Integer key = entry.getKey();
            boolean exists = maps.stream().anyMatch(map -> key.equals(Integer.parseInt(map.get("c_police_source").toString())));

            // 如果 maps 中没有该 key，则创建一个新的 map 并添加进去
            if (!exists) {
                Map<String, Object> newMap = new HashMap<>();
                newMap.put("c_police_source", key.toString());
                newMap.put("value", 0); // 默认值为 0 或者其他合适的默认值
                newMap.put("label", entry.getValue());
                maps.add(newMap);
            }
        }
        return ResponseHelper.ok(maps);
    }


    /**
     * 发放人员信息表单
     */
    @GetMapping("/selectlusse")
    public ResponseBean<List<Map<String,Object>>> selectlusse() {
        String sql ="SELECT c_status_info ,count(*) value from t_clothing_distributionpersonnel where isdeleted=0 "
                + "and c_status_info is not null group by c_status_info";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_distributionpersonnel","status_info");
        Map<Integer, String> optionMap = optionList.stream()
                .collect(Collectors.toMap(
                        OptionModel::getValue,
                        OptionModel::getLabel,
                        (existing, replacement) -> existing // 或者 (existing, replacement) -> replacement
                ));
        for (Map<String, Object> map : maps){
            map.put("label", optionMap.get(Integer.parseInt(map.get("c_status_info").toString())));
        }
        return ResponseHelper.ok(maps);
    }

    /**
     * 分配任务表单
     */
    @GetMapping("/task")
    public ResponseBean<List<Map<String,Object>>> task() {
        String sql ="SELECT \n" +
                "    tpb.c_batch_type AS type,\n" +
                "    SUM(ccp.c_allocate_num) AS value  \n" +
                "FROM \n" +
                "    t_clothing_plan_batch tpb  \n" +
                "JOIN \n" +
                "    t_clothing_contract_production ccp   \n" +
                "ON \n" +
                "    tpb.clothing_plan_batchId = ccp.c_plan_batch_id  \n" +
                "WHERE\n" +
                "    tpb.isdeleted=0 AND ccp.isdeleted=0 "+
                " GROUP BY \n" +
                "    tpb.c_batch_type;                \n";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_plan_batch","batch_type");
        Map<Integer, String> optionMap = optionList.stream()
                .collect(Collectors.toMap(
                        OptionModel::getValue,
                        OptionModel::getLabel,
                        (existing, replacement) -> existing // 或者 (existing, replacement) -> replacement
                ));
        for (Map<String, Object> map : maps){
            map.put("name", optionMap.get(Integer.parseInt(map.get("type").toString())));
        }
        return ResponseHelper.ok(maps);
    }

    /**
     * 生产任务年份统计
     * @return
     */
    @GetMapping("/task/year")
    public ResponseBean<Map<String, List<Object>>> taskByYear() {
        String sql = "SELECT \n" +
                "    tpb.c_plan_year AS date,\n" +
                "    tpb.c_batch_type AS type,\n" +
                "    SUM(ccp.c_allocate_num) AS value\n" +
                "FROM \n" +
                "    t_clothing_plan_batch tpb\n" +
                "JOIN \n" +
                "    t_clothing_contract_production ccp\n" +
                "ON \n" +
                "    tpb.clothing_plan_batchId = ccp.c_plan_batch_id\n" +
                "WHERE \n" +
                "    tpb.isdeleted = 0 AND ccp.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    tpb.c_plan_year,\n" +
                "    tpb.c_batch_type\n" +
                "ORDER BY \n" +
                "    date DESC,\n" +
                "    type;";

        List<Map<String, Object>> maps = crudService.queryListBySql(sql);

        // 构建返回结构
        Map<Integer, Map<Integer, Integer>> yearTypeValueMap = new LinkedHashMap<>();
        Set<Integer> years = new LinkedHashSet<>();

        for (Map<String, Object> map : maps) {
            Integer year = Integer.parseInt(map.get("date").toString());
            Integer type = ((Number) map.get("type")).intValue();
            Integer value = ((Number) map.get("value")).intValue();

            years.add(year);
            yearTypeValueMap.computeIfAbsent(year, k -> new HashMap<>()).put(type, value);
        }

        // 获取所有出现的 type 并排序
        final List<Integer> allTypes = maps.stream()
                .map(map -> ((Number) map.get("type")).intValue())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 构建最终返回结构
        Map<String, List<Object>> result = new HashMap<>();
        result.put("year", new ArrayList<>(years));

        for (Integer type : allTypes) {
            List<Object> values = years.stream()
                    .map(year -> yearTypeValueMap.getOrDefault(year, Collections.emptyMap()).get(type))
                    .collect(Collectors.toList());
            result.put("value" + type, values);
        }

        return ResponseHelper.ok(result);
    }
    /**
     * 计划批次统计1
     */
    @GetMapping("/plan")
    public ResponseBean<List<Map<String, Object>>> plan() {
        String sql = "SELECT " +
                "SUM(CASE WHEN NOW() < c_start_date THEN 1 ELSE 0 END) AS value1, " +
                "SUM(CASE WHEN NOW() BETWEEN c_start_date AND c_end_date THEN 1 ELSE 0 END) AS value2, " +
                "SUM(CASE WHEN NOW() > c_end_date THEN 1 ELSE 0 END) AS value3 " +
                "FROM t_clothing_plan_batch WHERE isdeleted = 0";

        Map<String, Object> result = crudService.queryMapBySql(sql);

        List<Map<String, Object>> responseList = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();

        // 使用数组或列表统一管理状态名称和对应的字段
        String[][] statusMapping = {
                {"未开始", "value1"},
                {"进行中", "value2"},
                {"已结束", "value3"}
        };

        for (String[] mapping : statusMapping) {
            item.clear();
            item.put("name", mapping[0]);
            item.put("value", Optional.ofNullable(result.get(mapping[1])).map(Object::toString).orElse("0"));
            responseList.add(new HashMap<>(item)); // 避免引用复用问题
        }

        return ResponseHelper.ok(responseList);
    }
    @GetMapping("/plan/batch")
    public ResponseBean<Map<String, List<Object>>> planYear(){
        String sql = "SELECT\n" +
                "  c_plan_year date,\n" +
                "  c_batch_type type,\n" +
                "  COUNT ( * ) \n" +
                "VALUE\n" +
                "  \n" +
                "FROM\n" +
                "  t_clothing_plan_batch \n" +
                "WHERE\n" +
                "  isdeleted = 0 \n" +
                "GROUP BY\n" +
                "  c_plan_year,\n" +
                "  c_batch_type"+
                " ORDER BY c_plan_year asc";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);

        // 构建返回结构
        Map<Integer, Map<Integer, Integer>> yearTypeValueMap = new LinkedHashMap<>();
        Set<Integer> years = new LinkedHashSet<>();

        for (Map<String, Object> map : maps) {
            Integer year = Integer.parseInt(map.get("date").toString());
            Integer type = Integer.parseInt(map.get("type").toString());
            Integer value = Integer.parseInt(map.get("value").toString());


            years.add(year);
            yearTypeValueMap.computeIfAbsent(year, k -> new HashMap<>()).put(type, value);
        }

        // 获取所有出现的 type 并排序
        final List<Integer> allTypes = maps.stream()
                .map(map -> ((Number) map.get("type")).intValue())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 构建最终返回结构
        Map<String, List<Object>> result = new HashMap<>();
        result.put("year", new ArrayList<>(years));

        for (Integer type : allTypes) {
            List<Object> values = years.stream()
                    .map(year -> {
                        Map<Integer, Integer> innerMap = yearTypeValueMap.getOrDefault(year, Collections.emptyMap());
                        return innerMap.getOrDefault(type, 0); // 这里设置默认值为 0
                    })
                    .collect(Collectors.toList());
            result.put("value" + type, values);
        }

        return ResponseHelper.ok(result);
    }

    /**
     * 合同登记
     * Clothing_contract_info
     */
    @GetMapping("/contract")
    public ResponseBean<Map<String, List<Object>>> contract() {
        String sql="SELECT \n" +
                "    EXTRACT(YEAR FROM c_signing_date) AS signing_year,  \n" +
                "   c_type_info,   SUM(c_contract_amount) AS total_contract_amount     \n" +
                "FROM \n" +
                "    \"t_clothing_contract_info\" \n" +
                "WHERE \n" +
                "    isdeleted = 0                                      \n" +
                "GROUP BY \n" +
                "    EXTRACT(YEAR FROM c_signing_date),c_type_info                   \n" +
                "ORDER BY \n" +
                "    signing_year";
        ;
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        Map<Integer, Map<Integer, Integer>> yearTypeValueMap = new LinkedHashMap<>();
        Set<Integer> years = new LinkedHashSet<>();

        for (Map<String, Object> map : maps) {
            Integer year = Integer.parseInt(map.get("signing_year").toString());
            Integer type = Integer.parseInt(map.get("c_type_info").toString());
            Integer intValue = ((Double) (Double.parseDouble(map.get("total_contract_amount").toString()))).intValue();


            years.add(year);
            yearTypeValueMap.computeIfAbsent(year, k -> new HashMap<>()).put(type, intValue);
        }

        // 获取所有出现的 type 并排序
        final List<Integer> allTypes = maps.stream()
                .map(map -> ((Number) map.get("c_type_info")).intValue())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        // 构建最终返回结构
        Map<String, List<Object>> result = new HashMap<>();
        result.put("year", new ArrayList<>(years));

        for (Integer type : allTypes) {
            List<Object> values = years.stream()
                    .map(year -> {
                        Map<Integer, Integer> innerMap = yearTypeValueMap.getOrDefault(year, Collections.emptyMap());
                        return innerMap.getOrDefault(type, 0); // 这里设置默认值为 0
                    })
                    .collect(Collectors.toList());
            result.put("value" + type, values);
        }

        return ResponseHelper.ok(result);
    }
    @GetMapping("/contract/select")
    public ResponseBean<List<Map<String,Object>>> contractselect() {
        String sql ="SELECT \n" +
                "   \n" +
                "    c_type_info, \n" +
                "    COUNT(*) AS VALUE    \n" +
                "FROM \n" +
                "    \"t_clothing_contract_info\" \n" +
                "WHERE \n" +
                "    isdeleted = 0                                      \n" +
                "GROUP BY \n" +
                "   c_type_info ";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_contract_info", "type_info");
        Map<Integer, String> optionMap = optionList.stream()
                .collect(Collectors.toMap(
                        OptionModel::getValue,
                        OptionModel::getLabel,
                        (existing, replacement) -> existing // 或者 (existing, replacement) -> replacement
                ));
        for (Map<String, Object> map : maps){
            map.put("name", optionMap.get(Integer.parseInt(map.get("c_type_info").toString())));
        }
        return ResponseHelper.ok(maps);
    }


    /**
     * 到货登记
     * @return
     */
    @GetMapping("/daohuo")
    public ResponseBean<List<Map<String,Object>>> daohuo() {
        String sql ="SELECT c_mandate_state ,count(*) value from t_clothing_collection_mandate where isdeleted=0 "
                + "and c_mandate_state is not null group by c_mandate_state";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);
        List<OptionModel> optionList = optionManagerService.getOptionList("Clothing_collection_mandate", "mandate_state");
        Map<Integer, String> optionMap = optionList.stream()
                .collect(Collectors.toMap(
                        OptionModel::getValue,
                        OptionModel::getLabel,
                        (existing, replacement) -> existing // 或者 (existing, replacement) -> replacement
                ));
        for (Map<String, Object> map : maps){
            map.put("label", optionMap.get(Integer.parseInt(map.get("c_mandate_state").toString())));
        }
        return ResponseHelper.ok(maps);
    }

}

