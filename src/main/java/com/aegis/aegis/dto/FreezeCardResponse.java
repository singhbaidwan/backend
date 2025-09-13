package com.aegis.aegis.dto;

import lombok.Data;

@Data
public class FreezeCardResponse {
    private String status; // PENDING_OTP | FROZEN
}

