package tn.salon.gestionrdv.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tn.salon.gestionrdv.dto.CreneauResponse;
import tn.salon.gestionrdv.dto.RendezVousResponse;
import tn.salon.gestionrdv.entity.RendezVous;
import tn.salon.gestionrdv.service.ClientService;

//@RestController -> on retourne du JSON pas de page HTML
@RestController
@RequestMapping("/client")
public class ClientController {
    
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }
    
    @PostMapping("/rendezvous")
    public RendezVous prendreRendezVous(@RequestParam Long creneauId) {
        System.out.println(">>> API /client/rendezvous appelée");
        return clientService.prendreRendezVous(creneauId);
    
    }

    @GetMapping("/rendezvous")
    public List<RendezVousResponse>  consulterRendezVous() {
        return clientService.consulterRendezVous();        
    }
    //GET -> lecture
    // ex url : GET /client/rendezvous

    @DeleteMapping("/rendezvous/{rendezVousId}")
    public void annulerRendezVous(@PathVariable Long rendezVousId) {
        clientService.annulerRendezVous(rendezVousId);
    }
    //@PathVariable -> révupère l'id depuis l'url 
    //ex url : DELETE /client/rendezvous/5
    //@RequestParam récupère ?clientId=1
    //Angular appelera simplement : DELETE /client/rendezvous/5?clientId=1

    @GetMapping("/creneaux-disponibles")
    public List<CreneauResponse> consulterCreneauxDisponibles() {
        return clientService.consulterCreneauDisponibles();
    }

    @GetMapping("/test")
    public String test() {
        return "CLIENT OK";
    }





}

