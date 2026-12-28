package br.com.websbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Sem o usuário padrão do Spring: a autenticação do projeto é por JWT.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class WebsBookApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebsBookApplication.class, args);
    }
}
