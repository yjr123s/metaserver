package cn.granitech.business.service;

import cn.granitech.business.plugins.trigger.TriggerLock;
import cn.granitech.business.plugins.trigger.TriggerService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.WeekDateUtil;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.CanteenWarehousingSql;
import cn.granitech.web.controller.UserController;
import cn.granitech.web.enumration.TriggerWhenEnum;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.checkerframework.checker.units.qual.A;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 食堂管理
 */
@Service
public class CanteenWarehousingService {
    @Autowired
    private CrudService crudService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    PluginService pluginService;
    @Resource
    HttpServletRequest request;
    @Resource
    private UserController userController;
    @Resource
    private ThreadPoolExecutor threadPoolExecutor;
    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    CallerContext callerContext;

    /**
     * 查询入库明细
     * @param conditions
     * @return
     */
    public Map<String, Object> receiptDetails(Map<String, Object> conditions) {
        Integer receiptDetailType = DataProcessingUtil.parseInteger(conditions.get("receiptDetailType"));//类型 1采购入库 2其他入库
        Object startDateTime = conditions.get("startDateTime");//开始时间
        Object endDateTime = conditions.get("endDateTime");//结束时间
        Integer pageNo = DataProcessingUtil.parseInteger(conditions.get("pageNo"));//当前页
        Integer pageSize = DataProcessingUtil.parseInteger(conditions.get("pageSize"));//显示的条数
        List<Map<String,Object>> result;
        Long totalCount;
        if (receiptDetailType==1){//采购入库
            result= crudService.queryListBySql(CanteenWarehousingSql.queryPurchaseReceiptDetailsSql(startDateTime,endDateTime,pageNo,pageSize));
            Map<String, Object> map = crudService.queryMapBySql(CanteenWarehousingSql.getPurchaseReceiptDetailsTotalCountSql(startDateTime, endDateTime));
            totalCount =(Long) map.get("totalCount");
        }else{//其他入库
            result=crudService.queryListBySql(CanteenWarehousingSql.otherPurchaseDetailsSql(startDateTime,endDateTime,pageNo,pageSize));
            Map<String, Object> map = crudService.queryMapBySql(CanteenWarehousingSql.getOtherPurchaseDetailsTotalCountSql(startDateTime, endDateTime));
            totalCount =(Long) map.get("totalCount");
        }
        Map<String,Object> resultMap=new HashMap<>();
        resultMap.put("total", totalCount);
        resultMap.put("resultList", result);
        return resultMap;
    }



