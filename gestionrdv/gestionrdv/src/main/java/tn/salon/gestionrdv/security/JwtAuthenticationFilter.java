package tn.salon.gestionrdv.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

//Ce filtre intercepte chaque requête, récupère le token JWT depuis le header Authorization,
// le valide, extrait l’email et le rôle, puis crée un utilisateur pour Spring Security 
// et l’enregistre dans le SecurityContext. Cela permet de sécuriser les routes selon les rôles

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    //OncePerRequestFilter -> le filtre s'exécute une fois par requete

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Pas de token → on laisse passer
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extraire le token
        String token = authHeader.substring(7);
        //commence de 7 : pour enlever "Bearer "-> il reste JWT uniquement

        // vérifier le token
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        //  extraire email + role
        String email = jwtService.extractEmail(token);
        String role = jwtService.extractRole(token);

        //Créer l'utilisateur pour Spring Security
        //car Spring Security ne connait pas l'utilisateur 
        //il connait seulement username(email) + authorities(roles)
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );
                //"ROLE"+role car Spring Security attend : ROLE_ADMINISTRATEUR ou ROLE_LIENT

        // Dire à Spring : "cet utilisateur est authentifié"
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        //sans cette ligne : le requete est bloqué et le controller n'est jamais appelé
        filterChain.doFilter(request, response);
    }
}
