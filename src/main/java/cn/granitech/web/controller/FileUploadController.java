package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.service.database.DatabaseService;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.MinioHelper;
import cn.granitech.util.QiNiuHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.UploadDir;
import cn.granitech.web.pojo.application.CloudStorageSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import com.qiniu.common.QiniuException;
import com.qiniu.util.Auth;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/12/18 16:11
 * @Version: 1.0
 */

@RestController
@RequestMapping("/file")
public class FileUploadController extends BaseController {

    //TODO: 是否需要检查用户上传、下载权限？？

    public final static String QINIU_STORAGE = "QiNiu";

    private final ResourceLoader resourceLoader;

    private final UploadDir uploadDir;

    @javax.annotation.Resource
    SystemSetting systemSetting;


    public static String CLOUD_STORAGE_QINIU_KEY = "QiNiu=";

    @Autowired
    public FileUploadController(ResourceLoader resourceLoader, UploadDir uploadDir) {
        this.resourceLoader = resourceLoader;
        this.uploadDir = uploadDir;
    }

    //下载
    @RequestMapping(method = RequestMethod.GET, value = "/get/{file:.+}", produces = {"application/octet-stream"})
    @ResponseBody
    public ResponseEntity<?> getFile(@PathVariable String file, @RequestParam(required = false) String fileName,
                                     HttpServletRequest request, HttpServletResponse response) {
        String ROOT = uploadDir.getFileDir();
        try {
            String qiNiuKey = CLOUD_STORAGE_QINIU_KEY;
            if(file.startsWith(qiNiuKey)) {
                String downloadUrl = QiNiuHelper.getDownloadUrl(file.substring(qiNiuKey.length()), HttpUtil.isHttps(request.getScheme()));
                response.sendRedirect(downloadUrl);
                return null;
            }
            fileName = (StringUtils.isBlank(fileName) ? file : fileName);
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment;filename=" +
                    URLEncoder.encode(fileName, "UTF-8"));  /* 解决中文文件名乱码！！ */
            Resource fileResource = resourceLoader.getResource("file:" + Paths.get(ROOT, file).toString());
            String canonicalPath = resourceLoader.getResource("file:" + ROOT).getFile().getCanonicalFile().getPath();
            if(fileResource.getFile().isDirectory() || !fileResource.getFile().getCanonicalFile().getPath().startsWith(canonicalPath)){
                throw new ServiceException("非法路径！");
            }
            return ResponseEntity.ok().headers(headers).body(fileResource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    //下载备份文件
    @RequestMapping(method = RequestMethod.GET, value = "/get/backup/{file:.+}", produces = {"application/octet-stream"})
    @ResponseBody
    @SystemRight(SystemRightEnum.ADMIN_ROLE)
    public ResponseEntity<?> getBackupFile(@PathVariable String file, @RequestParam(required = false) String fileName,
                                     HttpServletRequest request, HttpServletResponse response) {
        if (systemSetting.getTrialVersionFlag()) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        return getFile("backup/"+file,fileName,request,response);
    }


    //上传图片
    @RequestMapping(method = RequestMethod.POST, value = "/upload")
    public ResponseBean<Map<String, String>> upload(MultipartFile file) throws IOException {
        try {
            CloudStorageSetting cloudStorageSetting = systemSetting.getCloudStorageSetting();
            boolean openStatus = cloudStorageSetting.isOpenStatus();
            if(openStatus){
                // 1. 获取文件基本信息
                String originalName = file.getOriginalFilename();
                assert originalName != null;
                // 2. 生成带随机字符串的文件名（保留原扩展名）
                String fileExtName = originalName.substring(originalName.lastIndexOf("."));
                String fileName = originalName.substring(0, originalName.lastIndexOf("."))
                        + randomFileString() + fileExtName;

                // 3. 判断是否为图片（用于区分MinIO存储目录）
                boolean isImage = file.getContentType().startsWith("image/");

                // 4. 通过MinIO SDK直接上传
                CloudStorageSetting setting = MinioHelper.getCloudStorageSetting();
                MinioClient client = MinioHelper.getMinioClient();
                String bucket = MinioHelper.getBucket();
                // 生成MinIO中的对象键（类似本地文件的"目录/文件名"）
                String objectKey = MinioHelper.getObjectKey(fileName, isImage);

                client.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucket)
                                .object(objectKey)
                                .stream(file.getInputStream(), file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );

                // 6. 构建返回结果（类似本地的"/file/get/文件名"，替换为MinIO访问URL）
                Map<String, String> uploadResult = new HashMap<>();
                uploadResult.put("name", originalName);
                uploadResult.put("url", MinioHelper.getPublicDownloadUrl(objectKey)); // MinIO访问路径
                return ResponseHelper.ok(uploadResult, "success");
            }else{
                String ROOT = uploadDir.getFileDir();
                String originalName = file.getOriginalFilename();
                String fileName = file.getOriginalFilename();
                assert fileName != null;
                String fileExtName = fileName.substring(fileName.lastIndexOf("."));
                fileName = fileName.substring(0, fileName.lastIndexOf(".")) + randomFileString() + fileExtName;
                File dir = new File(ROOT);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                file.transferTo(Paths.get(ROOT, fileName));

                Map<String, String> uploadResult = new HashMap<String, String>();
                uploadResult.put("name", originalName);
                uploadResult.put("url", "/file/get/" + fileName);
                return ResponseHelper.ok(uploadResult, "success");
            }
        } catch (Exception e) {
            return ResponseHelper.fail("文件上传失败：" + e.getMessage());
        }
    }


    private String randomFileString() {
        String msPart = new SimpleDateFormat("mmss").format(new Date());
        String randomPart = String.format("%02d", new Random().nextInt(99));
        return "_" + randomPart + msPart;
    }

    /**
     * 获取文件存储信息
     *
     * @return
     */
    @RequestMapping(value = "/getStorageInfo", method = RequestMethod.GET)
    public ResponseBean<Map> getStorageInfo() {
        Map<String, Object> result = new HashMap();
        CloudStorageSetting cloudStorageSetting = systemSetting.getCloudStorageSetting();
        boolean cloudStorage = ObjectUtil.isNotNull(cloudStorageSetting) && cloudStorageSetting.isOpenStatus()
                && StringUtils.isNotBlank(cloudStorageSetting.getHost()) && StringUtils.isNotBlank(cloudStorageSetting.getBucket())
                && StringUtils.isNotBlank(cloudStorageSetting.getSecretKey()) && StringUtils.isNotBlank(cloudStorageSetting.getAccessKey());
        result.put("cloudStorage",cloudStorage);
        if (cloudStorage) {
            result.put("cloudStorageType", QINIU_STORAGE);
            Map<String, Object> qiNiuMap = new HashMap();
            qiNiuMap.put("token", QiNiuHelper.getToken(null));
            try {
                qiNiuMap.put("bucketInfo", QiNiuHelper.getBucketInfo());
            } catch (QiniuException e) {
                e.printStackTrace();
                throw new ServiceException("七牛云信息获取异常");
            }
            result.put("cloudStorageData", qiNiuMap);
        }
        return ResponseHelper.ok(result, "success");
    }


}
