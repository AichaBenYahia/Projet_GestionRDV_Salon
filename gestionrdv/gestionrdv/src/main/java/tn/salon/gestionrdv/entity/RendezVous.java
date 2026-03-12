package tn.salon.gestionrdv.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "rendezvous")
public class RendezVous {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRendezVous statut;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Utilisateur client;


    @ManyToOne
    @JoinColumn(name = "creneau_id", nullable = false)
    private Creneau creneau;

    public RendezVous() {}

    public RendezVous(Utilisateur client, Creneau creneau, StatutRendezVous statut) {
        this.client = client;
        this.creneau = creneau;
        this.statut = statut;
    }
    
    public Long getId() {
        return id;
    }

    public Utilisateur getClient() {
        return client;
    }

    public void setClient(Utilisateur client) {
        this.client = client;
    }

    public Creneau getCreneau() {
        return creneau;
    }

    public void setCreneau(Creneau creneau) {
        this.creneau = creneau;
    }

    public StatutRendezVous getStatut() {
        return statut;
    }

    public void setStatut(StatutRendezVous statut) {
        this.statut = statut;
    } 
}
