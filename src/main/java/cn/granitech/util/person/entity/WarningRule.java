package cn.granitech.util.person.entity;

import cn.granitech.variantorm.metadata.ID;
import org.yaml.snakeyaml.events.Event;

import java.io.Serializable;
import java.util.List;

public class WarningRule implements Serializable {
    private ID unitId;//负责单位
    private String warningMessageDefinitionId;//预警消息Id
    private String warningTitle;//预警标题
    private List<ID> warningPerson;//发送预警人员
    private List<WarningLevel> warningLevels;//规则等级

    public ID getUnitId() {
        return unitId;
    }

    public void setUnitId(ID unitId) {
        this.unitId = unitId;
    }

    public String getWarningMessageDefinitionId() {
        return warningMessageDefinitionId;
    }

    public void setWarningMessageDefinitionId(String warningMessageDefinitionId) {
        this.warningMessageDefinitionId = warningMessageDefinitionId;
    }

    public List<ID> getWarningPerson() {
        return warningPerson;
    }

    public void setWarningPerson(List<ID> warningPerson) {
        this.warningPerson = warningPerson;
    }


    public String getWarningTitle() {
        return warningTitle;
    }

    public void setWarningTitle(String warningTitle) {
        this.warningTitle = warningTitle;
    }

    public List<WarningLevel> getWarningLevels() {
        return warningLevels;
    }

    public void setWarningLevels(List<WarningLevel> warningLevels) {
        this.warningLevels = warningLevels;
    }

    public static class WarningLevel  implements Serializable{
        private Integer level;//预警级别
        private Integer conditions;//发送预警条件 or =
        private String warningContent;//预警内容
        private Boolean whetherToPopUp;//是否弹窗
        private List<WarningRules> warningRules;//预警规则

        public Boolean getWhetherToPopUp() {
            return whetherToPopUp;
        }

        public void setWhetherToPopUp(Boolean whetherToPopUp) {
            this.whetherToPopUp = whetherToPopUp;
        }

        public String getWarningContent() {
            return warningContent;
        }

        public void setWarningContent(String warningContent) {
            this.warningContent = warningContent;
        }

        public Integer getLevel() {
            return level;
        }

        public void setLevel(Integer level) {
            this.level = level;
        }

        public Integer getConditions() {
            return conditions;
        }

        public void setConditions(Integer conditions) {
            this.conditions = conditions;
        }

        public List<WarningRules> getWarningRules() {
            return warningRules;
        }

        public void setWarningRules(List<WarningRules> warningRules) {
            this.warningRules = warningRules;
        }

        public static class WarningRules  implements Serializable{
            private Integer rulesType;//规则类型
            private String operator;//运算符
            private String rulesValue;//规则值

            public String getOperator() {
                return operator;
            }

            public void setOperator(String operator) {
                this.operator = operator;
            }

            public String getRulesValue() {
                return rulesValue;
            }

            public void setRulesValue(String rulesValue) {
                this.rulesValue = rulesValue;
            }

            public Integer getRulesType() {
                return rulesType;
            }

            public void setRulesType(Integer rulesType) {
                this.rulesType = rulesType;
            }
        }
    }
}
