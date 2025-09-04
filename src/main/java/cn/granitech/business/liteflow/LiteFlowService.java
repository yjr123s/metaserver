package cn.granitech.business.liteflow;

import cn.granitech.business.liteflow.context.TriggerScriptContext;
import cn.granitech.business.service.BaseService;
import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.collection.ListUtil;
import com.alibaba.fastjson2.JSON;
import com.gitee.starblues.core.classloader.PluginClassLoader;
import com.gitee.starblues.loader.classloader.GenericClassLoader;
import com.yomahub.liteflow.builder.LiteFlowNodeBuilder;
import com.yomahub.liteflow.enums.ScriptTypeEnum;
import com.yomahub.liteflow.flow.FlowBus;
import com.yomahub.liteflow.flow.element.Node;
import com.yomahub.liteflow.script.validator.ScriptValidator;
import com.yomahub.liteflow.slot.DataBus;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * LiteFlow
 * https://liteflow.cc/pages/5816c5/
 */
@Service
public class LiteFlowService extends BaseService {

    private final Logger log = LoggerFactory.getLogger(getClass());
    @Resource
    SystemSetting systemSetting;

    /**
     * 脚本检查
     *
     * @param script 脚本
     */
    public boolean scriptValidator(String script) {
        if (systemSetting.getTrialVersionFlag()) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        return ScriptValidator.validate(script, ScriptTypeEnum.JAVA);
    }

    /**
     * 脚本执行
     *
     * @param nodeId      脚本id
     * @param script      脚本
     * @param contextBean 上下文对象
     */
    public void executeScript(String nodeId, String script, Object... contextBean) {
        if (systemSetting.getTrialVersionFlag()) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        //获取普通组件
        Node node = getScriptNode(nodeId, script);
        try {
            assert node != null;
            node.execute(DataBus.offerSlotByBean(ListUtil.toList(contextBean)));
        } catch (ServiceException e) {
            throw e;
        }catch (Exception e) {
            log.error("脚本执行异常",e);
            throw new ServiceException("脚本执行异常");
        }
    }


    /**
     * 获取脚本节点
     *
     * @param nodeId 脚本节点ID
     * @param script 脚本（可以为空,不为空会更新脚本内容）
     * @return 脚本节点
     */
    private Node getScriptNode(String nodeId, String script) {
        //TODO 待优化(插件的接口调用主项目时，当前线程的类加载器为插件的类加载器)
        ClassLoader pluginClassLoader = null;
        if (Thread.currentThread().getContextClassLoader() instanceof PluginClassLoader) {
            pluginClassLoader = Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(this.getClass().getClassLoader());
        }
        Node node = FlowBus.getNode(nodeId);
        if (node == null) {
            if (StringUtils.isBlank(script)) {
                return null;
            }
            LiteFlowNodeBuilder.createScriptNode().setId(nodeId)
                    .setName(nodeId)
                    .setScript(script)
                    .setLanguage("java")
                    .build();
            node = FlowBus.getNode(nodeId);
        } else {
            if (StringUtils.isNotBlank(script) && !script.equals(node.getScript())) {
                FlowBus.reloadScript(nodeId, script);
            }
        }
        if (pluginClassLoader != null) {
            Thread.currentThread().setContextClassLoader(pluginClassLoader);
        }
        return node;
    }

    public Map<String, Object> triggerScriptTest(ID recordId, String script, Map<String, Object> updateData) {
        TriggerScriptContext context = new TriggerScriptContext(recordId, updateData);
        String nodeId = "TriggerScriptTest_" + UUID.randomUUID();
        log.info("执行测试脚本，执行对象：{},执行脚本：\n{}", recordId, script);
        this.executeScript(nodeId, script, context);
        FlowBus.removeNode(nodeId);
        Map<String, Object> result = new HashMap<>();
        result.put("recordId", context.getRecordId());
        result.put("updateData", JSON.toJSONString(context.getUpdateData()));
        result.put("result", context.getResult());
        log.info("执行测试脚本完成，result：{}", result);
        return result;
    }
}
