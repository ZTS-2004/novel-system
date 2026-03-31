package com.novel.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class AesEncryptUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";
    private static final String SECRET_KEY = "NovelSys2024CS!!";
    private static final int KEY_LENGTH = 32;

    public static String encrypt(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }

        try {
            SecretKeySpec secretKey = new SecretKeySpec(
                    padKey(SECRET_KEY).getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] encrypted = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            return content;
        }
    }

    public static String decrypt(String encryptedContent) {
        if (encryptedContent == null || encryptedContent.isEmpty()) {
            return encryptedContent;
        }

        try {
            SecretKeySpec secretKey = new SecretKeySpec(
                    padKey(SECRET_KEY).getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedContent));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return encryptedContent;
        }
    }

    private static String padKey(String key) {
        if (key.length() >= KEY_LENGTH) {
            return key.substring(0, KEY_LENGTH);
        }
        StringBuilder sb = new StringBuilder(key);
        while (sb.length() < KEY_LENGTH) {
            sb.append("0");
        }
        return sb.toString();
    }

    public static String generateSessionToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}