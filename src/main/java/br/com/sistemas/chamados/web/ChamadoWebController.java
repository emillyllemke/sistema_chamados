package br.com.sistemas.chamados.web;

import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.sistemas.chamados.dto.CategoriaResponse;
import br.com.sistemas.chamados.dto.ChamadoRequest;
import br.com.sistemas.chamados.dto.ChamadoResponse;
import br.com.sistemas.chamados.dto.ClienteResponse;
import br.com.sistemas.chamados.dto.ComentarioRequest;
import br.com.sistemas.chamados.dto.TecnicoResponse;
import br.com.sistemas.chamados.entity.Prioridade;
import br.com.sistemas.chamados.entity.StatusChamado;
import br.com.sistemas.chamados.exception.ChamadoFechadoException;
import br.com.sistemas.chamados.exception.RecursoNaoEncontradoException;
import br.com.sistemas.chamados.service.CategoriaService;
import br.com.sistemas.chamados.service.ChamadoService;
import br.com.sistemas.chamados.service.ClienteService;
import br.com.sistemas.chamados.service.TecnicoService;
import br.com.sistemas.chamados.web.form.ChamadoForm;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/app/chamados")
public class ChamadoWebController {

    private static final int TAMANHO_PAGINA = 10;

    private final ChamadoService service;
    private final ClienteService clienteService;
    private final CategoriaService categoriaService;
    private final TecnicoService tecnicoService;
    private final Formatacao fmt;

    public ChamadoWebController(ChamadoService service, ClienteService clienteService,
                                CategoriaService categoriaService, TecnicoService tecnicoService,
                                Formatacao fmt) {
        this.service = service;
        this.clienteService = clienteService;
        this.categoriaService = categoriaService;
        this.tecnicoService = tecnicoService;
        this.fmt = fmt;
    }

    // ------------------------------------------------------------------ listagem

    @GetMapping
    public String listar(@RequestParam(required = false) StatusChamado status,
                         @RequestParam(required = false) Prioridade prioridade,
                         @RequestParam(required = false) Long clienteId,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {

        PageRequest pageable = PageRequest.of(Math.max(page, 0), TAMANHO_PAGINA,
                Sort.by(Sort.Direction.DESC, "dataAbertura"));
        Page<ChamadoResponse> pagina = service.listarComFiltros(status, prioridade, clienteId, pageable);

        model.addAttribute("pagina", pagina);
        model.addAttribute("statusLista", StatusChamado.values());
        model.addAttribute("prioridades", Prioridade.values());
        model.addAttribute("clientes", clienteService.listar());
        carregarNomes(model);

        // Filtros em String ("" = sem filtro) para montar os links de paginação.
        model.addAttribute("fStatus", status == null ? "" : status.name());
        model.addAttribute("fPrioridade", prioridade == null ? "" : prioridade.name());
        model.addAttribute("fCliente", clienteId == null ? "" : clienteId.toString());
        return "chamados/lista";
    }

    // ------------------------------------------------------------------ detalhe

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        model.addAttribute("chamado", service.buscarPorId(id));
        model.addAttribute("historico", service.listarHistorico(id));
        model.addAttribute("statusLista", StatusChamado.values());
        model.addAttribute("tecnicos", tecnicoService.listar());
        carregarNomes(model);
        return "chamados/detalhe";
    }

