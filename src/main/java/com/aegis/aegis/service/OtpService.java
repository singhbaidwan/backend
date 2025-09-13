package com.aegis.aegis.service;

import com.aegis.aegis.dto.OtpEntry;
import com.aegis.aegis.dto.OtpResult;
import com.aegis.aegis.dto.VerifyOtpRequest;
import com.aegis.aegis.dto.VerifyResult;
import com.aegis.aegis.util.OtpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class OtpService {

    private RedisTemplate<String, OtpEntry> otpRedisTemplate;
    private final String serverSecret = "super-secret"; // TODO move to env
    private final long otpTtlSeconds = 300; // 5 minutes
    private final int maxAttempts = 5;

    @Autowired
    public OtpService(RedisTemplate<String, OtpEntry> otpRedisTemplate) {
        this.otpRedisTemplate = otpRedisTemplate;
    }

    public OtpResult createOtp(String cardId) {
        String otp = OtpUtil.generateNumericOtp(6);
        String hashed = OtpUtil.hashOtp(serverSecret, otp);
        String requestId = UUID.randomUUID().toString();

        OtpEntry entry = new OtpEntry(requestId, cardId, hashed,
                Instant.now().plusSeconds(otpTtlSeconds), maxAttempts);

        String key = "otp:freeze:" + requestId;
        try {
            otpRedisTemplate.opsForValue().set(key, entry, Duration.ofSeconds(otpTtlSeconds));
        } catch (Exception e) {
            System.out.println(e.getMessage());

        }
        // For dev: print OTP to console
        System.out.println("Generated OTP for " + cardId + " = " + otp);

        return new OtpResult(requestId, otpTtlSeconds);
    }

    public VerifyResult verifyOtp(VerifyOtpRequest req) {
        String key = "otp:freeze:" + req.getRequestId();
        OtpEntry entry = null;
//        try {
            entry = (OtpEntry) otpRedisTemplate.opsForValue().get(key);
//        } catch (Exception e) {
//            System.out.println(e.getMessage());
//        }
        if (entry == null || Instant.now().isAfter(entry.getExpiresAt())) {
            return VerifyResult.expired();
        }

        if (entry.getAttemptsLeft() <= 0) {
            return VerifyResult.locked();
        }

        String hashedAttempt = OtpUtil.hashOtp(serverSecret, req.getOtp());
        if (hashedAttempt.equals(entry.getHashedOtp())) {
            otpRedisTemplate.delete(key);
            return VerifyResult.success();
        } else {
            entry.setAttemptsLeft(entry.getAttemptsLeft() - 1);
            otpRedisTemplate.opsForValue().set(key, entry,
                    Duration.between(Instant.now(), entry.getExpiresAt()));
            return VerifyResult.invalid(entry.getAttemptsLeft());
        }
    }
}

