package cn.granitech.web.pojo.filter;

import cn.hutool.core.date.DateUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * @Author lg
 * @Date 2023/7/3 13:07
 * @Description: 高级查询筛选实体
 */
public class FilterItem {


    String fieldName;
    String op;
    String value;
    String value2;
    String refLabel;

    public FilterItem() {
    }

    public FilterItem(String fieldName, String op, String value) {
        this.fieldName = fieldName;
        this.op = op;
        this.value = value;
    }

    public FilterItem(String fieldName, String op, String value, String value2) {
        this.fieldName = fieldName;
        this.op = op;
        this.value = value;
        this.value2 = value2;
    }

    public String getRefLabel() {
        return refLabel;
    }

    public void setRefLabel(String refLabel) {
        this.refLabel = refLabel;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getOp() {
        return op;
    }

    public void setOp(String op) {
        this.op = op;
    }

    public String getValue2() {
        return value2;
    }

    public void setValue2(String value2) {
        this.value2 = value2;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }


}
