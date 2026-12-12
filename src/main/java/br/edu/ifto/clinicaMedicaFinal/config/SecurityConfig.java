package br.edu.ifto.clinicaMedicaFinal.config;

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
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/pacientes/novo", "/pacientes/salvar", "/h2-console/**").permitAll()
                        .requestMatchers("/medicos/novo", "/medicos/editar/**", "/medicos/salvar").hasAnyRole("ADMIN", "SECRETARIA")
                        .requestMatchers("/pacientes", "/pacientes/editar/**").hasAnyRole("ADMIN", "SECRETARIA")
                        .requestMatchers("/agenda/novo", "/agenda/salvar", "/agenda/excluir/**").hasAnyRole("ADMIN", "SECRETARIA", "MEDICO")
                        .requestMatchers("/agendamentos/confirmar/**").hasAnyRole("ADMIN", "SECRETARIA")
                        .requestMatchers("/consultas/nova/**", "/consultas/salvar").hasRole("MEDICO")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
