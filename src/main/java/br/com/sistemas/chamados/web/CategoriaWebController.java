package br.com.sistemas.chamados.web;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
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

import br.com.sistemas.chamados.dto.CategoriaRequest;
import br.com.sistemas.chamados.dto.CategoriaResponse;
import br.com.sistemas.chamados.exception.RegraNegocioException;
import br.com.sistemas.chamados.service.CategoriaService;
import br.com.sistemas.chamados.web.form.CategoriaForm;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/app/categorias")
public class CategoriaWebController {

    private final CategoriaService service;

    public CategoriaWebController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String busca, Model model) {
        List<CategoriaResponse> categorias = service.listar();
        if (busca != null && !busca.isBlank()) {
            String termo = busca.trim().toLowerCase();
            categorias = categorias.stream()
                    .filter(c -> c.nome().toLowerCase().contains(termo)
                            || c.descricao().toLowerCase().contains(termo))
                    .toList();
        }
        model.addAttribute("categorias", categorias);
        model.addAttribute("busca", busca);
        return "categorias/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("form", new CategoriaForm());
        return "categorias/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        CategoriaResponse c = service.buscar(id);
        CategoriaForm form = new CategoriaForm();
        form.setId(c.id());
        form.setNome(c.nome());
        form.setDescricao(c.descricao());
        model.addAttribute("form", form);
        return "categorias/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("form") CategoriaForm form,
                         BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "categorias/form";
        }
        CategoriaRequest request = new CategoriaRequest(form.getNome().trim(), form.getDescricao().trim());
        try {
            if (form.getId() == null) {
                service.criar(request);
                ra.addFlashAttribute("sucesso", "Categoria cadastrada com sucesso.");
            } else {
                service.atualizar(form.getId(), request);
                ra.addFlashAttribute("sucesso", "Categoria atualizada com sucesso.");
            }
            return "redirect:/app/categorias";
        } catch (RegraNegocioException e) {
            result.rejectValue("nome", "duplicado", e.getMessage());
            return "categorias/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Categoria excluída.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: esta categoria possui chamados vinculados.");
        }
        return "redirect:/app/categorias";
    }
}
