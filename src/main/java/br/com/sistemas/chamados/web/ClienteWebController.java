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

import br.com.sistemas.chamados.dto.ClienteRequest;
import br.com.sistemas.chamados.dto.ClienteResponse;
import br.com.sistemas.chamados.exception.RegraNegocioException;
import br.com.sistemas.chamados.service.ClienteService;
import br.com.sistemas.chamados.web.form.ClienteForm;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/app/clientes")
public class ClienteWebController {

    private final ClienteService service;

    public ClienteWebController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String busca, Model model) {
        List<ClienteResponse> clientes = service.listar();
        if (busca != null && !busca.isBlank()) {
            String termo = busca.trim().toLowerCase();
            clientes = clientes.stream()
                    .filter(c -> c.nome().toLowerCase().contains(termo)
                            || c.email().toLowerCase().contains(termo))
                    .toList();
        }
        model.addAttribute("clientes", clientes);
        model.addAttribute("busca", busca);
        return "clientes/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new ClienteForm());
        return "clientes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        ClienteResponse c = service.buscar(id);
        ClienteForm form = new ClienteForm();
        form.setId(c.id());
        form.setNome(c.nome());
        form.setEmail(c.email());
        form.setTelefone(c.telefone());
        model.addAttribute("form", form);
        return "clientes/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("form") ClienteForm form,
                         BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "clientes/form";
        }
        String telefone = (form.getTelefone() == null || form.getTelefone().isBlank())
                ? null : form.getTelefone().trim();
        ClienteRequest request = new ClienteRequest(form.getNome().trim(), form.getEmail().trim(), telefone);
        try {
            if (form.getId() == null) {
                service.criar(request);
                ra.addFlashAttribute("sucesso", "Cliente cadastrado com sucesso.");
            } else {
                service.atualizar(form.getId(), request);
                ra.addFlashAttribute("sucesso", "Cliente atualizado com sucesso.");
            }
            return "redirect:/app/clientes";
        } catch (RegraNegocioException e) {
            result.rejectValue("email", "duplicado", e.getMessage());
            return "clientes/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Cliente excluído.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: este cliente possui chamados vinculados.");
        }
        return "redirect:/app/clientes";
    }
}
