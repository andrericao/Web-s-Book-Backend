package br.com.websbook.shared.infrastructure;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SegurancaConfig {

    private static final String[] CAMINHOS_PUBLICOS = {
        "/actuator/health", "/actuator/health/**",
        "/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"
    };

    /** Leitura do livro sem login (openapi.yaml, security: []). Só GET. */
    private static final String[] LEITURA_PUBLICA = {
        "/partes", "/partes/*/capitulos", "/experiencias", "/experiencias/*"
    };

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                // Sem sessão no servidor. O refresh por cookie terá a proteção por X-Requested-With (API.md).
                .csrf(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(CAMINHOS_PUBLICOS).permitAll()
                        .requestMatchers(HttpMethod.GET, LEITURA_PUBLICA).permitAll()
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                problema(res, 401, "Não autenticado", "NAO_AUTENTICADO"))
                        .accessDeniedHandler((req, res, ex) ->
                                problema(res, 403, "Sem permissão", "SEM_PERMISSAO")))
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${websbook.cors.origens-permitidas}") List<String> origens) {
        if (origens.contains(CorsConfiguration.ALL)) {
            throw new IllegalStateException("CORS_ALLOWED_ORIGINS não aceita *");
        }
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(origens);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "Accept-Language", "X-Client", "X-Requested-With"));
        cors.setAllowCredentials(true);
        var fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", cors);
        return fonte;
    }

    private static void problema(HttpServletResponse resposta, int status, String titulo, String code)
            throws IOException {
        resposta.setStatus(status);
        resposta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        resposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resposta.getWriter()
                .write("{\"status\":%d,\"title\":\"%s\",\"code\":\"%s\"}".formatted(status, titulo, code));
    }
}
