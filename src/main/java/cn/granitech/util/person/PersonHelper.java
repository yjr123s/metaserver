package cn.granitech.util.person;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.NotificationService;
import cn.granitech.business.service.RoleService;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author Xing ShenDa
 * @date 2025-04-10
 * @Description 业务需求通用包
 */
@Service
public class PersonHelper {

    /**
     * 持久层管理器，可以从中获取元数据信息和数据存取接口
     */
    @Resource
    PersistenceManager pm;

    /**
     * 数据操作service,用于操作实体数据
     */
    @Resource
    CrudService crudService;

    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    CallerContext callerContext;

    /**
     * 获取系统配置
     */
    @Resource
    SystemSetting systemSetting;

    /**
     * 用于发送消息
     */
    @Resource
    NotificationService notificationService;


    /**
     * 用于角色查询
     */
    @Resource
    RoleService roleService;


    /**
     * 获取上传目录ID
     * 1.校验目录路径是否存在
     * 2.校验目录路径层数
     * 3.查询末级是否存在,不存在则逐级查询(前提: 名称字段唯一不可重复)
     * 4.查询目录是否存在,不存在则创建
     * 5.返回末级目录ID
     * @param directory_paths 模块目录路径 如: "业务模块-业务模块-业务模块" 根据实际需求进行调整层数;moduleSign 模块标识
     * @return 返回末级目录ID
     */
    public ID uploadGetDirectory(String directory_paths, String moduleSign) throws ServiceException {
        // 校验目录路径是否存在(代号:SC001)
        if (ObjectUtil.isEmpty(directory_paths)) {
            throw new ServiceException("附件上传异常,异常代号:SC001!");
        }
        List<String> directory_path = Arrays.asList(directory_paths.split("-"));
        ID parentId = null;
        for (int i = 0; i < directory_path.size(); i++) {
            String path = directory_path.get(i);
            String condition = "";
            if (ObjectUtil.isNotEmpty(parentId)) {
                condition = String.format(" directory_name = '%s' and parent_id = '%s' and module_sign = '%s' ",path, parentId, moduleSign);
            }else {
                condition = String.format(" directory_name = '%s' and module_sign = '%s' ",path, moduleSign);
            }
            EntityRecord directorySub = crudService.queryOneRecord("File_directory", condition , null, null, null);
            if (ObjectUtil.isNotEmpty(directorySub)) {
                parentId = directorySub.id();
            }else {
                EntityRecord directoryNew = crudService.newRecord("File_directory");
                directoryNew.setFieldValue("parent_id",parentId);
                directoryNew.setFieldValue("directory_name",path);
                directoryNew.setFieldValue("sort",1);
                directoryNew.setFieldValue("module_sign",moduleSign);
                parentId = crudService.createRecord(directoryNew);
            }
        }
        return parentId;
    }

    /**
     * @author: Xing ShenDa
     * @date: 2025/05/04
     * @version: 1.0.1
     * @param search
     * @return 角色人员列表
     */
    public List<EntityRecord> roleUserList(String search){
        return roleService.listRole(search,null);
    }

}
