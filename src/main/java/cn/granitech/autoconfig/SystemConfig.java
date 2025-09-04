package cn.granitech.autoconfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 系统配置
 */
@Configuration
public class SystemConfig {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Value("${system.account:}")
    String account;

    @Value("${system.secret-key:}")
    String secretKey;

    @Value("${system.license-code:}")
    String licenseCode;

    /**
     * 重定向白名单，白名单格式为正则
     * 白名单未配置视为无限制
     * 相关接口：
     * 1. /open/redirectCarrySessionId
     */
    @Value("${system.redirect-white-list:}")
    List<String> redirectWhiteList;


    /**
     * 检测重定向是否在白名单内
     * 白名单未配置视为无限制
     * @param url
     * @return
     */
    public boolean redirectCheck(String url){
        if(redirectWhiteList == null || redirectWhiteList.isEmpty()){
            return true;
        }
        if(url == null || url.isEmpty()){
            return false;
        }
        for (String regex : redirectWhiteList) {
            try {
                Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(url);
                if (matcher.matches()) {
                    return true;
                }
            } catch (Exception e) {
                log.error("白名单检查失败！",e);
            }
        }
        return false;
    }


    public List<String> getRedirectWhiteList() {
        return redirectWhiteList;
    }

    public void setRedirectWhiteList(List<String> redirectWhiteList) {
        this.redirectWhiteList = redirectWhiteList;
    }


    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getLicenseCode() {
        return licenseCode;
    }

    public void setLicenseCode(String licenseCode) {
        this.licenseCode = licenseCode;
    }
}
