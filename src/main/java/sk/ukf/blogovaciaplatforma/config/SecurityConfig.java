package sk.ukf.blogovaciaplatforma.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorizeRequests ->
                        authorizeRequests

                                .requestMatchers("/registracia", "/registracia/**").permitAll()
                                .requestMatchers("/",  "/style.css",  "/script.js",  "api/**" ,
                                        "/kategoria/**", "/o-platforme", "/assets/**", "/static/**", "/css/**", "/js/**").permitAll()


                                .requestMatchers("/profil/moje-clanky").hasAuthority("author")
                                .requestMatchers("/profil/administracia").hasAuthority("admin")

                                .anyRequest().authenticated()
                )
                .formLogin(formLogin ->
                        formLogin
                                .loginPage("/login")
                                .loginProcessingUrl("/log-in")
                                .defaultSuccessUrl("/", true)
                                .permitAll()
                )
                .logout(logout -> logout.permitAll())
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling
                                .accessDeniedPage("/error")
                                .authenticationEntryPoint((request, response, authException) -> {
                                    response.sendRedirect("/login");
                                })  // Ak používateľ nie je prihlásený, presmerovanie na login stránku
                );

        return http.build();
    }
}
