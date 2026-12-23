package ma.emsi.recrutement.review.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class AiClient {

    public record Sentiment(String sentiment, Double score) {}

    private final RestClient rest;

    public AiClient(@Value("${app.ai-service-url:http://localhost:8000}") String baseUrl) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
    }

    public Sentiment sentiment(String texte, int note) {
        return rest.post().uri("/sentiment")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("texte", texte == null ? "" : texte, "note", note))
                .retrieve().body(Sentiment.class);
    }
}
