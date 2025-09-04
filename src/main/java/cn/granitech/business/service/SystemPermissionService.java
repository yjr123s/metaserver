package cn.granitech.business.service;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import javax.annotation.Resource;
import java.util.Map;
@Service
public class SystemPermissionService {
    public static final String UNIT_ALL_DATA="r99999";//查看单位全部数据权限
    public static final String SYSTEM_UNIT="Unit";//查看单位全部数据权限
    /**
     * 用于获取当前登录人信息，及检查当前登录人权限
     */
    @Resource
    private CallerContext callerContext;
    @Resource
    private CrudService crudService;
    @Resource
    private RoleService roleService;

    /**
     * 根据权限code 判断当前登录人的角色是否有相对应的权限
     * @param authorityCode
     * @return
     */
    public Boolean maximumAuthority(String authorityCode) throws JsonProcessingException {
        //自定义权限常量默认都是布尔值
        Map<String, Object> rightMapOfUser = roleService.getRightMapOfUser(callerContext.getCallerID());
        Object isAuthority= rightMapOfUser.get(authorityCode);
        if (ObjectUtils.isEmpty(isAuthority)) return false;
        if (isAuthority instanceof Boolean){
            return (Boolean) isAuthority;
        }
        return false;
    }


    /**
     * 单位权限过滤sql
     */
    public String unitPermissionsFilterSql(){
        EntityRecord entityRecord = crudService.queryOneRecord("User_details", String.format("user_id = '%s'",callerContext.getCallerId()),null,null,"unit_id");
        if (entityRecord == null) return null;
        ID unitId = entityRecord.getFieldValue("unit_id");
        return String.format("unitId = '%s'", unitId.getId());
    }



}
