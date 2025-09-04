package cn.granitech.util.person.entity;

import java.util.List;
import java.util.Map;

public class ComplyWithDataVO {
    private Map<String,WarningRule.WarningLevel> levelMap;
    private List<Map<String, Object>> withData;

    public Map<String, WarningRule.WarningLevel> getLevelMap() {
        return levelMap;
    }

    public void setLevelMap(Map<String, WarningRule.WarningLevel> levelMap) {
        this.levelMap = levelMap;
    }

    public List<Map<String, Object>> getWithData() {
        return withData;
    }

    public void setWithData(List<Map<String, Object>> withData) {
        this.withData = withData;
    }
}
