package com.alberto.foro.security;

import static com.alberto.foro.config.ErroresConstantes.ADMINISTRADOR;
import static com.alberto.foro.config.ErroresConstantes.MODERADOR;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.validation.Validator;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AuthenticationConfiguration authenticationConfiguration;

    public SecurityConfig(AuthenticationConfiguration authenticationConfiguration){
        this.authenticationConfiguration = authenticationConfiguration;
    }

    @Bean 
    AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(
        HttpSecurity http,
        AuthenticationManager authenticationManager,
        ObjectMapper objectMapper,
        Validator validator
    ) throws Exception {

        JwtAuthenticationFilter loginFilter = new JwtAuthenticationFilter(
            authenticationManager,
            objectMapper,
            validator
        );
        loginFilter.setFilterProcessesUrl("/api/auth/login");

        http
            .securityMatcher("/api/**")
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                        .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives(
                        "default-src 'self'; " +
                        "script-src 'self' https://cdn.jsdelivr.net; " +
                        "style-src 'self' https://cdn.jsdelivr.net; " +
                        "img-src 'self' data:; " +
                        "font-src 'self' data:; " +
                        "object-src 'none'; " +
                        "frame-ancestors 'none'; " +
                        "base-uri 'self'; " +
                        "form-action 'self'; " +
                        "frame-src 'none'; " +
                        "manifest-src 'self'; " +
                        "worker-src 'self';"
                    )
                )
                        )
            
            // CSRF deshabilitado únicamente para la API REST,
            // que utiliza autenticación JWT mediante Authorization: Bearer
            // y no depende de cookies ni sesiones HTTP.
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilter(loginFilter)
            .addFilterBefore(
                new JwtValidationFilter(),
                UsernamePasswordAuthenticationFilter.class
            )
            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/rol/**").hasRole(ADMINISTRADOR)

                .requestMatchers("/api/usuario/perfil").authenticated()
                .requestMatchers("/api/usuario/obtener/**").hasRole(ADMINISTRADOR)
                .requestMatchers("/api/usuario/crear").permitAll()
                .requestMatchers("/api/usuario/borrar-logico/{id}").hasAnyRole(ADMINISTRADOR, MODERADOR)
                .requestMatchers("/api/usuario/borrar/{id}").hasRole(ADMINISTRADOR)
                .requestMatchers("/api/usuario-rol/asignar-rol").hasRole(ADMINISTRADOR)

                .requestMatchers(HttpMethod.GET,
                    "/api/evento/obtener-todos-activos",
                    "/api/evento/obtener-activos-{id:\\d+}",
                    "/api/evento/obtener-regiones").permitAll()

                .requestMatchers(HttpMethod.GET, 
                    "/api/evento/obtener-todos",
                    "/api/evento/obtener-{id:\\d+}").hasAnyRole(ADMINISTRADOR, MODERADOR)
                
                .requestMatchers(HttpMethod.POST, "/api/evento/crear")
                    .hasAnyRole(ADMINISTRADOR, MODERADOR)
                
                .requestMatchers(HttpMethod.PUT, "/api/evento/modificar")
                    .hasAnyRole(ADMINISTRADOR, MODERADOR)
                
                .requestMatchers(HttpMethod.PATCH, "/api/evento/borrar-logico-{id:\\d+}")
                    .hasAnyRole(ADMINISTRADOR, MODERADOR)
                
                .requestMatchers(HttpMethod.DELETE, "/api/evento/borrar-fisico-{id:\\d+}").hasAnyRole(ADMINISTRADOR, MODERADOR)

                .requestMatchers(HttpMethod.GET, "/api/comentario/obtener-por-evento-{id:\\d+}")
                    .permitAll()
                .requestMatchers(HttpMethod.GET,
                    "/api/comentario/obtener-todos",
                    "/api/comentario/obtener-{id:\\d+}").hasAnyRole(ADMINISTRADOR, MODERADOR)

                .requestMatchers(HttpMethod.POST, "/api/comentario/crear")
                    .authenticated()
                
                .requestMatchers(HttpMethod.PUT, "/api/comentario/modificar")
                    .authenticated()
                
                .requestMatchers(HttpMethod.DELETE, "/api/comentario/eliminar-{id:\\d+}")
                    .authenticated()

                .requestMatchers("/api/auth/**").permitAll()

                .anyRequest().authenticated()
            );
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:4203", "http://localhost:4200")
            
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Content-Type", "Authorization")
        );

        configuration.setAllowCredentials(false);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

}