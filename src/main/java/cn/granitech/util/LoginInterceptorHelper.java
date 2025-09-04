package cn.granitech.util;

import cn.hutool.extra.servlet.ServletUtil;

import javax.servlet.http.HttpServletRequest;

/**
 * @Author lg
 * @Date 2023/12/18 17:25
 * @Description: 登录拦截器工具类
 */
public class LoginInterceptorHelper {

    //TODO: 拦截器路径可能需要调整！！
    private static String SKIP_INTERCEPTOR_PATH = ".*/((index.html)|(mobile.html)|(.*.ico)|(css/)|(js/)|(fonts/)|(user/login)|(picture/get)|(anon)|(queryPublic)|(mobile-img/)|(img/)|(/)).*";
    //private static final String SKIP_INTERCEPTOR_PATH = ".*/((.css)|(.ico)|(.js)|(images)|(login)|(usertest)|(anon)).*";

    /**
     * 文件下载地址（图片及文件）
     */
    private static String FILE_PREVIEW_PATH = ".*/((file/get)|(picture/get)).*";
    /**
     * 备份文件下载地址
     */
    private static String BACKUP_FILE_PREVIEW_PATH = ".*/((file/get/backup/)).*";

    static {
        //钉钉
        addSkipInterceptorPath("dingTalk/");
        //企业微信
        addSkipInterceptorPath("wxWork/");
        //外置表单请求
        addSkipInterceptorPath("external/");
        //获取登录信息
        addSkipInterceptorPath("user/getLoginUser");
        //TODO 后续该接口需要增加令牌+限流等安全限制
        addSkipInterceptorPath("picture/upload");

        //登录相关路径
        addSkipInterceptorPath("user/codeLogin");
        addSkipInterceptorPath("user/sendSMSCode");
        addSkipInterceptorPath("user/imgVerificationCode");
        addSkipInterceptorPath("user/getPublicKey");

        //公开接口
        addSkipInterceptorPath("open/");
        addSkipInterceptorPath("equipScreen/approvalStatistics");//装备数据大屏装备审批统计
        addSkipInterceptorPath("equipScreen/equipVerification");//装备数据大屏装备核定排名
        addSkipInterceptorPath("equipScreen/equipCount");//装备数据大屏装备核定排名装备库存
        addSkipInterceptorPath("bigDataScreen/*");
        addSkipInterceptorPath("equip/getEquipCountByUnitId");//装备数据大屏装备 查询单位装备数量
        addSkipInterceptorPath("applicationForOccupancy/queryUnitInformation");
        addSkipInterceptorPath("real_estate/*");

    }

    public static boolean check(String path, HttpServletRequest request){
        //文件地址允许内网不登录访问（用于文件预览等第三方服务使用）
        if(path.matches(FILE_PREVIEW_PATH) && !path.matches(BACKUP_FILE_PREVIEW_PATH)){
            String clientIP = ServletUtil.getClientIP(request, null);
            if(clientIP.equals("127.0.0.1")
                    || clientIP.startsWith("192.168.")
                    || clientIP.startsWith("10.")
                    || clientIP.startsWith("172.16.")
                    || clientIP.startsWith("172.31.")){
                return true;
            }
        }
        return path.matches(SKIP_INTERCEPTOR_PATH);
    }

    /**
     * 新增免登录路径
     * @param path
     */
    public static void addSkipInterceptorPath(String path){
        int lastIndexOf = SKIP_INTERCEPTOR_PATH.lastIndexOf(")");
        SKIP_INTERCEPTOR_PATH = String.format("%s|(%s)%s",SKIP_INTERCEPTOR_PATH.substring(0,lastIndexOf),path,SKIP_INTERCEPTOR_PATH.substring(lastIndexOf));
    }



}
