package ma.emsi.recrutement.review.services;

import ma.emsi.recrutement.review.clients.AiClient;
import ma.emsi.recrutement.review.entities.Review;
import ma.emsi.recrutement.review.repositories.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/** Analyse de sentiment en arrière-plan, puis mise à jour du classement. */
@Service
public class SentimentService {
    private static final Logger log = LoggerFactory.getLogger(SentimentService.class);

    private final ReviewRepository reviews;
    private final AiClient ai;
    private final ClassementService classement;
    private final CircuitBreaker breaker;

    public SentimentService(ReviewRepository reviews, AiClient ai, ClassementService classement,
                            CircuitBreakerFactory<?, ?> factory) {
        this.reviews = reviews;
        this.ai = ai;
        this.classement = classement;
        this.breaker = factory.create("ai-service");
    }

    @Async
    public void analyser(Long reviewId) {
        reviews.findById(reviewId).ifPresent(r -> {
            AiClient.Sentiment s = breaker.run(() -> ai.sentiment(r.getCommentaire(), r.getNote()), e -> {
                log.warn("Service IA indisponible, sentiment déduit de la note : {}", e.getMessage());
                return null;
            });
            if (s != null) {
                r.setSentiment(s.sentiment());
                r.setScoreSentiment(s.score());
                reviews.save(r);
            }
            classement.recalculer();
        });
    }
}