    //查询菜谱情况
    public Map<String, Object> selectCurrentMenu(Map<String, Object> conditions) {
        //获取当前登录用户信息的userId

        ResponseBean<Map<String, Object>> responseBean = userController.getLoginUser(null, request);
        Object userId = responseBean.getData().get(UserService.USER_ID);
        Map<String, Object> resultMap = new HashMap<>();
        //获取对应时间
        Object date = conditions.get("date");
        //获取对应菜名
        Object cDishesDsec = conditions.get("c_dishes_dsec");
        String sql = "select autoid,canteen_cookbookid,c_dishes_dsec,c_dishes_type,c_dishes_photo,c_like_num,c_dislike_num\n" +
                "from t_canteen_cookbook\n" +
                "where isdeleted=0 and c_dishes_date='%s' ";
        sql = String.format(sql, date);
        if (!ObjectUtil.isEmpty(cDishesDsec)) {
            sql = sql + String.format("and c_dishes_dsec like '%s' ", "%" + cDishesDsec + "%");
        }

        sql = sql + "order by createdon desc";
        //是否获取所有数据
//        int total = 0;
//        if (ObjectUtils.isEmpty(date)) {
//            //查询总记录数
//            total = crudService.selectCount("select count(0) from t_canteen_cookbook where isdeleted=0");
//            Integer pageNo = Integer.valueOf(conditions.get("pageNo") + "");
//            Integer pageSize = Integer.valueOf(conditions.get("pageSize") + "");
//            //获取所有数据
//            sql = "select autoid,canteen_cookbookid,c_dishes_dsec,c_dishes_type,c_dishes_photo,c_dishes_date,c_week_day\n" +
//                    "from t_canteen_cookbook\n" +
//                    "where isdeleted=0 ";
//            //获取开始时间和结束时间
//            Object startDate = conditions.get("startDate");
//            Object endDate = conditions.get("endDate");
//            //获取餐次
//            Object cDishesType = conditions.get("cDishesType");
//            //获取菜品说明
//            Object cDishesDsec = conditions.get("cDishesDsec");
//
//            if (!ObjectUtils.isEmpty(startDate) && !ObjectUtils.isEmpty(endDate)) {
//                sql = String.format(sql + " and c_dishes_date between '%s' and '%s'", startDate, endDate);
//            }
//            if (!ObjectUtils.isEmpty(cDishesType)) {
//                sql = String.format(sql + " and c_dishes_type='%s'", cDishesType);
//            }
//            if (!ObjectUtils.isEmpty(cDishesDsec)) {
//                sql = String.format(sql + " and c_dishes_dsec like '%s'", "%" + cDishesDsec + "%");
//            }
//            if (ObjectUtils.isEmpty(pageNo)) {
//                pageNo = 1;
//            }
//            if (ObjectUtils.isEmpty(pageSize)) {
//                pageSize = 10;
//            }
////            sql=sql+" order by createdon desc limit  %s offset %s";
//            sql += " order by createdon desc limit " + pageSize + " offset " + (pageNo - 1) * pageSize;
//            resultMap.put("total", total);
//            resultMap.put("pageNo", pageNo);
//            resultMap.put("pageSize", pageSize);
//
//        } else {

//        }


        List<Map<String, Object>> result = crudService.queryListBySql(sql);
        //查询canteen_cookbookid
        if (!ObjectUtil.isEmpty(result)) {
            for (Map<String, Object> r : result) {
                //去数据库中查询
                Object canteenCookbookid = r.get("canteen_cookbookid");
                sql = "select c_islike\n" +
                        "from t_canteen_cookbook_like\n" +
                        "where c_userid='%s' and mdcanteen_cookbookid='%s'";
                sql = String.format(sql, userId, canteenCookbookid);
                Map<String, Object> map = crudService.queryMapBySql(sql);
                //将其填充到要返回的对象中
                r.put("isLike", ObjectUtil.isEmpty(map) ? null : map.get("c_islike"));
            }
        }
        //查询一周每个菜谱所有喜欢人总量
        String[] weekDates = WeekDateUtil.getWeekDates(LocalDate.parse(date.toString()));
        String weekSql ="select sum(t1.c_like_num) total_like\n" +
                "from (\n" +
                "select c_like_num\n" +
                "from t_canteen_cookbook\n" +
                "where c_dishes_date between '%s' and '%s' and c_like_num>0 and isdeleted=0\n" +
                "\n" +
                ") t1";
        weekSql=String.format(weekSql.toString(), weekDates[1], weekDates[0]);
        Map<String, Object> map = crudService.queryMapBySql(weekSql);
        resultMap.put("resultList", result);
        resultMap.putAll(map);
        return resultMap;
    }


