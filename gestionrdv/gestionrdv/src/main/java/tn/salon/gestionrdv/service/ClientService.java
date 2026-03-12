package tn.salon.gestionrdv.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import tn.salon.gestionrdv.dto.CreneauResponse;
import tn.salon.gestionrdv.dto.RendezVousResponse;
import tn.salon.gestionrdv.entity.Creneau;
import tn.salon.gestionrdv.entity.RendezVous;

import tn.salon.gestionrdv.entity.StatutRendezVous;
import tn.salon.gestionrdv.entity.Utilisateur;
import tn.salon.gestionrdv.exception.BadRequestException;
import tn.salon.gestionrdv.exception.ForbiddenException;
import tn.salon.gestionrdv.exception.NotFoundException;
import tn.salon.gestionrdv.repository.CreneauRepository;
import tn.salon.gestionrdv.repository.JourBloqueRepository;
import tn.salon.gestionrdv.repository.RendezVousRepository;
import tn.salon.gestionrdv.repository.UtilisateurRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

@Service
public class ClientService {

    private final UtilisateurRepository utilisateurRepository;
    private final RendezVousRepository rendezVousRepository;
    private final CreneauRepository creneauRepository;
    private final JourBloqueRepository jourBloqueRepository;

    public ClientService(UtilisateurRepository utilisateurRepository,
                        RendezVousRepository rendezVousRepository,
                        CreneauRepository creneauRepository,
                        JourBloqueRepository jourBloqueRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.creneauRepository = creneauRepository;
        this.jourBloqueRepository = jourBloqueRepository;
    }



    public RendezVous prendreRendezVous(Long creneauId) {

        // récupérer l'utilisateur connecté depuis le token
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // email mis dans le token

        Utilisateur client = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client non trouvable"));


        //  récupérer le créneau
        Creneau creneau = creneauRepository.findById(creneauId)
                .orElseThrow(() -> new NotFoundException("Créneau non trouvable"));

        //  interdire créneau passé (NOUVELLE VÉRIFICATION)
        if (creneau.getDateHeureDebut().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Impossible de prendre un rendez-vous dans le passé");
        }

        //  jour bloqué
        LocalDate dateCreneau = creneau.getDateHeureDebut().toLocalDate();
        if (jourBloqueRepository.existsByDate(dateCreneau)) {
            throw new BadRequestException("Impossible de prendre rendez-vous : jour bloqué");
        }

        // déjà réservé ?
        boolean dejaReserve = rendezVousRepository.existsByClientAndCreneauAndStatutIn(
                client,
                creneau,
                List.of(StatutRendezVous.EN_ATTENTE, StatutRendezVous.ACCEPTE)
        );

        if (dejaReserve) {
            throw new BadRequestException("Vous avez déjà un rendez-vous sur ce créneau");
        }

        // capacité
        long nbRdvActifs = rendezVousRepository.countByCreneauAndStatutIn(
                creneau,
                List.of(StatutRendezVous.EN_ATTENTE, StatutRendezVous.ACCEPTE)
        );

        if (nbRdvActifs >= creneau.getCapaciteMax()) {
            throw new BadRequestException("Créneau complet");
        }

        // création du rendez-vous
        RendezVous rendezVous = new RendezVous();
        rendezVous.setClient(client);
        rendezVous.setCreneau(creneau);
        rendezVous.setStatut(StatutRendezVous.EN_ATTENTE);

        rendezVousRepository.save(rendezVous);

        // mise à jour disponibilité
        creneau.setDisponible(nbRdvActifs + 1 < creneau.getCapaciteMax());
        creneauRepository.save(creneau);

        return rendezVous;
    }




    public void annulerRendezVous(Long rendezVousId) {

        // utilisateur connecté (depuis le token)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur client = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client non trouvable"));

        // récupérer le rendez-vous
        RendezVous rendezVous = rendezVousRepository.findById(rendezVousId)
                .orElseThrow(() -> new NotFoundException("Rendez-vous non trouvable"));

        // sécurité : vérifier le propriétaire
        if (!rendezVous.getClient().getId().equals(client.getId())) {
            throw new ForbiddenException("Vous ne pouvez pas annuler ce rendez-vous");
        }

        // déjà annulé ?
        if (rendezVous.getStatut() == StatutRendezVous.ANNULE) {
            throw new BadRequestException("Rendez-vous déjà annulé");
        }
        // annulation
        rendezVous.setStatut(StatutRendezVous.ANNULE);
        rendezVousRepository.save(rendezVous);

        // recalcul disponibilité du créneau
        Creneau creneau = rendezVous.getCreneau();

        long nbRdvActifs = rendezVousRepository.countByCreneauAndStatutIn(
                creneau,
                List.of(
                        StatutRendezVous.EN_ATTENTE,
                        StatutRendezVous.ACCEPTE
                )
        );
        creneau.setDisponible(nbRdvActifs < creneau.getCapaciteMax());
        creneauRepository.save(creneau);
    }


    public List<RendezVousResponse> consulterRendezVous() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur client = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client non trouvable"));

        return rendezVousRepository.findByClient(client)
                .stream()
                .map(rdv -> new RendezVousResponse(
                        rdv.getId(),
                        rdv.getStatut(),
                        rdv.getCreneau().getDateHeureDebut(),
                        rdv.getCreneau().getDateHeureFin(),
                        client.getId(),
                        client.getNom(),
                        client.getPrenom(),
                        client.getTelephone(),
                        client.getEmail()
                ))
                .toList();
    }


    public List<CreneauResponse> consulterCreneauDisponibles() {

        return creneauRepository.findByDisponibleTrue()
                .stream()
                .map(c -> new CreneauResponse(
                        c.getId(),
                        c.getDateHeureDebut(),
                        c.getDateHeureFin(),
                        c.isDisponible(),
                        c.getCapaciteMax()
                ))
                .toList();
    }


}
