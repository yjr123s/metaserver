package cn.granitech.integration.dingtalk;

import java.util.List;

/**
 * 钉钉部门对象
 *
 * @Author KanXiangGui
 * @Date 2023/11/23
 * @Description
 */
public class Department {
    /**
     * 部门群已经创建后，有新人加入部门是否会自动加入该群
     */
    private boolean auto_add_user;
    /**
     * 是否同步创建一个关联此部门的企业群
     */
    private boolean create_dept_group;
    /**
     * 部门ID
     */
    private int dept_id;
    /**
     * 部门名称
     */
    private String name;
    /**
     * 父部门ID
     */
    private int parent_id;

    private List<String> dept_manager_userid_list;

    public boolean isAuto_add_user() {
        return auto_add_user;
    }

    public void setAuto_add_user(boolean auto_add_user) {
        this.auto_add_user = auto_add_user;
    }

    public boolean isCreate_dept_group() {
        return create_dept_group;
    }

    public void setCreate_dept_group(boolean create_dept_group) {
        this.create_dept_group = create_dept_group;
    }

    public int getDept_id() {
        return dept_id;
    }

    public void setDept_id(int dept_id) {
        this.dept_id = dept_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getParent_id() {
        return parent_id;
    }

    public void setParent_id(int parent_id) {
        this.parent_id = parent_id;
    }

    public List<String> getDept_manager_userid_list() {
        return dept_manager_userid_list;
    }

    public void setDept_manager_userid_list(List<String> dept_manager_userid_list) {
        this.dept_manager_userid_list = dept_manager_userid_list;
    }

    @Override
    public String toString() {
        return "Department{" + "auto_add_user=" + auto_add_user + ", create_dept_group=" + create_dept_group + ", dept_id=" + dept_id + ", name='" + name + '\'' + ", parent_id=" + parent_id + '}';
    }
}
