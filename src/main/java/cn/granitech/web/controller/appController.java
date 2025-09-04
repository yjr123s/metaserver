package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.AppService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.ZipHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.ListQueryRequestBody;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

/**
 * 应用管理接口
 */
@RestController
@RequestMapping("/app")
public class appController {

    private final Logger log = LoggerFactory.getLogger(getClass());


    @Resource
    AppService appService;

    /**
     * 列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    @SystemRight(SystemRightEnum.APP_MANAGEMENT)
    public ResponseBean<ListQueryResult> queryListMap(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.AppManagement);
        ListQueryResult listQueryResult = appService.queryListMap(requestBody);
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
    @SystemRight(SystemRightEnum.APP_MANAGEMENT)
    public ResponseBean<EntityRecord> saveRecord(String recordId, @RequestBody Map<String, Object> dataMap) {
        EntityRecord record = appService.saveApp(recordId, dataMap);
        return ResponseHelper.ok(record, "success");
    }


    /**
     * 删除版本管理
     *
     * @param recordId 实体类ID
     * @return
     */
    @RequestMapping("/deleteRecord")
    @SystemRight(SystemRightEnum.APP_MANAGEMENT)
    public ResponseBean<Void> deleteRecord(String recordId) {
        appService.deleteApp(recordId);
        return ResponseHelper.ok(null, "success");
    }


    /**
     * 导出应用
     *
     * @param response
     * @return
     */
    @RequestMapping("/exportApp")
    @SystemRight(SystemRightEnum.APP_MANAGEMENT)
    public ResponseBean<String> exportApp(HttpServletResponse response, String appAbbr, String password) {
        try (ZipFile zipFile = appService.exportApp(appAbbr, password)) {
            // 将ZIP文件写入响应输出流
            byte[] bytes = Files.readAllBytes(zipFile.getFile().toPath());
            return ResponseHelper.ok(Base64.encodeBase64String(bytes));
        } catch (IOException e) {
            log.error("导出应用包失败", e);
            return ResponseHelper.fail("导出应用包失败!");
        }
    }

    /**
     * 安装应用
     *
     * @return
     */
    @RequestMapping("/installApp")
    @SystemRight(SystemRightEnum.APP_MANAGEMENT)
    public ResponseBean<List<String>> installApp(String password, MultipartFile file) throws IOException {
        // 返回成功信息
        return ResponseHelper.ok(appService.installApp(file.getInputStream(), password));
    }

}
