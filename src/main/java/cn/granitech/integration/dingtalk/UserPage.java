package cn.granitech.integration.dingtalk;

import java.util.List;

/**
 * 钉钉用户分页对象
 * @Author KanXiangGui
 * @Date 2023/11/24
 * @Description
 */
public class UserPage {
    /**
     * 是否还有更多的数据
     */
    private boolean has_more;
    /**
     * 下一次分页的游标
     */
    private int next_cursor;
    /**
     * 用户信息列表
     */
    private List<User> list;

    public boolean isHas_more() {
        return has_more;
    }

    public void setHas_more(boolean has_more) {
        this.has_more = has_more;
    }

    public int getNext_cursor() {
        return next_cursor;
    }

    public void setNext_cursor(int next_cursor) {
        this.next_cursor = next_cursor;
    }

    public List<User> getList() {
        return list;
    }

    public void setList(List<User> list) {
        this.list = list;
    }
}
