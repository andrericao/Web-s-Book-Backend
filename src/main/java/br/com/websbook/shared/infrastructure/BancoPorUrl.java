package br.com.websbook.shared.infrastructure;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.logging.Log;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.boot.logging.DeferredLogFactory;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

/**
 * Aceita o endereço do banco como o Render o entrega: {@code postgres://usuario:senha@host[:porta]/banco}.
 * Vale {@code DB_URL}; sem ela, {@code DATABASE_URL}. A URL e a senha nunca vão para o log nem para os erros.
 */
class BancoPorUrl implements EnvironmentPostProcessor, Ordered {

    private static final String JDBC = "jdbc:";
    private static final int PORTA_PADRAO = 5432;

    private final Log log;

    BancoPorUrl(DeferredLogFactory logs) {
        this.log = logs.getLog(BancoPorUrl.class);
    }

    /** Depois da leitura do application.yml e do .env. */
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment ambiente, SpringApplication aplicacao) {
        String variavel = StringUtils.hasText(ambiente.getProperty("DB_URL")) ? "DB_URL" : "DATABASE_URL";
        String url = ambiente.getProperty(variavel);
        if (!StringUtils.hasText(url)) {
            if (ambiente.containsProperty("RENDER")) {
                throw new IllegalStateException("Banco não configurado no Render: defina DATABASE_URL "
                        + "(a Internal Database URL do banco) ou DB_URL, DB_USER e DB_PASSWORD.");
            }
            return; // no computador vale o padrão do application.yml
        }

        url = url.strip();
        boolean jdbc = url.startsWith(JDBC);
        URI endereco = interpretar(variavel, jdbc ? url.substring(JDBC.length()) : url);
        Map<String, Object> banco = new HashMap<>();
        banco.put("spring.datasource.url", jdbc ? url : urlJdbc(endereco));
        if (!jdbc && endereco.getRawUserInfo() != null) {
            String[] credenciais = endereco.getRawUserInfo().split(":", 2);
            banco.put("spring.datasource.username", decodificar(credenciais[0]));
            if (credenciais.length == 2) {
                banco.put("spring.datasource.password", decodificar(credenciais[1]));
            }
        }
        ambiente.getPropertySources().addFirst(new MapPropertySource("bancoPorUrl", banco));
        log.info("Banco: " + endereco.getHost() + endereco.getPath() + " (de " + variavel + ")");
    }

    private static URI interpretar(String variavel, String url) {
        try {
            var uri = new URI(url);
            boolean postgres = "postgres".equals(uri.getScheme()) || "postgresql".equals(uri.getScheme());
            if (postgres && uri.getHost() != null && uri.getPath().length() > 1) {
                return uri;
            }
        } catch (URISyntaxException e) {
            // Sem a causa de propósito: a mensagem dela contém a URL inteira, com a senha.
        }
        throw new IllegalStateException(variavel + " inválida: use postgresql://usuario:senha@host:porta/banco "
                + "(caracteres especiais da senha codificados, como %40 para @) ou jdbc:postgresql://host:porta/banco.");
    }

    private static String urlJdbc(URI uri) {
        int porta = uri.getPort() == -1 ? PORTA_PADRAO : uri.getPort();
        String parametros = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        return "jdbc:postgresql://" + uri.getHost() + ":" + porta + uri.getRawPath() + parametros;
    }

    /** O "+" fica como está: só em formulários ele significa espaço. */
    private static String decodificar(String texto) {
        return URLDecoder.decode(texto.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
