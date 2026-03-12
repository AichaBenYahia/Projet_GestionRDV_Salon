package tn.salon.gestionrdv.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tn.salon.gestionrdv.dto.RegisterRequest;
import tn.salon.gestionrdv.entity.Role;
import tn.salon.gestionrdv.entity.Utilisateur;
import tn.salon.gestionrdv.exception.BadRequestException;
import tn.salon.gestionrdv.exception.NotFoundException;
import tn.salon.gestionrdv.repository.UtilisateurRepository;

@Service
public class UtilisateurService {

    private final PasswordEncoder passwordEncoder;
    private final UtilisateurRepository utilisateurRepository;
    
    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }
    //spring boot voit @Service -> il crée un objet UtilisateurService
    //il voit un constructeur avec UtilisateurRepository
    //il cherche un @Repository UtilisateurRepository -> il l'injecte automatiquement 
    
    //cette méthode cherche l'utilisateur et vérifie le mot de passe
    //puis retourne l'utilisateur connecté 
    public Utilisateur connexion(String email, String motDePasse) {

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));

        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            throw new BadRequestException("Mot de passe incorrect");
        }//matches() -> chiffre le mot de passe saisi et le compare avec le hash stocké

        return utilisateur;
    }

    public void deconnexion() {
        //plus tard avec Spring Security / JWT
    }

    public Utilisateur inscription(RegisterRequest request) {

        boolean existe = utilisateurRepository
                .findByEmail(request.getEmail())
                .isPresent();
        
        if (existe) {
            throw new BadRequestException("Email déja utilisé");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(request.getPrenom());
        utilisateur.setNom(request.getNom());
        utilisateur.setTelephone(request.getTelephone());
        utilisateur.setEmail(request.getEmail());
        utilisateur.setMotDePasse(
            passwordEncoder.encode(request.getMotDePasse())
        ); 
        utilisateur.setRole(Role.CLIENT);

        return utilisateurRepository.save(utilisateur);
    }

}
