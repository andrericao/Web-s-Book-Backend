package br.com.websbook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "websbook.cors.origens-permitidas=http://localhost:8081")
@Import(WebsBookApplicationTests.Banco.class)
class WebsBookApplicationTests {

    @TestConfiguration(proxyBeanMethods = false)
    static class Banco {
        @Bean
        @ServiceConnection
        PostgreSQLContainer<?> postgres() {
            return new PostgreSQLContainer<>("postgres:16-alpine");
        }
    }

    @Autowired
    private TestRestTemplate http;

    @Test
    void sobeComHealthPublico() {
        var resposta = http.getForEntity("/actuator/health", String.class);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void negaPorPadrao() {
        var resposta = http.getForEntity("/qualquer-coisa", String.class);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(resposta.getBody()).contains("NAO_AUTENTICADO");
    }

    @Test
    void corsSoLiberaAOrigemConfigurada() {
        assertThat(preflight("http://localhost:8081").getHeaders().getAccessControlAllowOrigin())
                .isEqualTo("http://localhost:8081");
        assertThat(preflight("http://outra.origem").getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private ResponseEntity<String> preflight(String origem) {
        var cabecalhos = new HttpHeaders();
        cabecalhos.setOrigin(origem);
        cabecalhos.setAccessControlRequestMethod(HttpMethod.GET);
        return http.exchange("/actuator/health", HttpMethod.OPTIONS, new HttpEntity<>(cabecalhos), String.class);
    }
}
