package cn.granitech.web.enumration;

import java.util.HashMap;
import java.util.Map;

public enum ClothingEntityEnum {

    generalPolice(1, "普警"),
    trafficPolice(2, "交警"),
    patrolMan(3, "巡警"),
    masquerade(4, "化装"),
    installation(5, "置装"),
    superintend(6, "督查"),
    peacekeepingPolice(7, "违和警"),
    immigrationPolice(8, "出入境警"),
    handler(9, "警犬训练员"),
    railwayPoliceman(10, "乘警"),
    boatPatrolPolice(11, "船艇乘警"),
    riotPolice(12, "防暴警"),
    swat(15, "特警"),
    prisonGuard(17, "狱警"),
    criminalPolice(16, "刑警"),
    student(13, "学员"),
    firefighter(18, "消防员"),
    borderPolice(19, "边防警察"),
    civilAviationPolice(20, "民航警察"),
    other(14, "其他");


    private final int code; // 对应数据库中的数字值
    private final String description; // 描述信息

    ClothingEntityEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return description;
    }

    // 根据数字值获取对应的枚举实例
    public static Map<String, Object> fromCode(int code) {
        Map<String, Object> info = new HashMap<>();
        for (ClothingEntityEnum option : values()) {
            if (option.getCode() == code) {
                info.put("code", option.getCode());
                info.put("name", option.getName());
                return info;
            }
        }
        throw new IllegalArgumentException("Invalid OptionType code: " + code);
        // 根据数字值获取对应的枚举实例

    }
    public static Integer fromName (String name){
        for (ClothingEntityEnum option : values()) {
            if (option.getName() == name) {
                return option.code;
            }
        }
        throw new IllegalArgumentException("Invalid OptionType code: " + name);
    }
}
