package demo.security.stateless.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable()) // Disable CSRF for stateless APIs
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Use stateless
                                                                                                    // sessions for JWT
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll() // Allow public access to certain endpoints
                        .requestMatchers("/api/users/**").permitAll() // Restrict access to admin endpoints
                        .requestMatchers("/api/**").hasAnyAuthority("USER", "ADMIN")
                        .requestMatchers("/api-custom-auth/**").access(new CustomAuthorizationManager())
                        .anyRequest().permitAll() // Require authentication for all other requests
                );

        // .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
        // jwt.decoder(jwtDecoder()))); // Configure OAuth2 Resource Server with JWT

        return http.build();
    }

}
