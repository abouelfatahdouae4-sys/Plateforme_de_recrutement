package ma.emsi.recrutement.user;

import ma.emsi.recrutement.user.entities.Administrateur;
import ma.emsi.recrutement.user.entities.Role;
import ma.emsi.recrutement.user.repositories.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Crée le compte administrateur au premier démarrage. */
    @Bean
    CommandLineRunner initAdmin(UtilisateurRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByEmail("admin@plateforme.ma").isEmpty()) {
                Administrateur admin = new Administrateur();
                admin.setNom("Administrateur");
                admin.setEmail("admin@plateforme.ma");
                admin.setMotDePasse(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setDateInscription(LocalDate.now());
                repo.save(admin);
            }
        };
    }
}
