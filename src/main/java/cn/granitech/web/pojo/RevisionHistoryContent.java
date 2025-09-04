package cn.granitech.web.pojo;

public class RevisionHistoryContent {
    /**
     * 字段
     */
    private String fileId;
    /**
     * 之前
     */
    private Object before;
    /**
     * 之后
     */
    private Object after;

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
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
