package cn.granitech.aop;

import cn.granitech.business.service.CrudService;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.alibaba.druid.support.json.JSONUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用于判断出入库是否上锁的切面类
 */
@Component
@Aspect
public class LockAspect {
    @Resource
    private CrudService crudService;
    @Pointcut("execution(public * cn.granitech.web.controller.CrudController.queryReferenceFieldRecord2(..)) ")
    public void lockPointCut() {

    }

    @Around("lockPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        //获取方法上索引为5的参数是否包含lock_flag字段
        Object[] args = joinPoint.getArgs();
        Object arg = args[5];
        if(ObjectUtils.isNotEmpty(arg)){
            if(arg.toString().contains("lock_flag")){
                //进行没有被锁消耗品数据的查询
                String sql="select tcm.consumable_managementid\n" +
                        "from t_consumable_management tcm left join t_consumable_depot tcd \n" +
                        "on tcm.c_depot=tcd.consumable_depotid \n" +
                        "where tcd.c_is_lock=0 and tcd.isdeleted=0 and tcm.isdeleted=0";
                List<Map<String, Object>> list = crudService.queryListBySql(sql);

                //判断是否为空
                if(ObjectUtils.isEmpty(list)){
                    throw new RuntimeException("当前所有仓库已被锁定，请等待仓库解锁!");
                }
                StringBuilder str=new StringBuilder("consumable_managementId in (");
                for(int i=0;i<list.size();i++){
                    str.append("'%s',");
                }
                List<Object> consumableManagementid = list.stream().map(l -> l.get("consumable_managementid")).collect(Collectors.toList());
                str.deleteCharAt(str.length()-1);
                str.append(")");
                args[5]=String.format(str.toString(),consumableManagementid.toArray());


            }
            else {
                //说明可能是个json字符串

                try {
                    Object parse = JSONUtils.parse(arg + "");
                    Map<String,Object> map = (Map<String,Object>) parse;
                    //获取表名
                    String entity =(String) map.get("entity");
                    //获取要筛选的字段
                    String selectFiled = (String) map.get("selectFiled");
                    //获取实体字段名entityFiled
                    String entityFiled = (String) map.get("entityFiled");
                    //获取要拼接的字段名和字段值
                    Map<String,Object> filedAndVale = (Map<String,Object>)map.get("filedAndVale");
                    //获取字段名
                    String filed = (String) filedAndVale.get("filed");
                    //获取字段值
                    Object value = filedAndVale.get("value");
                    //获取字段类型，如果是String或时间类型的，前端就传个String标识
                    String type = (String)filedAndVale.get("type");
                    //拼接sql
                    StringBuilder sql=new StringBuilder("select " +selectFiled+
                            " from " +entity+
                            " where isdeleted=0 and ");
                    if("String".equals(type)){
                        sql.append(String.format(filed+"='%s'",value));
                    }
                    else {
                        sql.append(String.format(filed+"=%s",value));
                    }

                    List<Map<String, Object>> list = crudService.queryListBySql(String.valueOf(sql));
                    //拼接实体要进行过滤的条件
                    StringBuilder str=new StringBuilder(entityFiled+" in(");
                    if(ObjectUtils.isEmpty(list)){
                        str.append(String.format("%s)",null));
                        args[5]=String.valueOf(str);

                    }
                    else {
                        List<Object> ids = list.stream().map(l -> l.get(selectFiled)).collect(Collectors.toList());
                        for(int i=0;i<ids.size();i++){
                            if(i==ids.size()-1){
                                str.append("'%s')");
                                break;
                            }
                            str.append("'%s',");
                        }
                        args[5]=String.format(str.toString(),ids.toArray());
                    }

                } catch (Exception e) {
                    e.printStackTrace();

                }


            }
        }

        Object proceed = joinPoint.proceed(args);
        return proceed;

    }
}
