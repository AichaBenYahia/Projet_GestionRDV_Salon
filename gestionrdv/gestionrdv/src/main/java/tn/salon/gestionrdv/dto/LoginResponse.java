package tn.salon.gestionrdv.dto;

import tn.salon.gestionrdv.entity.Role;

public class LoginResponse {
    private Long id;
    private String prenom;
    private String nom;
    private String email;
    private Role role;
    private String token; 

    public LoginResponse(Long id, String prenom, String nom, String email, Role role, String token) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.role = role;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public String getToken() {
        return this.token;
    }
}
