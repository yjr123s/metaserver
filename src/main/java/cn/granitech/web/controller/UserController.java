package cn.granitech.web.controller;

import cn.granitech.aop.annotation.SystemRight;
import cn.granitech.business.query.SqlInjectionHelper;
import cn.granitech.business.service.*;
import cn.granitech.exception.ServiceException;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.interceptor.SessionIPChecker;
import cn.granitech.util.*;
import cn.granitech.util.person.SimpleCryptoUtils;
import cn.granitech.variantorm.constant.CommonFields;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.*;
import cn.granitech.web.constant.SessionNames;
import cn.granitech.web.enumration.EntityRightEnum;
import cn.granitech.web.enumration.MessageEnum;
import cn.granitech.web.enumration.RedisKeyEnum;
import cn.granitech.web.enumration.SystemRightEnum;
import cn.granitech.web.pojo.*;
import cn.granitech.web.pojo.application.SystemSetting;
import cn.granitech.web.pojo.application.WechatMiniAppSetting;
import cn.granitech.web.pojo.vo.UserInfoVO;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.gif.AnimatedGifEncoder;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.ServletUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentInfo;
import cn.hutool.http.useragent.UserAgentUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.nutz.lang.random.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/25 13:40
 * @Version: 1.0
 */

@RestController
@RequestMapping("/user")
public class UserController {

    private final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    CrudService crudService;

    @Autowired
    UserService userService;

    @Resource
    RoleService roleService;

    @Resource
    CallerContext callerContext;

    @Resource
    SystemSetting systemSetting;

    @Resource
    SystemService systemService;

    @Resource
    PersistenceManager pm;

    @Resource
    RedisUtil redisUtil;

    @Resource
    NotificationService notificationService;

    /**
     * 获取当前登录用户
     * @param wechatCode 微信小程序code
     * @param request
     * @return
     */
    @RequestMapping("/getLoginUser")
    public ResponseBean<Map<String, Object>> getLoginUser(@RequestParam(required = false,value = "wechatCode") String wechatCode,HttpServletRequest request) {




        String loginUserId = (String) request.getSession().getAttribute(SessionNames.LoginUserId);

        if (StrUtil.isBlank(loginUserId)) {
            if (StringUtils.isBlank(wechatCode)) {
                return ResponseHelper.ok(null);
            }
            WechatMiniAppSetting wechatMiniApp = systemSetting.getWechatMiniAppSetting();
            if(wechatMiniApp == null || !wechatMiniApp.getOpenStatus()){
                return ResponseHelper.ok(null);
            }
            //请求参数包含微信小程序传来的code时。根据code获取用户openId,执行小程序自动登录相关逻辑
            String openid = WechatHelper.jscode2session(wechatCode,wechatMiniApp.getAppId() , wechatMiniApp.getAppSecret());
            if (openid == null) {
                return ResponseHelper.ok(null);
            }
            request.getSession().setAttribute(SessionNames.WechatOpenId, openid);
            EntityRecord user = userService.queryUserByOpenId(openid);
            if (user == null) {
                return ResponseHelper.ok(null);
            }
            loginUserId = user.id().getId();
            userService.handleUserSession(request,loginUserId);
        }

        callerContext.setCallerId(loginUserId);
        Map<String, Object> result = new HashMap<>();
        EntityRecord user = userService.getUserById(ID.valueOf(loginUserId));
        result.put(UserService.USER_ID, user.getFieldValue(UserService.USER_ID));
        result.put(UserService.USER_NAME, user.getFieldValue(UserService.USER_NAME));
        result.put(UserService.LOGIN_NAME, user.getFieldValue(UserService.LOGIN_NAME));
        result.put(UserService.DEPARTMENT_ID, user.getFieldValue(UserService.DEPARTMENT_ID));
        result.put(UserService.DEPARTMENT_NAME, userService.getDepartmentNameOfUser(user.getFieldValue(UserService.USER_ID)));
        result.put(UserService.JOB_TITLE, user.getFieldValue(UserService.JOB_TITLE));
        result.put(UserService.OWNER_TEAM, user.getFieldValue(UserService.OWNER_TEAM));
        result.put(UserService.EMAIL, user.getFieldValue(UserService.EMAIL));
        result.put(UserService.MOBILE_PHONE, user.getFieldValue(UserService.MOBILE_PHONE));
        return ResponseHelper.ok(result);
    }


