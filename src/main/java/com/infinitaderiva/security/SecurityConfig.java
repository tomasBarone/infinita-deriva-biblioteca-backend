package com.infinitaderiva.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${app.cors.allowed-origins:http://localhost:5173,https://biblioteca-frontend-self.vercel.app,https://infinita-deriva.vercel.app}")
    private String allowedOrigins;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
               .cors(Customizer.withDefaults()) 
               .csrf(csrf -> csrf.disable()) 
               .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) 
               .authorizeHttpRequests(auth -> auth
                   .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                   .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                   .requestMatchers("/api/auth/**").permitAll()
                   
                   // === Health check para orquestadores en la nube (Paso 6 del Checklist) ===
                   .requestMatchers("/actuator/health").permitAll()
                   
                   // === Recursos públicos informativos ===
                   .requestMatchers(HttpMethod.GET, "/api/movimientos/all").permitAll()
                   .requestMatchers(HttpMethod.GET, "/api/libros/**").permitAll()
                   .requestMatchers(HttpMethod.GET, "/api/corrientes/**").permitAll()
                   .requestMatchers("/actuator/health").permitAll()
                   .requestMatchers(HttpMethod.POST, "/api/pase-lector/solicitar").permitAll()
                   
                   
                   .anyRequest().authenticated() 
               )
               .httpBasic(h -> h.disable()) 
               .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
               .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Soporta múltiples orígenes separados por coma (ej: "https://mi-app.com,https://staging.mi-app.com")
        List<String> origins = Arrays.asList(allowedOrigins.split(","));
        config.setAllowedOrigins(origins); 
        config.addAllowedOriginPattern("https://*.vercel.app"); // Permite cualquier deploy de Vercel
        
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("http://192.168.1.54:5173");
        config.addAllowedOriginPattern("http://192.168.*.*:5173");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}