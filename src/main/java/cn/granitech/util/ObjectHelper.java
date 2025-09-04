package cn.granitech.util;

import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Entity;
import com.alibaba.fastjson2.JSON;
import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/7/5 12:58
 * @Description: 对象操作工具类
 */
public class ObjectHelper {

    private static final Logger log = LoggerFactory.getLogger(ObjectHelper.class);

    /**
     * 浅拷贝
     * @param object
     * @param <T>
     * @return
     */
    public static <T> T clone(T object){
        try{
            Class<?> clazz = object.getClass();
            Object newObj = clazz.newInstance();
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                // 设置可访问性
                field.setAccessible(true);
                // 跳过静态字段和常量字段
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                    continue;
                }
                field.set(newObj, field.get(object));
            }
            return (T)newObj;
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 实体转对象
     * @param object
     * @param <T>
     * @return
     */
    public static <T> T entityToObj(EntityRecord record, T object){
        try {
            Collection<cn.granitech.variantorm.pojo.Field> fieldSet = record.getEntity().getFieldSet();
            Map<String, Object> valuesMap = record.getValuesMap();

            List<String> fields = Arrays.stream(object.getClass().getDeclaredFields()).map(Field::getName).collect(Collectors.toList());
            for (cn.granitech.variantorm.pojo.Field field : fieldSet) {
                if(!fields.contains(field.getName())){
                    continue;
                }
                Field declaredField = object.getClass().getDeclaredField(field.getName());
                declaredField.setAccessible(true);
                declaredField.set(object,valuesMap.get(field.getName()));
            }
            return (T)object;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();

        }
        return object;
    }

    /**
     * map转对象
     * @param object
     * @return
     */
    public static void mapToObj(Map<String,Object> map, Object object){
        try{
            Class<?> clazz = object.getClass();
            for (String key : map.keySet()) {
                Field field;
                try {
                    field = clazz.getDeclaredField(key);
                } catch (NoSuchFieldException e) {
                    log.info("数据库配置{}未使用，请仔细核对！", key);
                    continue;
                }
                // 设置可访问性
                field.setAccessible(true);
                // 跳过静态字段和常量字段
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                    continue;
                }
                field.set(object, map.get(key));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
