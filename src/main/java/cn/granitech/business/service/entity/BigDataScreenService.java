package cn.granitech.business.service.entity;

import cn.granitech.business.service.CrudService;
import cn.granitech.exception.ServiceException;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @Author:jqp
 * @Date:2025年5月28日16:01:23
 * @Description:数据大屏接口
 */
@Service
public class BigDataScreenService {


    /**
     * 数据操作service,用于操作实体数据
     */
    @Autowired
    CrudService crudService;

    /**
     * @Description:获取最近六个月食堂采购数量
     * @Author:jqp
     * @Date:2025年5月28日17:30:39
     * @return
     */
    public JSONObject getCanteenPurchaseTotalByMounth(){
        String SQL = " SELECT \n" +
                "    date_trunc('month', c_oper_time) AS month,\n" +
                "    COUNT(*) AS order_count\n" +
                "FROM \n" +
                "    t_canteen_purchase_order_head\n" +
                "WHERE \n" +
                "    isdeleted = 0\n" +
                "    AND c_oper_time >= date_trunc('month', CURRENT_DATE - INTERVAL '5 months')\n" +
                "GROUP BY \n" +
                "    date_trunc('month', c_oper_time)\n" +
                "ORDER BY \n" +
                "    month DESC;";
        //获取前6个月的数据（包含当月一共6个月)
        List<Map<String, Object>> maps = crudService.queryListBySql(SQL);

        //整理数据
        Map<String,Long> resultMap = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String formatStr = DateUtil.format((Date) map.get("month"), "YYYY-MM");
            resultMap.put(formatStr, (Long) map.get("order_count"));
        }
        List<YearMonth> lastNumMonths = getLastNumMonths(5);
        JSONObject result = new JSONObject().set("xdata", new JSONArray()).set("seriesData", new JSONArray());
        for (YearMonth lastNumMonth : lastNumMonths) {
            DateTime parse = DateUtil.parse(lastNumMonth.toString(), "yyyy-MM");
            result.getJSONArray("xdata").add(DateUtil.format(parse, "M月"));
            if(resultMap.containsKey(lastNumMonth.toString())){
                result.getJSONArray("seriesData").add(resultMap.get(lastNumMonth.toString()));
            }else{
                result.getJSONArray("seriesData").add(0);
            }
        }
        return  result;
//{
//	xdata: ['1月','2月','3月','4月','5月','6月'],
//	seriesData: [800, 100, 400, 200, 700, 600]
//}
    }

    /**
     * @Description:获取最近六个月食堂采购金额
     * @Author:jqp
     * @Date:2025年5月28日18:03:29
     * @return
     */
    public JSONObject getCanteenPurchasePriceByMounth(){
        String SQL = "SELECT \n" +
                "    date_trunc('month', c_oper_time) AS month,\n" +
                "    SUM(c_total_price) AS price\n" +
                "FROM \n" +
                "    t_canteen_purchase_order_head\n" +
                "WHERE \n" +
                "    isdeleted = 0\n" +
                "    AND c_oper_time >= date_trunc('month', CURRENT_DATE - INTERVAL '5 months')\n" +
                "GROUP BY \n" +
                "    date_trunc('month', c_oper_time)\n" +
                "ORDER BY \n" +
                "    month;";
        //获取前6个月的数据（包含当月一共6个月)
        List<Map<String, Object>> maps = crudService.queryListBySql(SQL);

        //整理数据
        Map<String, BigDecimal> resultMap = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String formatStr = DateUtil.format((Date) map.get("month"), "YYYY-MM");
            resultMap.put(formatStr, (BigDecimal) map.get("price"));
        }
        List<YearMonth> lastNumMonths = getLastNumMonths(5);
        JSONArray arr = new JSONArray();
        arr.add(new JSONObject().set("name","未使用").set("data",new JSONArray()));

        JSONObject result = new JSONObject().set("categories", new JSONArray()).set("series", arr);
        for (YearMonth lastNumMonth : lastNumMonths) {
            DateTime parse = DateUtil.parse(lastNumMonth.toString(), "yyyy-MM");
            result.getJSONArray("categories").add(DateUtil.format(parse, "M月"));
            if(resultMap.containsKey(lastNumMonth.toString())){
                result.getJSONArray("series").getJSONObject(0).getJSONArray("data").add(resultMap.get(lastNumMonth.toString()));
            }else{
                result.getJSONArray("series").getJSONObject(0).getJSONArray("data").add(0);
            }
        }
        return  result;
