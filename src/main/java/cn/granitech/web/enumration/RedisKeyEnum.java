package cn.granitech.web.enumration;

import org.apache.commons.lang3.StringUtils;

/**
 * @Author lg
 * @Date 2023/7/26 10:10
 * @Description: redis Key统一管理
 */
public enum RedisKeyEnum {


    /**
     * 消息统计
     */
    NOTIFICATION_COUNT(),

    /**
     * 一对一引用（Reference）、一对多引用（AnyReference） 缓存key
     */
    REFERENCE_CACHE("RC"),

    /**
     * 多对多引用（ReferenceList） 缓存key
     */
    REFERENCE_LIST_MAP(),

    /**
     * 触发器：自动分配 分配记录
     * 用于 轮询依次分配，记录上一次分配对象
     */
    TRIGGER_ASSIGN("TRIGGER_ASSIGN_V2"),

    /**
     * 系统配置
     */
    CONFIG_SETTING(),

    /**
     * 用户布局缓存
     * 缓存用户最新选择的导航、筛选等布局
     */
    USER_LAYOUT_CACHE(),

    /**
     * 用户相关缓存
     */
    USER_CACHE(),

    /**
     * 快速查询字段缓存
     */
    QUICK_FILTER(),

    /**
     * 默认查询字段缓存
     */
    DEFAULT_FILTER(),

    /**
     * 登录token
     */
    LOGIN_TOKEN(),

    /**
     * 存储自增Id
     */
    INCREMENT_ID(),

    /**
     * 图片验证码
     */
    IMG_VERIFICATION_CODE(),

    /**
     * 短信验证码
     */
    SMS_VERIFICATION_CODE(),

    /**
     * 临时缓存.
     * 用于有时限且不重要的临时缓存
     */
    TMP_CACHE(),

    /**
     * session登录信息缓存
     */
    SESSION_LOGIN_INFO_CACHE(),

    /**
     * session指纹缓存
     */
    SESSION_FINGERPRINT(),


    ;


    /**
     * 简称
     * 如果数据可能需要大批量存储，可以设置简称节省内存。
     */
    String shortName;

    RedisKeyEnum() {
    }

    RedisKeyEnum(String shortName) {
        this.shortName = shortName;
    }


    public String getKey() {
        return StringUtils.isEmpty(this.shortName) ? this.name() : this.shortName;
    }

    public String getKey(String... keys) {
        return getKey() + ":" + String.join(":",keys);
    }

}
