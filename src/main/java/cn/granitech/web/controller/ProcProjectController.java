package cn.granitech.web.controller;

import cn.granitech.business.service.ProcProjectService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/procProject")
public class ProcProjectController {

    @Autowired
    public ProcProjectService procProjectService;

    /**
     * 统计每个单位的项目节点审批流状态
     * @param unitName
     * @param pageNo
     * @param pageSize
     * @return
     */
    @RequestMapping(value = "/queryProjectNodeApprovalStatus", method = RequestMethod.GET)
    public ResponseBean queryProjectNodeApprovalStatus(@RequestParam(required = false) String unitName,
                                                       @RequestParam(defaultValue = "1") Integer pageNo,
                                                       @RequestParam(defaultValue = "10") Integer pageSize)  {
        return ResponseHelper.ok(procProjectService.queryProjectNodeApprovalStatus(unitName,pageNo,pageSize));
    }
}
