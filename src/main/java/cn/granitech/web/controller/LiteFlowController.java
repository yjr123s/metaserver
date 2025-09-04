package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.liteflow.LiteFlowScript;
import cn.granitech.business.liteflow.LiteFlowService;
import cn.granitech.business.service.UserService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.ResponseBean;
import com.gitee.starblues.core.PluginInfo;
import com.gitee.starblues.integration.AutoIntegrationConfiguration;
import com.gitee.starblues.utils.PluginConfigUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;


@RestController
@RequestMapping("/liteFlow")
public class LiteFlowController {

    @Resource
    LiteFlowService liteFlowService;


    @Resource
    AutoIntegrationConfiguration autoIntegrationConfiguration;

    /**
     * 脚本检查
     *
     * @param script 脚本
     */
    @PostMapping("/scriptValidator")
    public ResponseBean<Boolean> scriptValidator(@RequestBody LiteFlowScript script) {
        return ResponseHelper.ok(liteFlowService.scriptValidator(script.getScript()));
    }


    /**
     * 触发器脚本测试
     * @param recordId 相关记录ID
     * @param script 脚本内容
     * @return 测试结果
     */
    @PostMapping("/triggerScriptTest")
    @SystemRight(SystemRightEnum.ADMIN_ROLE)
    public ResponseBean<Map<String, Object>> triggerScriptTest(String recordId, @RequestBody String script) {
        return ResponseHelper.ok(liteFlowService.triggerScriptTest(ID.valueOf(recordId), script, null));
    }


}