//        {
//        categories:['1月','2月','3月','4月','5月','6月'],
//        series:[
//            {
//                name: '未使用',
//                data: [1,5,4,3,2,3]
//            },
//        ]
//    }
    }

    /**
     * @Description:获取消耗品统计七个月份
     * @Author:jqp
     * @Date:2025年5月28日18:03:29
     * @return
     */
    public JSONObject getConsumableOutCountByMounth(){
        String SQL = "SELECT \n" +
                "    to_char(h.c_oper_time, 'YYYY-MM') AS month,\n" +
                "    SUM(i.c_oper_number) AS c_oper_number\n" +
                "FROM \n" +
                "    t_consumable_out_head h\n" +
                "JOIN \n" +
                "    t_consumable_out_item i ON h.consumable_out_headid = i.mdconsumable_out_headid\n" +
                "WHERE \n" +
                "    h.isdeleted = 0\n" +
                "    AND h.c_oper_time >= date_trunc('month', CURRENT_DATE - INTERVAL '6 months')  \n" +
                "GROUP BY \n" +
                "    to_char(h.c_oper_time, 'YYYY-MM')\n" +
                "ORDER BY \n" +
                "    month DESC;";
        //获取前7个月数据 （包含当前月一共7个月)
        List<Map<String, Object>> maps = crudService.queryListBySql(SQL);


        Map<String,BigDecimal> resultMap = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String key  = (String) map.get("month");
            BigDecimal value = (BigDecimal) map.get("c_oper_number");
            resultMap.put(key, value);
        }

        List<YearMonth> lastNumMonths = getLastNumMonths(6);

        JSONArray arr = new JSONArray();
        arr.add(new JSONObject().set("name","AA").set("data",new JSONArray()));
        JSONObject result = new JSONObject().set("categories", new JSONArray()).set("series", arr);

        for (YearMonth lastNumMonth : lastNumMonths) {
            DateTime parse = DateUtil.parse(lastNumMonth.toString(), "yyyy-MM");
            result.getJSONArray("categories").add(DateUtil.format(parse, "M月"));
            if(resultMap.containsKey(lastNumMonth.toString())){
                result.getJSONArray("series").getJSONObject(0).getJSONArray("data").add(resultMap.get(lastNumMonth.toString()));
            }else{
                result.getJSONArray("series").getJSONObject(0).getJSONArray("data").add(0);
            }
        }
        return result;
        //{
        //        categories:['1月','2月','3月','4月','5月','6月','7月'],
        //        series:[
        //            {
        //                name: 'AA',
        //                data: [17,27,18,14,32,26,16]
        //            }
        //        ]
        //    }

    }


    /**
     * @Description:获取用房超标统计
     * @Author:jqp
     * @Date:2025年6月12日14:03:41
     * @param unitId 单位id
     * @return
     * exceedArea 超标总面积 BigDecimal
     * exceedPeopleCount 超标总人数 Integer
     * unitExceedPeopleArea 各单位超标面积 List
     */
    public JSONObject getExcessiveUseHouseTop(String unitId){
        if(StrUtil.isBlank(unitId)){ //防止后面插入 in条件的值为空
            throw new ServiceException("unitId不可为空");
        }
        //先根据单位id 查询下级单位列表
        String queryChildUnitSQL = "SELECT\n" +
                "  unitid\n" +
                "FROM\n" +
                "  t_unit\n" +
                "WHERE\n" +
                "  isdeleted = 0\n" +
                "  AND c_parent_id = '%s'";
        List<Map<String, Object>> unitIds = crudService.queryListBySql(String.format(queryChildUnitSQL,unitId));
        List<String> unitIdList = unitIds.stream().map(item -> (String)item.get("unitid")).collect(Collectors.toList());
        unitIdList.add(unitId);//包含本单位 即使没有查到子级id 也能有一个值 不让后面in条件为空报错
        String collect = unitIdList.stream().collect(Collectors.joining("','", "'", "'"));

        String SQL = "SELECT\n" +
                "  u.unitid,\n" +
                "  u.c_unit_name,\n" +
                "  rer.real_estate_roomid,\n" +
                "  rer.c_used_area,\n" +
                "  rerpl.real_estate_room_people_linkid,\n" +
                "  rerpl.c_people_name,\n" +
                "  rerpl.c_standard_area\n" +
                "FROM\n" +
                "  t_real_estate_room rer\n" +
                "  JOIN t_real_estate_room_people_link rerpl ON rerpl.mdreal_estate_roomid = rer.real_estate_roomid\n" +
                "  JOIN t_unit u ON u.unitid = rer.c_use_unit_id\n" +
                "WHERE\n" +
                "  rer.isdeleted = 0\n" +
                "  AND rerpl.isdeleted = 0\n" +
                "  AND u.isdeleted = 0\n" +
                "  AND rer.c_use_unit_id IN (%s)";
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL,collect));
        //处理roomid和对应的使用面积的映射
        Map<String, BigDecimal> roomMap = maps.stream()
                .collect(Collectors.toMap(
                        item -> (String) item.get("real_estate_roomid"),  // Key 提取
                        item -> (BigDecimal) item.get("c_used_area"),     // Value 提取
                        (existing, replacement) -> existing              // 冲突处理（如果 key 重复，保留旧值）
                ));

        Map<String, List<Map<String, Object>>> groupMap = maps.stream()
                .collect(Collectors.groupingBy(
                        map -> (String) map.get("real_estate_roomid")  // 按 real_estate_roomid 分组
                ));
        //这个里面 key为 单位id  value的Map里面 两个key 一个是name这个记录单位名称 一个value为超标面积
        Map<String,Map<String,Object>> resultMap = new HashMap<>();
        final BigDecimal[] exceedArea = {BigDecimal.ZERO};//超标的总面积
        AtomicReference<Integer> exceedPeopleCount = new AtomicReference<>(0);//超标的人数
        //遍历这个整理后的map
        groupMap.forEach((key,value) ->{
            //计算这个房间下的所有人员的标准面积之和
            BigDecimal cStandardAreaSum = value.stream().map(item -> (BigDecimal) item.get("c_standard_area")).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal useArea = roomMap.get(key);//这个房间的使用面积
            //比较房间使用面积和人员标准面积之和
            if(useArea.compareTo(cStandardAreaSum)>0){
                exceedPeopleCount.set(exceedPeopleCount.get() + value.size());//加超标人数
                exceedArea[0] = exceedArea[0].add(useArea.subtract(cStandardAreaSum).abs());//加超标面积
                if(!value.isEmpty()){
                    String unitid = (String) value.get(0).get("unitid");//单位id
                    String unitName = (String) value.get(0).get("c_unit_name");//单位名称

                    if(resultMap.containsKey(unitid)){//如果房间使用面积大于 则标记为超标
                        Map<String, Object> map = resultMap.get(unitid);
                        map.put("value",useArea.subtract(cStandardAreaSum).abs().add((BigDecimal) map.get("value")));
                        resultMap.put(unitid,map);
                    }else{
                        Map<String,Object> map = new HashMap<>();
                        map.put("name",unitName);
                        map.put("value",useArea.subtract(cStandardAreaSum).abs());
                        resultMap.put(unitid,map);
                    }
                }
            }
        });

        JSONObject result = new JSONObject();
        result.set("exceedArea",exceedArea[0]);
        result.set("exceedPeopleCount",exceedPeopleCount.get());
        result.set("unitExceedPeopleArea",resultMap.values().stream().sorted((o1, o2) -> {
            BigDecimal o1Val = (BigDecimal)o1.get("value");
            BigDecimal o2Val = (BigDecimal)o2.get("value");
            return o1Val.compareTo(o2Val);
        }).collect(Collectors.toList()));
        return result;
    }

    /**
     * @Description:获取用房增长趋势
     * @Author:jqp
     * @Date:2025年6月12日18:10:23
     * @param unitId 单位id
     * @return
     */
    public JSONObject getUseHouseTrend(String unitId){
        List<String> years = getYear(6);
        //办公楼
        String SQL1 = "SELECT c_built_year,COUNT(*) FROM t_real_estate_building where isdeleted = 0 AND c_purpose = 1 AND c_unit_id = '%s' GROUP BY c_built_year";
        //业务楼
        String SQL2 = "SELECT c_built_year,COUNT(*) FROM t_real_estate_building where isdeleted = 0 AND c_purpose = 2 AND c_unit_id = '%s' GROUP BY c_built_year";

        //办公楼数量 按建成年代分组
        List<Map<String, Object>> map1 = crudService.queryListBySql(String.format(SQL1,unitId));
        //业务楼数量 按建成年代分组
        List<Map<String, Object>> map2 = crudService.queryListBySql(String.format(SQL2, unitId));

        //key 是年份 value是数量
        Map<String, Long> bangong = map1.stream().collect(Collectors.toMap(
                key -> (String) key.get("c_built_year"),
                value -> (Long) value.get("count")
        ));
        //key 是年份 value是数量
        Map<String, Long> yewu = map2.stream().collect(Collectors.toMap(
                key -> (String) key.get("c_built_year"),
                value -> (Long) value.get("count")
        ));

        JSONArray bangongArray = new JSONArray();
        JSONArray yewuArray = new JSONArray();
        for (String year : years) {
            bangongArray.add(bangong.getOrDefault(year,0L));
            yewuArray.add(yewu.getOrDefault(year,0L));
        }
        JSONObject result = new JSONObject();
        result.set("categories",years);
        JSONArray array = new JSONArray();
        array.add(new JSONObject().set("name","办公楼").set("data",bangongArray));
        array.add(new JSONObject().set("name","业务楼").set("data",yewuArray));
        result.set("series",array);
        return result;
    }

    /**
     * 获取当前年份 以及前num年
     * @param num
     * @return
     */
    public static List<String> getYear(int num){
        int year = DateUtil.year(new Date());
        List<Integer> yearList = new ArrayList<>();
        for(int i = num;i>=0;i--){
            yearList.add(year-i);
        }
        return yearList.stream().map(Object::toString).collect(Collectors.toList());
    }
    /**
     * 获取当前月以及变量数量月份
     * 例：num=5 返回一共六个月 包含本月以及前5个月
     * @param num 获取月份数量
     * @return
     */
    public static List<YearMonth> getLastNumMonths(int num) {
        List<YearMonth> months = new ArrayList<>();
        YearMonth current = YearMonth.now();

        for (int i = num; i >= 0; i--) {
            months.add(current.minusMonths(i));
        }
        return months;
    }
    /**
     * 获取子级单位
     * @param parentUnitId 子级单位id
     * @param administrativeCode 行政区域编码
     * @Author:jqp
     * @Date:2025年6月12日18:30:21
     * @return
     */
    public List<Map<String, Object>> getChildUnit(String parentUnitId,String administrativeCode){
        String SQL = " SELECT * FROM t_unit WHERE isdeleted = 0 AND c_parent_id = '%s'";
        //c_administrative_code
        List<Map<String, Object>> maps;
        if(StrUtil.isNotBlank(administrativeCode)){
            SQL += " AND c_administrative_code = '%s'";
            maps = crudService.queryListBySql(String.format(SQL, parentUnitId, administrativeCode));
        }else{
            maps = crudService.queryListBySql(String.format(SQL,parentUnitId));
        }
        return maps;
    }

    /**
     * 获取单位信息
     * @param unitId 单位id
     * @Author:jqp
     * @Date:2025年6月15日16:25:02
     * @return
     */
    public Map<String, Object> getUnitInfo(String unitId){
        String SQL = "SELECT * FROM t_unit WHERE isdeleted = 0 AND unitid = '%s'";
        Map<String, Object> unitInfo = crudService.queryMapBySql(String.format(SQL,unitId));
        return unitInfo;
    }
}