    /**
     * 获取用户角色
     *
     * @return
     */
    @RequestMapping("/getUserRole")
    public ResponseBean<List<Map<String, Object>>> getUserRole(@RequestParam(value = "userId") ID userId) {
        return ResponseHelper.ok(userService.getUserRole(userId));
    }

    /**
     * 获取团队、角色成员列表信息
     *
     * @param id
     * @return
     */
    @RequestMapping("/teamOrRoleUsers")
    public ResponseBean<List<UserInfoVO>> teamOrRoleUsers(@RequestParam(value = "id") ID id) {
        return ResponseHelper.ok(userService.teamOrRoleUsers(id));
    }

    /**
     * 给团队批量添加用户
     *
     * @param referenceList
     * @return
     */
    @RequestMapping("/addUsersOfTeam")
    public ResponseBean<Void> addUsersOfTeam(@RequestBody ReferenceList referenceList) {
        userService.addUsersOfTeam(referenceList);
        return ResponseHelper.ok();
    }

    /**
     * 给用户批量添加角色
     *
     * @param referenceList
     * @return
     */
    @RequestMapping("/addRolesOfUser")
    public ResponseBean<Void> addRolesOfUser(@RequestBody ReferenceList referenceList) {
        userService.addRolesOfUser(referenceList);
        return ResponseHelper.ok();
    }

    /**
     * 给角色批量添加用户
     *
     * @param referenceList
     * @return
     */
    @RequestMapping("/addUsersOfRole")
    public ResponseBean<Void> addUsersOfRole(@RequestBody ReferenceList referenceList) {
        userService.addUsersOfRole(referenceList);
        return ResponseHelper.ok();
    }

    /**
     * 删除团队或角色成员
     *
     * @return
     */
    @RequestMapping("/delTeamOrRoleUsersUser")
    public ResponseBean delTeamOrRoleUsersUser(@RequestParam(value = "id") ID id, @RequestParam(value = "userId") ID userId) {
        userService.delTeamOrRoleUser(id, userId);
        return ResponseHelper.ok();
    }

    @GetMapping(value = "/getPublicKey")
    public ResponseBean<Map<String, String>> getLoginPublicKey() {
        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("publicKey", RsaHelper.PUBLIC_KEY);
        String randomId = UUID.randomUUID().toString();
        redisUtil.set(RedisKeyEnum.TMP_CACHE.getKey(randomId), randomId, 60L);
        resultMap.put("loginToken", randomId);
        return ResponseHelper.ok(resultMap);
    }


    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> login(HttpServletRequest request, @RequestBody LoginInfo loginInfo) {
        if ((loginInfo == null) || StringUtils.isBlank(loginInfo.getUser()) ||
                StringUtils.isBlank(loginInfo.getPassword())) {
            return ResponseHelper.fail("参数异常！");
        }

        if(systemSetting.getVerificationCodeLogin()){
            checkImgVerificationCode(loginInfo.getImgCode(), request);
        }
        // TODO: 邢身达 => 临时解决 SecurityException: JCE cannot authenticate the provider BC 导致的无法登录问题, 换一种加密解密方式
//        String password = SimpleCryptoUtils.decrypt(loginInfo.getPassword().trim());
//        if (password == null) {
//            return ResponseHelper.fail("密码解密失败");
//        }
        String password = userService.decryptPassword(loginInfo.getPassword().trim());
        EntityRecord loginUser = userService.getLoginUser(loginInfo.getUser().trim(), password);
        // 判断 如果登录用户为null 则有可能登录账号为警号，需要调用警号登录接口
        if(ObjectUtil.isNull(loginUser)){
            // 判断是否为警号登录
            loginUser = userService.getLoginUser_JH(loginInfo.getUser().trim(), password);
        }
        return userLogin(loginUser, request, loginInfo.getAutoLogin());
    }

