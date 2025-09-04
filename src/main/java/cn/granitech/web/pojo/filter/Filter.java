package cn.granitech.web.pojo.filter;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * @Author lg
 * @Date 2023/7/3 10:28
 * @Description: 筛选实体类
 */
public class Filter {


    private String equation;
    private List<FilterItem> items;

    public Filter() {
    }

    public Filter(String equation, List<FilterItem> items) {
        this.equation = equation;
        this.items = items;
    }

    public Filter(String equation, FilterItem... itemArray) {
        this.equation = equation;
        this.items = Arrays.asList(itemArray);
    }

    public String getEquation() {
        return equation;
    }

    public void setEquation(String equation) {
        this.equation = equation;
    }

    public List<FilterItem> getItems() {
        return items;
    }

    public void setItems(List<FilterItem> items) {
        this.items = items;
    }
}

