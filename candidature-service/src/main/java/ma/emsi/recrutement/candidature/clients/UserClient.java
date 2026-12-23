package ma.emsi.recrutement.candidature.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {
    @GetMapping("/api/users/associations/{id}")
    AssociationDto getAssociation(@PathVariable("id") Long id);

    @PutMapping("/internal/collaborateurs/{id}/profil-ia")
    void majProfilIA(@PathVariable("id") Long id, @RequestBody Map<String, Object> profil);
}
