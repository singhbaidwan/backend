package com.aegis.aegis.service;

import com.aegis.aegis.dto.FreezeCardRequest;
import com.aegis.aegis.dto.FreezeCardResponse;
import com.aegis.aegis.repository.CardRepository;
import org.springframework.stereotype.Service;

@Service
public class ActionService {

    private final CardRepository cardRepo;

    public ActionService(CardRepository cardRepo) {
        this.cardRepo = cardRepo;
    }

    public FreezeCardResponse freezeCard(FreezeCardRequest req) {
        FreezeCardResponse res = new FreezeCardResponse();

        var card = cardRepo.findById(req.getCardId())
                .orElseThrow(() -> new RuntimeException("Card not found"));

        // OTP required for demo
        if (req.getOtp() == null || !req.getOtp().equals("123456")) {
            res.setStatus("PENDING_OTP");
            return res;
        }

        // update status
        card.setStatus("FROZEN");
        cardRepo.save(card);

        res.setStatus("FROZEN");
        return res;
    }
}

