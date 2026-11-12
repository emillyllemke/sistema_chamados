package br.com.sistemas.chamados.web;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.com.sistemas.chamados.dto.ChamadoResponse;
import br.com.sistemas.chamados.entity.StatusChamado;
import br.com.sistemas.chamados.service.CategoriaService;
import br.com.sistemas.chamados.service.ChamadoService;
import br.com.sistemas.chamados.service.ClienteService;
import br.com.sistemas.chamados.service.TecnicoService;

@Controller
public class HomeController {

    private final ChamadoService chamadoService;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;
    private final CategoriaService categoriaService;

    public HomeController(ChamadoService chamadoService, ClienteService clienteService,
                          TecnicoService tecnicoService, CategoriaService categoriaService) {
        this.chamadoService = chamadoService;
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<ChamadoResponse> chamados = chamadoService.listarTodos();

        Map<StatusChamado, Long> porStatus = new EnumMap<>(StatusChamado.class);
        for (StatusChamado s : StatusChamado.values()) {
            porStatus.put(s, 0L);
        }
        chamados.forEach(c -> porStatus.merge(c.getStatus(), 1L, Long::sum));

        List<ChamadoResponse> recentes = chamados.stream()
                .sorted(Comparator.comparing(ChamadoResponse::getDataAbertura,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .toList();

        model.addAttribute("totalChamados", chamados.size());
        model.addAttribute("porStatus", porStatus);
        model.addAttribute("recentes", recentes);
        model.addAttribute("totalClientes", clienteService.listar().size());
        model.addAttribute("totalTecnicos", tecnicoService.listar().size());
        model.addAttribute("totalCategorias", categoriaService.listar().size());
        return "index";
    }
}