    //更新想不想吃的操作
    @Transactional(propagation = Propagation.NESTED)
    public void addLikeMenu(Map<String, Object> conditions, ID userId) {
        RLock redisLock=null;
        try {
            Object isLike = conditions.get("isLike");
            Object canteenCookbookid = conditions.get("canteen_cookbookid");
            //定义锁，防止多个线程过来查询到不存在该数据都进行添加了
            String lock = userId.toString() + ":" + canteenCookbookid+":lock";
            redisLock = redissonClient.getLock(lock);
            redisLock.lock();
            EntityRecord entityRecord = crudService.queryOneRecord("Canteen_cookbook_like", String.format(" userId='%s' and mdCanteen_cookbookId='%s'", userId, new ID((String) canteenCookbookid)), null, null, null);
            //如果map中有数据则进行更新，如果map中没有数据则进行添加
            TriggerService triggerService = pluginService.getTriggerService();
            if(!ObjectUtil.isEmpty(entityRecord)){
                entityRecord.setFieldValue("isLike",isLike);
                EntityRecord entityRecord_old = crudService.queryRecordById(entityRecord.id());  //先从数据库加载已有记录
                //过滤掉客户未修改的数据
                Map<String, Object> updateMap = EntityHelper.getUpdateMap(entityRecord_old.getEntity(), entityRecord.getValuesMap(), entityRecord_old.getValuesMap());
                crudService.updateRecord(entityRecord);
                //异步执行触发器
                CompletableFuture.runAsync(()->{
                    //执行触发器
                    if (triggerService != null) {
                        TriggerLock triggerLock = triggerService.getTriggerLock();
                        triggerLock.setUpdateDataCache(updateMap);
                        triggerLock.setSourceDataCache(entityRecord.getValuesMap());
                        triggerService.executeTrigger(TriggerWhenEnum.UPDATE, entityRecord.id(), triggerLock);
                    }
                },threadPoolExecutor);

            }
            else{
                EntityRecord canteenCookbookLike = crudService.newRecord("Canteen_cookbook_like");
                //进行添加
                canteenCookbookLike.setFieldValue("userId",userId);
                canteenCookbookLike.setFieldValue("mdCanteen_cookbookId",canteenCookbookid);
                canteenCookbookLike.setFieldValue("isLike",isLike);
                ID id = crudService.createRecord(canteenCookbookLike);
                //手动触发触发器
                //异步执行触发器
                CompletableFuture.runAsync(()->{
                    //执行触发器
                    if (triggerService != null) {
                        if (triggerService != null) {
                            triggerService.executeTrigger(TriggerWhenEnum.CREATE, id, triggerService.getTriggerLock());
                        }
                    }
                },threadPoolExecutor);

            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if(redisLock.isHeldByCurrentThread()){
                redisLock.unlock();
            }
        }
    }


    /**
     * 查询所有菜谱模板数据
     *
     * @return
     */
    public List<Map<String, Object>> getAllRecipeTemplate() {
        //拼接要查询的sql
        String sql = "select t1.c_template_name templateName,t2.c_dishes_desc dishesDesc,t2.c_dishes_type dishesType,t2.c_week_day weekDay,t2.c_dishes_phoyo dishesPhoyo,\n" +
                "tcm.canteen_materialid,tcm.c_material_name\n" +
                "from t_recipe_template t1 left join t_recipe_template_detail t2\n" +
                "on t1.recipe_templateid=t2.mdrecipe_templateid\n" +
                "left join t_canteen_material tcm\n" +
                "on t2.c_dish_select=tcm.canteen_materialid\n" +
                "where t1.isdeleted=0\n" +
                "order by weekDay asc,dishesType asc";

        List<Map<String, Object>> result = crudService.queryListBySql(sql);
        return result;
    }

    /**
     * 按照模板导入一周菜谱数据
     *
     * @param data
     */
    @Transactional
    public void addTemplateDate(List<Map<String, Object>> data) {

        //判断当前是本周还是下周或者是个时间段yyyy-MM-dd,yyyy-MM-dd
        Object week = data.get(0).get("week");
        String[] weekDates = new String[7];
        Map<String, Integer> dateWeekdayMap = null;
        if ("currentWeek".equals(week)) {
            //本周
            //获取本周周一到周日的时间
            weekDates = WeekDateUtil.getWeekDates(WeekDateUtil.CURRENT_WEEK);

        } else if ("nextWeek".equals(week)) {
            //下周
            weekDates = WeekDateUtil.getWeekDates(WeekDateUtil.NEXT_WEEK);
        } else {
            //时间段
            //按照,进行
            String[] dates = week.toString().split(",");
            dateWeekdayMap = WeekDateUtil.getDateWeekdayMap(dates[0], dates[1]);

        }

        if (ObjectUtils.isEmpty(dateWeekdayMap)) {
            //把传入的数据格式改一下，能让工具类直接使用
            for (int i = 1; i < data.size(); i++) {
                Map<String, Object> record = new HashMap<>(data.get(i).size());
                Object weekDay = data.get(i).get("weekDay");
                record.put("dishes_dsec", data.get(i).get("dishesDesc"));
                record.put("dishes_type", data.get(i).get("dishesType"));
                record.put("week_day", weekDay);
                record.put("dishes_photo", data.get(i).get("dishesPhoyo"));
                record.put("dish_select",data.get(i).get("c_dish_select"));
                //处理菜品日期
                Integer value = Integer.valueOf(weekDay + "");
                if (value.equals(7)) {
                    value = 0;
                }
                record.put("dishes_date", weekDates[value]);

                crudService.saveRecord("Canteen_cookbook", null, record);
            }
        } else {
            for (Map.Entry<String, Integer> entry : dateWeekdayMap.entrySet()) {
                //先判断是否有周期和entry中的周期对上
                for (int i = 1; i < data.size(); i++) {
                    Object weekDay = data.get(i).get("weekDay");
                    if (entry.getValue().equals(weekDay)) {
                        Map<String, Object> record = new HashMap<>(data.get(i).size());
                        record.put("dishes_dsec", data.get(i).get("dishesDesc"));
                        record.put("dishes_type", data.get(i).get("dishesType"));
                        record.put("week_day", weekDay);
                        record.put("dishes_photo", data.get(i).get("dishesPhoyo"));
                        //处理菜品日期
                        record.put("dishes_date", entry.getKey());
                        record.put("dish_select",data.get(i).get("c_dish_select"));
                        crudService.saveRecord("Canteen_cookbook", null, record);
                    }
                }
            }
        }


    }
}
