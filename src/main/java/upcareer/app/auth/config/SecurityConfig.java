package upcareer.app.auth.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import upcareer.app.auth.security.JwtAuthenticationFilter;
import upcareer.app.auth.service.CustomUserDetailsService;
import upcareer.app.auth.util.JwtUtil;

@SuppressWarnings("removal")
@Configuration
@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;


    @Value("${app.allowed-endpoint}")
    private String allowedEndpoints;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {        
    
        String[] allowedEndpoint = allowedEndpoints.split(",");
    
        // Enable CORS with your custom configuration
        http.cors().configurationSource(corsConfigurationSource());
            
        // Disable CSRF
        http.csrf().disable();        
    
        // Define authorization rules
        http.authorizeHttpRequests(requests ->
            requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(allowedEndpoint).permitAll()
                .anyRequest().authenticated()
        );        
    
        // Add JWT authentication filter
        http.addFilterBefore(
            new JwtAuthenticationFilter(jwtUtil, customUserDetailsService, allowedEndpoints),
            UsernamePasswordAuthenticationFilter.class
        );        
    
        return http.build();
    }
    
    
    

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {        
        String[] allowedOrigin = allowedOrigins.split(",");
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigin));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT","PATCH","DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*")); // allow any headers
        configuration.setAllowCredentials(true); // needed if credentials are used (cookies/auth headers)                    
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();        
        source.registerCorsConfiguration("/**", configuration);        
        return source;
    }
    
    

    @Bean
    @ConditionalOnMissingBean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    @ConditionalOnMissingBean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}