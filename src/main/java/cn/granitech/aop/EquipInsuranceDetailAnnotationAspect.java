package cn.granitech.aop;

import cn.granitech.aop.annotation.EquipInsuranceDetailAnnotation;
import cn.granitech.business.service.CrudService;
import cn.granitech.listener.HeaderDataListener;
import cn.granitech.listener.ListenerInterface;
import cn.granitech.listener.event.HeaderDataEvent;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用于扩展装备顶部数据的切面类
 */
@Component
@Aspect
public class EquipInsuranceDetailAnnotationAspect {
    @Resource
    private CrudService crudService;
    @Resource
    private ApplicationEventPublisher eventPublisher; // 注入事件发布器
    @Resource
    private HttpServletRequest request;
//    @Resource
//    private ListenerInterface headerDataListener;

    @Pointcut("@annotation(cn.granitech.aop.annotation.EquipInsuranceDetailAnnotation)")
    public void equipInsuranceDetailAnnotationPointCut() {

    }

    @Around(value = "equipInsuranceDetailAnnotationPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        //获取当前登录用户的userId
        String userId = (String) request.getSession().getAttribute(SessionNames.LoginUserId);
        //获取其单位id
        String sql = "select c_unit_id,ownerdepartment \n" +
                "from t_user_details\n" +
                "where c_user_id='0000021-00000000000000000000000000000001'";
        String cUnitId = crudService.queryMapBySql(sql).get("c_unit_id") + "";
        String ownerdepartment = crudService.queryMapBySql(sql).get("ownerdepartment") + "";
        ResponseBean<List<Map<String, Object>>> proceed = (ResponseBean<List<Map<String, Object>>>) joinPoint.proceed();
        List<Map<String, Object>> data = proceed.getData();
        //获取注解上的数据
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        //获取方法上的注解
        EquipInsuranceDetailAnnotation equipInsuranceDetailAnnotation
                = methodSignature.getMethod().getAnnotation(EquipInsuranceDetailAnnotation.class);
        int[] value = equipInsuranceDetailAnnotation.value();
        //遍历删除
        int delFlag = 0;
        for (int i = 0; i < value.length; i++) {
            data.remove(value[i] - delFlag++);
        }
        getEquipInsuranceDetail(data, cUnitId,ownerdepartment);


        //等待所有监听器执行完毕
//        try {
//            headerDataListener.getLatch().await();
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
        return proceed;

    }

