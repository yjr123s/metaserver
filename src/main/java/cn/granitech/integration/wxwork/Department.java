package cn.granitech.integration.wxwork;

import java.util.List;

/**
 * 企业微信部门对象
 *
 * @Author KanXiangGui
 * @Date 2024/04/30
 * @Description
 */
public class Department {
    /**
     * 部门ID
     */
    private long id;
    /**
     * 部门名称
     */
    private String name;
    /**
     * 父部门ID
     */
    private long parentid;
    /**
     * 在父部门中的次序值。order值大的排序靠前
     */
    private long order;
    /**
     * 部门负责人的UserID
     */
    private List<String> department_leader;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getParentid() {
        return parentid;
    }

    public void setParentid(long parentid) {
        this.parentid = parentid;
    }

    public long getOrder() {
        return order;
    }

    public void setOrder(long order) {
        this.order = order;
    }

    public List<String> getDepartment_leader() {
        return department_leader;
    }

    public void setDepartment_leader(List<String> department_leader) {
        this.department_leader = department_leader;
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", parentid=" + parentid +
                ", order=" + order +
                ", department_leader=" + department_leader +
                '}';
    }
}
