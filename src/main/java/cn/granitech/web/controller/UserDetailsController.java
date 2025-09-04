package cn.granitech.web.controller;

import cn.granitech.business.service.UserDetailsService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户信息检索控制器
 *
 * @Author Yjr
 * @Date 2025/8/12 11:53
 */
@RequestMapping("/userDetails")
@RestController
public class UserDetailsController {
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * 获取调出减少人员
     * @return
     */
    @GetMapping("/decruitDecreasePersonnel")
    public ResponseBean<Map<String, Object>> getDecruitDecreasePersonnel(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getDecruitDecreasePersonnel(policeType,pageNo,pageSize));
    }

    /**
     * 人员基本信息中存在，净体尺寸中不存在的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getBasicInformationExistMeasureNonExistent")
    public ResponseBean<Map<String, Object>> getBasicInformationExistMeasureNonExistent(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getBasicInformationExistMeasureNonExistent(policeType,pageNo,pageSize));
    }

    /**
     * 净体尺寸中存在,人员基本信息中不存在的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getBasicInformationNonExistMeasureExistent")
    public ResponseBean<Map<String, Object>> getBasicInformationNonExistMeasureExistent(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getBasicInformationNonExistMeasureExistent(policeType,pageNo,pageSize));
    }

    /**
     * 个人号型明细中存在,个人基本信息中不存在的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getSizeInfoExistPersonnelNonExistent")
    public ResponseBean<Map<String, Object>> getSizeInfoExistPersonnelNonExistent(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getSizeInfoExistPersonnelNonExistent(policeType,pageNo,pageSize));
    }

    /**
     * 个人号型明细中,号型分类性别和人员性别不一致的
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getPersonnelGenderUnequalToTypeGender")
    public ResponseBean<Map<String, Object>> getPersonnelGenderUnequalToTypeGender(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getPersonnelGenderUnequalToTypeGender(policeType,pageNo,pageSize));
    }

    /**
     * 末次发放中,品种性别与人员性别不对应的记录进行删除处理
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getLastDistributionPersonnelGenderUnequalToTypeGender")
    public ResponseBean<Map<String, Object>> getLastDistributionPersonnelGenderUnequalToTypeGender(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getLastDistributionPersonnelGenderUnequalToTypeGender(policeType,pageNo,pageSize));
    }

    /**
     * 存在于中间级单位的人员
     * @param policeType
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/getMiddleLevelUnitPersonnel")
    public ResponseBean<Map<String, Object>> getMiddleLevelUnitPersonnel(Integer policeType,Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.getMiddleLevelUnitPersonnel(policeType,pageNo,pageSize));
    }

    /**
     * 汇总单位目录中各个单位的下级单位个数
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/subordinateUnitStatistics")
    public ResponseBean<Map<String, Object>> subordinateUnitStatistics(Integer pageNo,Integer pageSize){
        return ResponseHelper.ok(userDetailsService.subordinateUnitStatistics(pageNo,pageSize));
    }

    /**
     * 删除数据
     * @param ids 删除数据id集合
     * @return
     */
    @DeleteMapping("/deleteById")
    public ResponseBean<Map<String, Object>> deleteById(@RequestBody List< String> ids){
        return ResponseHelper.ok(userDetailsService.deleteById(ids));
    }
}
