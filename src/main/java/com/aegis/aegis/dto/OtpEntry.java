package com.aegis.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtpEntry {
    private String requestId;
    private String cardId;
    private String hashedOtp;
    private Instant expiresAt;
    private int attemptsLeft;
}

