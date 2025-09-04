package cn.granitech.web.controller;

import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.pojo.ResponseBean;
import cn.granitech.web.pojo.vo.UserDetailVo;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/userSave")
public class UserDetailController {
    @Autowired
    private CrudService crudService;

    @GetMapping("/selectCard")
    public ResponseBean<Map<String,Object>> selectCard(String cardId) {
        //String filter = String.format("identity_card='%s'", cardId);
        String targetSql = "SELECT " +
                "    user_detailsid AS user_detailsId," +
                "    c_user_name AS user_name," +
                "    c_gender AS gender," +
                "    c_identity_card AS identity_card," +
                "    c_clothing_classification AS clothing_classification," +
                "    c_police_rank_level AS police_rank_level," +
                "    c_police_number AS police_number," +
                "    c_first_release_date AS first_release_date," +
                "    c_zhiwu AS zhiwu," +
                "    c_police_source AS police_source," +
                "    c_funds_establishment AS funds_establishment," +
                "    c_award_date AS award_date," +
                "    c_first_promotion_year AS first_promotion_year," +
                "    c_phone AS phone," +
                "    c_phone_number AS phone_number," +
                "    c_staff_sort AS staff_sort," +
                "    c_increase_date AS increase_date," +
                "    c_remark AS remark," +
                " isdeleted AS isdeleted," +
                " c_police_number AS police_number" +
                " FROM " +
                "    t_user_details where c_identity_card='%s'";
        List<Map<String,Object>> targetRecords = crudService.queryListBySql(String.format(targetSql,cardId));
        System.out.println(targetRecords+"============");
        if (ObjectUtil.isNotEmpty(targetRecords)) {
            Map<String, Object> stringObjectMap = targetRecords.get(0);
            String police_rank_level = (String)stringObjectMap.get("police_rank_level");
            System.out.println(police_rank_level+"============");
            ID police_rank_level_id = new ID(police_rank_level);
            System.out.println(police_rank_level_id);
            EntityRecord entityRecord = crudService.queryById(police_rank_level_id);
            stringObjectMap.put ("rank_name",entityRecord.getFieldValue("rank_name"));
            int isdeleted = (int)stringObjectMap.get("isdeleted");
            if (isdeleted == 1) {
                return ResponseHelper.ok(stringObjectMap, "查询此人被删除");
            }else{
                return ResponseHelper.ok(stringObjectMap, "此人已存在");
            }
        }
        return ResponseHelper.ok(null, "查无此人");
    }


    @PostMapping("/save")
    public ResponseBean<EntityRecord> save(@RequestBody UserDetailVo userDetailVo){
        if (ObjectUtil.isNotEmpty(userDetailVo.getUser_detailsId())){
            ID id =new ID(userDetailVo.getUser_detailsId());
            EntityRecord entityRecord = crudService.queryById(id);
            entityRecord.setFieldValue("isdeleted",0);
            crudService.update(entityRecord);
        }else{
            EntityRecord entityRecord = crudService.newRecord("User_details");
            entityRecord.setFieldValue("user_name", userDetailVo.getUser_name());
            entityRecord.setFieldValue("gender", userDetailVo.getGender());
            entityRecord.setFieldValue("identity_card", userDetailVo.getIdentity_card());
            entityRecord.setFieldValue("clothing_classification", userDetailVo.getClothing_classification());
            entityRecord.setFieldValue("police_rank_level", userDetailVo.getPolice_rank_level());
            entityRecord.setFieldValue("police_number", userDetailVo.getPolice_number());
            entityRecord.setFieldValue("first_release_date", userDetailVo.getFirst_release_date());
            entityRecord.setFieldValue("zhiwu", userDetailVo.getZhiwu());
            entityRecord.setFieldValue("police_source", userDetailVo.getPolice_source());
            entityRecord.setFieldValue("funds_establishment", userDetailVo.getFunds_establishment());
            entityRecord.setFieldValue("award_date", userDetailVo.getAward_date());
            entityRecord.setFieldValue("first_promotion_year", userDetailVo.getFirst_promotion_year());
            entityRecord.setFieldValue("phone", userDetailVo.getPhone());
            entityRecord.setFieldValue("phone_number", userDetailVo.getPhone_number());
            entityRecord.setFieldValue("staff_sort", userDetailVo.getStaff_sort());
            entityRecord.setFieldValue("increase_date", userDetailVo.getIncrease_date());
            entityRecord.setFieldValue("remark", userDetailVo.getRemark());
            crudService.create(entityRecord);
        }
        return ResponseHelper.ok(null, "保存成功");
    }

}
