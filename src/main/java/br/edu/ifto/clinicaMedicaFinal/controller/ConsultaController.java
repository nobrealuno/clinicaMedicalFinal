package br.edu.ifto.clinicaMedicaFinal.controller;

import br.edu.ifto.clinicaMedicaFinal.model.Consulta;
import br.edu.ifto.clinicaMedicaFinal.model.Usuario;
import br.edu.ifto.clinicaMedicaFinal.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal Usuario usuario, Model model) {
        model.addAttribute("consultas", consultaService.listarPorUsuarioLogado(usuario));
        return "consulta/lista";
    }

    @GetMapping("/nova/{agendamentoId}")
    public String nova(@PathVariable Long agendamentoId, @AuthenticationPrincipal Usuario usuario,
                       Model model, RedirectAttributes attr) {
        try {
            model.addAttribute("agendamento", consultaService.validarEBuscarAgendamentoParaConsulta(agendamentoId, usuario));
            model.addAttribute("consulta", new Consulta());
            return "consulta/form";
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/agendamentos";
        }
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam Long agendamentoId, @Valid @ModelAttribute Consulta consulta,
                         BindingResult result, @AuthenticationPrincipal Usuario usuario,
                         Model model, RedirectAttributes attr) {
        if (result.hasErrors()) {
            model.addAttribute("agendamento", consultaService.validarEBuscarAgendamentoParaConsulta(agendamentoId, usuario));
            return "consulta/form";
        }
        try {
            consultaService.registrarConsulta(agendamentoId, consulta, usuario);
            attr.addFlashAttribute("sucesso", "Consulta registrada com sucesso!");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/consultas";
    }
}
