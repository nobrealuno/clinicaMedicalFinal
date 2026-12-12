package br.edu.ifto.clinicaMedicaFinal.controller;

import br.edu.ifto.clinicaMedicaFinal.model.Paciente;
import br.edu.ifto.clinicaMedicaFinal.model.Perfil;
import br.edu.ifto.clinicaMedicaFinal.model.Usuario;
import br.edu.ifto.clinicaMedicaFinal.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String busca, Model model) {
        model.addAttribute("pacientes", pacienteService.listar(busca));
        model.addAttribute("busca", busca);
        return "paciente/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "paciente/form";
    }

    @GetMapping("/meu-perfil")
    public String meuPerfil(@AuthenticationPrincipal Usuario usuario, Model model) {
        model.addAttribute("paciente", pacienteService.buscarPorLogin(usuario.getLogin()));
        return "paciente/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("paciente", pacienteService.buscarPorId(id));
        return "paciente/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute Paciente paciente, BindingResult result,
                         @AuthenticationPrincipal Usuario usuarioLogado, RedirectAttributes attr) {
        if (result.hasErrors()) {
            return "paciente/form";
        }
        try {
            pacienteService.salvar(paciente);
            attr.addFlashAttribute("sucesso", "Dados do paciente salvos com sucesso!");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "paciente/form";
        }
        if (usuarioLogado == null) {
            return "redirect:/login";
        }
        if (usuarioLogado.getPerfil() == Perfil.PACIENTE) {
            return "redirect:/";
        }
        return "redirect:/pacientes";
    }
}