    // ------------------------------------------------------------------ criar / editar

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new ChamadoForm());
        carregarOpcoes(model);
        return "chamados/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        ChamadoResponse c = service.buscarPorId(id);
        if (c.getStatus() == StatusChamado.FECHADO) {
            ra.addFlashAttribute("erro", "Chamados fechados não podem ser editados.");
            return "redirect:/app/chamados/" + id;
        }
        ChamadoForm form = new ChamadoForm();
        form.setId(c.getId());
        form.setTitulo(c.getTitulo());
        form.setDescricao(c.getDescricao());
        form.setPrioridade(c.getPrioridade());
        form.setClienteId(c.getClienteId());
        form.setCategoriaId(c.getCategoriaId());
        form.setTecnicoId(c.getTecnicoId());
        model.addAttribute("form", form);
        carregarOpcoes(model);
        return "chamados/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("form") ChamadoForm form,
                         BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            carregarOpcoes(model);
            return "chamados/form";
        }

        ChamadoRequest request = new ChamadoRequest();
        request.setTitulo(form.getTitulo().trim());
        request.setDescricao(form.getDescricao().trim());
        request.setPrioridade(form.getPrioridade());
        request.setClienteId(form.getClienteId());
        request.setCategoriaId(form.getCategoriaId());
        request.setTecnicoId(form.getTecnicoId());

        try {
            if (form.getId() == null) {
                ChamadoResponse criado = service.salvar(request);
                ra.addFlashAttribute("sucesso", "Chamado #" + criado.getId() + " aberto com sucesso.");
                return "redirect:/app/chamados/" + criado.getId();
            }
            service.atualizar(form.getId(), request);
            ra.addFlashAttribute("sucesso", "Chamado atualizado com sucesso.");
            return "redirect:/app/chamados/" + form.getId();
        } catch (ChamadoFechadoException | RecursoNaoEncontradoException e) {
            result.reject("negocio", e.getMessage());
            carregarOpcoes(model);
            return "chamados/form";
        }
    }

    // ------------------------------------------------------------------ ações do chamado

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        service.excluir(id);
        ra.addFlashAttribute("sucesso", "Chamado excluído.");
        return "redirect:/app/chamados";
    }

    @PostMapping("/{id}/status")
    public String atualizarStatus(@PathVariable Long id, @RequestParam StatusChamado status,
                                  RedirectAttributes ra) {
        try {
            service.atualizarStatus(id, status);
            ra.addFlashAttribute("sucesso", "Status alterado para " + fmt.rotulo(status) + ".");
        } catch (ChamadoFechadoException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/app/chamados/" + id;
    }

    @PostMapping("/{id}/atribuir")
    public String atribuirTecnico(@PathVariable Long id,
                                  @RequestParam(required = false) Long tecnicoId,
                                  RedirectAttributes ra) {
        if (tecnicoId == null) {
            ra.addFlashAttribute("erro", "Selecione um técnico para atribuir.");
            return "redirect:/app/chamados/" + id;
        }
        try {
            service.atribuirTecnico(id, tecnicoId);
            ra.addFlashAttribute("sucesso", "Técnico atribuído ao chamado.");
        } catch (ChamadoFechadoException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/app/chamados/" + id;
    }


    @PostMapping("/{id}/comentarios")
    public String comentar(@PathVariable Long id,
                           @RequestParam String autor,
                           @RequestParam String texto,
                           RedirectAttributes ra) {

        if (autor.isBlank() || texto.isBlank()) {
            ra.addFlashAttribute("erro", "Informe o autor e o texto do comentário.");
            return "redirect:/app/chamados/" + id;
        }

        ComentarioRequest request = new ComentarioRequest();
        request.setAutor(autor.trim());
        request.setTexto(texto.trim());

        try {
            service.adicionarComentario(id, request);
            ra.addFlashAttribute("sucesso", "Comentário adicionado.");
        } catch (ChamadoFechadoException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        } catch (RecursoNaoEncontradoException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/app/chamados/" + id;
    }

    // ------------------------------------------------------------------ apoio

    /** Listas usadas nos <select> do formulário. */
    private void carregarOpcoes(Model model) {
        model.addAttribute("clientes", clienteService.listar());
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("tecnicos", tecnicoService.listar());
        model.addAttribute("prioridades", Prioridade.values());
    }

    /** Mapas id -> nome, pois ChamadoResponse só traz os ids de cliente/categoria/técnico. */
    private void carregarNomes(Model model) {
        model.addAttribute("clienteNomes", clienteService.listar().stream()
                .collect(Collectors.toMap(ClienteResponse::id, ClienteResponse::nome)));
        model.addAttribute("categoriaNomes", categoriaService.listar().stream()
                .collect(Collectors.toMap(CategoriaResponse::id, CategoriaResponse::nome)));
        model.addAttribute("tecnicoNomes", tecnicoService.listar().stream()
                .collect(Collectors.toMap(TecnicoResponse::id, TecnicoResponse::nome)));
    }
}