    /**
     * 验证码登录
     * @param request
     * @param loginInfo
     * @return
     */
    @RequestMapping(value = "/codeLogin", method = RequestMethod.POST)
    public ResponseBean<Map<String, Object>> codeLogin(HttpServletRequest request, @RequestBody CodeLoginInfo loginInfo) {
        if (loginInfo == null || StringUtils.isBlank(loginInfo.getMobilePhone()) || StringUtils.isBlank(loginInfo.getCode())) {
            return ResponseHelper.fail("参数异常！");
        }
        //获取手机验证码
        String verificationCode = redisUtil.get(RedisKeyEnum.SMS_VERIFICATION_CODE.getKey(loginInfo.getMobilePhone()));
        if(StringUtils.isBlank(verificationCode) || !verificationCode.equals(loginInfo.getCode())){
            throw new ServiceException("手机验证码错误或已失效！");
        }
        EntityRecord loginUser = userService.getUserByMobilePhone(loginInfo.getMobilePhone());
        return userLogin(loginUser, request, loginInfo.getAutoLogin());
    }


    private ResponseBean<Map<String, Object>> userLogin(EntityRecord loginUser, HttpServletRequest request, boolean autoLogin) {
        if (ObjectUtil.isNotNull(loginUser)) {
            userService.handleUserSession(request, loginUser.getFieldValue(UserService.USER_ID).toString());
            if (autoLogin) {
                //检测小程序登录
                String wechatOpenId = (String) request.getSession().getAttribute(SessionNames.WechatOpenId);
                if (StringUtils.isNotBlank(wechatOpenId)) {
                    userService.updateUserOpenId(loginUser.id(), wechatOpenId);
                }
            }

            Map<String, Object> userMap = loginUser.getValuesMap();
            userMap.put(UserService.DEPARTMENT_NAME, userService.getDepartmentNameOfUser(loginUser.getFieldValue(UserService.USER_ID)));
            if(loginUser.getEntity().containsField(UserService.JOB_TITLE) && loginUser.getFieldValue(UserService.JOB_TITLE) != null){
                userMap.put("jobTitle", pm.getQueryCache().getOption(SystemEntities.User,UserService.JOB_TITLE,loginUser.getFieldValue(UserService.JOB_TITLE)));
            }
            return ResponseHelper.ok(userMap);
        } else {
            return ResponseHelper.fail("登录名或密码错误！");
        }
    }

