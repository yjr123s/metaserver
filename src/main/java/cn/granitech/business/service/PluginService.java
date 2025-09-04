package cn.granitech.business.service;

import cn.granitech.business.plugins.report.MetaReportService;
import cn.granitech.business.plugins.workFlow.FlowRelatedService;
import cn.granitech.business.plugins.workFlow.MetaWorkFlowService;
import cn.granitech.business.plugins.trigger.TriggerService;
import com.gitee.starblues.core.PluginInfo;
import com.gitee.starblues.integration.operator.PluginOperator;
import com.gitee.starblues.integration.user.PluginUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/10/11 10:09
 * @Description: 插件service统一管理
 */
@Service
public class PluginService {
    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource
    private PluginUser pluginUser;


    @Resource
    private PluginOperator pluginOperator;


    /**
     * 获取所有可用插件ID
     *
     * @return
     */
    public List<String> getPluginInfo() {
        List<PluginInfo> pluginInfoList = pluginOperator.getPluginInfo();
        List<String> pluginIdList = pluginInfoList.stream()
                .filter(pluginInfo -> pluginInfo.getPluginState().equals("STARTED"))
                .map(pluginInfo -> pluginInfo.getPluginId())
                .collect(Collectors.toList());
        return pluginIdList;
    }

    /**
     * 获取触发器service
     *
     * @return
     */
    public TriggerService getTriggerService() {
        TriggerService triggerService = (TriggerService) pluginUser.getBean("metaTrigger", "triggerServiceImpl");
        return triggerService;
    }


    /**
     * 获取复杂工作流service
     *
     * @return
     */
    public MetaWorkFlowService getMetaWfService() {
        return  (MetaWorkFlowService)pluginUser.getBean("metaWorkFlow", "metaWorkFlowServiceImpl");
    }


    /**
     * 获取复杂工作流MetaRelatedService
     *
     * @return
     */
    public FlowRelatedService getMetaRelatedService() {
        return (FlowRelatedService) pluginUser.getBean("metaWorkFlow", "metaRelatedService");
    }



    /**
     * 获取复杂工作流MetaRelatedService
     *
     * @return
     */
    public MetaReportService getMetaReportService() {
        return (MetaReportService) pluginUser.getBean("mannerReport", "metaReportServiceImpl");
    }

}
