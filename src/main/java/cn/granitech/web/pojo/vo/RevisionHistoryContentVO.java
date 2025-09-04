package cn.granitech.web.pojo.vo;

/**
 * 历史记录标签VO
 * @Author Kan XiangGui
 * @Date 2023/8/3
 * @Description
 */
public class RevisionHistoryContentVO {
    /**
     * 标签
     */
    private String label;
    /**
     * 之前
     */
    private Object before;
    /**
     * 之后
     */
    private Object after;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Object getBefore() {
        return before;
    }

    public void setBefore(Object before) {
        this.before = before;
    }

    public Object getAfter() {
        return after;
    }

    public void setAfter(Object after) {
        this.after = after;
    }
}
