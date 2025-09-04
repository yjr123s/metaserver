package cn.granitech.web.pojo;

import java.util.List;

/**
 * @Author lg
 * @Date 2023/9/13 10:36
 * @Description: 批量操作pojo
 */
public class BatchOperation {

    /**
     * 分配/分享 给谁(单个)
     */
    String toUser;

    /**
     * 给谁（多个）
     */
    List<String> toUsersId;
    /**
     * 记录Id
     */
    List<String> recordIds;

    /**
     * 级联对象
     */
    List<Cascade> cascades;
    /**
     * 权限
     */
    boolean withUpdate;

    /**
     * 是否跳过重复性检查
     * （目前只有复制记录使用）
     */
    boolean skipDuplicationCheck;


    public boolean getSkipDuplicationCheck() {
        return skipDuplicationCheck;
    }

    public void setSkipDuplicationCheck(boolean skipDuplicationCheck) {
        this.skipDuplicationCheck = skipDuplicationCheck;
    }

    public String getToUser() {
        return toUser;
    }

    public void setToUser(String toUser) {
        this.toUser = toUser;
    }

    public List<String> getRecordIds() {
        return recordIds;
    }

    public void setRecordIds(List<String> recordIds) {
        this.recordIds = recordIds;
    }

    public List<Cascade> getCascades() {
        return cascades;
    }

    public void setCascades(List<Cascade> cascades) {
        this.cascades = cascades;
    }

    public List<String> getToUsersId() {
        return toUsersId;
    }

    public void setToUsersId(List<String> toUsersId) {
        this.toUsersId = toUsersId;
    }

    public boolean isWithUpdate() {
        return withUpdate;
    }

    public void setWithUpdate(boolean withUpdate) {
        this.withUpdate = withUpdate;
    }
}
