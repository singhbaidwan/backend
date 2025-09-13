package com.aegis.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtpResult {
    private String requestId;
    private long ttlSeconds;
}

