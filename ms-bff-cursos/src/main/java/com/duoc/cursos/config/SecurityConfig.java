package com.duoc.cursos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collections;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilitamos CSRF ya que las APIs REST con tokens JWT son stateless
            .csrf(csrf -> csrf.disable())
            
            // Definición estricta de accesos basados en los roles de Azure AD B2C
            .authorizeHttpRequests(auth -> auth
                
                // Catálogo de cursos: Ambos roles pueden visualizar los cursos disponibles
                .requestMatchers(HttpMethod.GET, "/api/cursos/**").hasAnyAuthority("ROLE_consulta", "ROLE_gestion")

                // Crear y Eliminar cursos: Solo el rol 'gestion' puede realizarlas
                .requestMatchers(HttpMethod.POST, "/api/cursos/**").hasAuthority("ROLE_gestion")
                .requestMatchers(HttpMethod.DELETE, "/api/cursos/**").hasAuthority("ROLE_gestion")
                
                // Procesar Inscripción: Solo el rol 'gestion' puede gatillar el flujo productor a la cola
                .requestMatchers(HttpMethod.POST, "/api/inscripciones/**").hasAuthority("ROLE_gestion")
                
                // Cualquier otra ruta requerirá autenticación general obligatoria
                .anyRequest().authenticated()
            )
            
            // Configuramos el microservicio como un Servidor de Recursos OAuth2 para validar el JWT
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );
            
        return http.build();
    }

    /**
     * Convertidor personalizado que mapea el Custom Claim de Azure "extension_Role"
     * hacia las GrantedAuthorities de Spring Security con el prefijo "ROLE_".
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String atributoRol = jwt.getClaimAsString("extension_Role");
            
            if (atributoRol != null && !atributoRol.isEmpty()) {
                // Retorna la autoridad formateada (Ej: "ROLE_consulta" o "ROLE_gestion")
                return List.of(new SimpleGrantedAuthority("ROLE_" + atributoRol));
            }
            
            return Collections.emptyList();
        });
        return converter;
    }
}
