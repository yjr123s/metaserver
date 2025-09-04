package cn.granitech.web.controller;

import cn.granitech.exception.ServiceException;
import cn.granitech.util.MinioHelper;
import cn.granitech.util.QiNiuHelper;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.UploadDir;
import cn.granitech.web.pojo.application.CloudStorageSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.io.QR;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.http.HttpUtil;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/12/18 16:10
 * @Version: 1.0
 */

@RestController
@RequestMapping("/picture")
public class PictureUploadController extends BaseController {

    private final Logger log = LoggerFactory.getLogger(getClass());

    //TODO: 是否需要检查用户上传、下载权限？？


    private final ResourceLoader resourceLoader;

    private final UploadDir uploadDir;

    @Resource
    SystemSetting systemSetting;

    @Autowired
    public PictureUploadController(ResourceLoader resourceLoader, UploadDir uploadDir) {
        this.resourceLoader = resourceLoader;
        this.uploadDir = uploadDir;
    }

    //显示图片
    @RequestMapping(method = RequestMethod.GET, value = "/get/{filename:.+}", produces = {"image/jpeg;image/png;image/gif;"})
    @ResponseBody
    public ResponseEntity<?> getFile(@PathVariable String filename,
                                     HttpServletRequest request, HttpServletResponse response) {
        String ROOT = uploadDir.getImgDir();
        try {
            String qiNiuKey = FileUploadController.CLOUD_STORAGE_QINIU_KEY;
            if(filename.startsWith(qiNiuKey)) {
                String downloadUrl = QiNiuHelper.getDownloadUrl(filename.substring(qiNiuKey.length()), HttpUtil.isHttps(request.getScheme()));
                response.sendRedirect(downloadUrl);
                return null;
            }
            org.springframework.core.io.Resource resource = resourceLoader.getResource("file:" + Paths.get(ROOT, filename).toString());
            String canonicalPath = resourceLoader.getResource("file:" + ROOT).getFile().getCanonicalFile().getPath();
            if(resource.getFile().isDirectory() || !resource.getFile().getCanonicalFile().getPath().startsWith(canonicalPath)){
                throw new ServiceException("非法路径！");
            }
            return ResponseEntity.ok(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }




    @GetMapping(value = "/get/logo")
    public ResponseEntity logo(HttpServletRequest request,HttpServletResponse response) throws ServletException, IOException {
        String logo = systemSetting.getLogo();
        if(StrUtil.isBlank(logo) || !logo.startsWith("/picture")){
            logo = "/img/logo.png";
        }
        RequestDispatcher rd = request.getRequestDispatcher(logo);
        rd.forward(request,response);
        return ResponseEntity.ok(null);
    }


    //上传图片
    @RequestMapping(method = RequestMethod.POST, value = "/upload")
    public ResponseBean<Map<String, String>> upload(MultipartFile file) throws IOException {
        try {
            //获取是否开启状态
            CloudStorageSetting cloudStorageSetting = systemSetting.getCloudStorageSetting();
            boolean openStatus = cloudStorageSetting.isOpenStatus();
            if(openStatus){
                // 1. 判断文件类型（图片/普通文件）
                boolean isImage = file.getContentType().startsWith("image/");

                // 2. 生成唯一文件名（保留原扩展名）
                String originalName = file.getOriginalFilename();
                String uniqueFileName = MinioHelper.generateUniqueKey(originalName);

                // 3. 生成 MinIO 上传 URL
                CloudStorageSetting setting = MinioHelper.getCloudStorageSetting();
                MinioClient client = MinioHelper.getMinioClient();
                String bucket = MinioHelper.getBucket();
                String objectKey = MinioHelper.getObjectKey(uniqueFileName, isImage);

                client.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucket)
                                .object(objectKey)
                                .stream(file.getInputStream(), file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );
                // 6. 生成公共访问 URL（直接通过 MinIO 访问）
                String publicUrl = MinioHelper.getPublicDownloadUrl(objectKey);
                // 7. 返回结果
                Map<String, String> uploadResult = new HashMap<>();
                uploadResult.put("name", originalName);
                uploadResult.put("url", publicUrl); // 返回 MinIO 访问 URL
                return ResponseHelper.ok(uploadResult, "success");
            }else{
                String ROOT = uploadDir.getImgDir();
                String originalName = file.getOriginalFilename();
                String fileName = file.getOriginalFilename();
                assert fileName != null;
                fileName = fileName.substring(fileName.lastIndexOf("."));
                fileName = UUID.randomUUID().toString().replace("-", "") + fileName;

                File dir = new File(ROOT);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                file.transferTo(Paths.get(ROOT, fileName));

                Map<String, String> uploadResult = new HashMap<String, String>();
                uploadResult.put("name", originalName);
                uploadResult.put("url", "/picture/get/" + fileName);
                return ResponseHelper.ok(uploadResult, "success");
            }
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return ResponseHelper.fail("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 获取二维码
     * @param url
     */
    @PostMapping(value = "/getQR")
    public ResponseBean<Map<String,Object>> getQR(@RequestBody QR qr) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        QrCodeUtil.generate(qr.getUrl(),qr.getWidth(),qr.getHeight(), ImgUtil.IMAGE_TYPE_JPEG,outputStream);
        String base64Str = Base64.encodeBase64String(outputStream.toByteArray());

        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put("qrData",base64Str);
        return ResponseHelper.ok(resultMap, "success");
    }

}
