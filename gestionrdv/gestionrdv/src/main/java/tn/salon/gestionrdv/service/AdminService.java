package tn.salon.gestionrdv.service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import tn.salon.gestionrdv.dto.CreneauResponse;
import tn.salon.gestionrdv.dto.JourBloqueResponse;
import tn.salon.gestionrdv.dto.RendezVousResponse;
import tn.salon.gestionrdv.entity.Creneau;
import tn.salon.gestionrdv.entity.JourBloque;
import tn.salon.gestionrdv.entity.RendezVous;

import tn.salon.gestionrdv.entity.StatutRendezVous;
import tn.salon.gestionrdv.entity.Utilisateur;
import tn.salon.gestionrdv.exception.BadRequestException;
import tn.salon.gestionrdv.exception.NotFoundException;
import tn.salon.gestionrdv.repository.CreneauRepository;
import tn.salon.gestionrdv.repository.JourBloqueRepository;
import tn.salon.gestionrdv.repository.RendezVousRepository;
import tn.salon.gestionrdv.repository.UtilisateurRepository;

import org.springframework.security.core.Authentication;

import java.time.Duration;
@Service
//@Service indique à spring que cette classe contiend la logique métier
public class AdminService {
    //méthodes admin içi plus tard

    private final CreneauRepository creneauRepository;
    private final RendezVousRepository rendezVousRepository;
    private final JourBloqueRepository jourBloqueRepository;
    private final UtilisateurRepository utilisateurRepository;

