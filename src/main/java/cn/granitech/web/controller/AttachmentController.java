package cn.granitech.web.controller;


import cn.granitech.business.service.AttachmentService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.Pagination;
import cn.granitech.web.pojo.Attachment;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.ListQueryResult;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 附件相关接口
 */
@RestController
@RequestMapping("/attach")
public class AttachmentController {


    @Resource
    AttachmentService attachmentService;


    /**
     * 新增修改附件
     *
     * @param attachment
     * @return
     */
    @RequestMapping("/saveAttachment")
    public ResponseBean saveAttachment(@RequestBody Attachment attachment) {
        attachmentService.saveAttachment(attachment);
        return ResponseHelper.ok(null, "success");
    }

    /**
     * 删除指定附件
     *
     * @param attachmentId 附件id
     * @return
     */
    @RequestMapping("/deleteAttachment")
    public ResponseBean deleteAttachment(String attachmentId) {
        attachmentService.deleteAttachment(attachmentId);
        return ResponseHelper.ok(null, "success");
    }


    /**
     * 查看指定记录的附件
     *
     * @param recordId       记录id
     * @param fileDirectory  指定目录
     * @param searchValue    文件名称搜索
     * @param sort           排序
     * @param pageNo         当前页码
     * @param pageSize       每页数量
     * @param queryDirectory 是否查询出目录
     * @return
     */
    @RequestMapping("/queryAttachmentFile")
    public ResponseBean<Map<String,Object>> queryAttachmentFile(String recordId, String fileDirectory
            , String searchValue, String sort, @RequestParam(defaultValue = "1") int pageNo
            , @RequestParam(defaultValue = "20") int pageSize, @RequestParam(defaultValue = "false") boolean queryDirectory) {
        Pagination pagination = new Pagination(pageNo, pageSize);
        List<Map<String, Object>> dataList = attachmentService.queryAttachmentFile(ID.valueOf(recordId), ID.isId(fileDirectory) ? ID.valueOf(fileDirectory) : null, searchValue, sort, pagination,queryDirectory);
        Map<String,Object> result = new HashMap<>();
        result.put("dataList",dataList);
        result.put("pagination",pagination);
        return ResponseHelper.ok(result, "success");
    }

    /**
     * 查询目录树
     *
     * @param entityCode 实体code
     * @return
     */
    @RequestMapping("/queryAttachmentDirectory")
    public ResponseBean<Map<String, Object>> queryAttachmentDirectory(int entityCode) {
        return ResponseHelper.ok(attachmentService.queryAttachmentDirectory(entityCode), "success");
    }


}
