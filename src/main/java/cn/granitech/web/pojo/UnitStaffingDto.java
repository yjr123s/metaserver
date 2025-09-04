package cn.granitech.web.pojo;

import java.util.List;
import java.util.Map;

/**
 * 单位编制Dto
 */
public class UnitStaffingDto {
    private Integer auditStatus;//审核状态
    private List<Map<String,Object>> unitStaffingList;//明细数据

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public List<Map<String, Object>> getUnitStaffingList() {
        return unitStaffingList;
    }

    public void setUnitStaffingList(List<Map<String, Object>> unitStaffingList) {
        this.unitStaffingList = unitStaffingList;
    }
}
