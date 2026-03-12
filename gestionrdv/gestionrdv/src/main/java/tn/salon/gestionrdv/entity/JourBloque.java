package tn.salon.gestionrdv.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "jourbloque")
public class JourBloque {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(length = 255)
    private String raison;

    @ManyToOne
    @JoinColumn(name = "administrateur_id", nullable = false)
    private Utilisateur administrateur;

    public JourBloque() {}
    public JourBloque(LocalDate date, String raison, Utilisateur administrateur) {
        this.date = date;
        this.raison = raison;
        this.administrateur = administrateur;
    }  
    public Long getId() {
        return id;
    }
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getRaison() {
        return raison;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }
    public Utilisateur getAdministrateur() {
        return administrateur;
    }

    public void setAdministrateur(Utilisateur administrateur) {
        this.administrateur = administrateur;
    }    
}