    //获取装备头部数据
    private void getEquipInsuranceDetail(List<Map<String, Object>> proceed, String unitId,String ownerdepartmentId) {

//        //注入计数器
//        headerDataListener.setLatch(new CountDownLatch(5));
        String key = "total";
        //装备资产总数
        String currentSql = "select sum(c_quantity) total\n" +
                "from t_equip_assets\n" +
                "where c_assigned_date >=DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and c_assigned_date<DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "and isdeleted=0 and c_state_item not in(4,5,6) and c_depot_unit_id='%s'";


        String lastSql = "select sum(c_quantity) total\n" +
                "from t_equip_assets\n" +
                "where c_assigned_date >=DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 month'\n" +
                "and c_assigned_date<DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and isdeleted=0 and c_state_item not in(4,5,6) and c_depot_unit_id='%s'";
        currentSql=formatSql(currentSql,unitId);
        lastSql=formatSql(lastSql,unitId);
        List<String> sqls = new ArrayList<>();

        //封装sql和标题进集合中
        encapsulationSqlAndTitlethisMonthCountSql(currentSql, lastSql, "装备资产总数", sqls);


        //装备登记
        currentSql = "select sum(tedi.c_num) total\n" +
                "from t_equip_stock_in tesi left join \n" +
                "t_equip_detail_items tedi \n" +
                "on tesi.equip_stock_inid=tedi.mdequip_stock_inid\n" +
                "where tedi.isdeleted=0 and tesi.isdeleted=0 \n" +
                "and c_oper_time >=DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and c_oper_time <DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month' and tedi.c_unit_id='%s'";
        lastSql = "select sum(tedi.c_num) total\n" +
                "from t_equip_stock_in tesi left join \n" +
                "t_equip_detail_items tedi \n" +
                "on tesi.equip_stock_inid=tedi.mdequip_stock_inid\n" +
                "where tedi.isdeleted=0 and tesi.isdeleted=0 \n" +
                "and c_oper_time >=DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 month'\n" +
                "and c_oper_time <DATE_TRUNC('month', CURRENT_DATE)  and tedi.c_unit_id='%s'";
        currentSql=formatSql(currentSql,unitId);
        lastSql=formatSql(lastSql,unitId);
        //封装sql和标题进集合中
        encapsulationSqlAndTitlethisMonthCountSql(currentSql, lastSql, "装备登记", sqls);

        //待报废装备
        currentSql = "select sum(c_quantity) total\n" +
                "from t_equip_assets\n" +
                "where c_assigned_date >=DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and c_assigned_date<DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "and isdeleted=0 and c_state_item =3 and c_depot_unit_id='%s'";

        lastSql = "select sum(c_quantity) total\n" +
                "from t_equip_assets\n" +
                "where c_assigned_date >=DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 month'\n" +
                "and c_assigned_date<DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and isdeleted=0 and c_state_item =3 and c_depot_unit_id='%s'";
        currentSql=formatSql(currentSql,unitId);
        lastSql=formatSql(lastSql,unitId);
        //封装sql和标题进集合中
        encapsulationSqlAndTitlethisMonthCountSql(currentSql, lastSql, "待报废装备", sqls);

        //待维护装备
        currentSql = "select sum(c_quantity) total\n" +
                "from t_equip_assets\n" +
                "where c_assigned_date >=DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and c_assigned_date<DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'\n" +
                "and isdeleted=0 and c_state_item =9 and c_depot_unit_id='%s'";

        lastSql = "select sum(c_quantity) total\n" +
                "from t_equip_assets\n" +
                "where c_assigned_date >=DATE_TRUNC('month', CURRENT_DATE)- INTERVAL '1 month'\n" +
                "and c_assigned_date<DATE_TRUNC('month', CURRENT_DATE)\n" +
                "and isdeleted=0 and c_state_item =9 and c_depot_unit_id='%s'";
        currentSql=formatSql(currentSql,unitId);
        lastSql=formatSql(lastSql,unitId);
        //封装sql和标题进集合中
        encapsulationSqlAndTitlethisMonthCountSql(currentSql, lastSql, "待维护装备", sqls);

        //待维修装备
        currentSql = "select sum(temri.c_quantity) total\n" +
                "from t_equip_mr_records temr left join t_equip_mr_records_items temri \n" +
                "on temr.equip_mr_recordsid=temri.mdequip_mr_recordsid\n" +
                "where temr.lastapprovedon>=DATE_TRUNC('year', CURRENT_DATE)\n" +
                "and temr.lastapprovedon < DATE_TRUNC('year', CURRENT_DATE) + INTERVAL '1 year'  AND temr.isdeleted = 0 AND temr.c_state = 1\n" +
                "and temri.isdeleted = 0 and temri.c_department_id='%s'";
        lastSql ="select sum(temri.c_quantity) total\n" +
                "from t_equip_mr_records temr left join t_equip_mr_records_items temri \n" +
                "on temr.equip_mr_recordsid=temri.mdequip_mr_recordsid\n" +
                "where temr.lastapprovedon>=DATE_TRUNC('year', CURRENT_DATE) - INTERVAL '1 year'\n" +
                "and temr.lastapprovedon < DATE_TRUNC('year', CURRENT_DATE)  AND temr.isdeleted = 0 AND temr.c_state = 1\n" +
                "and temri.isdeleted = 0 and temri.c_department_id='%s'";
        currentSql=formatSql(currentSql,ownerdepartmentId);
        lastSql=formatSql(lastSql,ownerdepartmentId);
        //封装sql和标题进集合中
        encapsulationSqlAndTitlethisMonthCountSql(currentSql, lastSql, "待维修装备", sqls);
        for (int i = 0; i < sqls.size(); i += 3) {
            //异步监听器进行本月和上月或本年和上年数据封装
            eventPublisher.publishEvent(new HeaderDataEvent(this, key, i / 3,
                    sqls.get(i), sqls.get(i + 1),
                    sqls.get(i + 2), proceed));
        }

    }

    //封装sql和标题进集合中
    private void encapsulationSqlAndTitlethisMonthCountSql(String currentSql, String lastSql, String title, List<String> sqls) {
        sqls.add(currentSql);
        sqls.add(lastSql);
        //增加标题
        sqls.add(title);
    }

    private String formatSql(String sql, String key) {
        return String.format(sql, key);
    }



}


