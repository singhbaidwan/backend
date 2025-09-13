package com.aegis.aegis.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class OtpUtil {
    private static final SecureRandom RNG = new SecureRandom();

    public static String generateNumericOtp(int digits) {
        int bound = (int)Math.pow(10, digits);
        int n = RNG.nextInt(bound - bound/10) + bound/10;
        return String.format("%0" + digits + "d", n);
    }

    public static String hashOtp(String secret, String otp) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(otp.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(raw);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing OTP", e);
        }
    }
}

