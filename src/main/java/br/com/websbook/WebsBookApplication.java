package br.com.websbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Sem o usuário padrão do Spring: a autenticação do projeto é por JWT.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class WebsBookApplication {

    // Sem envio de dados de uso a terceiros. O Liquibase só lê isto de propriedade do sistema
    // ou variável de ambiente, não do application.yml.
    static {
        System.setProperty("liquibase.analytics.enabled", "false");
    }

    public static void main(String[] args) {
        SpringApplication.run(WebsBookApplication.class, args);
    }
}
