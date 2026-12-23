package ma.emsi.recrutement.review.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "CANDIDATURE-SERVICE")
public interface CandidatureClient {
    @GetMapping("/internal/candidatures/verifier")
    boolean aCollabore(@RequestParam("collaborateurId") Long collaborateurId,
                       @RequestParam("associationId") Long associationId);
}
