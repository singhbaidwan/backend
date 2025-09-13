package com.aegis.aegis.controller;

import com.aegis.aegis.dto.*;
import com.aegis.aegis.model.Card;
import com.aegis.aegis.repository.CardRepository;
import com.aegis.aegis.service.ActionService;
import com.aegis.aegis.service.OtpService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

//@RestController
//@RequestMapping("/api/action")
//public class ActionController {
//
//    private final ActionService actionService;
//
//    public ActionController(ActionService actionService) {
//        this.actionService = actionService;
//    }
//
//    @PostMapping("/freeze-card")
//    public FreezeCardResponse freezeCard(@RequestBody FreezeCardRequest req) {
//        return actionService.freezeCard(req);
//    }
//}

@RestController
@RequestMapping("/api/action")
public class ActionController {

    private final OtpService otpService;
    private final CardRepository cardRepo;

    public ActionController(OtpService otpService, CardRepository cardRepo) {
        this.otpService = otpService;
        this.cardRepo = cardRepo;
    }

    @PostMapping("/freeze-card")
    public Map<String, Object> freezeCard(@RequestBody FreezeCardRequest req) {
        // validate card exists
        cardRepo.findById(req.getCardId())
                .orElseThrow(() -> new RuntimeException("Card not found"));

        OtpResult r = otpService.createOtp(req.getCardId());
        return Map.of("status", "PENDING_OTP", "requestId", r.getRequestId(), "ttlSeconds", r.getTtlSeconds());
    }

    @PostMapping("/freeze-card/verify")
    public Map<String, Object> verifyFreeze(@RequestBody VerifyOtpRequest vr) {
        VerifyResult res = otpService.verifyOtp(vr);
        if ("SUCCESS".equals(res.getStatus())) {
            Card card = cardRepo.findById(vr.getRequestId()) // careful: requestId != cardId
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            card.setStatus("FROZEN");
            cardRepo.save(card);
        }
        return Map.of("status", res.getStatus(), "attemptsLeft", res.getAttemptsLeft());
    }
}
