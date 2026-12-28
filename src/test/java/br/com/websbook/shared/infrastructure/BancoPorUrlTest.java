package br.com.websbook.shared.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.impl.NoOpLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

class BancoPorUrlTest {

    private final MockEnvironment ambiente = new MockEnvironment();
    private final List<String> registros = new ArrayList<>();

    @ParameterizedTest
    @ValueSource(strings = {"postgres", "postgresql"})
    void usaDatabaseUrlComPortaPadrao(String esquema) {
        ambiente.setProperty("DATABASE_URL", esquema + "://ana:segredo@dpg-abc-a/livro");

        processar();

        confere("jdbc:postgresql://dpg-abc-a:5432/livro", "ana", "segredo");
    }

    @Test
    void mantemPortaEParametrosEDecodificaASenha() {
        ambiente.setProperty("DATABASE_URL", "postgresql://ana:a%40b+c:d@host.com:6543/livro?sslmode=require");

        processar();

        confere("jdbc:postgresql://host.com:6543/livro?sslmode=require", "ana", "a@b+c:d");
    }

    @Test
    void dbUrlVenceEAceitaOMesmoFormato() {
        ambiente.setProperty("DB_URL", "postgres://ana:segredo@um/livro");
        ambiente.setProperty("DATABASE_URL", "postgres://bia:outro@dois/outro");

        processar();

        confere("jdbc:postgresql://um:5432/livro", "ana", "segredo");
    }

    @Test
    void dbUrlVaziaNaoEscondeDatabaseUrl() {
        ambiente.setProperty("DB_URL", "");
        ambiente.setProperty("DATABASE_URL", "postgres://ana:segredo@um/livro");

        processar();

        confere("jdbc:postgresql://um:5432/livro", "ana", "segredo");
    }

    @Test
    void formatoJdbcMantemUsuarioESenhaDasVariaveis() {
        ambiente.setProperty("DB_URL", "jdbc:postgresql://um:5432/livro");
        ambiente.setProperty("spring.datasource.username", "ana");
        ambiente.setProperty("spring.datasource.password", "segredo");

        processar();

        confere("jdbc:postgresql://um:5432/livro", "ana", "segredo");
    }

    @Test
    void urlSemCredenciaisMantemAsDasVariaveis() {
        ambiente.setProperty("DATABASE_URL", "postgres://um/livro");
        ambiente.setProperty("spring.datasource.username", "ana");
        ambiente.setProperty("spring.datasource.password", "segredo");

        processar();

        confere("jdbc:postgresql://um:5432/livro", "ana", "segredo");
    }

    @Test
    void registraSoHostEBanco() {
        ambiente.setProperty("DATABASE_URL", "postgres://ana:segredo@um:6543/livro?password=segredo");

        processar();

        assertThat(registros).containsExactly("Banco: um/livro (de DATABASE_URL)");
    }

    @Test
    void semVariavelNoComputadorNaoMudaNada() {
        processar();

        assertThat(ambiente.getProperty("spring.datasource.url")).isNull();
        assertThat(registros).isEmpty();
    }

    @Test
    void semVariavelNoRenderParaComMensagemClara() {
        ambiente.setProperty("RENDER", "true");

        assertThatThrownBy(this::processar)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("defina DATABASE_URL");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "postgres://ana:segredo com espaço@um/livro",
        "postgres://ana:segredo@um",
        "mysql://ana:segredo@um/livro",
        "ana:segredo"
    })
    void urlInvalidaNaoRevelaASenha(String url) {
        ambiente.setProperty("DATABASE_URL", url);

        assertThatThrownBy(this::processar)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith("DATABASE_URL inválida")
                .hasNoCause()
                .message().doesNotContain("segredo");
    }

    private void processar() {
        Log log = new NoOpLog() {
            @Override
            public void info(Object mensagem) {
                registros.add(String.valueOf(mensagem));
            }
        };
        new BancoPorUrl(destino -> log).postProcessEnvironment(ambiente, new SpringApplication());
    }

    private void confere(String url, String usuario, String senha) {
        assertThat(ambiente.getProperty("spring.datasource.url")).isEqualTo(url);
        assertThat(ambiente.getProperty("spring.datasource.username")).isEqualTo(usuario);
        assertThat(ambiente.getProperty("spring.datasource.password")).isEqualTo(senha);
    }
}
