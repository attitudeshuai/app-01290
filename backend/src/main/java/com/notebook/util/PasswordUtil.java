package com.notebook.util;

import org.springframework.util.DigestUtils;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码加密工具类 - 使用加盐SHA-256（兼容JDK1.8，比MD5更安全）
 * 注：由于用户要求JDK1.8且不引入额外依赖，使用SHA-256+盐替代BCrypt
 */
public class PasswordUtil {

    private static final int SALT_LENGTH = 16;
    private static final String SEPARATOR = "$";

    /**
     * 加密密码（生成随机盐）
     * @param rawPassword 原始密码
     * @return 加密后的密码（格式：盐$哈希值）
     */
    public static String encrypt(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        // 生成随机盐
        byte[] saltBytes = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        
        // 计算哈希
        String hash = sha256(salt + rawPassword);
        
        return salt + SEPARATOR + hash;
    }

    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean verify(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        
        // 兼容旧的MD5密码（32位小写hex）
        if (encodedPassword.length() == 32 && !encodedPassword.contains(SEPARATOR)) {
            return md5(rawPassword).equals(encodedPassword);
        }
        
        // 新的加盐SHA-256格式
        int separatorIndex = encodedPassword.indexOf(SEPARATOR);
        if (separatorIndex <= 0) {
            return false;
        }
        
        String salt = encodedPassword.substring(0, separatorIndex);
        String hash = encodedPassword.substring(separatorIndex + 1);
        
        return sha256(salt + rawPassword).equals(hash);
    }

    /**
     * SHA-256 哈希
     */
    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    /**
     * MD5 哈希（仅用于兼容旧密码）
     */
    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }
}
