package cn.granitech.business.service;

import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.EntityHelper;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.Attachment;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.filter.Filter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttachmentService extends BaseService {


    @Resource
    CallerContext callerContext;


    public void saveAttachment(Attachment attachment) {
        String fileName = attachment.getFileName();
        if (StringUtils.isBlank(fileName)) {
            throw new ServiceException("参数异常！");
        }

        //检查权限
        if(attachment.getFileType().equals(Attachment.FILE_TYPE_FILE)){
            //能查看数据就有操作附件的权限
            EntityRecord record = queryRecordById(ID.valueOf(attachment.getRecordId()));
            if (!callerContext.checkQueryRight(record)) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        }else{
            if (!callerContext.checkSystemRight(SystemRightEnum.ADMIN_ROLE)) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        }

        //检查是否有同路径的同名文件
        String filter = String.format(" fileName = '%s' ", attachment.getFileName());
        filter += attachment.getParentDirectory() == null ? " AND parentDirectory is null " : String.format(" AND parentDirectory = '%s' ",attachment.getParentDirectory().toString());
        filter += attachment.getRecordId() == null ? " AND recordId is null " : String.format(" AND recordId = '%s' ",attachment.getRecordId());
        List<EntityRecord> attachmentList = super.queryListRecord(SystemEntities.Attachment, filter, null, null, null);
        if (attachment.getAttachmentId() != null) {
            attachmentList = attachmentList.stream().filter(entityRecord -> !entityRecord.getFieldValue("attachmentId").equals(attachment.getAttachmentId())).collect(Collectors.toList());
        }
        if (!attachmentList.isEmpty()) {
            throw new ServiceException("文件名已存在，请修改文件名称！");
        }

        //检查目录层级是否嵌套


        EntityRecord attachmentRecord = super.newRecord(SystemEntities.Attachment);
        attachmentRecord.setFieldValue("fileName", attachment.getFileName().trim());
        attachmentRecord.setFieldValue("fileUrl", attachment.getFileUrl());
        attachmentRecord.setFieldValue("fileType", attachment.getFileType());
        attachmentRecord.setFieldValue("parentDirectory", attachment.getParentDirectory());
        attachmentRecord.setFieldValue("fileSize", attachment.getFileSize());
        attachmentRecord.setFieldValue("recordId", attachment.getRecordId() == null ? null : attachment.getRecordId().getId());
        attachmentRecord.setFieldValue("entityCode", attachment.getEntityCode());
        super.saveOrUpdateRecord(attachment.getAttachmentId(), attachmentRecord);
    }


    public void deleteAttachment(String attachmentId) {
        EntityRecord attachment = super.queryRecordById(ID.valueOf(attachmentId));
        if (attachment == null) {
            return;
        }
        String recordId = attachment.getFieldValue("recordId");
        String fileType = attachment.getFieldValue("fileType");
        //检查权限
        if(fileType.equals(Attachment.FILE_TYPE_FILE)){
            //能查看数据就有操作附件的权限
            EntityRecord record = queryRecordById(ID.valueOf(recordId));
            if (!callerContext.checkQueryRight(record)) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        }else{
            if (!callerContext.checkSystemRight(SystemRightEnum.ADMIN_ROLE)) {
                throw new ServiceException("当前登录用户没有权限！");
            }
        }
        super.deleteRecord(ID.valueOf(attachmentId));
    }

    public List<Map<String, Object>> queryAttachmentFile(ID recordId, ID directoryId
            , String searchValue, String sort, Pagination pagination,boolean queryDirectory) {
        //能查看数据就有操作附件的权限
        EntityRecord record = queryRecordById(recordId);
        if (!callerContext.checkQueryRight(record)) {
            throw new ServiceException("当前登录用户没有权限！");
        }

        StringBuilder filter = new StringBuilder();
        if(queryDirectory){
            filter.append(" (recordId = '").append(recordId).append("' or entityCode = '").append(recordId.getEntityCode()).append("' ) ");
        }else{
            filter.append(" recordId = '").append(recordId).append("' ");
        }
        if(StringUtils.isNotBlank(searchValue)){
            filter.append(" AND fileName like '%").append(searchValue).append("%' ");
        }
        if (directoryId == null) {
            filter.append(" AND parentDirectory is null ");
        } else {
            filter.append(" AND parentDirectory = '").append(directoryId).append("' ");
        }

        QuerySchema querySchema = new QuerySchema();
        querySchema.setMainEntity(SystemEntities.Attachment);
        querySchema.setSelectFields(EntityHelper.getEntity(SystemEntities.Attachment).getFieldSet().stream().map(Field::getName).collect(Collectors.joining(",")));
        querySchema.setSort(sort);
        querySchema.setFilter(filter.toString());
        return super.queryListMap(querySchema, pagination);
    }


    public Map<String, Object> queryAttachmentDirectory(int entityCode) {
        Map<String, Object> baseMap = new HashMap<>();
        baseMap.put("label","根目录");
        baseMap.put("value",null);

        //获取当前实体所有目录
        String filter = String.format(" entityCode = '%s' AND fileType = '%s' ", entityCode,Attachment.FILE_TYPE_DIRECTORY);
        List<EntityRecord> entityRecords = super.queryListRecord(SystemEntities.Attachment, filter, null, " fileName ASC ", null);
        if(entityRecords == null){
            return baseMap;
        }

        //整理数据为map
        Map<ID, Map<String, Object>> directorys = new LinkedHashMap<>();
        entityRecords.forEach(entityRecord -> {
            Map<String, Object> directoryMap = new HashMap<>();
            directoryMap.put("label",entityRecord.getFieldValue("fileName"));
            directoryMap.put("value",entityRecord.getFieldValue("attachmentId"));
            directoryMap.put("parentId",entityRecord.getFieldValue("parentDirectory"));
            directoryMap.put("children", new ArrayList<>());
            directorys.put(entityRecord.getFieldValue("attachmentId"),directoryMap);
        });

        //整理层级关系
        directorys.keySet().forEach(key -> {
            Map<String, Object> directoryMap = directorys.get(key);
            if (directoryMap.get("parentId") != null) {
                Map<String, Object> parentMap = directorys.get((ID) directoryMap.get("parentId"));
                if (parentMap != null) {
                    ((List) parentMap.get("children")).add(directoryMap);
                }
            }
        });

        List<Map<String, Object>> childrenList = new ArrayList<>();
        directorys.keySet().forEach(key -> {
            Map<String, Object> dep = directorys.get(key);
            if(dep.get("parentId") == null){
                childrenList.add(dep);
            }
        });
        baseMap.put("children",childrenList);

        return baseMap;
    }
}
