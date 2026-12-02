package com.brassaria.internacional.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // A ordem importa: as rotas privadas vêm antes das públicas.
                .requestMatchers("/admin-produtos.html", "/admin-eventos.html", "/api/admin/**")
                    .hasRole("ADMIN")
                // Consultas públicas existentes, inclusive os testes para o professor.
                .requestMatchers(HttpMethod.GET,
                    "/api/produtos", "/api/produtos/**",
                    "/api/eventos", "/api/eventos/**")
                    .permitAll()
                // Evita que novas rotas de escrita sejam abertas inadvertidamente.
                .requestMatchers("/api/produtos", "/api/produtos/**",
                    "/api/eventos", "/api/eventos/**")
                    .hasRole("ADMIN")
                .anyRequest().permitAll()
            )
            // Spring Security verifica CSRF em POST/PUT/DELETE por padrão.
            .csrf(Customizer.withDefaults())
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/admin-produtos.html", false)
                .failureUrl("/login.html?erro")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?saiu")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Conta acadêmica única: usuário/senha vêm de variáveis de ambiente.
    // Não escreva credenciais reais no repositório Git.
    @Bean
    public UserDetailsService userDetailsService(
            @Value("${brassaria.admin.usuario}") String usuario,
            @Value("${brassaria.admin.senha}") String senha,
            PasswordEncoder encoder) {

        if (usuario.isBlank() || senha.length() < 8) {
            throw new IllegalStateException(
                "Configure BRASSARIA_ADMIN_USUARIO e BRASSARIA_ADMIN_SENHA (minimo 8 caracteres)."
            );
        }

        UserDetails administrador = User.withUsername(usuario)
            .password(encoder.encode(senha))
            .roles("ADMIN")
            .build();

        return new InMemoryUserDetailsManager(administrador);
    }
}
