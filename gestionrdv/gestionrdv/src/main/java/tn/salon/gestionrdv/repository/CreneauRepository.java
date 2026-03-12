package tn.salon.gestionrdv.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.salon.gestionrdv.entity.Creneau;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {
    
    List<Creneau> findByDisponibleTrue();

    boolean existsByDateHeureDebutAndDateHeureFin(LocalDateTime debut, LocalDateTime fin);

}
