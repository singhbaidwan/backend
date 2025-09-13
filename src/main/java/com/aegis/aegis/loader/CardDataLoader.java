package com.aegis.aegis.loader;

import com.aegis.aegis.model.Card;
import com.aegis.aegis.repository.CardRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class CardDataLoader implements CommandLineRunner {

    private final CardRepository cardRepo;

    public CardDataLoader(CardRepository cardRepo) {
        this.cardRepo = cardRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        if (cardRepo.count() == 0) {
            ObjectMapper mapper = new ObjectMapper();
            TypeReference<List<Card>> typeRef = new TypeReference<>() {};
            InputStream is = getClass().getResourceAsStream("/fixtures/cards.json");
            List<Card> cards = mapper.readValue(is, typeRef);
            cardRepo.saveAll(cards);
            System.out.println("Loaded " + cards.size() + " cards from fixtures");
        }
    }
}
