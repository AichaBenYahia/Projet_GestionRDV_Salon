package tn.salon.gestionrdv.dto;

import java.time.LocalDateTime;
import tn.salon.gestionrdv.entity.StatutRendezVous;

public class RendezVousResponse {

    private Long id;
    private StatutRendezVous statut;

    private LocalDateTime dateHeureDebut;
    private LocalDateTime dateHeureFin;

    // infos client (utiles surtout pour l’admin)
    private Long clientId;
    private String clientNom;
    private String clientPrenom;
    private String clientTelephone;
    private String clientEmail;

    public RendezVousResponse(
            Long id,
            StatutRendezVous statut,
            LocalDateTime dateHeureDebut,
            LocalDateTime dateHeureFin,
            Long clientId,
            String clientNom,
            String clientPrenom,
            String clientTelephone,
            String clientEmail
    ) {
        this.id = id;
        this.statut = statut;
        this.dateHeureDebut = dateHeureDebut;
        this.dateHeureFin = dateHeureFin;
        this.clientId = clientId;
        this.clientNom = clientNom;
        this.clientPrenom = clientPrenom;
        this.clientTelephone = clientTelephone;
        this.clientEmail = clientEmail;
    }

    public Long getId() { return id; }
    public StatutRendezVous getStatut() { return statut; }
    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public LocalDateTime getDateHeureFin() { return dateHeureFin; }
    public Long getClientId() { return clientId; }
    public String getClientNom() { return clientNom; }
    public String getClientPrenom() { return clientPrenom; }
    public String getClientTelephone() { return clientTelephone; }
    public String getClientEmail() { return clientEmail; }
}
