package cn.granitech.business.extend.excel;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author Kan XiangGui
 * @Date 2023/8/17
 * @Description
 */
public class Cell implements Serializable {

    private static final long serialVersionUID = -1590140578303295189L;

    public static final Cell NULL = new Cell(null);

    private final Object value;

    private final int rowNo;

    private final int columnNo;

    public Cell(Object value) {
        this(value, -1, -1);
    }

    public Cell(Object value, int rowNo, int columnNo) {
        this.value = value;
        this.rowNo = rowNo;
        this.columnNo = columnNo;
    }

    public int getRowNo() {
        return this.rowNo;
    }

    public int getColumnNo() {
        return this.columnNo;
    }

    public Object getRawValue() {
        return this.value;
    }

    public boolean isEmpty() {
        return StringUtils.isEmpty(asString());
    }

    public String asString() {
        return asString(false);
    }

    public String asString(boolean trim) {
        return (this.value == null) ? null : (trim ? this.value.toString().trim() : this.value.toString());
    }

    public String toString() {
        return asString();
    }

    public Integer asInt() {
        if (isEmpty()) return null;
        if (this.value instanceof Integer) return (Integer) this.value;
        String istr = asString().replace(",", "");
        return Integer.valueOf(NumberUtils.toInt(istr));
    }

    public Long asLong() {
        if (isEmpty()) return null;
        if (this.value instanceof Long) return (Long) this.value;
        String istr = asString().replace(",", "");
        return Long.valueOf(NumberUtils.toLong(istr));
    }

    public Double asDouble() {
        if (isEmpty()) return null;
        if (this.value instanceof Double) return (Double) this.value;
        String istr = asString(true).replace(",", "");
        return Double.valueOf(NumberUtils.toDouble(istr));
    }

    public BigDecimal asBigDecimal() {
        if (isEmpty()) return null;
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Boolean asBool() {
        if (isEmpty()) return null;
        if (this.value instanceof Boolean) return (Boolean) this.value;
        return Boolean.valueOf(BooleanUtils.toBoolean(asString(true)));
    }

    public Date asDate() {
        if (isEmpty()) return null;
        if (this.value instanceof Date) return (Date) this.value;
        String istr = asString(true);
        if (NumberUtils.isNumber(istr)) {
            long d = NumberUtils.toLong(istr);
            return DateUtil.date(d);
        }
        String[] dateFormats = {"yyyy/M/d H:m:s", "yyyy/M/d H:m", "yyyy/M/d", "yyyy-M-d"};
        for (String format : dateFormats) {
            try {
                DateTime parsedDate = DateUtil.parse(istr, format);
                if (parsedDate != null) {
                    return parsedDate.toSqlDate();
                }
            } catch (Exception e) {
            }
        }
        return null;
    }
}