    public AdminService(CreneauRepository creneauRepository,
                        RendezVousRepository rendezVousRepository,
                        JourBloqueRepository jourBloqueRepository,
                        UtilisateurRepository utilisateurRepository) {
        this.creneauRepository = creneauRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.jourBloqueRepository = jourBloqueRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Creneau ajouterCreneau(
            LocalDateTime debut,
            LocalDateTime fin,
            int capaciteMax
    ) {
        // récupérer l'admin connecté via le token
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur admin = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Administrateur non trouvable"));

        if (debut.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Impossible d'ajouter un créneau dans le passé");
        }

        if (!debut.toLocalDate().equals(fin.toLocalDate())) {
            throw new BadRequestException("Le créneau doit être dans la même journée");
        }

        if (fin.isBefore(debut) || fin.equals(debut)) {
            throw new BadRequestException("La date de fin doit être après la date de début");
        }

        Duration duree = Duration.between(debut, fin);
        if (duree.toHours() > 2 || duree.toMinutes() > 120) {
            throw new BadRequestException("La durée du créneau ne doit pas dépasser 2 heures");
        }

        if (capaciteMax <= 0) {
            throw new BadRequestException("La capacité doit être supérieure à 0");
        }

        LocalDate jour = debut.toLocalDate();
        if (jourBloqueRepository.existsByDate(jour)) {
            throw new BadRequestException("Impossible d'ajouter un créneau sur un jour bloqué");
        }

        boolean existe = creneauRepository
                .existsByDateHeureDebutAndDateHeureFin(debut, fin);

        if (existe) {
            throw new BadRequestException("Un créneau existe déjà pour cet horaire");
        }

        Creneau creneau = new Creneau();
        creneau.setDateHeureDebut(debut);
        creneau.setDateHeureFin(fin);
        creneau.setCapaciteMax(capaciteMax);
        creneau.setDisponible(true);
        creneau.setAdministrateur(admin);

        return creneauRepository.save(creneau);
    }

    public List<RendezVousResponse> consulterTousLesRendezVous() {

        return rendezVousRepository.findAll()
                .stream()
                .map(rdv -> new RendezVousResponse(
                        rdv.getId(),
                        rdv.getStatut(),
                        rdv.getCreneau().getDateHeureDebut(),
                        rdv.getCreneau().getDateHeureFin(),
                        rdv.getClient().getId(),
                        rdv.getClient().getNom(),
                        rdv.getClient().getPrenom(),
                        rdv.getClient().getTelephone(),
                        rdv.getClient().getEmail()
                ))
                .toList();
    }


    public RendezVous accepterRendezVous(Long rendezVousId) {

        RendezVous rdv = rendezVousRepository.findById(rendezVousId)
                .orElseThrow(() -> new NotFoundException("Rendez-vous non trouvable"));

        if (rdv.getStatut() != StatutRendezVous.EN_ATTENTE) {
            throw new BadRequestException(
                "Seuls les rendez-vous en attente peuvent être acceptés"
            );
        }

        rdv.setStatut(StatutRendezVous.ACCEPTE);
        return rendezVousRepository.save(rdv);
    }


    public RendezVous refuserRendezVous(Long rendezVousId) {

        RendezVous rdv = rendezVousRepository.findById(rendezVousId)
                .orElseThrow(() -> new NotFoundException("Rendez-vous non trouvable"));

        if (rdv.getStatut() == StatutRendezVous.REFUSE) {
            throw new BadRequestException("Ce rendez-vous est déjà refusé");
        }        

        rdv.setStatut(StatutRendezVous.REFUSE);
        rendezVousRepository.save(rdv);

        Creneau creneau = rdv.getCreneau();

        long nbRdvActifs = rendezVousRepository.countByCreneauAndStatutIn(
                creneau,
                List.of(
                    StatutRendezVous.EN_ATTENTE,
                    StatutRendezVous.ACCEPTE
                )
        );

        creneau.setDisponible(nbRdvActifs < creneau.getCapaciteMax());
        creneauRepository.save(creneau);

        return rdv;
    }


    public Creneau modifierCreneau(Long creneauId,
                                    LocalDateTime nouveauDebut,
                                    LocalDateTime nouveauFin,
                                    int nouvelleCapaciteMax) {
        Creneau creneau = creneauRepository.findById(creneauId)
                .orElseThrow(() -> new NotFoundException("Créneau non trouvable"));
                
        long nbRdv = rendezVousRepository.countByCreneau(creneau);
        if (nbRdv > 0 ) {
            throw new BadRequestException("Impossible de modifier un créneau avec des rendez-vous");
        }
        
        if (nouveauDebut.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Impossible de déplacer le créneau dans le passé");
        }

        LocalDate nouveauJour = nouveauDebut.toLocalDate();
        boolean jourBloque = jourBloqueRepository.existsByDate(nouveauJour);
        if (jourBloque) {
            throw new RuntimeException("Impossible de déplacer le créneau vers un jour bloqué");
        }

        if (nouveauFin.isBefore(nouveauDebut) || nouveauFin.equals(nouveauDebut)) {
            throw new RuntimeException("La date de fin doit être après la date de début");
        }

        if (nouvelleCapaciteMax <= 0) {
            throw new BadRequestException("La capacité doit etre supérieur à 0");
        }

        creneau.setDateHeureDebut(nouveauDebut);
        creneau.setDateHeureFin(nouveauFin);
        creneau.setCapaciteMax(nouvelleCapaciteMax);

        return creneauRepository.save(creneau);
    }

    public void supprimerCreneau(Long creneauId) {

        Creneau creneau = creneauRepository.findById(creneauId)
                .orElseThrow(() -> new NotFoundException("Créneau non trouvable"));
        
        long nbRdv = rendezVousRepository.countByCreneau(creneau);
        if (nbRdv > 0) {
            throw new BadRequestException("Impossible de supprimer un créneau avec des rendez-vous");
        }
        creneauRepository.delete(creneau);
    }

    public JourBloque bloquerJour(LocalDate date, String raison) {

        // récupérer l'utilisateur connecté depuis le token
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur admin = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Administrateur non trouvable"));

        // jour déjà bloqué ?
        if (jourBloqueRepository.existsByDate(date)) {
            throw new BadRequestException("Ce jour est déjà bloqué");
        }

        if (date.isBefore(LocalDate.now())) {
            throw new BadRequestException("Impossible de bloquer un jour passé");
        }

        // interdire le blocage s’il existe des rendez-vous actifs ce jour-là
        LocalDateTime debutJour = date.atStartOfDay();
        LocalDateTime finJour = date.atTime(23, 59, 59);

        long rdvActifs = rendezVousRepository
                .countByCreneau_DateHeureDebutBetweenAndStatutIn(
                        debutJour,
                        finJour,
                        List.of(
                                StatutRendezVous.EN_ATTENTE,
                                StatutRendezVous.ACCEPTE
                        )
                );

        if (rdvActifs > 0) {
            throw new BadRequestException(
                    "Impossible de bloquer un jour contenant des rendez-vous"
            );
        }

        JourBloque jourBloque = new JourBloque();
        jourBloque.setDate(date);
        jourBloque.setRaison(raison);
        jourBloque.setAdministrateur(admin);

        return jourBloqueRepository.save(jourBloque);
    }

    public List<CreneauResponse> consulterTousLesCreneaux() {

        return creneauRepository.findAll()
                .stream()
                .map(creneau -> new CreneauResponse(
                        creneau.getId(),
                        creneau.getDateHeureDebut(),
                        creneau.getDateHeureFin(),
                        creneau.isDisponible(),
                        creneau.getCapaciteMax()
                ))
                .toList();
    }


    public List<JourBloqueResponse> consulterJoursBloques() {

        return jourBloqueRepository.findAll()
                .stream()
                .map(jour -> new JourBloqueResponse(
                        jour.getId(),
                        jour.getDate(),
                        jour.getRaison()
                ))
                .toList();
    }


    public void debloquerJour(LocalDate date) {
        boolean exists = jourBloqueRepository.existsByDate(date);
        if (!exists) {
            throw new NotFoundException("Ce jour n'est pas bloqué");
        }

        jourBloqueRepository.deleteByDate(date);
    }
    
}
