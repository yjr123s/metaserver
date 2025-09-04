package cn.granitech.web.controller;

import cn.granitech.business.service.*;
import cn.granitech.exception.ServiceException;
import cn.granitech.util.*;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.pojo.FormLayout;
import cn.granitech.web.pojo.FormQueryResult;
import cn.granitech.web.pojo.FormUploadParam;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.application.CloudStorageSetting;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.layout.FieldProps;
import cn.hutool.core.util.ObjectUtil;
import com.qiniu.common.QiniuException;
import com.qiniu.storage.model.BucketInfo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.*;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/11 17:57
 * @Version: 1.0
 */

@RestController
@RequestMapping("/formLayout")
public class FormLayoutController extends BaseController {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    EntityManagerService entityManagerService;

    @Autowired
    OptionManagerService optionManagerService;

    @Autowired
    TagManagerService tagManagerService;

    @Autowired
    CrudService crudService;

    @Autowired
    FormLayoutManager formLayoutManager;

    @javax.annotation.Resource
    SystemSetting systemSetting;

    @RequestMapping("/save")
    public ResponseBean<ID> saveLayout(@RequestParam("entity") String entityName, @RequestParam(defaultValue = "默认表单布局") String layoutName, @RequestBody Map paramMap) {
        String shareTo = (String) paramMap.get("shareTo");
        shareTo = shareTo ==null ?"ALL":shareTo;
        String layoutJson = (String) paramMap.get("layoutJson");

        ID layoutId = formLayoutManager.saveLayout(entityName, layoutName,shareTo, layoutJson);
        return new ResponseBean<>(200, null, "success", layoutId);
    }

    @RequestMapping("/update")
    public ResponseBean<ID> updateLayout(@RequestParam("layoutId") String layoutId, @RequestBody String layoutJson) {
        ID savedId = formLayoutManager.updateLayout(layoutId, layoutJson);
        return new ResponseBean<>(200, null, "success", savedId);
    }

    @RequestMapping("/updateName")
    public ResponseBean<ID> updateName(String layoutId, String layoutName,@RequestBody Map paramMap) {
        String shareTo = (String) paramMap.get("shareTo");
        shareTo = shareTo ==null ?"ALL":shareTo;
        ID savedId = formLayoutManager.updateName(layoutId,layoutName, shareTo);
        return new ResponseBean<>(200, null, "success", savedId);
    }


    @RequestMapping("/delete")
    public ResponseBean deleteLayout(@RequestParam("layoutId") String layoutId) {
        formLayoutManager.deleteLayout(layoutId);
        return new ResponseBean<>(200, null, "success",null);
    }


    /**
     * 获取指定实体的表单
     *
     * @param entityName 实体名称
     * @param formId     指定表单ID（一个实体下可能会有多个表单，可以获取指定的表单）
     * @param forcefully true：忽略表单的权限判断  false：在原有权限过滤后获取表单
     * @return 实体的表单
     */
    @RequestMapping("/get")
    public ResponseBean<FormLayout> getLayout(@RequestParam("entity") String entityName
            , @RequestParam(value = "formId", required = false) String formId
            , @RequestParam(value = "forcefully", defaultValue = "false") Boolean forcefully) {
        FormLayout formLayout = formLayoutManager.getLayout(entityName, formId, forcefully);
        return ResponseHelper.ok(buildFormLayout(entityName, formLayout));
    }

    private FormLayout buildFormLayout(String entityName,FormLayout formLayout){
        try{
            if (formLayout == null) {
                FormLayout blankFormLayout = new FormLayout();
                EntityRecord formLayoutRecord = crudService.newRecord(SystemEntities.FormLayout);
                blankFormLayout.setEntityRecord(formLayoutRecord);
                blankFormLayout.setLayoutJson(null);
                blankFormLayout.setOptionData(buildOptionData(entityName));
                setUploadConfig(blankFormLayout);
                return blankFormLayout;
            } else {
                formLayout.setOptionData(buildOptionData(entityName));
                setUploadConfig(formLayout);
                return formLayout;
            }
        }catch (IOException e){
            log.error("表单获取失败（云存储信息异常）",e);
        }
        return null;
    }

