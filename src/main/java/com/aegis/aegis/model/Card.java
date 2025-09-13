package com.aegis.aegis.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    private String id;   // e.g. "card_093"

    private String customerId;  // link to Customer

    private String status; // ACTIVE | FROZEN | BLOCKED

    private String maskedPan; // optional, for display only
}

