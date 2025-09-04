package cn.granitech.util;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

public class DataProcessingUtil {
    private static final int GENDER_MALE = 1;
    private static final int GENDER_FEMALE = 2;
    private static final int IS_HIGH_POLICE_NO = 0;
    private static final int IS_HIGH_POLICE_YES = 1;

    public static LocalDate conversionLocalDate(Object releaseYearObj) {
        LocalDate releaseYear;
        if (releaseYearObj instanceof java.sql.Date) {
            // 如果是 java.sql.Date 类型，调用 toLocalDate() 方法
            releaseYear = ((java.sql.Date) releaseYearObj).toLocalDate();
        } else if (releaseYearObj instanceof LocalDate) {
            // 如果已经是 LocalDate 类型，直接强转
            releaseYear = (LocalDate) releaseYearObj;
        } else if (releaseYearObj instanceof String) {
            // 如果是字符串类型（如 "2023-01-01"），解析为 LocalDate
            releaseYear = LocalDate.parse((String) releaseYearObj, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } else if (releaseYearObj instanceof java.util.Date) {
            // 如果是 java.util.Date 类型，转换为 LocalDate
            releaseYear = ((java.util.Date) releaseYearObj).toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
        } else {
            return null;
        }
        return releaseYear;
    }
    public static Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Long){
            return ((Long) value).intValue();
        }
        if (value instanceof String) {
            try {
                if (StringUtils.isNotBlank((String)value))return Integer.parseInt((String) value);
                return null;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无效的整数值: " + value);
            }
        }
        throw new IllegalArgumentException("不支持的整数转换类型: " + value.getClass());
    }
    // 判断是否能通过加上若干个周期到达当前年份
    public static boolean canReachCurrentYear(LocalDate startDate, int periodInMonths) {
        int startYear = startDate.getYear();
        int startMonth = startDate.getMonthValue();
        int currentYear = LocalDate.now().getYear();

        int startMonthCount = getTotalMonths(startYear, startMonth);
        int targetMin = getTotalMonths(currentYear, 1);
        int targetMax = getTotalMonths(currentYear, 12);

        if (startMonthCount >= targetMin && startMonthCount <= targetMax) {
            return true;
        }

        int diffMin = targetMin - startMonthCount;
        if (diffMin < 0) {
            return false;
        }

        // 向上取整
        int n = (int) Math.ceil((double) diffMin / periodInMonths);
        int candidate = startMonthCount + n * periodInMonths;

        return candidate >= targetMin && candidate <= targetMax;
    }
    // 计算某日期对应的总月数（从公元0年开始算起）
    public static int getTotalMonths(int year, int month) {
        return year * 12 + month;
    }
    /**
     * 根据性别、当前年份、发布年份和是否是高警获取相应的标准
     *
     * @param gender       性别（1男，2女）
     * @param isHighPolice 是否是高警（0否，1是）
     * @param budgetMap    预算标准Map
     * @return 相应的标准
     */
    public static Integer getStandard(int gender, boolean isBackThen, int isHighPolice, Map<String, Object> budgetMap) {
        if (gender == GENDER_MALE) {
            if (isBackThen) {
                return (Integer) budgetMap.get("c_male_new_standard"); // 新警标准
            } else if (isHighPolice == IS_HIGH_POLICE_NO) {
                return (Integer) budgetMap.get("c_male_standard"); // 男警标准
            } else if (isHighPolice == IS_HIGH_POLICE_YES) {
                return (Integer) budgetMap.get("c_male_senior_standard"); // 男高警标准
            }
        } else if (gender == GENDER_FEMALE) {
            if (isBackThen) {
                return (Integer) budgetMap.get("c_female_new_standard"); // 新警标准
            } else if (isHighPolice == IS_HIGH_POLICE_NO) {
                return (Integer) budgetMap.get("c_female_standard"); // 女警标准
            } else if (isHighPolice == IS_HIGH_POLICE_YES) {
                return (Integer) budgetMap.get("c_female_senior_standard"); // 女高警标准
            }
        }
        return 0;
    }

    public static Integer getStandard(int gender, int isHighPolice, Map<String, Object> budgetMap) {
        if (gender == GENDER_MALE) {
            if (isHighPolice==0){
                return (Integer) budgetMap.get("c_male_standard");//男警
            }else if (isHighPolice==1){
                return (Integer) budgetMap.get("c_male_senior_standard");//男高警
            }
        } else if (gender == GENDER_FEMALE) {
            if (isHighPolice==0){
                return (Integer) budgetMap.get("c_female_standard");//女警
            }else if (isHighPolice==1){
                return (Integer) budgetMap.get("c_female_senior_standard");//女高警
            }
        }
        return 0;
    }
    public static Integer getNewStandard(Integer gender, Map<String, Object> budgetMap){
        if (gender == GENDER_MALE){
            return (Integer) budgetMap.get("c_male_new_standard");//男新警
        }else if (gender == GENDER_FEMALE){
            return (Integer) budgetMap.get("c_female_new_standard");//女新警
        }
        return 0;
    }

    /**
     * 根据性别、当前年份、发布年份和是否是高警获取相应的标准
     *
     * @param gender       性别（1男，2女）
     * @param isHighPolice 是否是高警（0否，1是）
     * @param budgetMap    预算标准Map
     * @return 相应的标准
     */
    public static Integer getPlanStandard(int gender, int isHighPolice, Map<String, Object> budgetMap) {
       if (gender == GENDER_MALE){
           if (isHighPolice==1){//男高警
               return (Integer) budgetMap.get("c_re_male_senior");
           }else if(isHighPolice==0){//非男高警察
               return (Integer) budgetMap.get("c_re_male");
           }
       }else if (gender == GENDER_FEMALE){
           if (isHighPolice==1){//女高警
               return (Integer) budgetMap.get("c_re_female_senior");
           }else if(isHighPolice==0){//非女高警
               return (Integer) budgetMap.get("c_re_female");
           }
       }

        return 0;
    }
    /**
     * 计算每年的服装件数
     *
     * @param gender       性别（1男，2女）
     * @param isHighPolice 是否是高警（0否，1是）
     * @param total        总人数
     * @param budgetMap    预算标准Map
     * @return 当年的服装件数
     */
    public static Integer calculateAnnualUniforms(int gender, boolean isBackThen, int isHighPolice, int total, Map<String, Object> budgetMap) {
        // 获取标准
        Integer standard = getStandard(gender, isBackThen, isHighPolice, budgetMap);
        // 返回总数乘以标准
        return standard * total;
    }

    public static Integer getPlanNewStandard(Integer gender, Integer isHighPolice, Map<String, Object> budgetMap) {
        if (gender == GENDER_MALE){
            if (isHighPolice==1){//新男高警
                return (Integer) budgetMap.get("c_male_new_senior");
            }else if(isHighPolice==0){//非新男高警察
                return (Integer) budgetMap.get("c_male_new");
            }
        }else if (gender == GENDER_FEMALE){
            if (isHighPolice==1){//新女高警
                return (Integer) budgetMap.get("c_female_new_senior");
            }else if(isHighPolice==0){//非新女高警
                return (Integer) budgetMap.get("c_female_new");
            }
        }
        return 0;
    }
    /**
     * 将字符串转换为 BigDecimal。
     *
     * @param value 待转换的字符串
     * @return 转换后的 BigDecimal 对象；如果转换失败，则返回 null。
     */
    public static BigDecimal stringToBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            // 如果输入为空或仅包含空白字符，则返回 null 或者你可以选择抛出异常
            return null;
        }

        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            // 记录错误日志（可选）
            // logger.error("Failed to convert string to BigDecimal: " + value, e);
            // 转换失败时的处理逻辑，这里选择返回 null
            return null;
        }
    }

    /**
     * 将 Object 转换为 BigDecimal
     * @param value 输入对象
     * @param defaultValue 转换失败时的默认值
     * @return 转换结果或默认值
     */
    public static BigDecimal toBigDecimal(Object value, BigDecimal defaultValue) {
        if (value == null) {
            return defaultValue;
        }

        // 已经是 BigDecimal 类型
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }

        // 处理字符串类型
        if (value instanceof String) {
            try {
                String str = ((String) value).trim();
                return str.isEmpty() ? defaultValue : new BigDecimal(str);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }

        // 处理整型家族
        if (value instanceof Integer) {
            return BigDecimal.valueOf((Integer) value);
        }
        if (value instanceof Long) {
            return BigDecimal.valueOf((Long) value);
        }
        if (value instanceof Byte) {
            return BigDecimal.valueOf((Byte) value);
        }
        if (value instanceof Short) {
            return BigDecimal.valueOf((Short) value);
        }

        // 处理浮点家族
        if (value instanceof Double) {
            return BigDecimal.valueOf((Double) value);
        }
        if (value instanceof Float) {
            return BigDecimal.valueOf((Float) value);
        }

        try {
            return new BigDecimal(value.toString().trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }
    /**
     * 判断目标日期是否在指定日期范围内（包含边界）
     *
     * @param targetDate 要判断的目标日期
     * @param startDate  起始日期（包含）
     * @param endDate    结束日期（包含）
     * @return 如果目标日期在范围内，返回 true；否则返回 false
     * @throws IllegalArgumentException 如果起始日期大于结束日期
     */
    public static boolean isDateInRange(LocalDate targetDate, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("起始日期不能晚于结束日期");
        }
        return !targetDate.isBefore(startDate) && !targetDate.isAfter(endDate);
    }

    /**
     * 将 Date 对象转换为 LocalDate，使用系统默认时区
     *
     * @param date Date 对象
     * @return LocalDate 对象，若 date 为 null 则返回 null
     */
    public static LocalDate toLocalDate(Date date) {
        return toLocalDate(date, ZoneId.systemDefault());
    }

    /**
     * 将 Date 对象转换为 LocalDate，支持自定义时区
     *
     * @param date   Date 对象
     * @param zoneId 时区（如 ZoneId.of("UTC")）
     * @return LocalDate 对象，若 date 为 null 则返回 null
     */
    private static LocalDate toLocalDate(Date date, ZoneId zoneId) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(zoneId).toLocalDate();
    }
    //获取补发人员对应应发的数量
    public static Integer getReissuePlanStandard(int gender, int isHighPolice, Map<String, Object> budgetMap) {
        if (gender == GENDER_MALE){
            if (isHighPolice==1){//男高警
                return (Integer) budgetMap.get("c_male_high");
            }else if(isHighPolice==0){//男警
                return (Integer) budgetMap.get("c_male");
            }
        }else if (gender == GENDER_FEMALE){
            if (isHighPolice==1){//女高警
                return (Integer) budgetMap.get("c_female_high");
            }else if(isHighPolice==0){//女警
                return (Integer) budgetMap.get("c_female");
            }
        }
        return 0;
    }
    public static void main(String[] args) {
        // 假设 alarmTime 是从 entityRecord.getFieldValue("createdOn") 获取的 Date 对象
        Date alarmTime = new Date(); // 示例数据
        System.out.println(toLocalDate(alarmTime));
    }


    /**
     * 将任意对象转换为 LocalDateTime
     * 支持：Date、String、LocalDateTime、LocalDate
     */
    public static LocalDateTime toLocalDateTime(Object dateObj) {
        if (dateObj == null) {
            return null;
        }

        // 1. 已经是 LocalDateTime
        if (dateObj instanceof LocalDateTime) {
            return (LocalDateTime) dateObj;
        }

        // 2. 是 LocalDate → 转为当天开始时间
        if (dateObj instanceof LocalDate) {
            return ((LocalDate) dateObj).atStartOfDay();
        }

        // 3. 是 Date（java.util.Date）
        if (dateObj instanceof Date) {
            return ((Date) dateObj).toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
        }

        // 4. 是 String，尝试多种格式解析
        if (dateObj instanceof String) {
            return parseStringToLocalDateTime((String) dateObj);
        }

        // 5. 其他类型（如 Timestamp、Calendar 等可在此扩展）
        // 暂不支持，返回 null
        return null;
    }

    /**
     * 解析字符串为 LocalDateTime
     */
    private static LocalDateTime parseStringToLocalDateTime(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        str = str.trim();

        // 常见格式数组
        String[] patterns = {
                "yyyy-MM-dd HH:mm:ss",           // 2025-04-01 12:30:45
                "yyyy/MM/dd HH:mm:ss",           // 2025/04/01 12:30:45
                "yyyy-MM-dd HH:mm",              // 2025-04-01 12:30
                "yyyy/MM/dd HH:mm",              // 2025/04/01 12:30
                "yyyy-MM-dd",                    // 2025-04-01 → 转为 00:00:00
                "yyyy/MM/dd",                    // 2025/04/01
                "dd-MM-yyyy HH:mm:ss",
                "dd/MM/yyyy HH:mm:ss",
                "dd-MM-yyyy",
                "dd/MM/yyyy"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                if (pattern.contains("yyyy-MM-dd") || pattern.contains("yyyy/MM/dd")) {
                    if (str.length() == 10) {
                        // 只有日期
                        return LocalDate.parse(str, formatter).atStartOfDay();
                    } else {
                        // 有时间
                        return LocalDateTime.parse(str, formatter);
                    }
                } else {
                    // 其他格式统一尝试 LocalDateTime 或 LocalDate
                    if (str.split(" ").length == 2) {
                        return LocalDateTime.parse(str, formatter);
                    } else {
                        return LocalDate.parse(str, formatter).atStartOfDay();
                    }
                }
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }

        // 解析失败
        return null;
    }
}
