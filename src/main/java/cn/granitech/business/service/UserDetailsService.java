package cn.granitech.business.service;

import cn.granitech.variantorm.metadata.ID;
import cn.hutool.core.collection.CollUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户信息检索业务层
 *
 * @Author Yjr
 * @Date 2025/8/12 11:57
 */
@Service
public class UserDetailsService {
    @Autowired
    private CrudService crudService;
    /**
     * 获取调出减少人员
     * @param policeType 警种
     * @return
     */
    public Map<String, Object> getDecruitDecreasePersonnel(Integer policeType,Integer pageNo,Integer pageSize) {
        if (policeType == null) {
            throw new RuntimeException("参数异常");
        }

        //基础sql
        String basisSql ="from t_clothing_personnel_transfer tcpt\n" +
                "left join t_unit tu on tu.unitid = c_from_unit_id\n" +
                "left join %s tcu on tcu.%s = tcpt.%s\n" +
                "where tcpt.c_police_type = %s\n" +
                "and tcpt.isdeleted=0 and tu.isdeleted=0 and tcu.isdeleted=0\n";


        String sql= "select tcpt.clothing_personnel_transferid as id,\n" +
                "       tcpt.c_transfer_type as transferType,\n" +
                "       tcpt.c_transfer_sub_type as transferSubType,\n" +
                "       tcpt.c_transfer_out_date as transferOutDate,\n" +
                "       tcpt.c_from_unit_id as fromUnitId,\n" +
                "       tu.c_unit_name as fromUnitName,\n" +
                "       tcu.%s as userName,\n" +
                "       tcpt.%s as userId,\n" +
                "       tcpt.c_police_type as policeType\n"+
                basisSql +
                "limit %s offset %s";

        if (policeType==1){
            //民警处理逻辑
            String countSql = "select count(*)\n" +
                    String.format(basisSql,"t_clothing_user","clothing_userid","c_personnel_id",policeType);
            Map<String, Object> countMap = crudService.queryMapBySql(countSql);
            if (CollUtil.isEmpty(countMap))return null;

            List<Map<String, Object>> data = crudService.queryListBySql(String.format(sql,
                    "c_user_name", "c_personnel_id",
                    "t_clothing_user", "clothing_userid",
                    "c_personnel_id", policeType,
                    pageSize, (pageNo - 1) * pageSize
            ));

            Map<String, Object> result = new HashMap<>();
            result.put("total", countMap.get("count")==null?0:countMap.get("count"));
            result.put("data", data);
            return result;

        }else {
            //辅警处理逻辑
            String countSql = "select count(*)\n" +
                    String.format(basisSql,"t_clothing_auxiliary","clothing_auxiliaryid","c_auxiliarypo_lice",policeType);
            Map<String, Object> countMap = crudService.queryMapBySql(countSql);
            if (CollUtil.isEmpty(countMap))return null;

            List<Map<String, Object>> data = crudService.queryListBySql(String.format(sql,
                    "c_auxiliary", "c_auxiliarypo_lice",
                    "t_clothing_auxiliary", "clothing_auxiliaryid",
                    "c_auxiliarypo_lice", policeType,
                    pageSize, (pageNo - 1) * pageSize
            ));

            Map<String, Object> result = new HashMap<>();
            result.put("total", countMap.get("total")==null?0:countMap.get("total"));
            result.put("data", data);
            return result;

        }
    }

