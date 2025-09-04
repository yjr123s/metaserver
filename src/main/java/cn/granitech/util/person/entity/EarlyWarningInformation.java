package cn.granitech.util.person.entity;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.enumration.WarningLevelColorEnum;

import java.util.List;

/**
 * 预警信息实体类
 */
public class EarlyWarningInformation {
    private Integer warningLevel;//预警级别
    private ID unitId;//负责单位
    private List<ID> persions;//负责人
    private Boolean whetherToPopUp;//是否弹窗
    private String popUpTitle;//弹窗标题
    private String popUpContent;//弹窗消息内容
    private String earlyWarningModule;//模块名称
    private String warningColor;//预警颜色
    private ID relatedNews;//相关消息ID


    public ID getRelatedNews() {
        return relatedNews;
    }

    public void setRelatedNews(ID relatedNews) {
        this.relatedNews = relatedNews;
    }

    public String getWarningColor() {
        return warningColor;
    }

    public Integer getWarningLevel() {
        return warningLevel;
    }

    public void setWarningLevel(Integer warningLevel) {
        this.warningLevel = warningLevel;
        String colorByLevel = WarningLevelColorEnum.getColorByLevel(warningLevel);
        this.warningColor =colorByLevel;
    }


    public ID getUnitId() {
        return unitId;
    }

    public void setUnitId(ID unitId) {
        this.unitId = unitId;
    }

    public List<ID> getPersions() {
        return persions;
    }

    public void setPersions(List<ID> persions) {
        this.persions = persions;
    }

    public Boolean getWhetherToPopUp() {
        return whetherToPopUp;
    }

    public void setWhetherToPopUp(Boolean whetherToPopUp) {
        this.whetherToPopUp = whetherToPopUp;
    }

    public String getPopUpTitle() {
        return popUpTitle;
    }

    public void setPopUpTitle(String popUpTitle) {
        this.popUpTitle = popUpTitle;
    }

    public String getPopUpContent() {
        return popUpContent;
    }

    public void setPopUpContent(String popUpContent) {
        this.popUpContent = popUpContent;
    }

    public String getEarlyWarningModule() {
        return earlyWarningModule;
    }

    public void setEarlyWarningModule(String earlyWarningModule) {
        this.earlyWarningModule = earlyWarningModule;
    }
}
