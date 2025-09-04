package cn.granitech.web.pojo.exportData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExportOtherData {

    List<Map<String,Object>> navigationList;
    List<Map<String,Object>> chartList;

    public ExportOtherData() {
        this.navigationList = new ArrayList<>();
        this.chartList = new ArrayList<>();
    }

    public List<Map<String, Object>> getNavigationList() {
        return navigationList;
    }

    public void setNavigationList(List<Map<String, Object>> navigationList) {
        this.navigationList = navigationList;
    }

    public List<Map<String, Object>> getChartList() {
        return chartList;
    }

    public void setChartList(List<Map<String, Object>> chartList) {
        this.chartList = chartList;
    }
}
