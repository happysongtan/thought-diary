package com.soonja.thought_diary.global.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public class TokenHashUtils {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private TokenHashUtils() {}

    //추측할 수 없는 랜덤 토큰(32바이트 ->URL에 안전한 문자열)
    public static String generateToken(){
        byte[] bytes=new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    //SHA-256 해시(16진수 64자)
    public static String hash(String raw){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException e){
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.",e);
        }
    }
}
