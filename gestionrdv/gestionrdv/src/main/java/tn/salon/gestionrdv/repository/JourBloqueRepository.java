package tn.salon.gestionrdv.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import jakarta.transaction.Transactional;
import tn.salon.gestionrdv.entity.JourBloque;

public interface JourBloqueRepository extends JpaRepository<JourBloque, Long> {
    
    List<JourBloque> findByDate(LocalDate date);
    
    boolean existsByDate(LocalDate date);

    @Transactional
    @Modifying
    void deleteByDate(LocalDate date);

    

}
