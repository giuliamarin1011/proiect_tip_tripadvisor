
package TravelGuide.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Pagini publice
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

                        // Vizualizarea paginilor publice
                        .requestMatchers(
                                HttpMethod.GET,
                                "/orase",
                                "/categorii",
                                "/atractii",
                                "/transporturi",
                                "/trasee",
                                "/recenzii",
                                "/atractii/detalii/**"
                        ).permitAll()

                        // USER și ADMIN pot publica sugestii și avertizări
                        .requestMatchers(
                                HttpMethod.POST,
                                "/atractii/detalii/*/sugestii"
                        ).hasAnyRole("USER", "ADMIN")

                        // USER și ADMIN pot solicita ștergerea unui mesaj.
                        // Dreptul efectiv este verificat și în service.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/atractii/sugestii/sterge"
                        ).hasAnyRole("USER", "ADMIN")

                        // Acces la contul USER
                        .requestMatchers("/cont").hasRole("USER")

                        // Administrarea atracțiilor și a celorlalte resurse
                        .requestMatchers(
                                "/administrare",
                                "/orase",
                                "/orase/**",
                                "/categorii",
                                "/categorii/**",
                                "/transporturi",
                                "/transporturi/**",
                                "/atractii",
                                "/atractii/**",
                                "/trasee",
                                "/trasee/**",
                                "/asocieri",
                                "/asocieri/**",
                                "/utilizatori",
                                "/utilizatori/**"
                        ).hasRole("ADMIN")

                        // Editarea și ștergerea recenziilor
                        .requestMatchers(
                                "/recenzii/editeaza/**",
                                "/recenzii/sterge/**"
                        ).hasRole("ADMIN")

                        // USER și ADMIN pot accesa restul funcționalităților recenziilor
                        .requestMatchers("/recenzii/**")
                        .hasAnyRole("USER", "ADMIN")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                )

                .exceptionHandling(exception ->
                        exception.accessDeniedPage("/access-denied")
                )

                .logout(logout ->
                        logout.logoutSuccessUrl("/")
                );

        return http.build();
    }
}
