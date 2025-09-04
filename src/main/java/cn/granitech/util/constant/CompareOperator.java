package cn.granitech.util.constant;

public enum CompareOperator {

    GREATER_THAN(1, ">"),
    LESS_THAN(2, "<"),
    EQUAL_TO(3, "="),
    GREATER_THAN_OR_EQUAL_TO(4, ">="),
    LESS_THAN_OR_EQUAL_TO(5, "<="),
    NOT_EQUAL_TO(6, "!=");

    private final Integer code;
    private final String symbol;

    CompareOperator(Integer code, String symbol) {
        this.code = code;
        this.symbol = symbol;
    }

    public Integer getCode() {
        return code;
    }

    public String getSymbol() {
        return symbol;
    }

    /**
     * 根据 code 获取对应的枚举
     */
    public static CompareOperator fromCode(Integer code) {
        for (CompareOperator operator : values()) {
            if (operator.getCode().equals(code)) {
                return operator;
            }
        }
        throw new IllegalArgumentException("Invalid code: " + code);
    }
}
