package tn.salon.gestionrdv.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.salon.gestionrdv.entity.Creneau;
import tn.salon.gestionrdv.entity.RendezVous;
import tn.salon.gestionrdv.entity.StatutRendezVous;
import tn.salon.gestionrdv.entity.Utilisateur;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    //voir historique personnel
    List<RendezVous> findByClient(Utilisateur client);
    List<RendezVous> findByClientId(Long clientId);

    Long countByCreneau(Creneau creneau);

    long countByCreneauAndStatutIn(Creneau creneau, List<StatutRendezVous> statuts);

    boolean existsByClientAndCreneauAndStatutIn(Utilisateur client, Creneau creneau, List<StatutRendezVous> statuts);

    long countByCreneau_DateHeureDebutBetweenAndStatutIn(LocalDateTime debut, LocalDateTime fin, List<StatutRendezVous> statuts);

}
