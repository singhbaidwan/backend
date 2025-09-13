package com.aegis.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyResult {
    private String status; // SUCCESS | INVALID | EXPIRED | LOCKED
    private int attemptsLeft;

    public static VerifyResult success() { return new VerifyResult("SUCCESS", 0); }
    public static VerifyResult invalid(int attempts) { return new VerifyResult("INVALID", attempts); }
    public static VerifyResult expired() { return new VerifyResult("EXPIRED", 0); }
    public static VerifyResult locked() { return new VerifyResult("LOCKED", 0); }
}