    /**
     * 员基本信息中存在，净体尺寸中不存在的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> getBasicInformationExistMeasureNonExistent(Integer policeType, Integer pageNo, Integer pageSize) {
        if (policeType == null){
            throw new RuntimeException("参数错误");
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        if (policeType==1){
            String sql = "select tcu.clothing_userid as id,\n" +
                    "       tcu.c_user_name as userName,\n" +
                    "       tcu.c_unit_id as unitId,\n" +
                    "       tu.c_unit_name as unitName,\n" +
                    "       tud.c_gender as  gender,\n" +
                    "       tud.c_identity_card as identityCard\n" +
                    "from t_clothing_user tcu\n" +
                    "left join t_unit tu on tu.unitid = tcu.c_unit_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcu.isdeleted=0 and tu.isdeleted=0 and tud.isdeleted=0\n" +
                    "and not exists(select 1 from t_clothing_body_measurements tcb where tcb.c_personnel_id=tcu.clothing_userid and tcb.isdeleted=0)\n"+
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_user tcu\n" +
                    "left join t_unit tu on tu.unitid = tcu.c_unit_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcu.isdeleted=0 and tu.isdeleted=0 and tud.isdeleted=0\n" +
                    "and not exists(select 1 from t_clothing_body_measurements tcb where tcb.c_personnel_id=tcu.clothing_userid and tcb.isdeleted=0)\n";

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);
        }else {
            String sql = "select tca.clothing_auxiliaryid as id,\n" +
                    "       tca.c_auxiliary as userName,\n" +
                    "       tca.c_unit_id as unitId,\n" +
                    "       tu.c_unit_name as unitName,\n" +
                    "       tud.c_gender as  gender,\n" +
                    "       tud.c_identity_card as identityCard\n" +
                    "from t_clothing_auxiliary tca\n" +
                    "         left join t_unit tu on tu.unitid = tca.c_unit_id\n" +
                    "         left join t_user_details tud on tud.user_detailsid = tca.c_user_detail\n" +
                    "where tca.isdeleted=0 and tu.isdeleted=0 and tud.isdeleted=0\n" +
                    "  and not exists(select 1 from t_clothing_body_measurements tcb where tcb.c_auxiliarypo_lice=tca.clothing_auxiliaryid and tcb.isdeleted=0)\n"+
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_auxiliary tca\n" +
                    "         left join t_unit tu on tu.unitid = tca.c_unit_id\n" +
                    "         left join t_user_details tud on tud.user_detailsid = tca.c_user_detail\n" +
                    "where tca.isdeleted=0 and tu.isdeleted=0 and tud.isdeleted=0\n" +
                    "  and not exists(select 1 from t_clothing_body_measurements tcb where tcb.c_auxiliarypo_lice=tca.clothing_auxiliaryid and tcb.isdeleted=0)\n";

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);

        }
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")==null?0:countMap.get("count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 净体尺寸中存在,人员基本信息中不存在的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> getBasicInformationNonExistMeasureExistent(Integer policeType, Integer pageNo, Integer pageSize) {
        if (policeType == null){
            throw new RuntimeException("参数错误");
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        if (policeType==1){
            String sql = "select *\n" +
                    "from t_clothing_body_measurements tcbm\n" +
                    "where tcbm.isdeleted=0 and tcbm.c_auxiliarypo_lice isnull\n" +
                    "and not exists(select 1 from t_clothing_user tcu where tcu.clothing_userid=tcbm.c_personnel_id and tcu.isdeleted=0)\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_body_measurements tcbm\n" +
                    "where tcbm.isdeleted=0 and tcbm.c_auxiliarypo_lice isnull\n" +
                    "and not exists(select 1 from t_clothing_user tcu where tcu.clothing_userid=tcbm.c_personnel_id and tcu.isdeleted=0)\n";

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);
        }else {
            String sql = "select *\n" +
                    "from t_clothing_body_measurements tcbm\n" +
                    "where tcbm.isdeleted=0 and tcbm.c_personnel_id isnull\n" +
                    "  and not exists(select 1 from t_clothing_auxiliary tca where tca.clothing_auxiliaryid=tcbm.c_auxiliarypo_lice and tca.isdeleted=0)\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_body_measurements tcbm\n" +
                    "where tcbm.isdeleted=0 and tcbm.c_personnel_id isnull\n" +
                    "  and not exists(select 1 from t_clothing_auxiliary tca where tca.clothing_auxiliaryid=tcbm.c_auxiliarypo_lice and tca.isdeleted=0)\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);

        }
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")==null?0:countMap.get("count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 个人号型明细中存在,个人基本信息中不存在的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> getSizeInfoExistPersonnelNonExistent(Integer policeType, Integer pageNo, Integer pageSize) {
        if (policeType == null){
            throw new RuntimeException("参数错误");
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        if (policeType==1){
            String sql = "select tcsi.clothing_size_infoid as id,\n" +
                    "       tcsi.c_category as categoryId,\n" +
                    "       tcsc.c_category_name as categoryName,\n" +
                    "       tcsi.c_personnel_id as userId,\n" +
                    "       tcsi.createdon as createdon,\n" +
                    "       tu.userName as createName\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "left join t_user tu on tu.userId = tcsi.createdby\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tu.isdeleted=0  and tcsi.c_auxiliarypo_lice isnull\n" +
                    "and not exists(select 1 from t_clothing_user tcu where tcu.clothing_userid=tcsi.c_personnel_id and tcu.isdeleted=0)\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "left join t_user tu on tu.userId = tcsi.createdby\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tu.isdeleted=0  and tcsi.c_auxiliarypo_lice isnull\n" +
                    "and not exists(select 1 from t_clothing_user tcu where tcu.clothing_userid=tcsi.c_personnel_id and tcu.isdeleted=0)\n";

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);
        }else {
            String sql = "select tcsi.clothing_size_infoid as id,\n" +
                    "       tcsi.c_category as categoryId,\n" +
                    "       tcsc.c_category_name as categoryName,\n" +
                    "       tcsi.c_auxiliarypo_lice as userId,\n" +
                    "       tcsi.createdon as createdon,\n" +
                    "       tu.userName as createName\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "         left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "         left join t_user tu on tu.userId = tcsi.createdby\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tu.isdeleted=0  and tcsi.c_personnel_id isnull\n" +
                    "  and not exists(select 1 from t_clothing_auxiliary tcu where tcu.clothing_auxiliaryid=tcsi.c_auxiliarypo_lice and tcu.isdeleted=0)\n" +
                    "limit 10 offset 0";
            String countSql = "select count(*)\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "         left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "         left join t_user tu on tu.userId = tcsi.createdby\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tu.isdeleted=0  and tcsi.c_personnel_id isnull\n" +
                    "  and not exists(select 1 from t_clothing_auxiliary tcu where tcu.clothing_auxiliaryid=tcsi.c_auxiliarypo_lice and tcu.isdeleted=0)\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);

        }
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")==null?0:countMap.get("count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 个人号型明细中,号型分类性别和人员性别不一致的
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> getPersonnelGenderUnequalToTypeGender(Integer policeType, Integer pageNo, Integer pageSize) {
        if (policeType == null){
            throw new RuntimeException("参数错误");
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        if (policeType==1){
            String sql = "select tcsc.c_category_name as categoryName,\n" +
                    "       tcsc.c_gender_division as typeGender,\n" +
                    "       tud.c_user_name as userName,\n" +
                    "       tud.c_gender as gender,\n" +
                    "       tcsi.clothing_size_infoid as id\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "left join t_clothing_user tcu on tcu.clothing_userid = tcsi.c_personnel_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "and tcsi.c_personnel_id is not null and tcsi.c_auxiliarypo_lice is null\n" +
                    "and tcsc.c_gender_division is not null\n" +
                    "and not exists(\n" +
                    "    select 1 from t_clothing_user tcu\n" +
                    "             left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "             where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "             and tud.c_gender = tcsc.c_gender_division\n" +
                    "             and tcsi.c_personnel_id = tcu.clothing_userid\n" +
                    ")\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "left join t_clothing_user tcu on tcu.clothing_userid = tcsi.c_personnel_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "and tcsi.c_personnel_id is not null and tcsi.c_auxiliarypo_lice is null\n" +
                    "and tcsc.c_gender_division is not null\n" +
                    "and not exists(\n" +
                    "    select 1 from t_clothing_user tcu\n" +
                    "             left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "             where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "             and tud.c_gender = tcsc.c_gender_division\n" +
                    "             and tcsi.c_personnel_id = tcu.clothing_userid\n" +
                    ")\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);
        }else {
            String sql = "select tcsc.c_category_name as categoryName,\n" +
                    "       tcsc.c_gender_division as typeGender,\n" +
                    "       tud.c_user_name as userName,\n" +
                    "       tud.c_gender as gender,\n" +
                    "       tcsi.clothing_size_infoid as id\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "left join t_clothing_auxiliary tcu on tcu.clothing_auxiliaryid = tcsi.c_auxiliarypo_lice\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "  and tcsi.c_auxiliarypo_lice is not null and tcsi.c_personnel_id is null\n" +
                    "  and tcsc.c_gender_division is not null\n" +
                    "  and not exists(\n" +
                    "    select 1 from t_clothing_auxiliary tcu\n" +
                    "    left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "    where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "      and tud.c_gender = tcsc.c_gender_division\n" +
                    "      and tcsi.c_auxiliarypo_lice = tcu.clothing_auxiliaryid\n" +
                    ")\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_size_info tcsi\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid = tcsi.c_category\n" +
                    "left join t_clothing_auxiliary tcu on tcu.clothing_auxiliaryid = tcsi.c_auxiliarypo_lice\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcsi.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "  and tcsi.c_auxiliarypo_lice is not null and tcsi.c_personnel_id is null\n" +
                    "  and tcsc.c_gender_division is not null\n" +
                    "  and not exists(\n" +
                    "    select 1 from t_clothing_auxiliary tcu\n" +
                    "    left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "    where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "      and tud.c_gender = tcsc.c_gender_division\n" +
                    "      and tcsi.c_auxiliarypo_lice = tcu.clothing_auxiliaryid\n" +
                    ")\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);

        }
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")==null?0:countMap.get("count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 末次发放中,品种性别与人员性别不对应的记录进行删除处理
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> getLastDistributionPersonnelGenderUnequalToTypeGender(Integer policeType, Integer pageNo, Integer pageSize) {
        if (policeType == null){
            throw new RuntimeException("参数错误");
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        if (policeType==1){
            String sql = "select tccd.c_directory_name as directoryName,\n" +
                    "       tcsc.c_gender_division as typeGender,\n" +
                    "       tud.c_user_name as userName,\n" +
                    "       tud.c_gender as gender,\n" +
                    "       tcld.clothing_last_distributionid as id\n" +
                    "from t_clothing_last_distribution tcld\n" +
                    "left join t_clothing_category_directory tccd on tccd.clothing_category_directoryid = tcld.c_category_id\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid=tccd.c_category_type_id\n" +
                    "left join t_clothing_user tcu on tcu.clothing_userid = tcld.c_personnel_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcld.isdeleted=0 and tccd.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "and tcld.c_personnel_id is not null and tcld.c_auxiliarypo_lice is null\n" +
                    "and tcsc.c_gender_division is not null\n" +
                    "and not exists(\n" +
                    "    select 1 from t_clothing_user tcu\n" +
                    "             left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "    where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "      and tud.c_gender = tcsc.c_gender_division\n" +
                    "      and tcld.c_personnel_id = tcu.clothing_userid\n" +
                    ")\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_last_distribution tcld\n" +
                    "left join t_clothing_category_directory tccd on tccd.clothing_category_directoryid = tcld.c_category_id\n" +
                    "left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid=tccd.c_category_type_id\n" +
                    "left join t_clothing_user tcu on tcu.clothing_userid = tcld.c_personnel_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcld.isdeleted=0 and tccd.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "and tcld.c_personnel_id is not null and tcld.c_auxiliarypo_lice is null\n" +
                    "and tcsc.c_gender_division is not null\n" +
                    "and not exists(\n" +
                    "    select 1 from t_clothing_user tcu\n" +
                    "             left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "    where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "      and tud.c_gender = tcsc.c_gender_division\n" +
                    "      and tcld.c_personnel_id = tcu.clothing_userid\n" +
                    ")\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);
        }else {
            String sql = "select tccd.c_directory_name as directoryName,\n" +
                    "       tcsc.c_gender_division as typeGender,\n" +
                    "       tud.c_user_name as userName,\n" +
                    "       tud.c_gender as gender,\n" +
                    "       tcld.clothing_last_distributionid as id\n" +
                    "from t_clothing_last_distribution tcld\n" +
                    "         left join t_clothing_category_directory tccd on tccd.clothing_category_directoryid = tcld.c_category_id\n" +
                    "         left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid=tccd.c_category_type_id\n" +
                    "         left join t_clothing_auxiliary tcu on tcu.clothing_auxiliaryid = tcld.c_auxiliarypo_lice\n" +
                    "         left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcld.isdeleted=0 and tccd.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "  and tcld.c_auxiliarypo_lice is not null and tcld.c_personnel_id is null\n" +
                    "  and tcsc.c_gender_division is not null\n" +
                    "  and not exists(\n" +
                    "    select 1 from t_clothing_auxiliary tcu\n" +
                    "                      left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "    where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "      and tud.c_gender = tcsc.c_gender_division\n" +
                    "      and tcld.c_auxiliarypo_lice = tcu.clothing_auxiliaryid\n" +
                    ")\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_last_distribution tcld\n" +
                    "         left join t_clothing_category_directory tccd on tccd.clothing_category_directoryid = tcld.c_category_id\n" +
                    "         left join t_clothing_size_category tcsc on tcsc.clothing_size_categoryid=tccd.c_category_type_id\n" +
                    "         left join t_clothing_auxiliary tcu on tcu.clothing_auxiliaryid = tcld.c_auxiliarypo_lice\n" +
                    "         left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcld.isdeleted=0 and tccd.isdeleted=0 and tcsc.isdeleted=0 and tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "  and tcld.c_auxiliarypo_lice is not null and tcld.c_personnel_id is null\n" +
                    "  and tcsc.c_gender_division is not null\n" +
                    "  and not exists(\n" +
                    "    select 1 from t_clothing_auxiliary tcu\n" +
                    "                      left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "    where tcu.isdeleted=0 and tud.isdeleted=0\n" +
                    "      and tud.c_gender = tcsc.c_gender_division\n" +
                    "      and tcld.c_auxiliarypo_lice = tcu.clothing_auxiliaryid\n" +
                    ")\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);

        }
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")==null?0:countMap.get("count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 汇总单位目录中各个单位的下级单位个数
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> subordinateUnitStatistics( Integer pageNo, Integer pageSize) {
        if (pageNo==null && pageSize==null){
            throw new RuntimeException("参数错误");
        }

        String sql = "select\n" +
                "    parent.unitid as parent_id,  \n" +
                "    parent.c_unit_name as parent_name,  \n" +
                "    count(tu.unitid) as child_count  \n" +
                "from t_unit tu  \n" +
                "\n" +
                "         inner join t_unit parent\n" +
                "                    on tu.c_parent_id = parent.unitid  \n" +
                "where\n" +
                "    tu.isdeleted = 0  \n" +
                "  and tu.c_parent_id is not null  \n" +
                "  and parent.isdeleted = 0  \n" +
                "group by\n" +
                "    parent.unitid,  \n" +
                "    parent.c_unit_name  \n" +
                "order by child_count\n"+
                "limit %s offset %s";

        String countSql ="select count(*) as total_count\n" +
                "from (\n" +
                "         -- 这里复用分页查询的核心逻辑（去掉排序和分页）\n" +
                "         select 1  -- 不需要具体字段，只需要统计分组数量\n" +
                "         from t_unit tu\n" +
                "                  inner join t_unit parent on tu.c_parent_id = parent.unitid\n" +
                "         where\n" +
                "             tu.isdeleted = 0\n" +
                "           and tu.c_parent_id is not null\n" +
                "           and parent.isdeleted = 0\n" +
                "         group by\n" +
                "             parent.unitid,\n" +
                "             parent.c_unit_name\n" +
                "     ) as temp";
        List<Map<String, Object>> data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
        Map<String, Object> countMap = crudService.queryMapBySql(countSql);
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("total_count")==null?0:countMap.get("total_count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 存在于中间级单位的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Map<String, Object> getMiddleLevelUnitPersonnel(Integer policeType, Integer pageNo, Integer pageSize) {
        if (policeType == null){
            throw new RuntimeException("参数错误");
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> countMap = new HashMap<>();
        if (policeType==1){
            String sql = "select tcu.clothing_userid as id,\n" +
                    "       tud.c_user_name as userName,\n" +
                    "       tud.c_gender as gender,\n" +
                    "       tud.c_identity_card as identityCard,\n" +
                    "       tu.unitid as unitId,\n" +
                    "       tu.c_unit_name as unitName,\n" +
                    "       tu.c_is_main_unit as isMainUnit\n" +
                    "from t_clothing_user tcu\n" +
                    "left join t_unit tu on tu.unitid = tcu.c_unit_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcu.isdeleted = 0 and tu.isdeleted = 0\n" +
                    "and tu.c_is_main_unit = 1\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_user tcu\n" +
                    "left join t_unit tu on tu.unitid = tcu.c_unit_id\n" +
                    "left join t_user_details tud on tud.user_detailsid = tcu.c_user_detail\n" +
                    "where tcu.isdeleted = 0 and tu.isdeleted = 0\n" +
                    "and tu.c_is_main_unit = 1\n" ;

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);
        }else {
            String sql = "select tca.clothing_auxiliaryid as id,\n" +
                    "       tud.c_user_name as userName,\n" +
                    "       tud.c_gender as gender,\n" +
                    "       tud.c_identity_card as identityCard,\n" +
                    "       tu.unitid as unitId,\n" +
                    "       tu.c_unit_name as unitName,\n" +
                    "       tu.c_is_main_unit as isMainUnit\n" +
                    "from t_clothing_auxiliary tca\n" +
                    "         left join t_unit tu on tu.unitid = tca.c_unit_id\n" +
                    "         left join t_user_details tud on tud.user_detailsid = tca.c_user_detail\n" +
                    "where tca.isdeleted = 0 and tu.isdeleted = 0\n" +
                    "  and tu.c_is_main_unit = 1\n" +
                    "limit %s offset %s";
            String countSql = "select count(*)\n" +
                    "from t_clothing_auxiliary tca\n" +
                    "         left join t_unit tu on tu.unitid = tca.c_unit_id\n" +
                    "         left join t_user_details tud on tud.user_detailsid = tca.c_user_detail\n" +
                    "where tca.isdeleted = 0 and tu.isdeleted = 0\n" +
                    "  and tu.c_is_main_unit = 1\n";

            data = crudService.queryListBySql(String.format(sql, pageSize, (pageNo - 1) * pageSize));
            countMap = crudService.queryMapBySql(countSql);

        }
        if (CollUtil.isEmpty(countMap)){
            return null;
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", countMap.get("count")==null?0:countMap.get("count"));
        resultMap.put("data", data);
        return resultMap;
    }

    /**
     * 删除数据
     * @param ids
     * @return
     */
    @Transactional
    public Map<String, Object> deleteById(List<String> ids) {
        if (CollUtil.isEmpty(ids)){
            throw new RuntimeException("参数错误");
        }

        for (String id : ids) {
            crudService.delete(new ID( id));
        }
        return null;
    }
}
