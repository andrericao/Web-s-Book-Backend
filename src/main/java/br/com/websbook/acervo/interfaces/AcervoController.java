package br.com.websbook.acervo.interfaces;

import br.com.websbook.acervo.application.ConsultaDoAcervo;
import br.com.websbook.acervo.domain.FiltroDeExperiencias;
import br.com.websbook.acervo.domain.Tema;
import br.com.websbook.acervo.interfaces.Respostas.CapituloResposta;
import br.com.websbook.acervo.interfaces.Respostas.ExperienciaResposta;
import br.com.websbook.acervo.interfaces.Respostas.ParteResposta;
import br.com.websbook.acervo.interfaces.Respostas.Resumo;
import br.com.websbook.shared.domain.Pagina;
import br.com.websbook.shared.domain.RequisicaoInvalidaException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AcervoController {

    private final ConsultaDoAcervo consulta;
    private final MessageSource mensagens;

    public AcervoController(ConsultaDoAcervo consulta, MessageSource mensagens) {
        this.consulta = consulta;
        this.mensagens = mensagens;
    }

    @GetMapping("/partes")
    List<ParteResposta> partes(Locale idioma) {
        return consulta.partes().stream()
                .map(p -> new ParteResposta(p.tema().id(),
                        mensagens.getMessage("tema." + p.tema().id(), null, idioma), p.disponivel()))
                .toList();
    }

    @GetMapping("/partes/{tema}/capitulos")
    List<CapituloResposta> capitulos(@PathVariable String tema) {
        return consulta.capitulos(Tema.de(tema)).stream().map(CapituloResposta::de).toList();
    }

    @GetMapping("/experiencias")
    Pagina<Resumo> experiencias(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String tema,
            @RequestParam(required = false) UUID capituloId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var filtro = new FiltroDeExperiencias(temaDoFiltro(tema), capituloId, q);
        return consulta.experiencias(filtro, page, size).map(Resumo::de);
    }

    @GetMapping("/experiencias/{id}")
    ExperienciaResposta experiencia(@PathVariable UUID id) {
        return ExperienciaResposta.de(consulta.experiencia(id));
    }

    private static Tema temaDoFiltro(String tema) {
        if (tema == null) {
            return null;
        }
        return Tema.buscar(tema).orElseThrow(RequisicaoInvalidaException::new);
    }
}