    @RequestMapping(value = "/logout", method = RequestMethod.POST)
    public ResponseBean<Boolean> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            String loginUserId = (String) request.getSession().getAttribute(SessionNames.LoginUserId);
            if(loginUserId != null){
                userService.clearUserOpenId(ID.valueOf(loginUserId));
            }
            userService.updateLoginLog(request.getSession().getId(), "手动登出");
            session.invalidate();
        }

        return ResponseHelper.ok(Boolean.TRUE, "success");
    }

    @RequestMapping(value = "/saveUser", method = RequestMethod.POST)
    public ResponseBean<FormQueryResult> saveUser(@RequestParam("entity") String entityName,
                                                  @RequestParam(value = "id", required = false) String recordId,
                                                  @RequestBody Map<String, Object> dataMap) {
        FormQueryResult formQueryResult = userService.saveUser(entityName, recordId, dataMap);
        return ResponseHelper.ok(formQueryResult, "success");
    }


    /**
     * 修改登录用户信息
     *
     * @param recordId
     * @param dataMap
     * @return
     */
    @RequestMapping(value = "/updateLoginUser", method = RequestMethod.POST)
    public ResponseBean<ID> updateLoginUser(@RequestParam("id") ID recordId,
                                            @RequestBody Map<String, Object> dataMap) {
        ID id = userService.updateLoginUser(recordId, dataMap);
        return ResponseHelper.ok(id, "success");
    }


    @RequestMapping(value = "/deleteUser", method = RequestMethod.POST)
    public ResponseBean<Boolean> deleteUser(@RequestParam String userId) {
        Boolean result = userService.deleteUser(ID.valueOf(userId));
        return ResponseHelper.ok(result, "success");
    }



    @PostMapping("/setUserCache")
    public ResponseBean<Boolean> setUserCache(String cacheKey,@RequestBody Object cacheValue) {
        boolean set = redisUtil.set(RedisKeyEnum.USER_CACHE.getKey(callerContext.getCallerId(), cacheKey), cacheValue);
        return ResponseHelper.ok(set, "success");
    }
    @GetMapping("/getUserCache")
    public ResponseBean<Object> getUserCache(String cacheKey) {
        Object cacheValue = redisUtil.get(RedisKeyEnum.USER_CACHE.getKey( callerContext.getCallerId(),cacheKey));
        return ResponseHelper.ok(cacheValue, "success");
    }


    /**
     * 用户自行更新用户密码
     *
     * @param userName
     * @param password
     * @param newPassword
     * @return
     */
    @RequestMapping(value = "/updatePassword")
    public ResponseBean updatePassword(String userName, String password, String newPassword) {
        EntityRecord loginUser = userService.getLoginUser(userName, password);
        if (loginUser == null) {
            return ResponseHelper.fail("当前密码错误！");
        }
        ID userId = loginUser.getFieldValue(UserService.USER_ID);
        Map<String, Object> map = new HashMap<>();
        map.put("loginPwd", MD5Helper.md5HexForSalt(newPassword, userName));
        userService.saveOrUpdateRecord(SystemEntities.User, userId, map);
        return ResponseHelper.ok("success");
    }

    /**
     * 用户管理 重置用户密码
     *
     * @param userId
     * @param password
     * @return
     */
    @RequestMapping(value = "/resetPassword")
    public ResponseBean resetPassword(String userId, String password) {
        //演示版本且是管理员不可重置密码
        if (systemSetting.getTrialVersionFlag() && SystemEntityCodes.ADMIN_USER_ID.equals(callerContext.getCallerId())) {
            throw new ServiceException("当前为演示版本，功能暂不开放！");
        }
        userService.resetPassword(ID.valueOf(userId), password);
        return ResponseHelper.ok("success");
    }


    /**
     * 获取用户权限
     *
     * @return
     */
    @RequestMapping(value = "/getRightMap")
    public ResponseBean getRightMap() {
        try {
            Map<String, Object> rightMap = roleService.getRightMapOfUser(ID.valueOf(callerContext.getCallerId()));
            return ResponseHelper.ok(rightMap, "success");
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return ResponseHelper.fail("获取用户权限失败");
    }


    /**
     * 获取用户头像
     *
     * @return
     */
    @GetMapping(value = "/avatar")
    @ResponseBody
    public ResponseEntity<?> getAvatar(String userId, HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        EntityRecord user;
        if (StrUtil.isNotBlank(userId)) {
            user = userService.getUserById(ID.valueOf(userId));
        } else {
            return ResponseEntity.ok(null);
        }

        List<UploadItem> avatar = user.getFieldValue("avatar");
        if (CollUtil.isNotEmpty(avatar) && avatar.size() >= 1) {
            RequestDispatcher rd = request.getRequestDispatcher(avatar.get(0).getUrl());
            rd.forward(request, response);
            return ResponseEntity.ok(null);
        }
        response.setContentType("image/GIF");
        String userName = user.getFieldValue("userName");
        writeAvatar(userName.substring(0, 1).toUpperCase(), response.getOutputStream());
        return ResponseEntity.ok("success");
    }


    @RequestMapping("/listUser")
    public ResponseBean<List<Map<String, Object>>> listUser(@RequestParam(required = false) String search,@RequestBody(required = false) ListQueryRequestBody requestBody) {
        //检查查询文本是否可能含有sql注入问题
        SqlInjectionHelper.checkSearchTextHasSqlInjection(search);

        List<Map<String, Object>> resultList = new ArrayList<>();
        //借用ListQueryRequestBody获取参数，只是用ListQueryRequestBody中筛选相关部分
        String filterSql = null;
        if(requestBody != null){
            requestBody.setMainEntity(SystemEntities.Department);
            filterSql = requestBody.querySchema().getFilter();
        }
        List<EntityRecord> userList = userService.listUser(search,filterSql);
        for (EntityRecord userRecord : userList) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("userId", userRecord.getFieldValue("userId").toString());
            userMap.put("userName", userRecord.getFieldValue("userName"));
            resultList.add(userMap);
        }
        return ResponseHelper.ok(resultList);
    }


    /**
     * 用户通用查询
     * 通用接口查询字段固定，只能查询普通字段
     * @param requestBody
     * @return
     */
    @RequestMapping("/listQuery")
    public ResponseBean<ListQueryResult> listQuery(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.User);
        requestBody.setFieldsList("userName,jobTitle");
        ListQueryResult listQueryResult = userService.queryListMap(requestBody);
        return new ResponseBean<>(200, null, "success", listQueryResult);
    }



    /**
     * 登录日志列表查询
     *
     * @param requestBody
     * @return
     */
    @RequestMapping("/userLoginLog")
    @SystemRight(SystemRightEnum.LOGIN_LOG_MANAGE)
    public ResponseBean<ListQueryResult> userLoginLog(@RequestBody ListQueryRequestBody requestBody) {
        requestBody.setMainEntity(SystemEntities.LoginLog);
        return new ResponseBean<>(200, null, "success", userService.queryListMap(requestBody));
    }


    /**
     * 权限判定
     *
     * @return
     */
    @RequestMapping("/checkRight")
    public ResponseBean<Boolean> checkRight(@RequestParam(value = "id", required = false) ID recordId, @RequestParam(value = "entityName", required = false) String entityName, int rightType) {

        Entity entity = recordId == null ? EntityHelper.getEntity(entityName) : EntityHelper.getEntity(recordId.getEntityCode());
        //明细实体校验其主实体权限
        if(entity.isDetailEntityFlag()){
            entity = entity.getMainEntity();
        }
        EntityRecord entityRecord;
        //新建或者非记录级权限只需要传空的Record即可
        if(rightType == EntityRightEnum.create.getRightType() || !entity.isAuthorizable()){
            entityRecord = userService.newRecord(entity.getName());
        }else{
            if(EntityHelper.getEntity(recordId.getEntityCode()).isDetailEntityFlag()){
                Field mainDetailField = EntityHelper.getEntity(recordId.getEntityCode()).getMainDetailField();
                //获取明细数据绑定的主实体数据Id
                EntityRecord record = userService.queryRecordById(recordId,mainDetailField.getName());
                recordId = record.getFieldValue(mainDetailField.getName());
            }
            entityRecord = userService.queryRecordById(recordId);
        }

        if(entityRecord == null){
            throw new ServiceException("记录不存在或已删除！");
        }

        boolean right;
        if (rightType == EntityRightEnum.create.getRightType()) {
            right = callerContext.checkCreateRight(entityRecord);
        } else if (rightType == EntityRightEnum.update.getRightType()) {
            right = callerContext.checkUpdateRight(entityRecord);
        } else if (rightType == EntityRightEnum.delete.getRightType()) {
            right = callerContext.checkDeleteRight(entityRecord);
        } else if (rightType == EntityRightEnum.assign.getRightType()) {
            right = callerContext.checkAssignRight(entityRecord);
        } else if (rightType == EntityRightEnum.share.getRightType()) {
            right = callerContext.checkShareRight(entityRecord);
        } else {
            throw new ServiceException("无效的rightType");
        }
        return ResponseHelper.ok(right);
    }




    /**
     * 发送短信图片验证码
     * @param mobilePhone 手机号
     * @param imgCode 短信验证码
     */
    @GetMapping("sendSMSCode")
    public ResponseBean sendSMSCode(String mobilePhone,String imgCode,HttpServletRequest req){
        checkImgVerificationCode(imgCode, req);

        EntityRecord loginUser = userService.getUserByMobilePhone(mobilePhone);
        if(loginUser == null){
            throw new ServiceException("手机号不存在或已禁用！");
        }

        //生成验证码
        Random random = new Random();
        String randomString = StringUtils.leftPad(random.nextInt(10000) + "", 4, "0");

        //发送手机验证码
        notificationService.sendSMS(mobilePhone, MessageEnum.LOGIN_SMS_CODE_MSG.getMessage(randomString));

        //保存手机验证码。有效期十分钟
        redisUtil.set(RedisKeyEnum.SMS_VERIFICATION_CODE.getKey(mobilePhone), randomString,600L);

        return ResponseHelper.ok();
    }

    /**
     * 检测图片验证码
     * @param imgCode
     * @param req
     */
    private void checkImgVerificationCode(String imgCode, HttpServletRequest req) {
        if(StringUtils.isBlank(imgCode)){
            throw new ServiceException("请输入图片验证码！");
        }
        String codeCache = redisUtil.get(RedisKeyEnum.IMG_VERIFICATION_CODE.getKey(req.getSession().getId()));
        if(StringUtils.isBlank(codeCache) || !codeCache.equalsIgnoreCase(imgCode)){
            throw new ServiceException("图片验证码错误或已失效！");
        }
        redisUtil.remove(RedisKeyEnum.IMG_VERIFICATION_CODE.getKey(req.getSession().getId()));
    }


    /**
     * 获取图片验证码
     * @param req
     * @param res
     */
    @GetMapping("imgVerificationCode")
    public void imgVerificationCode(HttpServletRequest req, HttpServletResponse res){
        int width = 85,height=38,fontSize=25;
        String sessionId = req.getSession().getId();
        //生成验证码
        String randomString = generateCaptchaText(4);

        //生成gif实例
        AnimatedGifEncoder encoder = new AnimatedGifEncoder();
        //设置循环次数 0为无限循环
        encoder.setRepeat(0);
        //设置gif播放速度
        encoder.setDelay(50);
        //设置gif存放的文件流
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        encoder.start(byteArrayOutputStream);
        Random random = new Random();


        //开始绘画,验证码的每个字符生成一张图片
        for (int i = 0; i < randomString.length(); i++) {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_BGR);
            Graphics2D graphics = image.createGraphics();
            //设置画布大小
            graphics.fillRect(0, 0, width, height);
            //一定范围内随机字体类型
            int style = random.nextInt(6);
            //一定范围内随机字体颜色（保持深色）
            Color color = new Color(random.nextInt(100), random.nextInt(100), 100);
            //设置字体的属性和颜色
            graphics.setFont(new Font(Font.SERIF, style, fontSize - random.nextInt(6)));
            graphics.setColor(color);

            //依次绘画验证码字符，不包含当前字符
            for (int index = 0; index < randomString.length(); index++) {
                if (index != i) {
                    graphics.drawString(randomString.substring(index, index + 1), (width / 4 * index), 25);
                }
            }
            //随机产生10条干扰线，使图象中的验证码不易被其它程序探测到
            for (int index = 0; index < 10; index++) {
                graphics.setColor(new Color(random.nextInt(255), random.nextInt(255), 255));
                graphics.drawLine(random.nextInt(width), random.nextInt(height), random.nextInt(width), random.nextInt(height));
            }
            //将图片写入gif 每张图片随机写入3~5帧，使验证码不易被其它程序探测到
            for (int index = 0; index < random.nextInt(3) + 3; index++) {
                encoder.addFrame(image);
            }
        }
        //绘制完成
        encoder.finish();
        try {
            res.setContentType("image/GIF");
            byte[] data = byteArrayOutputStream.toByteArray();
            OutputStream os = res.getOutputStream();
            os.write(data);
            os.close();
        } catch (IOException e) {
            log.error("生成图片验证码失败。",e);
        }
        redisUtil.set(RedisKeyEnum.IMG_VERIFICATION_CODE.getKey(sessionId), randomString,3600L);
    }

    // 生成随机验证码（排除易混淆字符）
    public static String generateCaptchaText(int length) {
        final String VALID_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = ThreadLocalRandom.current().nextInt(VALID_CHARS.length());
            sb.append(VALID_CHARS.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 创建头像
     *
     * @param drawString 要画的文字
     * @return
     */
    private void writeAvatar(String drawString, OutputStream os) {

        int width = 100;
        int height = 100;
        int fontSize = 50;
        try {
            BufferedImage buffImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = (Graphics2D) buffImg.getGraphics();
            //消除文字锯齿
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            //消除画图锯齿
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);
            String themeColor = systemSetting.getThemeColor();
            Color color = new Color(Integer.parseInt(themeColor.substring(1, 3), 16), Integer.parseInt(themeColor.substring(3, 5), 16), Integer.parseInt(themeColor.substring(5, 7), 16));
            g.setColor(color);

            g.fillRect(0, 0, width, height);
            // 创建字体，字体的大小应该根据图片的高度来定。
            Font font = new Font("宋体", Font.PLAIN, fontSize);
            //字体的大小信息
            FontMetrics metrics = g.getFontMetrics(font);
            //文字宽
            int fontWidth = metrics.stringWidth(drawString);
            //文字的高
            int fontHeight = metrics.getHeight();
            //基线(baseline)到该字体中大多数字符的升部(ascender)之间的距离
            int ascent = metrics.getAscent();
            g.setFont(font);
            g.setColor(Color.white);

            //drawString的坐标指的是文字左下角的坐标
            g.drawString(drawString, width / 2 - fontWidth / 2, height / 2 - fontHeight / 2 + ascent);
            ImageIO.write(buffImg, "JPG", os);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                os.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


}
