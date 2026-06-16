package com.notebook.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 */
public class Md5Util {

    /**
     * MD5加密
     * @param str 原始字符串
     * @return 加密后的字符串(32位小写)
     */
    public static String encrypt(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(str.getBytes());
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 验证密码
     * @param inputPassword 输入的密码
     * @param dbPassword 数据库中的密码
     * @return 是否匹配
     */
    public static boolean verify(String inputPassword, String dbPassword) {
        if (inputPassword == null || dbPassword == null) {
            return false;
        }
        return encrypt(inputPassword).equals(dbPassword);
    }
}
