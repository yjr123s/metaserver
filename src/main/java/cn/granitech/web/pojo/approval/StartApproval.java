package cn.granitech.web.pojo.approval;


import cn.granitech.variantorm.metadata.ID;

import java.util.List;

/**
 * 开启流程入参
 */
public class StartApproval {


    /**
     * 自选审批人（基础审批流有效）
     */
    List<ID> optionalApprovals;


    public List<ID> getOptionalApprovals() {
        return optionalApprovals;
    }

    public void setOptionalApprovals(List<ID> optionalApprovals) {
        this.optionalApprovals = optionalApprovals;
    }
}
