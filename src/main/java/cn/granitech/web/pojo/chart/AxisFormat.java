package cn.granitech.web.pojo.chart;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Collections;

/**
 * @Author lg
 * @Date 2023/10/7 11:21
 * @Description: 数据格式化
 */
public class AxisFormat {


    /**
     * 千分位分隔符
     */
    private boolean thousandsSeparator;

    /**
     * 小数保留位
     */
    private int decimalPlaces;

    /**
     * 数据单位
     */
    private String numericUnits;


    public AxisFormat() {
    }

    public AxisFormat(boolean thousandsSeparator, int decimalPlaces, String numericUnits) {
        this.thousandsSeparator = thousandsSeparator;
        this.decimalPlaces = decimalPlaces;
        this.numericUnits = numericUnits;
    }

    public boolean isThousandsSeparator() {
        return thousandsSeparator;
    }

    public void setThousandsSeparator(boolean thousandsSeparator) {
        this.thousandsSeparator = thousandsSeparator;
    }

    public int getDecimalPlaces() {
        return decimalPlaces;
    }

    public void setDecimalPlaces(int decimalPlaces) {
        this.decimalPlaces = decimalPlaces;
    }

    public String getNumericUnits() {
        return numericUnits;
    }

    public void setNumericUnits(String numericUnits) {
        this.numericUnits = numericUnits;
    }
}
