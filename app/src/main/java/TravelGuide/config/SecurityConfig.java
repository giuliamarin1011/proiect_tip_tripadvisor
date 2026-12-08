
package TravelGuide.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // PAGINI PUBLICE
                        .requestMatchers(
                                "/",
                                "/login",
                                "/access-denied",
                                "/inregistrare",
                                "/parola-uitata",
                                "/resetare-parola",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        // WEBHOOK STRIPE
                        .requestMatchers("/plati/webhook").permitAll()

                        // ADMINISTRARE ORASE - doar ADMIN
                        .requestMatchers(
                                HttpMethod.GET,
                                "/orase/nou",
                                "/orase/editeaza/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/orase/**"
                        ).hasRole("ADMIN")

                        // FOTOGRAFII ORASE
                        .requestMatchers(
                                HttpMethod.GET,
                                "/fotografii-oras/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/fotografii-oras/adauga/**",
                                "/fotografii-oras/sterge/**"
                        ).hasRole("ADMIN")

                        // ADMINISTRARE ATRACTII - doar ADMIN
                        .requestMatchers(
                                "/atractii/nou",
                                "/atractii/editeaza/**",
                                "/atractii/sterge/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/atractii/salveaza"
                        ).hasRole("ADMIN")

                        // ADMINISTRARE CATEGORII
                        .requestMatchers(
                                "/categorii/nou",
                                "/categorii/editeaza/**",
                                "/categorii/sterge/**"
                        ).hasRole("ADMIN")

                        // ADMINISTRARE TRANSPORTURI
                        .requestMatchers(
                                "/transporturi/nou",
                                "/transporturi/editeaza/**",
                                "/transporturi/sterge/**"
                        ).hasRole("ADMIN")

                        // ADMINISTRARE TRASEE SI ASOCIERI
                        .requestMatchers(
                                "/trasee/nou",
                                "/trasee/editeaza/**",
                                "/trasee/sterge/**",
                                "/asocieri",
                                "/asocieri/**"
                        ).hasRole("ADMIN")

                        // ADMINISTRARE UTILIZATORI
                        .requestMatchers(
                                "/utilizatori",
                                "/utilizatori/**",
                                "/administrare"
                        ).hasRole("ADMIN")

                        // ADMINISTRARE RECENZII
                        .requestMatchers(
                                "/recenzii/editeaza/**",
                                "/recenzii/sterge/**"
                        ).hasRole("ADMIN")

                        // VIZUALIZARE PUBLICA ORASE
                        .requestMatchers(
                                HttpMethod.GET,
                                "/orase",
                                "/orase/*"
                        ).permitAll()

                        // VIZUALIZARE PUBLICA CATEGORII
                        .requestMatchers(
                                HttpMethod.GET,
                                "/categorii",
                                "/categorii/**"
                        ).permitAll()

                        // VIZUALIZARE PUBLICA ATRACTII
                        .requestMatchers(
                                HttpMethod.GET,
                                "/atractii",
                                "/atractii/detalii/**"
                        ).permitAll()

                        // VIZUALIZARE PUBLICA TRANSPORTURI SI TRASEE
                        .requestMatchers(
                                HttpMethod.GET,
                                "/transporturi",
                                "/trasee"
                        ).permitAll()

                        // VIZUALIZARE PUBLICA RECENZII
                        .requestMatchers(
                                HttpMethod.GET,
                                "/recenzii"
                        ).permitAll()

                        // SUGESTII PENTRU ATRACTII
                        .requestMatchers(
                                HttpMethod.POST,
                                "/atractii/detalii/*/sugestii",
                                "/atractii/sugestii/sterge"
                        ).hasAnyRole("USER", "ADMIN")

                        // ITINERARII
                        .requestMatchers(
                                "/itinerarii",
                                "/itinerarii/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // FAVORITE
                        .requestMatchers(
                                "/favorite",
                                "/favorite/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // VERIFICARE BILETE - doar ADMIN
                        .requestMatchers(
                                "/bilete/verificare",
                                "/bilete/verificare/**"
                        ).hasRole("ADMIN")

                        // BILETE SI CODURI QR
                        .requestMatchers(
                                "/bilete/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // PLATI STRIPE
                        .requestMatchers(
                                "/plati/checkout",
                                "/plati/succes",
                                "/plati/anulata"
                        ).hasAnyRole("USER", "ADMIN")

                        // CONT UTILIZATOR
                        .requestMatchers("/cont").hasRole("USER")

                        // RECENZII - utilizatori autentificati
                        .requestMatchers(
                                "/recenzii/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // FOTOGRAFII DIN RECENZII
                        .requestMatchers(
                                HttpMethod.GET,
                                "/fotografii-recenzie/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/fotografii-recenzie/sterge/**"
                        ).hasAnyRole("USER", "ADMIN")

                        // METEO
                        .requestMatchers(
                                "/api/meteo/**"
                        ).permitAll()


                        .requestMatchers("/admin/catalog-transport/**").hasRole("ADMIN")

                        // PLANIFICATOR TRANSPORT PUBLIC - ACCES PUBLIC
                        .requestMatchers(
                                "/transport-public",
                                "/transport-public/**"
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orase",
                                "/api/orase/**",
                                "/api/atractii",
                                "/api/atractii/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()

                        // ORICE ALTA RUTA NECESITA AUTENTIFICARE
                        .anyRequest().authenticated()
                )

                // CSRF dezactivat doar pentru webhook Stripe
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/plati/webhook")
                )

                // AUTENTIFICARE
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                )

                // ACCES INTERZIS
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                )

                // DECONECTARE
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                );

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "https://rush-indicator-detected-departments.trycloudflare.com"
        ));
        configuration.setAllowedMethods(List.of("GET", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/api/**", configuration);

        return source;
    }
}

