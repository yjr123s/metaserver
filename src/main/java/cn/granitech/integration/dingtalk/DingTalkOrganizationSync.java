package cn.granitech.integration.dingtalk;

import cn.granitech.integration.DeptInfoBean;
import cn.granitech.integration.OrganizationSync;
import cn.granitech.integration.UserInfoBean;
import cn.granitech.variantorm.metadata.ID;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 钉钉集成获取组织信息
 *
 * @Author KanXiangGui
 * @Date 2023/11/30
 * @Description
 */
public class DingTalkOrganizationSync extends OrganizationSync {

    public DingTalkOrganizationSync(ID defaultRole) {
        super(defaultRole);
    }

    @Override
    protected String departmentField() {
        return "dingDepartmentId";
    }

    @Override
    protected String userField() {
        return "dingTalkUserId";
    }

    @Override
    public List<UserInfoBean> fetchUsers() {
        List<UserInfoBean> userInfoBeanList = new ArrayList<>();
        Set<String> existDingUserId = new HashSet<>();

        List<User> dingTalkUsers = DingTalkSdk.findAllUser();
        for (User dingTalkUser : dingTalkUsers) {
            String dingTalkUserId = dingTalkUser.getUserid();
            // 检查是否已经处理过钉钉userId，如果是则跳过
            if (existDingUserId.contains(dingTalkUserId)) {
                continue;
            }
            UserInfoBean userInfoBean = new UserInfoBean();
            existDingUserId.add(dingTalkUserId);
            userInfoBean.setExternalUserId(dingTalkUser.getUserid());
            userInfoBean.setUserName(dingTalkUser.getName());
            userInfoBean.setEmail(dingTalkUser.getEmail());
            userInfoBean.setMobilePhone(dingTalkUser.getMobile());
            userInfoBean.setJobTitle(dingTalkUser.getTitle());

            //用户可能存在多个部门，拿最后一个部门，无部门则归到总部
            List<Long> deptIdList = dingTalkUser.getDept_id_list();
            userInfoBean.setDepartmentId(deptIdList.isEmpty() ? "1" : String.valueOf(deptIdList.get(deptIdList.size() - 1)));

            userInfoBeanList.add(userInfoBean);
        }
        return userInfoBeanList;
    }

    @Override
    public List<DeptInfoBean> fetchDepts() {
        List<DeptInfoBean> deptInfoBeanList = new ArrayList<>();
        List<Department> dingTalkDepartments = DingTalkSdk.findAllDepartment();
        for (Department dingTalkDepartment : dingTalkDepartments) {
            DeptInfoBean deptInfoBean = new DeptInfoBean();
            deptInfoBean.setDepartmentName(dingTalkDepartment.getName());
            deptInfoBean.setDescription("钉钉同步部门");
            deptInfoBean.setExternalDepartmentId(String.valueOf(dingTalkDepartment.getDept_id()));
            deptInfoBean.setParentDepartmentId(String.valueOf(dingTalkDepartment.getParent_id()));
            if ((dingTalkDepartment.getDept_manager_userid_list() != null) &&
                 !dingTalkDepartment.getDept_manager_userid_list().isEmpty()) {
                deptInfoBean.setLeaderIdList(dingTalkDepartment.getDept_manager_userid_list());
            }
            deptInfoBeanList.add(deptInfoBean);
        }
        return deptInfoBeanList;
    }

    @Override
    protected void sendMessage(String message, String userId) {
        DingTalkSdk.sendMessage(message, userId);
    }
}
