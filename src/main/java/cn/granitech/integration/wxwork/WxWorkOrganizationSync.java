package cn.granitech.integration.wxwork;

import cn.granitech.integration.DeptInfoBean;
import cn.granitech.integration.OrganizationSync;
import cn.granitech.integration.UserInfoBean;
import cn.granitech.variantorm.metadata.ID;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 企业微信集成获取组织信息
 *
 * @Author KanXiangGui
 * @Date 2024/04/30
 * @Description
 */
public class WxWorkOrganizationSync extends OrganizationSync {

    public WxWorkOrganizationSync(ID defaultUser) {
        super(defaultUser);
    }


    @Override
    protected String departmentField() {
        return "wxWorkDepartmentId";
    }

    @Override
    protected String userField() {
        return "wxWorkUserId";
    }

    @Override
    public List<UserInfoBean> fetchUsers() {
        List<UserInfoBean> userInfoBeanList = new ArrayList<>();
        Set<String> existWxWorkUserId = new HashSet<>();

        List<User> wxWorkUsers = WxWorkSdk.findAllUser();
        for (User wxWorkUser : wxWorkUsers) {
            String wxWorkUserId = wxWorkUser.getUserid();
            // 检查是否已经处理过企业微信userId，如果是则跳过
            if (existWxWorkUserId.contains(wxWorkUserId)) {
                continue;
            }
            existWxWorkUserId.add(wxWorkUserId);
            UserInfoBean userInfoBean = new UserInfoBean();
            userInfoBean.setExternalUserId(wxWorkUser.getUserid());
            userInfoBean.setUserName(wxWorkUser.getName());
            userInfoBean.setEmail(wxWorkUser.getEmail());
            userInfoBean.setMobilePhone(wxWorkUser.getMobile());
            userInfoBean.setJobTitle(wxWorkUser.getPosition());

            //用户可能存在多个部门，拿最后一个部门，无部门则归到总部
            List<Long> deptIdList = wxWorkUser.getDepartment();
            userInfoBean.setDepartmentId(deptIdList.isEmpty() ? "1" : String.valueOf(deptIdList.get(deptIdList.size() - 1)));

            userInfoBeanList.add(userInfoBean);
        }
        return userInfoBeanList;
    }

    @Override
    public List<DeptInfoBean> fetchDepts() {
        List<DeptInfoBean> deptInfoBeanList = new ArrayList<>();
        List<Department> wxDepartments = WxWorkSdk.findAllDepartment();
        for (Department wxDepartment : wxDepartments) {
            DeptInfoBean deptInfoBean = new DeptInfoBean();
            deptInfoBean.setDepartmentName(wxDepartment.getName());
            deptInfoBean.setDescription("企业微信同步部门");
            deptInfoBean.setExternalDepartmentId(String.valueOf(wxDepartment.getId()));
            deptInfoBean.setParentDepartmentId(String.valueOf(wxDepartment.getParentid()));
            if ((wxDepartment.getDepartment_leader() != null) && !wxDepartment.getDepartment_leader().isEmpty()) {
                deptInfoBean.setLeaderIdList(wxDepartment.getDepartment_leader());
            }

            deptInfoBeanList.add(deptInfoBean);
        }
        return deptInfoBeanList;
    }

    @Override
    protected void sendMessage(String message, String userId) {
        WxWorkSdk.sendMessage(message, userId);
    }
}
