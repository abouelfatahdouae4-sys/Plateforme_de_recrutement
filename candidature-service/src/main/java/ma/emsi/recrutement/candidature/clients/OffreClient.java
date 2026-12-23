package ma.emsi.recrutement.candidature.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "OFFRE-SERVICE")
public interface OffreClient {
    @GetMapping("/api/offres/{id}")
    OffreDto getOffre(@PathVariable("id") Long id);
}
