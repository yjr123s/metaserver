package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.PersonalapplyService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/personalapply")
@Service
public class PersonalapplyController {

    @Autowired
    PersonalapplyService personalapplyService;
    @Autowired
    CrudService crudService;

    /**
     * 申报状况查询
     * @return
     */
    @RequestMapping(value = "/queryPersonalapplyList", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryPersonalapplyList(@RequestParam(name="unitId") String unitId,@RequestParam(name="batchId") String batchId,@RequestParam(name="pageNo") Integer pageNo,@RequestParam(name="pageSize") Integer pageSize){
//        Map<String, Object> map = personalapplyService .queryPersonalapplyList(pageNo,pageSize);
        Map<String, Object> map = personalapplyService .getApplyStatusList(unitId, batchId, pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 申购填报列表查询
     * @return
     */
    @RequestMapping(value = "/queryPersonalDetails", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryPersonalDetails(@RequestParam(name = "batchId") String batchId,@RequestParam(name = "unitId") String unitId,@RequestParam(name = "pageNo") Integer pageNo,@RequestParam(name = "pageSize") Integer pageSize){
        Map<String, Object> map = personalapplyService.queryPersonalDetails(batchId,unitId,pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 发放人员查看发放明细查询
     * @param clothing_userid
     * @return
     */
    @RequestMapping(value = "/queryDistributionDetails", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryDistributionDetails(@RequestParam("clothing_userid") String clothing_userid){
        List<Map<String, Object>> map = personalapplyService.queryDistributionDetails(clothing_userid);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 未填报人员查询
     * @param status_info
     * @return
     */
    @RequestMapping(value = "/queryStatusinfo", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryStatusinfo(@RequestParam("unitId") String unitId,@RequestParam("batchId") String batchId,@RequestParam("status_info") String status_info,@RequestParam("pageNo") Integer pageNo,@RequestParam("pageSize") Integer pageSize){
        Map<String, Object> map = personalapplyService.queryStatusinfo(unitId,batchId,status_info,pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 单位列表查询
     * @return
     */
    @RequestMapping(value = "/queryTreeList", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryTreeList(){
        List<Map<String, Object>> map = personalapplyService.queryTreeList();
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 根据选中单位过滤数据
     * @param unitId
     * @return
     */
    @RequestMapping(value = "/getFilteredData", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> getFilteredData(@RequestParam("unitId") String unitId,@RequestParam("pageNo") Integer pageNo,@RequestParam("pageSize") Integer pageSize){
        Map<String, Object> map = personalapplyService.getFilteredData(unitId,pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 批次列表查询
     * @return
     */
    @RequestMapping(value = "/getPlanBatch", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> getPlanBatch(){
        List<Map<String, Object>> map = personalapplyService.getPlanBatch();
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 用于获取指定单位的数据
     * @param unitId
     * @return
     */
    @RequestMapping(value = "/queryPersonalapplyListByUnitId", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryPersonalapplyListByUnitId(@RequestParam("unitId") String unitId, @RequestParam("pageNo") Integer pageNo,@RequestParam("pageSize") Integer pageSize){
        Map<String, Object> map = personalapplyService.queryPersonalapplyListByUnitId(unitId,pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 单位id查询民警申购填报
     * @param unitId
     * @return
     */
   /* @RequestMapping(value = "/queryPersonalDetailsBuUnitId", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryPersonalDetailsBuUnitId(@RequestParam("unitId") String unitId,@RequestParam(name = "pageNo") Integer pageNo,@RequestParam(name = "pageSize") Integer pageSize){
        Map<String, Object> map = personalapplyService.queryPersonalDetailsBuUnitId(unitId,pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }*/

    /**
     * 检验人员填报金额查询
     * @return
     */
    @RequestMapping(value = "/queryPersonalFunds", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> queryPersonalFunds(@RequestParam("unitId") String unitId,@RequestParam("batchId") String batchId,@RequestParam("pageNo") Integer pageNo,@RequestParam("pageSize") Integer pageSize){
        Map<String, Object> map = personalapplyService.queryPersonalFunds(unitId, batchId, pageNo,pageSize);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 单位id过滤检验人员填报金额数据
     * @param unitid
     * @return
     */
    @RequestMapping(value = "/queryPersonalFundsByUnitid", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryPersonalFundsByUnitid(@RequestParam("unitid") String unitid){
        List<Map<String, Object>> map = personalapplyService.queryPersonalFundsByUnitid(unitid);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 批次id过滤检验人员填报金额数据
     * @param batchid
     * @return
     */
    @RequestMapping(value = "/queryPersonalFundsByBatchid", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryPersonalFundsByBatchid(@RequestParam("batchid") String batchid){
        List<Map<String, Object>> map = personalapplyService.queryPersonalFundsByBatchid(batchid);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 批次id过滤未填报人员数据
     * @param batchid
     * @return
     */
    @RequestMapping(value = "/queryStatusinfoByBatchid", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryStatusinfoByBatchid(@RequestParam("batchid") String batchid){
        List<Map<String, Object>> map = personalapplyService.queryStatusinfoByBatchid(batchid);
        return ResponseHelper.ok(map,"success");
    }

    /**
     * 批次id过滤申报状况数据
     * @param batchid
     * @return
     */
    @RequestMapping(value = "/queryPersonalapplyListByBatchid", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryPersonalapplyListByBatchid(@RequestParam("batchid") String batchid){
        List<Map<String, Object>> map = personalapplyService.queryPersonalapplyListByBatchid(batchid);
        return ResponseHelper.ok(map,"success");
    }


   /* @RequestMapping(value = "/queryPersonalDetailsByBatchId", method = RequestMethod.POST)
    public ResponseBean<List<Map<String, Object>>> queryPersonalDetailsByBatchId(@RequestParam("batchid") String batchid){
        List<Map<String, Object>> map = personalapplyService.queryPersonalDetailsByBatchId(batchid);
        return ResponseHelper.ok(map,"success");
    }*/

    /**
     * 未按申报修改号型功能
     * @param pageNo 页码
     * @param pageSize 每页数量
     * @return
     */
    @GetMapping("/failureToDeclareInformation")
    public ResponseBean<Map<String, Object>> failureToDeclareInformation(Integer pageNo ,Integer pageSize){
        String sql = "select tcdd.clothing_distribution_detailsid as id,\n" +
                "       tccd.c_category_type_id               as categoryTypeId,\n" +
                "       tccd.c_directory_name                as categoryName,\n" +
                "       tcdd.c_category_info_down_id         as categoryInfoDownId,\n" +
                "       tcdd.c_category_info_up_id           as categoryInfoUpId,\n" +
                "       tcdd.c_personal_id                   as personalId,\n" +
                "       tcdd.c_auxiliarypo_lice              as auxiliarypoLice\n" +
                "from t_clothing_distribution_details tcdd\n" +
                "left join t_clothing_category_directory tccd on tccd.clothing_category_directoryid = tcdd.c_category_id\n" +
                "where tcdd.isdeleted = 0 and tccd.isdeleted = 0\n" +
                "  and (c_category_info_up_id is not null or c_category_info_down_id is not null)";
        List<Map<String, Object>> mapList = crudService.queryListBySql(sql);

        if (CollUtil.isEmpty(mapList)) return null;
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> map : mapList) {
            if (CollUtil.isEmpty( map)) continue;

            if (map.get("personalId")== null && map.get("auxiliarypoLice")== null) continue;
            Object userId = null;
            Integer policeType = null;
            if (map.get("personalId")!= null){
                 userId = map.get("personalId");
                 policeType = 1;
            }else {
                 userId = map.get("auxiliarypoLice");
                 policeType = 2;
            }

            if (map.get("categoryTypeId")== null) continue;

            String sizeCategoryId = map.get("categoryTypeId").toString();

            //获取型号分类详细数据sql
            String sizeInfoSql = "select tcsi.c_category_info_id as oldCategoryInfoId,\n" +
                    "       tcsci.c_category_details as oldCategoryDetails,\n" +
                    "       tcu.%s as name\n"+
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category_info tcsci on tcsi.c_category_info_id = tcsci.clothing_size_category_infoid\n" +
                    "left join %s tcu on tcsi.%s = tcu.%s\n"+
                    "where tcsi.isdeleted = 0 and tcsci.isdeleted = 0\n" +
                    "  and tcsi.%s = '%s'\n" +
                    "  and tcsi.c_category = '%s'\n" +
                    "  and tcsi.c_category_info_id != '%s'";

            //获取号型列表sql
            String sizeSql = "select clothing_size_category_infoid as sizeId,\n" +
                    "       c_category_details            as sizeName\n" +
                    "from t_clothing_size_category_info\n" +
                    "where mdclothing_size_categoryid = '%s'\n" +
                    "  and isdeleted = 0\n" +
                    "order by c_category_details";

            if (map.get("categoryInfoDownId")!=null && map.get("categoryInfoUpId")!=null){
                //获取上下装号型id
                String categoryInfoDownId = map.get("categoryInfoDownId").toString();
                String categoryInfoUpId = map.get("categoryInfoUpId").toString();

                //获取子类的型号分类id
                String sizeCategorySql = "select c_bottom_size_category as bottomSizeCategoryId,\n" +
                        "       c_top_size_category as topSizeCategoryId\n" +
                        "from t_clothing_size_category\n" +
                        "where isdeleted = 0\n" +
                        "and c_top_bottom_numbering = 1\n" +
                        "and c_top_size_category is not null and c_bottom_size_category is not null\n" +
                        "and clothing_size_categoryid = '%s'";
                if (map.get("categoryTypeId")==null) continue;
                Map<String, Object> sizeCategoryMap = crudService.queryMapBySql(String.format(sizeCategorySql, sizeCategoryId));
                if (CollUtil.isEmpty(sizeCategoryMap)) continue;
                String bottomSizeCategoryId = sizeCategoryMap.get("bottomSizeCategoryId").toString();
                String topSizeCategoryId = sizeCategoryMap.get("topSizeCategoryId").toString();

                //获取型号分类详细数据
                Map<String, Object> bottomSizeInfoMap = null;
                Map<String, Object> topSizeInfoMap = null;
                if (policeType==1) {
                    bottomSizeInfoMap = crudService.queryMapBySql(String.format(sizeInfoSql,
                            "c_user_name","t_clothing_user",
                            "c_personnel_id","clothing_userid",
                            "c_personnel_id",userId,
                            bottomSizeCategoryId,categoryInfoDownId));
                    topSizeInfoMap = crudService.queryMapBySql(String.format(sizeInfoSql,
                            "c_user_name","t_clothing_user",
                            "c_personnel_id","clothing_userid",
                            "c_personnel_id",userId,
                            topSizeCategoryId,categoryInfoUpId));
                }else {
                    bottomSizeInfoMap = crudService.queryMapBySql(String.format(sizeInfoSql,
                            "c_auxiliary","t_clothing_auxiliary",
                            "c_auxiliarypo_lice","clothing_auxiliaryid",
                            "c_auxiliarypo_lice", userId.toString(),
                            bottomSizeCategoryId,categoryInfoDownId));
                    topSizeInfoMap = crudService.queryMapBySql(String.format(sizeInfoSql,
                            "c_auxiliary","t_clothing_auxiliary",
                            "c_auxiliarypo_lice","clothing_auxiliaryid",
                            "c_auxiliarypo_lice", userId.toString(),
                            topSizeCategoryId,categoryInfoUpId));
                }

                //获取号型列表
                List<Map<String, Object>> categoryInfoDownSizeList = crudService.queryListBySql(String.format(sizeSql, categoryInfoDownId));
                List<Map<String, Object>> categoryInfoUpSizeList = crudService.queryListBySql(String.format(sizeSql, categoryInfoUpId));

                //封装数据返回
                EntityRecord entityRecordUp = crudService.queryById(new ID(map.get("categoryInfoUpId").toString()), "category_details");
                EntityRecord entityRecordDown = crudService.queryById(new ID(map.get("categoryInfoDownId").toString()), "category_details");
                if (CollUtil.isEmpty(topSizeInfoMap) && CollUtil.isEmpty(bottomSizeInfoMap)) continue;
                if (CollUtil.isNotEmpty(topSizeInfoMap)) {
                    map.put("oldCategoryInfoUpId", topSizeInfoMap.get("oldCategoryInfoId"));
                    map.put("oldCategoryInfoUpName", topSizeInfoMap.get("oldCategoryDetails"));
                    map.put("name", topSizeInfoMap.get("name"));
                }
                if (CollUtil.isNotEmpty(bottomSizeInfoMap)) {
                    map.put("oldCategoryInfoDownId", bottomSizeInfoMap.get("oldCategoryInfoId"));
                    map.put("oldCategoryInfoDownName", bottomSizeInfoMap.get("oldCategoryDetails"));
                }
                map.put("categoryInfoUpName", entityRecordUp.getFieldValue("category_details"));
                map.put("categoryInfoUpSizeList", categoryInfoUpSizeList);
                map.put("categoryInfoDownName", entityRecordDown.getFieldValue("category_details"));
                map.put("categoryInfoDownSizeList", categoryInfoDownSizeList);
                resultList.add( map);

            }else {
                String categoryInfoId = map.get("categoryInfoDownId") == null ? map.get("categoryInfoUpId").toString() : map.get("categoryInfoDownId").toString();
                Map<String, Object> sizeInfoMap = null;
                if (policeType==1) {
                    sizeInfoMap = crudService.queryMapBySql(String.format(sizeInfoSql,
                            "c_user_name","t_clothing_user",
                            "c_personnel_id","clothing_userid",
                            "c_personnel_id",userId,
                            sizeCategoryId,categoryInfoId));
                }else {
                    sizeInfoMap = crudService.queryMapBySql(String.format(sizeInfoSql,
                            "c_auxiliary","t_clothing_auxiliary",
                            "c_auxiliarypo_lice","clothing_auxiliaryid",
                            "c_auxiliarypo_lice", userId.toString(),
                            sizeCategoryId,categoryInfoId));
                }
                if (CollUtil.isEmpty(sizeInfoMap) || (sizeInfoMap.get("oldCategoryInfoId")==null && sizeInfoMap.get("oldCategoryDetails")==null)) continue;

                //获取号型值列表
                List<Map<String, Object>> sizeList = crudService.queryListBySql(String.format(sizeSql, sizeCategoryId));

                EntityRecord entityRecord = crudService.queryById(new ID(categoryInfoId), "category_details");
                map.put("oldCategoryInfoUpId", sizeInfoMap.get("oldCategoryInfoId"));
                map.put("oldCategoryInfoUpName", sizeInfoMap.get("oldCategoryDetails"));
                map.put("oldCategoryInfoDownId", null);
                map.put("oldCategoryInfoDownName", null);
                map.put("categoryInfoUpName", entityRecord.getFieldValue("category_details"));
                map.put("categoryInfoUpSizeList", sizeList);
                map.put("categoryInfoDownName", null);
                map.put("categoryInfoDownSizeList", null);
                map.put("name", sizeInfoMap.get("name"));
                resultList.add( map);

            }
        }
        //根据分页数据获取截取集合的开始索引和结束索引
        int startIndex = (pageNo - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, resultList.size());
        //截取resultList
        if (CollUtil.isNotEmpty(resultList)) {
            Map<String, Object> returnMap = new HashMap<>();
            Integer total = resultList.size();
            returnMap.put("total", total);
            resultList = resultList.subList(startIndex, endIndex);
            returnMap.put("data", resultList);
            return ResponseHelper.ok(returnMap);
        }

        return ResponseHelper.ok();
    }

    /**
     * 修改号型
     * @param id 被装发放明细表id
     * @param upSizeId 上装号型id
     * @param downSizeId 下装号型id
     * @return
     */
    @PutMapping("/updateSize")
    public ResponseBean updateSize(String id ,String upSizeId,String downSizeId){
        if (StrUtil.isBlank( id) || (StrUtil.isBlank(upSizeId) && StrUtil.isBlank(downSizeId))){
            throw new RuntimeException("参数异常");
        }
        EntityRecord entityRecord = crudService.newRecord("Clothing_distribution_details");
        if (StrUtil.isNotBlank(upSizeId)) entityRecord.setFieldValue("category_info_up_id", upSizeId);
        if (StrUtil.isNotBlank(downSizeId)) entityRecord.setFieldValue("category_info_down_id", downSizeId);

        crudService.saveOrUpdateRecord(new ID(id), entityRecord);

        return ResponseHelper.ok();
    }


}
