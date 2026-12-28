package br.com.websbook.acervo.application;

import br.com.websbook.acervo.domain.AcervoRepository;
import br.com.websbook.acervo.domain.Capitulo;
import br.com.websbook.acervo.domain.Experiencia;
import br.com.websbook.acervo.domain.FiltroDeExperiencias;
import br.com.websbook.acervo.domain.Parte;
import br.com.websbook.acervo.domain.Tema;
import br.com.websbook.shared.domain.NaoEncontradoException;
import br.com.websbook.shared.domain.Pagina;
import br.com.websbook.shared.domain.RequisicaoInvalidaException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ConsultaDoAcervo {

    private static final int PAGINA_MAXIMA = 10_000;
    private static final int TAMANHO_MAXIMO = 100;
    private static final int TERMO_MAXIMO = 100;

    private final AcervoRepository acervo;

    public ConsultaDoAcervo(AcervoRepository acervo) {
        this.acervo = acervo;
    }

    public List<Parte> partes() {
        return acervo.partes();
    }

    public List<Capitulo> capitulos(Tema tema) {
        return acervo.capitulos(tema);
    }

    public Pagina<Experiencia> experiencias(FiltroDeExperiencias filtro, int pagina, int tamanho) {
        var termo = filtro.termo();
        if (pagina < 0 || pagina > PAGINA_MAXIMA || tamanho < 1 || tamanho > TAMANHO_MAXIMO
                || termo != null && (termo.length() > TERMO_MAXIMO || termo.indexOf('\0') >= 0)) {
            throw new RequisicaoInvalidaException();
        }
        return acervo.experiencias(filtro, pagina, tamanho);
    }

    public Experiencia experiencia(UUID id) {
        return acervo.experiencia(id).orElseThrow(NaoEncontradoException::new);
    }
}
