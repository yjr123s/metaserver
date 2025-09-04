package cn.granitech.util.person;

import java.util.Base64;
/**
 * 自定义简单加密解密工具类（基于XOR和Base64）
 * 注意：此方案安全性较低，仅适用于非高敏感场景
 */
public class SimpleCryptoUtils {
    // 固定加密密钥（生产环境建议从配置文件读取）
    private static final String FIXED_KEY = "temporary_encryption_key_BS";

    /**
     * 加密方法
     * @param plaintext 明文
     * @return 加密后的字符串
     */
    public static String encrypt(String plaintext) {
        if (plaintext == null) return null;

        byte[] keyBytes = FIXED_KEY.getBytes();
        byte[] textBytes = plaintext.getBytes();
        byte[] encryptedBytes = new byte[textBytes.length];

        // XOR异或运算
        for (int i = 0; i < textBytes.length; i++) {
            encryptedBytes[i] = (byte) (textBytes[i] ^ keyBytes[i % keyBytes.length]);
        }

        // Base64编码转换为字符串
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 解密方法
     * @param ciphertext 加密后的字符串
     * @return 解密后的明文
     */
    public static String decrypt(String ciphertext) {
        if (ciphertext == null) return null;

        try {
            byte[] keyBytes = FIXED_KEY.getBytes();
            byte[] encryptedBytes = Base64.getDecoder().decode(ciphertext);
            byte[] decryptedBytes = new byte[encryptedBytes.length];

            // XOR异或运算（与加密相同过程）
            for (int i = 0; i < encryptedBytes.length; i++) {
                decryptedBytes[i] = (byte) (encryptedBytes[i] ^ keyBytes[i % keyBytes.length]);
            }

            return new String(decryptedBytes);
        } catch (Exception e) {
            // 解密失败处理
            return null;
        }
    }
}
