package tn.salon.gestionrdv.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.salon.gestionrdv.dto.CreneauResponse;

import tn.salon.gestionrdv.service.ClientService;

//role du @RestController : retourne du JSON
@RestController
@RequestMapping("/public")
// "/public" : toutes les URL commencent par /public
public class PublicController {
    
    private final ClientService clientService;

    public PublicController(ClientService clientService) {
        this.clientService= clientService;
    }

    //URL : GET  /public/crneaux-disponibles
    @GetMapping("/creneaux-disponibles")
    public List<CreneauResponse> consulterCreneauDisponibles() {
        return clientService.consulterCreneauDisponibles();
    }
}
