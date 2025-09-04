package cn.granitech.web.pojo;

import java.util.List;
import java.util.Map;

public class ExportUpgradeSqlBody {

    /**
     * 开始版本
     */
    int beginVersion;

    /**
     * 结束版本
     */
    int endVersion;

    List<String> exportTypeList;


    public int getBeginVersion() {
        return beginVersion;
    }

    public void setBeginVersion(int beginVersion) {
        this.beginVersion = beginVersion;
    }

    public int getEndVersion() {
        return endVersion;
    }

    public void setEndVersion(int endVersion) {
        this.endVersion = endVersion;
    }

    public List<String> getExportTypeList() {
        return exportTypeList;
    }

    public void setExportTypeList(List<String> exportTypeList) {
        this.exportTypeList = exportTypeList;
    }
}
