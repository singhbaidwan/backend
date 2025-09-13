package com.aegis.aegis.dto;

import lombok.Data;

@Data
public class FreezeCardRequest {
    private String cardId;
    private String otp; // optional
}

