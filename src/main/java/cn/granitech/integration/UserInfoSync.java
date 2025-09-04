package cn.granitech.integration;

import cn.granitech.business.task.HeavyTask;
import cn.granitech.variantorm.metadata.ID;

/**
 * 第三方用户信息同步
 *
 * @Author KanXiangGui
 * @Date 2023/11/29
 * @Description
 */
public abstract class UserInfoSync extends HeavyTask<Integer> {

    final private ID defaultUser;    // 默认用户

    public UserInfoSync(ID defaultUser) {
        this.defaultUser = defaultUser;
    }

    @Override
    protected Integer execute() throws Exception {
        return null;
    }
}
