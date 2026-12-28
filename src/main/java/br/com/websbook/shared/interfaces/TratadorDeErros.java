package br.com.websbook.shared.interfaces;

import br.com.websbook.shared.domain.NaoEncontradoException;
import br.com.websbook.shared.domain.RequisicaoInvalidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Erros em application/problem+json, com a propriedade code de API.md. */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(NaoEncontradoException.class)
    ProblemDetail naoEncontrado() {
        return problema(HttpStatus.NOT_FOUND, "Não encontrado", "NAO_ENCONTRADO");
    }

    @ExceptionHandler({RequisicaoInvalidaException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail requisicaoInvalida() {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", "REQUISICAO_INVALIDA");
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String code) {
        var problema = ProblemDetail.forStatus(status);
        problema.setTitle(titulo);
        problema.setProperty("code", code);
        return problema;
    }
}
