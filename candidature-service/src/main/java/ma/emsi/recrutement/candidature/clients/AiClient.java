package ma.emsi.recrutement.candidature.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Appels REST vers le service IA (Python / FastAPI). */
@Component
public class AiClient {

    public record AnalyseCV(String texte, List<String> competences, String categorie,
                            Double confiance, Integer experienceAns) {}

    public record Matching(Double score, List<String> competencesCommunes) {}

    private final RestClient rest;

    public AiClient(@Value("${app.ai-service-url:http://localhost:8000}") String baseUrl) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
    }

    public AnalyseCV analyserCV(byte[] pdf, String nomFichier) {
        MultipartBodyBuilder body = new MultipartBodyBuilder();
        body.part("file", new ByteArrayResource(pdf) {
            @Override
            public String getFilename() {
                return nomFichier;
            }
        }).contentType(MediaType.APPLICATION_PDF);
        return rest.post().uri("/cv/analyze")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body.build())
                .retrieve().body(AnalyseCV.class);
    }

    public AnalyseCV analyserTexte(String texte) {
        return rest.post().uri("/cv/analyze-text")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("texte", texte))
                .retrieve().body(AnalyseCV.class);
    }

    public Matching matching(String offre, String profil) {
        return rest.post().uri("/match")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("offre", offre, "profil", profil))
                .retrieve().body(Matching.class);
    }
}
