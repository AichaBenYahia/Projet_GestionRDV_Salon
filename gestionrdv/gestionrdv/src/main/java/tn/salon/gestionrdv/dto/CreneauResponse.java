package tn.salon.gestionrdv.dto;

import java.time.LocalDateTime;

public class CreneauResponse {

    private Long id;
    private LocalDateTime dateHeureDebut;
    private LocalDateTime dateHeureFin;
    private boolean disponible;
    private int capaciteMax;

    public CreneauResponse(
            Long id,
            LocalDateTime dateHeureDebut,
            LocalDateTime dateHeureFin,
            boolean disponible,
            int capaciteMax
    ) {
        this.id = id;
        this.dateHeureDebut = dateHeureDebut;
        this.dateHeureFin = dateHeureFin;
        this.disponible = disponible;
        this.capaciteMax = capaciteMax;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateHeureDebut() {
        return dateHeureDebut;
    }

    public LocalDateTime getDateHeureFin() {
        return dateHeureFin;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }
}
