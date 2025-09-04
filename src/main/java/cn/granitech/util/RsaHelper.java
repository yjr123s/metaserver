package cn.granitech.util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: LZH
 * @date 2023/4/20 16:20
 */

public class RsaHelper {

    public static final String ENCRYPT_TYPE = "RSA";


    /**
     * 公钥
     */
    public static final String PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCUva+HEQ91hzvRp0rruxRlj9xZzPqTZZyRiWI75zp9GYv6PMcA1WrAYWALkYw5xAM+gm8T9RnVPlIdfCb/B22kHYbLcJoCUPwGN1lk8uWMhf8W0Id8Lkm30kVOBVaTUd2rwo7LWLRybOifPdMdB++TFnf5ZYZNwc3bz6xY+bqL4QIDAQAB";

    /**
     * 私钥
     */
    private static final String PRIVATE_KEY = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAJS9r4cRD3WHO9GnSuu7FGWP3FnM+pNlnJGJYjvnOn0Zi/o8xwDVasBhYAuRjDnEAz6CbxP1GdU+Uh18Jv8HbaQdhstwmgJQ/AY3WWTy5YyF/xbQh3wuSbfSRU4FVpNR3avCjstYtHJs6J890x0H75MWd/llhk3BzdvPrFj5uovhAgMBAAECgYBp2b/DgCmfOxkf700LCzzNth5bLduY77QHglyNQtXF11tdPslkV3y74dBHC1JefZbNcmd4LXIv5kTrxMG/tlqYWE+5HbKJ7wX+YE2lkgtjBkBJKBX8xcr5ZpBIgVw6i9CY62/0Orjaac2yl6DqLIHwNpeF4aOEJMVP5KmaQZJIUQJBAO3uWM4eo6xirLH8Zpk52ll/VDnXhGlXS7A9rY5hNmDBYX8AOvQ3tyzNZY0t/n7GWjnrKytHhQ3wnLeapU+y060CQQCgCWGHXOFouGM6s8IkutWNXd51pgL6n/5Vij3vJXgI/2oBo/vbegTnPUVwqxTVnypE2OyKzf4MXamoMLWeBz+FAkBF/uiBOuJLxHupoOdODIb/7UWJ/q0lkFjj8EEuscqdjEZyZk7xqbJpq8NEVVOZWCETCOwaP2AVScPQ/93CJInBAkBOvg7kwYiPNBpu6b+evucQVZ19mZ9hnZNQl2J95pu3IaURBZSImvMKrBUcqLDpoxTzJyDL8ysK/pLZlI3oIXzZAkEApGV/pSeMN6adrUqD7GCo+RaR3DMreFw3XlEEQV2QzL0OH2cDW30/eefNV3JhThb512uUdfPVdt7x4/OpizM8/Q==";

    public static void main(String[] args) {
        generateKey();
        String content = "loginTest测试";

        String encrypt = RsaHelper.encrypt(content, PUBLIC_KEY);

        String decrypt = RsaHelper.decrypt(encrypt);
        System.out.println(decrypt);

    }

    /**
     * 生成后替换
     */
    public static void generateKey() {

        Map<String, String> stringStringMap = RsaHelper.generateKeyPair();

        String RSAPublicKey = stringStringMap.get("PUBLIC_KEY");

        String RSAPrivateKey = stringStringMap.get("PRIVATE_KEY");
        System.out.println(RSAPublicKey);
        System.out.println("************************");
        System.out.println(RSAPrivateKey);

    }

    public static Map<String, String> generateKeyPair() {
        try {
            KeyPair pair = SecureUtil.generateKeyPair(ENCRYPT_TYPE);
            PrivateKey privateKey = pair.getPrivate();
            PublicKey publicKey = pair.getPublic();
            // 获取 公钥和私钥 的 编码格式（通过该 编码格式 可以反过来 生成公钥和私钥对象）
            byte[] pubEncBytes = publicKey.getEncoded();
            byte[] priEncBytes = privateKey.getEncoded();

            // 把 公钥和私钥 的 编码格式 转换为 Base64文本 方便保存
            String pubEncBase64 = Base64.getEncoder().encodeToString(pubEncBytes);
            String priEncBase64 = Base64.getEncoder().encodeToString(priEncBytes);

            Map<String, String> map = new HashMap<String, String>(2);
            map.put("PUBLIC_KEY", pubEncBase64);
            map.put("PRIVATE_KEY", priEncBase64);

            return map;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 公钥加密
     *
     * @param content   要加密的内容
     * @param publicKey 公钥
     */
    public static String encrypt(String content, String publicKey) {
        try {
            RSA rsa = new RSA(null, publicKey);
            return rsa.encryptBase64(content, KeyType.PublicKey);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 私钥解密
     *
     * @param content 要解密的内容
     */
    public static String decrypt(String content) {
        try {
            RSA rsa = new RSA(PRIVATE_KEY, null);
            return rsa.decryptStr(content, KeyType.PrivateKey);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

