package cn.granitech.util;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class IDCardValidatorUtil {
    private static final Map<String, String> AREA_CODES = new HashMap<>();
    static {
        // 直辖市
        AREA_CODES.put("11", "北京市");
        AREA_CODES.put("12", "天津市");
        AREA_CODES.put("31", "上海市");
        AREA_CODES.put("50", "重庆市");

        // 河北、山西、内蒙古
        AREA_CODES.put("13", "河北省");
        AREA_CODES.put("14", "山西省");
        AREA_CODES.put("15", "内蒙古自治区");

        // 辽宁、吉林、黑龙江
        AREA_CODES.put("21", "辽宁省");
        AREA_CODES.put("22", "吉林省");
        AREA_CODES.put("23", "黑龙江省");

        // 江苏、浙江、安徽、福建、江西、山东
        AREA_CODES.put("32", "江苏省");
        AREA_CODES.put("33", "浙江省");
        AREA_CODES.put("34", "安徽省");
        AREA_CODES.put("35", "福建省");
        AREA_CODES.put("36", "江西省");
        AREA_CODES.put("37", "山东省");

        // 河南、湖北、湖南、广东、广西、海南
        AREA_CODES.put("41", "河南省");
        AREA_CODES.put("42", "湖北省");
        AREA_CODES.put("43", "湖南省");
        AREA_CODES.put("44", "广东省");
        AREA_CODES.put("45", "广西壮族自治区");
        AREA_CODES.put("46", "海南省");

        // 四川、贵州、云南、西藏
        AREA_CODES.put("51", "四川省");
        AREA_CODES.put("52", "贵州省");
        AREA_CODES.put("53", "云南省");
        AREA_CODES.put("54", "西藏自治区");

        // 陕西、甘肃、青海、宁夏、新疆
        AREA_CODES.put("61", "陕西省");
        AREA_CODES.put("62", "甘肃省");
        AREA_CODES.put("63", "青海省");
        AREA_CODES.put("64", "宁夏回族自治区");
        AREA_CODES.put("65", "新疆维吾尔自治区");

        // 台湾、香港、澳门
        AREA_CODES.put("71", "台湾省");
        AREA_CODES.put("81", "香港特别行政区");
        AREA_CODES.put("82", "澳门特别行政区");
    }

    // 校验码对照表
    private static final char[] CHECK_CODES = {'1','0','X','9','8','7','6','5','4','3','2'};
    // 加权因子
    private static final int[] WEIGHT_FACTOR = {7,9,10,5,8,4,2,1,6,3,7,9,10,5,8,4,2};

    /**
     * 验证身份证号有效性
     * @param idNumber 身份证号码
     * @return 是否有效
     */
    public static boolean validate(String idNumber) {
        // 1. 基础格式校验
        if (!Pattern.matches("^[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$", idNumber)) {
            return false;
        }

        // 2. 地区码校验
        String areaCode = idNumber.substring(0, 2);
        if (!AREA_CODES.containsKey(areaCode)) {
            return false;
        }

        // 3. 出生日期校验
        try {
            int year = Integer.parseInt(idNumber.substring(6, 10));
            int month = Integer.parseInt(idNumber.substring(10, 12));
            int day = Integer.parseInt(idNumber.substring(12, 14));

            // 简单日期有效性检查（实际项目应使用java.time.LocalDate）
            if (month < 1 || month > 12) return false;
            if (day < 1 || day > 31) return false;
            if ((month == 4 || month == 6 || month == 9 || month == 11) && day > 30) return false;
            if (month == 2) {
                boolean isLeapYear = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                if (day > (isLeapYear ? 29 : 28)) return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }

        // 4. 校验码验证
        return checkCodeValid(idNumber);
    }

    /**
     * 校验码计算验证
     */
    private static boolean checkCodeValid(String idNumber) {
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (idNumber.charAt(i) - '0') * WEIGHT_FACTOR[i];
        }

        char actualCheckCode = Character.toUpperCase(idNumber.charAt(17));
        char expectedCheckCode = CHECK_CODES[sum % 11];

        return actualCheckCode == expectedCheckCode;
    }


}
