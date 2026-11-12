package br.com.sistemas.chamados.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import br.com.sistemas.chamados.exception.RecursoNaoEncontradoException;

/**
 * Trata erros apenas dos controllers deste pacote (telas). A API REST continua
 * usando o GlobalExceptionHandler, que responde em JSON.
 */
@ControllerAdvice(basePackages = "br.com.sistemas.chamados.web")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class WebExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String naoEncontrado(RecursoNaoEncontradoException ex, Model model) {
        model.addAttribute("titulo", "Registro não encontrado");
        model.addAttribute("mensagem", ex.getMessage());
        return "erro";
    }
}
