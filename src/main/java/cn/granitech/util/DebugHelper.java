package cn.granitech.util;


import org.springframework.core.NamedThreadLocal;

import java.util.HashMap;
import java.util.Map;

/**
 * debug专用
 */
public class DebugHelper {

    public static final ThreadLocal<Map<String, Long>> EFFICIENCY_RESOURCES =
            new NamedThreadLocal<>("efficiency map resources");


    public static void initEfficiency() {
        EFFICIENCY_RESOURCES.set(new HashMap<>());
    }

    public static Long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    public static Long addEfficiency(String name, Long beginTime) {
        Map<String, Long> map = EFFICIENCY_RESOURCES.get();
        if (map == null) {
            initEfficiency();
            map = EFFICIENCY_RESOURCES.get();
        }
        Long now = System.currentTimeMillis();
        Long time = now - beginTime;
        if (!map.containsKey(name)) {
            map.put(name, time);
        } else {
            map.put(name, map.get(name) + time);
        }
        return now;
    }

    public static void printlnEfficiency() {
        Map<String, Long> map = EFFICIENCY_RESOURCES.get();
        if (map == null) {
            return;
        }
        map.keySet().forEach(key -> System.out.println(key + " 总执行时长：" + map.get(key)));
    }

    /**
     * 打印方法的调用路径
     */
    public static void printCallPath() {
        // 获取当前线程的堆栈跟踪
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();

        // 从堆栈跟踪中提取调用路径
        StringBuilder callPath = new StringBuilder();
        for (int i = 2; i < stackTraceElements.length; i++) {
            StackTraceElement element = stackTraceElements[i];
            callPath.append(element.getClassName())
                    .append(".")
                    .append(element.getMethodName())
                    .append("()")
                    .append(" (Line: ")
                    .append(element.getLineNumber())
                    .append(")")
                    .append(" -> \n");
        }

        // 去掉最后一个 " -> "
        if (callPath.length() > 4) {
            callPath.setLength(callPath.length() - 4);
        }
        // 打印调用路径
        System.out.println("Call Path: " + callPath.toString());
    }

}
