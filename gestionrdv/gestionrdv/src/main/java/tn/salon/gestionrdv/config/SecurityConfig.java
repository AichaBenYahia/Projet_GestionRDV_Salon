package tn.salon.gestionrdv.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import tn.salon.gestionrdv.security.JwtAuthenticationFilter;
import tn.salon.gestionrdv.security.JwtService;
import org.springframework.web.cors.CorsConfigurationSource;

//c'est un fichier de configuration
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // on en a besoin pour créer le filtre JWT
    private final JwtService jwtService;
    private final CorsConfigurationSource corsConfigurationSource;

    //création du filtre JWT car spring ne crée pas le filtre automatiquement
    //on le crée manuellement
    public SecurityConfig(
            JwtService jwtService,
            CorsConfigurationSource corsConfigurationSource
    ) {
        this.jwtService = jwtService;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(jwtService);

        http
            
            //désactiver ce qu'on utilise pas
            // API REST (pas formulaire)
            .csrf(csrf -> csrf.disable())
            // pas de page login
            .formLogin(form -> form.disable())
            //pas de popup navigateur
            .httpBasic(basic -> basic.disable())
            //ajouté 26/01/2026
            .cors(cors -> cors.configurationSource(corsConfigurationSource))

            //règles d'authorisation
            .authorizeHttpRequests(auth -> auth
                //ceci ajouté 26/01/2026
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRATEUR")
                .requestMatchers("/client/**").hasRole("CLIENT")
                .anyRequest().authenticated()          
            )
            //ajout du filtre JWT
            //Exécute mon filtre JWT AVANT le filtre de login classique
            .addFilterBefore(
                jwtFilter, 
                UsernamePasswordAuthenticationFilter.class
            );
            //c a d "Exécute JwtAuthentificationFilter AVANT le filtre Spring par séfaut"
            //sans ça : token ignoré , Utilisateur inconnu et accès refusé
        return http.build();
    }


    //j'utilise l'outil standard : BCrypt
    //Spring fournit BCryptPasswordEncoder : sécurisé , standard et automatique
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    //il est mis içi car c'est une classe de configuration
    //Spring pourra l'injecter partout

}
