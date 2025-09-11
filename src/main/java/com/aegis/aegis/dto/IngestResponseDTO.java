package com.aegis.aegis.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IngestResponseDTO {
    private boolean accepted;
    private int count;
    private UUID requestId;

}
