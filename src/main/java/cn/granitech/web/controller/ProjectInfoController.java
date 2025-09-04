package cn.granitech.web.controller;


import cn.granitech.business.service.entity.ProjectInfoService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.UploadDir;
import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.rmi.ServerException;
import java.util.List;

@RestController
@RequestMapping("/projectInfo")
public class ProjectInfoController extends BaseController {


    @Autowired
    public ProjectInfoService projectInfoService;

    private final UploadDir uploadDir;

    @Autowired
    public ProjectInfoController(UploadDir uploadDir) {
        this.uploadDir = uploadDir;
    }

    /**
     *
     * 获取任务列表的每一个最新的进度汇报
     * @Author jiang
     * @Date 2025年6月10日09:56:16
     * @param taskIds 任务列表
     * @return
     */
    @PostMapping("/getTaskProgressByTaskIds")
    public ResponseBean<JSONObject> getTaskProgressByTaskIds(@RequestBody List<String> taskIds){
        JSONObject taskProgressByTaskIds = projectInfoService.getTaskProgressByTaskIds(taskIds);
        return ResponseHelper.ok(taskProgressByTaskIds);
    }

    /**
     * 获取项目申请顶端统计数据
     * @Author jiang
     * @Date 2025年7月2日14:18:09
     * @return
     */
    @GetMapping("/getProjectInfoTopData")
    public ResponseBean<JSONObject> getProjectInfoTopData(){
        return ResponseHelper.ok(projectInfoService.getProjectInfoTopData());
    }

    /**
     * 导出归档zip文件
     * @param projectInfoId 项目信息id
     * @param response
     * @Author jqp
     * @Date 2025年7月22日13:56:25
     * @throws IOException
     */
    @PostMapping("/exportFile")
    public void exportFile(@RequestParam String projectInfoId, HttpServletResponse response) throws IOException {
        JSONObject result = projectInfoService.exportFile(projectInfoId, uploadDir.getFileDir());
        try {
            File zipFile = FileUtil.file(result.getStr("zipPath"));
            // 设置响应头
            response.setContentType("application/zip");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=" + URLEncoder.encode(result.getStr("filename"), "UTF-8"));
            response.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(zipFile.length()));
            // 使用try-with-resources确保流正确关闭
            try (InputStream in = Files.newInputStream(zipFile.toPath());
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[1024 * 8];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServerException("文件下载异常");
        } finally {
            if(response.isCommitted()){
                JSONArray tempDirs = result.getJSONArray("tempDirs");
                //清除临时文件夹
                for (int i = 0; i < tempDirs.size(); i++) {
                    String tempPath = tempDirs.getStr(i);
                    if (FileUtil.exist(tempPath)) {
                        FileUtil.del(tempPath);
                    }
                }
            }
        }
    }
}
