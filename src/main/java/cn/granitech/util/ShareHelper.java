package cn.granitech.util;


import cn.granitech.business.service.UserService;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 共享指定用户 工具类
 * 基本定义：
 * 实体拥有shareTo字段
 * shareTo为ALL表示所有人可用
 * shareTo为SELF表示创建人可用
 * shareTo为id集合（逗号隔开）表示指定人可用
 */
public class ShareHelper {


    /**
     * 分享给谁：所有人
     */
    public static final String SHARE_TO_ALL = "ALL";
    /**
     * 分享给谁：私有
     */
    public static final String SHARE_TO_SELF = "SELF";



    /**
     * 判定当前用户是否可用entityRecord
     *
     * @param entityRecord 记录
     * @return
     */
    public static boolean shareToCaller(EntityRecord entityRecord) {
        String shareTo = entityRecord.getFieldValue("shareTo");
        ID createdBy = entityRecord.getFieldValue(CommonFields.createdBy);
        return shareToCaller(shareTo,createdBy);
    }


    public static boolean shareToCaller(String shareTo,ID createdBy) {
        if (StringUtils.isBlank(shareTo)) {
            return true;
        }
        if (shareTo.equals(SHARE_TO_ALL)) {
            return true;
        }
        CallerContext callerContext = SpringHelper.getBean(CallerContext.class);
        if (shareTo.equals(SHARE_TO_SELF)) {
            return createdBy != null && createdBy.equals(callerContext.getCallerID());
        }
        UserService userService = SpringHelper.getBean(UserService.class);
        List<ID> userList = userService.getUserListByIds(shareToIdList(shareTo));
        return userList.contains(ID.valueOf(callerContext.getCallerId()));
    }


    /**
     * 获取ShareTo字段中的所有ID
     *
     * @return
     */
    public static List<String> shareToIdList(String shareTo) {
        JSONArray array = JSON.parseArray(shareTo);
        List<String> ids = array.stream().map(object -> {
            JSONObject idName = (JSONObject) object;
            return (String) idName.get("id");
        }).collect(Collectors.toList());
        return ids;
    }

}
