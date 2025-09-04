package cn.granitech.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Map;

/**
 * 日期工具类
 */
public class WeekDateUtil {
    private WeekDateUtil() {
    }

    // 日期格式化器，固定为yyyy-MM-dd格式
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // 常量标识：本周
    public static final int CURRENT_WEEK = 0;
    // 常量标识：下周
    public static final int NEXT_WEEK = 1;

    /**
     * 获取指定周（本周或下周）的日期数组
     *
     * @param weekFlag 周标识，使用CURRENT_WEEK表示本周，NEXT_WEEK表示下周
     * @return 日期字符串数组，0:周日，1:周一，2:周二，3:周三，4:周四，5:周五，6:周六
     */
    public static String[] getWeekDates(int weekFlag) {
        // 验证输入参数
        if (weekFlag != CURRENT_WEEK && weekFlag != NEXT_WEEK) {
            throw new IllegalArgumentException("无效的周标识，请使用WeekDateUtil.CURRENT_WEEK或WeekDateUtil.NEXT_WEEK");
        }

        // 创建存储日期的数组
        String[] weekDates = new String[7];

        // 获取当前日期
        LocalDate today = LocalDate.now();

        // 计算基准周一（本周一或下周一）
        LocalDate baseMonday;
        if (weekFlag == CURRENT_WEEK) {
            // 计算本周一：当前日期减去(今天是星期几的值 - 1)天
            baseMonday = today.minusDays(today.getDayOfWeek().getValue() - 1);
        } else {
            // 计算下周一：本周一加上7天
            baseMonday = today.minusDays(today.getDayOfWeek().getValue() - 1).plusWeeks(1);
        }

        // 计算该周的周日（周一加6天）
        LocalDate sunday = baseMonday.plusDays(6);

        // 将周日存入数组索引0
        weekDates[0] = sunday.format(DATE_FORMATTER);

        // 循环计算周一到周六的日期，存入数组索引1到6
        for (int i = 0; i < 6; i++) {
            LocalDate date = baseMonday.plusDays(i);
            weekDates[i + 1] = date.format(DATE_FORMATTER);
        }

        return weekDates;
    }


    /**
     * 计算指定日期范围内每天对应的星期几
     *
     * @param startDateStr 开始日期字符串（yyyy-MM-dd）
     * @param endDateStr 结束日期字符串（yyyy-MM-dd）
     * @return 包含日期和对应星期几的Map，键为日期字符串，值为1-7（周一到周日）
     * @throws IllegalArgumentException 当日期格式错误或开始日期晚于结束日期时抛出
     */
    public static Map<String, Integer> getDateWeekdayMap(String startDateStr, String endDateStr) {
        // 解析日期
        LocalDate startDate;
        LocalDate endDate;
        try {
            startDate = LocalDate.parse(startDateStr, DATE_FORMATTER);
            endDate = LocalDate.parse(endDateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("无效的日期格式，请使用yyyy-MM-dd", e);
        }

        // 验证日期范围
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("开始日期不能晚于结束日期");
        }

        // 存储结果的Map
        Map<String, Integer> resultMap = new HashMap<>();

        // 循环处理范围内的所有日期
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            // 格式化日期为字符串
            String dateStr = currentDate.format(DATE_FORMATTER);

            // 获取星期几（Java中DayOfWeek.MONDAY为1，DayOfWeek.SUNDAY为7）
            int weekday = currentDate.getDayOfWeek().getValue();

            // 存入Map
            resultMap.put(dateStr, weekday);

            // 日期加1天
            currentDate = currentDate.plusDays(1);
        }

        return resultMap;
    }


    /**
     * 计算指定日期所在周的所有日期
     * @param date 指定日期
     * @return 日期数组，0号索引为星期日，1-6号为星期一至星期六
     */
    public static String[] getWeekDates(LocalDate date) {
        // 创建一个长度为7的数组，0号放星期日，1-6号放星期一到星期六
        String[] weekDates = new String[7];

        // 找到本周的星期一
        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // 依次计算星期一到星期六
        for (int i = 0; i < 6; i++) {
            weekDates[i + 1] = monday.plusDays(i).format(DATE_FORMATTER);
        }

        // 计算星期日（星期一加6天）
        LocalDate sunday = monday.plusDays(6);
        weekDates[0] = sunday.format(DATE_FORMATTER);

        return weekDates;
    }

}
