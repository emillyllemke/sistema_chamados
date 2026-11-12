package br.com.sistemas.chamados.web;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.stereotype.Component;

/** Helpers de formatação usados nos templates Thymeleaf via ${@fmt.metodo(...)}. */
@Component("fmt")
public class Formatacao {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String dataHora(LocalDateTime data) {
        return data == null ? "—" : data.format(DATA_HORA);
    }

    /** EM_ATENDIMENTO -> "Em atendimento" */
    public String rotulo(Enum<?> valor) {
        if (valor == null) {
            return "—";
        }
        String texto = valor.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    /** EM_ATENDIMENTO -> "em-atendimento" (usado em classes CSS) */
    public String css(Enum<?> valor) {
        return valor == null ? "" : valor.name().toLowerCase().replace('_', '-');
    }

    /** Busca um nome no mapa id -> nome, sem quebrar com id nulo. */
    public String nome(Map<Long, String> mapa, Long id) {
        if (id == null) {
            return "—";
        }
        return mapa.getOrDefault(id, "—");
    }
}