    @RequestMapping("/getList")
    public ResponseBean<List<FormLayout>> getList(@RequestParam("entity") String entityName) {
        List<FormLayout> formLayoutList = crudService.getFormLayoutList(entityName);
        if(formLayoutList == null){
            formLayoutList = new ArrayList<>();
        }
        if(formLayoutList.isEmpty()){
            formLayoutList.add(buildFormLayout(entityName,null));
        }else{
            formLayoutList.forEach(formLayout -> buildFormLayout(entityName,formLayout));
        }
        return ResponseHelper.ok(formLayoutList);
    }

    private void setUploadConfig(FormLayout formLayout) throws QiniuException {
        CloudStorageSetting cloudStorageSetting = systemSetting.getCloudStorageSetting();
        boolean cloudStorage = ObjectUtil.isNotNull(cloudStorageSetting) && cloudStorageSetting.isOpenStatus()
                && StringUtils.isNotBlank(cloudStorageSetting.getHost()) && StringUtils.isNotBlank(cloudStorageSetting.getBucket())
                && StringUtils.isNotBlank(cloudStorageSetting.getSecretKey()) && StringUtils.isNotBlank(cloudStorageSetting.getAccessKey());

        //是否minio配置
        boolean cloudStorages = ObjectUtil.isNotNull(cloudStorageSetting) && cloudStorageSetting.isOpenStatus()
                && StringUtils.isNotBlank(cloudStorageSetting.getEndpoint()) && StringUtils.isNotBlank(cloudStorageSetting.getBucket())
                && StringUtils.isNotBlank(cloudStorageSetting.getSecretKey()) && StringUtils.isNotBlank(cloudStorageSetting.getAccessKey());
        FormUploadParam fuParam = new FormUploadParam();
        if (cloudStorage) {
            fuParam.setCloudStorage("true");
            fuParam.setCloudUploadToken(QiNiuHelper.getToken(null));
            BucketInfo bucketInfo = QiNiuHelper.getBucketInfo();
            String region = bucketInfo.getRegion();
            fuParam.setPicUploadURL(String.format("https://up-%s.qiniup.com", region));
            fuParam.setFileUploadURL(String.format("https://up-%s.qiniup.com", region));
            fuParam.setPicDownloadPrefix("/picture/get/QiNiu=");
            fuParam.setFileDownloadPrefix("/file/get/QiNiu=");
        } else if (cloudStorages) {
            fuParam.setCloudStorage("true");
            fuParam.setCloudUploadToken("");
            // 直接使用公开上传URL（endpoint + bucket）
            String endpoint = cloudStorageSetting.getEndpoint();
            if (!endpoint.endsWith("/")) {
                endpoint += "/";
            }
            String imgDir = MinioHelper.getStaticImgDir(); // 图片目录（如 "img-upload-dir"）
            String fileDir = MinioHelper.getStaticFileDir(); // 文件目录（如 "file-upload-dir"）
            // 图片上传URL：endpoint + bucket + /img-upload-dir
            fuParam.setPicUploadURL(endpoint + cloudStorageSetting.getBucket() + "/"+imgDir);
            // 文件上传URL：endpoint + bucket + /file-upload-dir
            fuParam.setFileUploadURL(endpoint + cloudStorageSetting.getBucket() + "/"+fileDir);
            // 下载前缀使用公开访问路径
            fuParam.setPicDownloadPrefix("/picture/get/MinIO=");
            fuParam.setFileDownloadPrefix("/file/get/MinIO=");
        } else {
            fuParam.setCloudStorage("false");
            fuParam.setCloudUploadToken("");
            fuParam.setPicUploadURL("DSV['uploadServer'] + '/picture/upload'");
            fuParam.setFileUploadURL("DSV['uploadServer'] + '/file/upload'");
            fuParam.setPicDownloadPrefix("/picture/get/");
            fuParam.setFileDownloadPrefix("/file/get/");
        }
        formLayout.setFormUploadParam(fuParam);
    }

