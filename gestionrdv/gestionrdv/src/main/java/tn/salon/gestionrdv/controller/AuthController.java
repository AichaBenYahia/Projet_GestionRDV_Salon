package tn.salon.gestionrdv.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.salon.gestionrdv.dto.LoginRequest;
import tn.salon.gestionrdv.dto.LoginResponse;
import tn.salon.gestionrdv.dto.RegisterRequest;
import tn.salon.gestionrdv.entity.Utilisateur;
import tn.salon.gestionrdv.security.JwtService;
import tn.salon.gestionrdv.service.UtilisateurService;

//AuthController = gestion de l'identité 
//il sert à l'inscription , connexion ,(plus tard) déconnexion et JWT/Security

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final UtilisateurService utilisateurService;
    private final JwtService jwtService;

    public AuthController(UtilisateurService utilisateurService,
                            JwtService jwtService ) {
        this.utilisateurService = utilisateurService;
        this.jwtService = jwtService;
    }

    //inscription
    @PostMapping("/register")
    public Utilisateur register(@Valid @RequestBody RegisterRequest request) {
        return utilisateurService.inscription(request);
    }
    //@Valid déclenche la validation automatique, si une règle échoue, exception levée

    //connexion
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        Utilisateur utilisateur = utilisateurService.connexion(
                request.getEmail(),
                request.getMotDePasse()
        );

        String token = jwtService.generateToken(
                utilisateur.getEmail(),
                utilisateur.getRole().name()
        );

        return new LoginResponse(
                utilisateur.getId(),
                utilisateur.getPrenom(),
                utilisateur.getNom(),
                utilisateur.getEmail(),
                utilisateur.getRole(),
                token
        );
    }


}
