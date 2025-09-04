package cn.granitech.business.service.entity;

import cn.granitech.business.service.CrudService;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目管理的业务
 * @Author jiang
 * @Date 2025年6月10日09:55:24
 */
@Service
public class ProjectInfoService {


    /**
     * 数据操作service,用于操作实体数据
     */
    @Autowired
    CrudService crudService;

    /**
     *
     * 获取任务列表的每一个最新的进度汇报
     * @Author jiang
     * @Date 2025年6月10日09:56:16
     * @param taskIds 任务列表
     * @return
     */
    public JSONObject getTaskProgressByTaskIds(List<String> taskIds){
        String SQL = "SELECT * FROM t_projecttaskprogress where isdeleted = 0 AND c_state = 2 AND c_taskid IN (%s) ORDER BY createdon DESC";
        String collectStr = taskIds.stream().collect(Collectors.joining("','", "'", "'"));

//        List<EntityRecord> projectTaskProgress = crudService.queryListRecord("ProjectTaskProgress", "state = 2 AND taskId IN (" + collectStr + ")", null, null, null);
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, collectStr));
        Map<String,Object> result = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String taskId = (String) map.get("c_taskid");
            if (!result.containsKey(taskId)) {
                result.put(taskId, map);
            }
        }
        return JSONUtil.parseObj(result);
    }


    /**
     *
     * 获取项目申请顶端统计数据
     * @Author jiang
     * @Date 2025年7月2日14:18:09
     * @return
     */
    public JSONObject getProjectInfoTopData(){
        String SQL = "SELECT COUNT(*) FROM t_projectinfo WHERE isdeleted = 0 ";//项目总数
        String SQL1 = "SELECT COUNT(*) FROM t_projectinfo WHERE isdeleted = 0 AND c_state != 9 AND c_state != 1";//已启动项目 统计不为待启动和已结项以外的状态全为已启动
        String SQL2 = "SELECT COUNT(*) FROM t_projectinfo WHERE isdeleted = 0 AND c_state = 9";//已结项项目
        String SQL3 = "SELECT COUNT(*) FROM t_projectinfo WHERE isdeleted = 0 AND c_state = 1";//待启动项目

        Map<String, Object> map = crudService.queryMapBySql(SQL);
        Map<String, Object> map1 = crudService.queryMapBySql(SQL1);
        Map<String, Object> map2 = crudService.queryMapBySql(SQL2);
        Map<String, Object> map3 = crudService.queryMapBySql(SQL3);

        JSONObject result = new JSONObject();

        result.set("projectInfoCount",map.get("count"));
        result.set("projectInfoQiDongCount",map1.get("count"));
        result.set("projectInfoJieXiangCount",map2.get("count"));
        result.set("projectInfoDaiQiDongCount",map3.get("count"));

        return result;
    }

    /**
     * 导出归档zip文件
     * @param projectInfoId 项目信息id
     * @param rootPath 文件根目录路径
     * @Author jqp
     * @Date 2025年7月22日13:54:38
     * @return 返回的JsonObject中filename为文件名 zipPath为压缩文件路径 tempDirs为临时目录列表 下载后会进行删除
     */
    public JSONObject exportFile(String projectInfoId,String rootPath){
        String SQL = "SELECT * FROM t_project_files WHERE isdeleted = 0 AND c_project_id = '%s'";
        //查询该项目下的所有文件信息
        List<Map<String, Object>> maps = crudService.queryListBySql(String.format(SQL, projectInfoId));
        //这个新map中key为目录的id value为该目录下的文件列表
        Map<String,List<File>> newMaps = new HashMap<>();
        for (Map<String, Object> map : maps) {
            String dir = (String) map.get("c_directory_id");
            JSONArray jsonarray = JSONUtil.parseArray(map.get("c_project_file"));
            if(jsonarray.isEmpty()){
                continue;
            }
            String url = jsonarray.getJSONObject(0).getStr("url");
            String filePath = rootPath+url.substring(url.lastIndexOf("/"));
            if(newMaps.containsKey(dir)){
                newMaps.get(dir).add(FileUtil.file(filePath));
            }else{
                List<File> list = new ArrayList<>();
                list.add(FileUtil.file(filePath));
                newMaps.put(dir,list);
            }
        }
        String directorySQL = "SELECT * FROM t_project_file_directory WHERE isdeleted =0 AND c_project_id = '%s'";
        //查询该项目下的所有目录信息
        List<Map<String, Object>> maps1 = crudService.queryListBySql(String.format(directorySQL, projectInfoId));
        //定义内部类方便后面整理树形结构
        class Directory{
            private String id;
            private String parentId;
            private String dirName;
            public Directory(String id, String parentId, String dirName) {this.id = id;this.parentId = parentId;this.dirName = dirName;}
            public String getId() {return id;}
            public void setId(String id) {this.id = id;}
            public String getParentId() {return parentId;}
            public void setParentId(String parentId) {this.parentId = parentId;}
            public String getDirName() {return dirName;}
            public void setDirName(String dirName) {this.dirName = dirName;}
        }
        //目录列表
        List<Directory> dirs = new ArrayList<>();
        maps1.stream().forEach(map -> {
            String fileDirectoryid = (String)map.get("project_file_directoryid");
            String c_parent_id = (String) map.get("c_parent_id");
            String c_directory_name = (String) map.get("c_directory_name");
            dirs.add(new Directory(fileDirectoryid,c_parent_id,c_directory_name));
        });
        //整理成树形
        List<Tree<Object>> build = TreeUtil.build(dirs, null, (directory, tree) -> {
            // 设置节点ID
            tree.setId(directory.getId());
            // 设置父节点ID
            tree.setParentId(directory.getParentId());
            // 设置节点名称
            tree.setName(directory.getDirName());
            tree.putExtra("fileList",newMaps.get(directory.getId()));
        });
        //开始整理对应文件路径并打包zip
        String baseDir = rootPath+"/tempLinshi";//这个临时文件夹直接在生成zip后清理
        String zipPath = rootPath+"/tempZip";
        if(!FileUtil.exist(zipPath)){
            FileUtil.mkdir(zipPath);
        }
        String zipName = "output.zip";
        createAndZipDirectories(build,baseDir,zipPath+"/"+zipName);
        JSONArray tempDirs = new JSONArray();
        tempDirs.add(zipPath);
        return new JSONObject().set("filename","output.zip").set("zipPath",zipPath+"/"+zipName).set("tempDirs",tempDirs);
    }


    /**
     * 根据树结构创建文件夹并打包
     * @param treeList 树结构列表
     * @param baseDir 基础目录（所有文件夹将在此目录下创建）
     * @param outputZip 输出的zip文件路径
     */
    public static void createAndZipDirectories(List<Tree<Object>> treeList, String baseDir, String outputZip) {
        // 1. 创建基础目录
        File baseDirectory = new File(baseDir);
        if (!baseDirectory.exists()) {
            baseDirectory.mkdirs();
        }

        // 2. 递归创建文件夹结构并复制文件
        for (Tree<Object> tree : treeList) {
            createDirectoryAndFiles(tree, baseDir);
        }

        // 3. 打包成zip
        ZipUtil.zip(baseDir, outputZip);

        // 4. 删除临时文件夹
        FileUtil.del(baseDir);
    }

    /**
     * 递归创建文件夹和文件
     * @param tree 当前树节点
     * @param parentPath 父目录路径
     */
    private static void createDirectoryAndFiles(Tree<Object> tree, String parentPath) {
        // 创建当前文件夹
        String dirName = tree.getName().toString();
        String currentDirPath = parentPath + File.separator + dirName;
        File currentDir = new File(currentDirPath);
        currentDir.mkdir();

        // 获取当前文件夹的文件列表
        List<File> fileList = (List<File>) tree.get("fileList");
        if (fileList != null) {
            for (File file : fileList) {
                // 复制文件到当前目录
                File targetFile = new File(currentDirPath + File.separator + file.getName());
                FileUtil.copy(file, targetFile, true);
            }
        }

        // 递归处理子文件夹
        List<Tree<Object>> children = tree.getChildren();
        if (children != null && !children.isEmpty()) {
            for (Tree<Object> child : children) {
                createDirectoryAndFiles(child, currentDirPath);
            }
        }
    }
}
