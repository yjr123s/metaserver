package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.DevVersionHistoryService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.*;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 版本管理
 */
@RestController
@RequestMapping("/devVersionHistory")
public class DevVersionHistoryController {

    @Resource
    DevVersionHistoryService devVersionHistoryService;
    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.VERSIONING)
    public ResponseBean<ListQueryResult> listQuery(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.DevVersionHistory);
        ListQueryResult listQueryResult = devVersionHistoryService.queryListMap(requestBody);
        return new ResponseBean<>(200, null, "success", listQueryResult);
    }

    /**
     * 保存、更新版本管理
     *
     * @param recordId 实体类ID
     * @param dataMap  映射对象
     * @return
     */
    @RequestMapping("/saveRecord")
    @SystemRight(SystemRightEnum.VERSIONING)
    public ResponseBean<EntityRecord> saveRecord(String recordId, @RequestBody Map<String, Object> dataMap) {
        EntityRecord record = devVersionHistoryService.saveDevVersionHistory(recordId, dataMap);
        return ResponseHelper.ok(record, "success");
    }


    /**
     * 删除版本管理
     *
     * @param recordId 实体类ID
     * @return
     */
    @RequestMapping("/deleteRecord")
    @SystemRight(SystemRightEnum.VERSIONING)
    public ResponseBean<Void> deleteRecord(String recordId) {
        devVersionHistoryService.deleteRecord(recordId);
        return ResponseHelper.ok(null, "success");
    }

    /**
     * 导出指定版本的的开发sql脚本
     *
     * @param response
     * @return
     */
    @RequestMapping("/exportDevelopSql")
    @SystemRight(SystemRightEnum.VERSIONING)
    public ResponseBean<Map<String,Object>> exportUpgradeSql(HttpServletResponse response, @RequestBody ExportUpgradeSqlBody exportUpgradeSqlBody) {
        StringBuffer developSql = devVersionHistoryService.exportUpgradeSql(exportUpgradeSqlBody);
        String filename = String.format("developUpgradeSql_%s_%s.sql", exportUpgradeSqlBody.getBeginVersion(), exportUpgradeSqlBody.getEndVersion());
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("filename",filename);
        resultMap.put("bytes",developSql.toString());
        return ResponseHelper.ok(resultMap);
    }

    /**
     * 导入版本sql
     *
     * @return
     * @throws IOException
     */
    @RequestMapping(method = RequestMethod.POST, value = "/upgradeDevelopSql")
    @SystemRight(SystemRightEnum.VERSIONING)
    public ResponseBean<Integer> upgradeDevelopSql(MultipartFile file) throws IOException {
        int version = devVersionHistoryService.upgradeDevelopSql(file.getInputStream());
        return ResponseHelper.ok(version);
    }

}