    private Map<String, List<OptionModel>> buildOptionData(String entityName) {
        Map<String, List<OptionModel>> resultMap = new HashMap<>();
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        addOptionDataOfEntity(entity, resultMap, false);

        entity.getDetailEntitySet().forEach(de -> {
            addOptionDataOfEntity(de, resultMap, true);
        });

        return resultMap;
    }

    private void addOptionDataOfEntity(Entity entity, Map<String, List<OptionModel>> optionDataMap,
                                       Boolean detailEntityFlag) {
        for (Field fld : entity.getFieldSet()) {
            String optionDataKey = fld.getName();
            if (detailEntityFlag) {
                optionDataKey = entity.getName() + "." + fld.getName();
            }
            addOptionDataOfField(entity, optionDataMap, fld, optionDataKey);
            
            //处理引用字段的表单虚拟字段
            if (fld.getType().equals(FieldTypes.REFERENCE) && !fld.isMainDetailFieldFlag() &&
                    !fld.getReferTo().isEmpty()) {
                Entity refEntity = fld.getReferTo().iterator().next();
                if ((fld.getReferenceSetting() != null) && !fld.getReferenceSetting().isEmpty()) {
                    ReferenceModel refModel = fld.getReferenceSetting().get(0);
                    if (refModel.getVirtualFields() != null) {
                        refModel.getVirtualFields().forEach(virtualFieldName -> {
                            Field virtualField = EntityHelper.getEntityField(refEntity, virtualFieldName);
                            String virtualOptionDataKey = fld.getName() + "##" + virtualFieldName;
                            if (detailEntityFlag) {
                                virtualOptionDataKey = entity.getName() + "." + virtualOptionDataKey;
                            }
                            addOptionDataOfField(refEntity, optionDataMap, virtualField, virtualOptionDataKey);
                        });
                    }
                }
            }
        }
    }

    private void addOptionDataOfField(Entity entity, Map<String, List<OptionModel>> optionDataMap, Field fld, String optionDataKey) {
        if ((fld.getType() == FieldTypes.OPTION) || (fld.getType() == FieldTypes.MULTIOPTION)) {
            List<OptionModel> omList = optionManagerService.getOptionList(entity.getName(), fld.getName());
            optionDataMap.put(optionDataKey, omList);
        } else if (fld.getType() == FieldTypes.STATUS) {
            List<OptionModel> omList = optionManagerService.getStatusList(fld.getName());
            optionDataMap.put(optionDataKey, omList);
        }else if (fld.getType() == FieldTypes.TAG) {
            List<TagModel> tmList = tagManagerService.getTagList(entity.getName(), fld.getName());
            List<OptionModel> newOmList = new ArrayList<>();
            int index = 1;
            for (TagModel tm : tmList) {
                OptionModel newOm = new OptionModel(index, tm.getValue(), tm.getDisplayOrder());
                newOmList.add(newOm);
                index += 1;
            }
            optionDataMap.put(optionDataKey, newOmList);
        } else if (fld.getType() == FieldTypes.BOOLEAN) {
//                OptionModel newOmTrue = new OptionModel(1, "是", 1);
//                OptionModel newOmFalse = new OptionModel(0, "否", 2);
//                OptionModel newOmNull = new OptionModel(-1, "未指定", 3);
//                OptionModel[] omArray = new OptionModel[] {newOmTrue, newOmFalse, newOmNull};
//                optionDataMap.put(optionDataKey, Arrays.asList(omArray));
        }
    }

    @RequestMapping("/previewLayout")
    public ResponseBean<FormQueryResult> previewLayout(@RequestParam("entity") String entityName) {
        Map<String, FieldProps> fieldPropsMap = new HashMap<>();
        Entity entity = entityManagerService.getMetadataManager().getEntity(entityName);
        entity.getFieldSet().forEach(field -> {
            FieldProps fieldProps = CommonHelper.copyFieldProps(field);
            fieldPropsMap.put(field.getName(), fieldProps);
        });

        FormQueryResult formQueryResult = new FormQueryResult(null, fieldPropsMap, null, null, null);
        return ResponseHelper.ok(formQueryResult, "success");
    }

}
