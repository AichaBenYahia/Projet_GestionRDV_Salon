package tn.salon.gestionrdv.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.salon.gestionrdv.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
     
    Optional<Utilisateur> findByEmail(String email);
}
