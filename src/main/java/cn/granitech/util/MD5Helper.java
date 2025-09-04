package cn.granitech.util;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * @Author lg
 * @Date 2023/8/29 10:14
 * @Description: md5相关加密方法
 */
public class MD5Helper {

    /**
     * md5加盐加密
     *
     * @param loginPwd
     * @return
     */
    public static String md5HexForSalt(String loginPwd, String salt) {
        loginPwd = DigestUtils.md5Hex(loginPwd);
        return DigestUtils.md5Hex(String.format("Meta%sCode%s", loginPwd, salt));
    }


}
