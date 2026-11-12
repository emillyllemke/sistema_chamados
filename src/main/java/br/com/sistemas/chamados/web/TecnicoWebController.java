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

import br.com.sistemas.chamados.dto.TecnicoRequest;
import br.com.sistemas.chamados.dto.TecnicoResponse;
import br.com.sistemas.chamados.entity.Perfil;
import br.com.sistemas.chamados.exception.RegraNegocioException;
import br.com.sistemas.chamados.service.TecnicoService;
import br.com.sistemas.chamados.web.form.TecnicoForm;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/app/tecnicos")
public class TecnicoWebController {

    private final TecnicoService service;

    public TecnicoWebController(TecnicoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String busca, Model model) {
        List<TecnicoResponse> tecnicos = service.listar();
        if (busca != null && !busca.isBlank()) {
            String termo = busca.trim().toLowerCase();
            tecnicos = tecnicos.stream()
                    .filter(t -> t.nome().toLowerCase().contains(termo)
                            || t.email().toLowerCase().contains(termo))
                    .toList();
        }
        model.addAttribute("tecnicos", tecnicos);
        model.addAttribute("busca", busca);
        return "tecnicos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new TecnicoForm());
        model.addAttribute("perfis", Perfil.values());
        return "tecnicos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        TecnicoResponse t = service.buscar(id);
        TecnicoForm form = new TecnicoForm();
        form.setId(t.id());
        form.setNome(t.nome());
        form.setEmail(t.email());
        form.setPerfil(t.perfil());
        model.addAttribute("form", form);
        model.addAttribute("perfis", Perfil.values());
        return "tecnicos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("form") TecnicoForm form,
                         BindingResult result, Model model, RedirectAttributes ra) {
        model.addAttribute("perfis", Perfil.values());
        if (result.hasErrors()) {
            return "tecnicos/form";
        }
        TecnicoRequest request = new TecnicoRequest(form.getNome().trim(), form.getEmail().trim(), form.getPerfil());
        try {
            if (form.getId() == null) {
                service.criar(request);
                ra.addFlashAttribute("sucesso", "Técnico cadastrado com sucesso.");
            } else {
                service.atualizar(form.getId(), request);
                ra.addFlashAttribute("sucesso", "Técnico atualizado com sucesso.");
            }
            return "redirect:/app/tecnicos";
        } catch (RegraNegocioException e) {
            result.rejectValue("email", "duplicado", e.getMessage());
            return "tecnicos/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Técnico excluído.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: este técnico está atribuído a chamados.");
        }
        return "redirect:/app/tecnicos";
    }
}
