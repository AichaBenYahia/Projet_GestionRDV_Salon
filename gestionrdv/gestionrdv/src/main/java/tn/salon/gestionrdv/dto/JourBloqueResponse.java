package tn.salon.gestionrdv.dto;

import java.time.LocalDate;

public class JourBloqueResponse {

    private Long id;
    private LocalDate date;
    private String raison;

    public JourBloqueResponse(Long id, LocalDate date, String raison) {
        this.id = id;
        this.date = date;
        this.raison = raison;
    }

    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getRaison() { return raison; }
}
