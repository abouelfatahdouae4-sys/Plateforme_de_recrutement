package ma.emsi.recrutement.review.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {
    @GetMapping("/api/users/associations")
    List<AssociationDto> associationsValidees();

    @PutMapping("/internal/associations/{id}/score")
    void majScore(@PathVariable("id") Long id, @RequestParam("score") double score, @RequestParam("nbAvis") int nbAvis);
}
