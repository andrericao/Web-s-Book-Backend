package br.com.websbook;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestePostgres.class)
class LeituraTest {

    private static final String DIVIDAS = "c0000000-0000-4000-8000-000000000001";
    private static final String EXPERIENCIA = "e0000000-0000-4000-8000-000000000001";

    @Autowired
    private TestRestTemplate http;

    @Test
    void listaOsSeisTemasComDoisDisponiveis() {
        var partes = json("/partes");

        assertThat(partes.findValuesAsText("tema")).containsExactly(
                "dinheiro", "carreira", "familia", "relacionamentos", "saude-emocional", "estudos");
        assertThat(partes.findValuesAsText("disponivel"))
                .containsExactly("true", "true", "false", "false", "false", "false");
        assertThat(partes.get(0).get("nome").asText()).isEqualTo("Dinheiro");
    }

    @Test
    void traduzONomeDoTema() {
        var cabecalhos = new HttpHeaders();
        cabecalhos.set(HttpHeaders.ACCEPT_LANGUAGE, "en");

        var partes = http.exchange("/partes", HttpMethod.GET, new HttpEntity<>(cabecalhos), JsonNode.class);

        assertThat(partes.getBody().get(0).get("nome").asText()).isEqualTo("Money");
    }

    @Test
    void sumarioContaAsExperiencias() {
        var capitulos = json("/partes/dinheiro/capitulos");

        assertThat(capitulos.findValuesAsText("titulo")).containsExactly("Dívidas", "Primeiro negócio");
        assertThat(capitulos.get(0).get("totalExperiencias").asInt()).isEqualTo(1);
        assertThat(json("/partes/estudos/capitulos")).isEmpty();
    }

    @Test
    void filtraPorTemaCapituloETermo() {
        assertThat(json("/experiencias").get("total").asInt()).isEqualTo(4);
        assertThat(json("/experiencias?tema=carreira").get("total").asInt()).isEqualTo(2);
        assertThat(json("/experiencias?capituloId=" + DIVIDAS).get("total").asInt()).isEqualTo(1);
        assertThat(json("/experiencias?q=CADERNO").get("total").asInt()).isEqualTo(1);
        assertThat(json("/experiencias?q=caderno&tema=carreira").get("total").asInt()).isZero();
        // % é texto comum, não curinga.
        assertThat(json("/experiencias?q={q}", "%").get("total").asInt()).isZero();
    }

    @Test
    void paginaDasMaisNovasParaAsAntigas() {
        var pagina = json("/experiencias?page=1&size=3");

        assertThat(pagina.get("pagina").asInt()).isEqualTo(1);
        assertThat(pagina.get("tamanho").asInt()).isEqualTo(3);
        assertThat(pagina.get("total").asInt()).isEqualTo(4);
        assertThat(pagina.get("itens").findValuesAsText("id")).containsExactly(EXPERIENCIA);
    }

    @Test
    void abreUmaExperienciaSemIdentificarOAutorAnonimo() {
        var experiencia = json("/experiencias/" + EXPERIENCIA);

        assertThat(experiencia.get("titulo").asText()).startsWith("Exemplo:");
        assertThat(experiencia.get("autor").toString()).isEqualTo("{\"anonimo\":true}");
        assertThat(experiencia.get("selos").toString()).isEqualTo("[\"VIVENCIA\"]");
        assertThat(experiencia.get("revisaoId").asText()).isNotBlank();
        assertThat(experiencia.get("historia").asText()).isNotBlank();
        assertThat(experiencia.get("numeros").has("mediaEstrelas")).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
        "/experiencias/e0000000-0000-4000-8000-000000000999, 404, NAO_ENCONTRADO",
        "/partes/viagem/capitulos, 404, NAO_ENCONTRADO",
        "/experiencias/abc, 400, REQUISICAO_INVALIDA",
        "/experiencias?tema=viagem, 400, REQUISICAO_INVALIDA",
        "/experiencias?size=101, 400, REQUISICAO_INVALIDA",
        "/experiencias?page=-1, 400, REQUISICAO_INVALIDA",
        "/experiencias?page=x, 400, REQUISICAO_INVALIDA"
    })
    void respondeErrosNoFormatoDoContrato(String caminho, int status, String code) {
        var resposta = http.getForEntity(caminho, String.class);

        assertThat(resposta.getStatusCode().value()).isEqualTo(status);
        assertThat(resposta.getHeaders().getContentType()).hasToString("application/problem+json");
        assertThat(resposta.getBody()).contains("\"code\":\"" + code + "\"");
    }

    @Test
    void escritaContinuaNegada() {
        var resposta = http.postForEntity("/experiencias", "{}", String.class);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private JsonNode json(String caminho, Object... variaveis) {
        var resposta = http.getForEntity(caminho, JsonNode.class, variaveis);
        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
        return resposta.getBody();
    }
}
