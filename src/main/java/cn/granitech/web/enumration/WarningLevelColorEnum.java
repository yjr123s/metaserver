package cn.granitech.web.enumration;

/**
 * 预警级别颜色枚举
 */
/**
 * 预警级别颜色枚举
 */
public enum WarningLevelColorEnum {

    ONE_EARLY_WARNING(1, "红色"),
    TWO_EARLY_WARNING(2, "橙色"),
    THREE_EARLY_WARNING(3, "黄色"),
    FOUR_EARLY_WARNING(4, "蓝色");

    private final int level;
    private final String color;

    WarningLevelColorEnum(int level, String color) {
        this.level = level;
        this.color = color;
    }

    public int getLevel() {
        return level;
    }

    public String getColor() {
        return color;
    }

    /**
     * 根据级别获取对应的颜色
     */
    public static String getColorByLevel(int level) {
        for (WarningLevelColorEnum warningLevel : values()) {
            if (warningLevel.getLevel() == level) {
                return warningLevel.getColor();
            }
        }
        return null; // 或抛异常、返回默认值
    }
}
