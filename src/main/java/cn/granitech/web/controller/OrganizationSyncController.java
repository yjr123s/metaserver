package cn.granitech.web.controller;

import cn.granitech.business.task.TaskExecutors;
import cn.granitech.integration.OrganizationSync;
import cn.granitech.integration.dingtalk.DingTalkOrganizationSync;
import cn.granitech.integration.dingtalk.DingTalkSdk;
import cn.granitech.integration.wxwork.WxWorkOrganizationSync;
import cn.granitech.integration.wxwork.WxWorkSdk;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 组织部门同步
 *
 * @Author KanXiangGui
 * @Date 2023/12/8
 * @Description
 */
@RestController
@RequestMapping("/organizationSync")
public class OrganizationSyncController {


    /**
     * 同步钉钉组织架构
     */
    @GetMapping("/dingtalkSyncUser")
    public ResponseBean dingtalkSyncUser(@RequestParam(name = "defaultRole",required = false) ID defaultRole) {
        DingTalkSdk.getDingTalkConfig();

        OrganizationSync dingTalkSync = new DingTalkOrganizationSync(defaultRole);
        String taskId = TaskExecutors.submit(dingTalkSync, ID.valueOf(SystemEntityCodes.ADMIN_USER_ID));
        return ResponseHelper.ok(taskId);
    }

    /**
     * 同步企业微信组织架构
     */
    @GetMapping("/wxWorkSyncUser")
    public ResponseBean wxWorkSyncUser(@RequestParam(name = "defaultRole", required = false) ID defaultRole) {
        WxWorkSdk.getWxWorkConfig();

        OrganizationSync wxWorkSync = new WxWorkOrganizationSync(defaultRole);
        String taskId = TaskExecutors.submit(wxWorkSync, ID.valueOf(SystemEntityCodes.ADMIN_USER_ID));
        return ResponseHelper.ok(taskId);
    }
}
