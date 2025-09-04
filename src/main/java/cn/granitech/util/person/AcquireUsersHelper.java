package cn.granitech.util.person;

import cn.granitech.business.service.CrudService;
import cn.granitech.business.service.DepartmentService;
import cn.granitech.business.service.UserService;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 获取用户助手
 */
public class AcquireUsersHelper {
    private static final DepartmentService departmentService = SpringHelper.getBean(DepartmentService.class);
    private static final UserService userService = SpringHelper.getBean(UserService.class);
    private static final CrudService crudService = SpringHelper.getBean(CrudService.class);

    /**
     * 通过单位和角色 获取用户Id
     * @param unitId
     * @param roleId
     */
    public static String getUserOfRole(String unitId,String roleId){
        //通过单位获取关联部门
        String filter=String.format("unitId = '%s'", unitId);
        EntityRecord unitEntity = crudService.queryOneRecord("Unit", filter, null, null, "dept_id");
        if (unitEntity!=null){
            ID deptId = unitEntity.getFieldValue("dept_id");
            // 获取指定部门的所有子部门（包括本身）
            List<String> childrenDepartment = departmentService.getChildrenDepartment(deptId.getId());
            for (String childDepartmentId : childrenDepartment) {
                EntityRecord entityRecord = crudService.queryOneRecord("Department", String.format("departmentId = '%s'", childDepartmentId), null, null, "departmentOwnerUser");
                ID departmentOwnerUser = entityRecord.getFieldValue("departmentOwnerUser");
                if (departmentOwnerUser!=null){
                    EntityRecord userEntity = crudService.queryOneRecord("User", String.format("userId = '%s'", departmentOwnerUser.getId()), null, null, "userId","roles");
                    if (userEntity !=null){
                        ID[] roles = userEntity.getFieldValue("roles");
                        List<String> roleIds = new ArrayList<>();
                        if (roles != null) {
                            roleIds = Arrays.stream(roles)
                                    .map(ID::getId)
                                    .collect(Collectors.toList());
                        }
                        if (roleIds.contains(roleId)){
                            ID fieldValue = userEntity.getFieldValue("userId");
                            return fieldValue.getId();
                        }
                    }
                }
            }


        }
        return null;
    }

    //查询指定单位的角色 下面所有的用户
    public static List<ID> queryOccupancyUnitPersonInCharge(CrudService crudService,String roleId,String cOccupancyUnit) {

        List<Map<String, Object>> listMap = crudService.queryListBySql(queryUnitRoleUser(roleId, cOccupancyUnit));
        List<ID> idList = new ArrayList<>();
        for (Map<String, Object> map : listMap) {
            idList.add(ID.valueOf(map.get("userId")));
        }
        return idList;

    }

    /**
     * 查询指定单位角色 下的用户id
     * @param roleId
     * @param unitId
     * @return
     */
    private static String queryUnitRoleUser(String roleId,String unitId){
        return String.format("select us.userId from t_user as us\n" +
                "inner join t_user_details as details\n" +
                "on details.c_user_id= us.userId\n" +
                "and details.isdeleted=0 and details.c_unit_id='%s'\n" +//单位id
                "inner join t_reference_list_map as reference\n" +
                "on reference.entityname='User' and reference.fieldname='roles'\n" +
                "and reference.toid='%s' --角色id\n" +
                "and us.userId=reference.objectid\n" +
                "where us.isdeleted=0",unitId,roleId);
    }



}
