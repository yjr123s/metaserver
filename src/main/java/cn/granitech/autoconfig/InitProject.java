package cn.granitech.autoconfig;

import cn.granitech.business.service.SystemService;
import cn.granitech.business.service.TodoTaskService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.RedisUtil;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.cache.QueryCache;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.web.enumration.RedisKeyEnum;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;

/**
 * @Author lg
 * @Date 2023/8/17 9:41
 * @Description: 项目启动完成执行
 */
@Component
public class InitProject {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    SystemService systemService;

    @Resource
    PersistenceManager pm;

    @Resource
    UserService userService;

    @Resource
    RedisUtil redisUtil;

    @Resource
    TodoTaskService todoTaskService;

    /**
     * 容器加载时执行（bean实例化后执行）
     * 请勿直接书写业务代码
     *
     * @throws Exception
     */
    @PostConstruct
    public void init() {
        //加载SystemSetting
        systemService.loadSystemSetting();
        //授权注册
        systemService.license();
        //更新IDName和多引用缓存
        initQueryCache();
        //待办任务
        todoTaskService.saveTodoTaskJob();
        //加载用户缓存
        userService.reloadCache();

        //清除临时缓存key
        cleanRedisTMPCache();
    }


    /**
     * 更新IDName和多引用缓存
     * 只在查询不到基础缓存信息的时候触发
     */

    private void initQueryCache() {
        QueryCache queryCache = pm.getQueryCache();
        String name = redisUtil.get(RedisKeyEnum.REFERENCE_CACHE.getKey(SystemEntityCodes.ADMIN_USER_ID));
        if (StringUtils.isEmpty(name)) {
            log.info("initQueryCache:初始化IDName");
            queryCache.initIDName();
        }
        List<IDName> roles = queryCache.getIDNameList(SystemEntities.User, "roles", SystemEntityCodes.ADMIN_USER_ID);
        if (roles == null) {
            log.info("initQueryCache:初始化IDNameList");
            queryCache.initIDNameList();
        }
    }

    /**
     * 删除redis临时key
     */
    private void cleanRedisTMPCache() {
        redisUtil.removePattern(RedisKeyEnum.TMP_CACHE.getKey("*"));
        redisUtil.removePattern(RedisKeyEnum.SESSION_FINGERPRINT.getKey("*"));
    }

}
