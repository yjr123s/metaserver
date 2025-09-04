package cn.granitech.web.pojo.io;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 更新脚本前言
 * 记录脚本信息
 */
public class UpgradeForeword {

    private final String FOREWORD_PREFIX = "---";

    int beginVersion;

    int endVersion;

    String databaseType;

    int forewordEndIndex;

    public UpgradeForeword(int beginVersion, int endVersion, String databaseType) {
        this.beginVersion = beginVersion;
        this.endVersion = endVersion;
        this.databaseType = databaseType;
    }

    public UpgradeForeword(List<String> forewordList) {
        Map<String, String> forewordMap = new HashMap<>();
        int forewordEndIndex = 0;
        for (String text : forewordList) {
            if(!text.startsWith(FOREWORD_PREFIX)){
                this.forewordEndIndex = forewordEndIndex;
                break;
            }
            String foreword = text.substring(FOREWORD_PREFIX.length());
            if(foreword.contains(":")){
                forewordMap.put(foreword.substring(0, foreword.indexOf(":")), foreword.substring(foreword.indexOf(":") + 1));
            }
            forewordEndIndex ++;
        }
        this.beginVersion = Integer.parseInt(forewordMap.get("beginVersion").trim());
        this.endVersion = Integer.parseInt(forewordMap.get("endVersion").trim());
        this.databaseType = forewordMap.get("databaseType");
    }


    public StringBuffer getForewordText(){
        return new StringBuffer(FOREWORD_PREFIX).append("beginVersion").append(":").append(this.beginVersion).append("\n")
                .append(FOREWORD_PREFIX).append("endVersion").append(":").append(this.endVersion).append("\n")
                .append(FOREWORD_PREFIX).append("databaseType").append(":").append(this.databaseType).append("\n");
    }

    public int getForewordEndIndex() {
        return forewordEndIndex;
    }

    public void setForewordEndIndex(int forewordEndIndex) {
        this.forewordEndIndex = forewordEndIndex;
    }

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

    public String getDatabaseType() {
        return databaseType;
    }

    public void setDatabaseType(String databaseType) {
        this.databaseType = databaseType;
    }
}
