package tn.salon.gestionrdv.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tn.salon.gestionrdv.dto.CreneauResponse;
import tn.salon.gestionrdv.dto.JourBloqueResponse;
import tn.salon.gestionrdv.dto.RendezVousResponse;
import tn.salon.gestionrdv.entity.Creneau;
import tn.salon.gestionrdv.entity.JourBloque;
import tn.salon.gestionrdv.entity.RendezVous;
import tn.salon.gestionrdv.service.AdminService;

@RestController
@RequestMapping("/admin")
public class AdminController {
    
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/creneaux")
    public Creneau ajouterCreneau(

            @RequestParam
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime debut,

            @RequestParam
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin,

            @RequestParam int capaciteMax) {

        return adminService.ajouterCreneau(debut, fin, capaciteMax);
    }
    //@RequestParam LocalDateTime debut
    //vient de l’URL, exemple : /admin/creneaux?debut=2026-01-20T10:00&fin=2026-01-20T11:00


    @GetMapping("/rendezvous")
    public List<RendezVousResponse> consulterTousLesRendezVous() {
        return adminService.consulterTousLesRendezVous();
    }

    @PutMapping("/rendezvous/{id}/accepter")
    public RendezVous accepterRendezVous(@PathVariable Long id) {
        return adminService.accepterRendezVous(id);
    }
    @PutMapping("/rendezvous/{id}/refuser")
    public RendezVous refuseRendezVous(@PathVariable Long id) {
        return adminService.refuserRendezVous(id);
    }
    //Put -> modification

    @PutMapping("/creneaux/{id}")
    public Creneau modifierCreneau(
            @PathVariable Long id,

            @RequestParam
            @org.springframework.format.annotation.DateTimeFormat(
                iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime debut,

            @RequestParam
            @org.springframework.format.annotation.DateTimeFormat(
                iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin,

            @RequestParam int capaciteMax) {

        return adminService.modifierCreneau(id, debut, fin, capaciteMax);
    }


    @DeleteMapping("/creneaux/{id}")
    public void supprimerCreneau(@PathVariable Long id) {
        adminService.supprimerCreneau(id);
    }

    @PostMapping("/jours-bloques")
    public JourBloque bloquerJour(
            @RequestParam LocalDate date,
            @RequestParam String raison) {
        return adminService.bloquerJour(date, raison);
    }

    @GetMapping("/creneaux")
    public List<CreneauResponse> consulterTousLesCreneaux() {
        return adminService.consulterTousLesCreneaux();
    } 

    @GetMapping("/jours-bloques")
    public List<JourBloqueResponse> consulterJoursBloques() {
        return adminService.consulterJoursBloques();
    }

    @DeleteMapping("/jours-bloques")
    public void debloquerJour(@RequestParam LocalDate date) {
        adminService.debloquerJour(date);
    }
}
