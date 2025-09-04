package cn.granitech.web.websocket.pojo;

/**
 * 被装计算实时返回结果
 */
public class ClothingCalculationData extends UnificationMessage {
    private Integer completed;      // 已完成数
    private Integer total;          // 总任务数
    private Integer status;    //计算状态 1开始 2计算失败 3待定 4计算完成
    private Boolean whetherItIsMultipleUnits;

    public Boolean getWhetherItIsMultipleUnits() {
        return whetherItIsMultipleUnits;
    }

    public void setWhetherItIsMultipleUnits(Boolean whetherItIsMultipleUnits) {
        this.whetherItIsMultipleUnits = whetherItIsMultipleUnits;
    }

    public Integer getCompleted() {
        return completed;
    }

    public void setCompleted(Integer completed) {
        this.completed = completed;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}