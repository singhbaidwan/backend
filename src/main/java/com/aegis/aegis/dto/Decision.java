package com.aegis.aegis.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Decision {
    private String risk; // low|medium|high
    private double score;
    private List<String> reasons;
    private String recommendedAction; // "freeze"|"dispute"|"contact"|"none"


}
