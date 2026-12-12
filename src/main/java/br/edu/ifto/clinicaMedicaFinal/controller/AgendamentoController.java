package br.edu.ifto.clinicaMedicaFinal.controller;

import br.edu.ifto.clinicaMedicaFinal.model.*;
import br.edu.ifto.clinicaMedicaFinal.service.AgendamentoService;
import br.edu.ifto.clinicaMedicaFinal.service.PacienteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;
    private final PacienteService pacienteService;

    public AgendamentoController(AgendamentoService agendamentoService, PacienteService pacienteService) {
        this.agendamentoService = agendamentoService;
        this.pacienteService = pacienteService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) StatusAgendamento status,
                         @AuthenticationPrincipal Usuario usuario, Model model) {
        model.addAttribute("agendamentos", agendamentoService.listarPorUsuarioLogado(usuario, status));
        model.addAttribute("statusLista", StatusAgendamento.values());
        model.addAttribute("statusSelecionado", status);
        return "agendamento/lista";
    }

    @PostMapping("/reservar")
    public String reservar(@RequestParam Long horarioId,
                           @RequestParam(required = false) Long pacienteId,
                           @AuthenticationPrincipal Usuario usuario,
                           RedirectAttributes attr) {
        try {
            Long idPacienteFinal = pacienteId;
            if (usuario.getPerfil() == Perfil.PACIENTE) {
                idPacienteFinal = pacienteService.buscarPorLogin(usuario.getLogin()).getId();
            }
            agendamentoService.agendar(horarioId, idPacienteFinal);
            attr.addFlashAttribute("sucesso", "Agendamento realizado com sucesso!");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
            return "redirect:/agenda/disponiveis";
        }
        return "redirect:/agendamentos";
    }

    @GetMapping("/confirmar/{id}")
    public String confirmar(@PathVariable Long id, RedirectAttributes attr) {
        try {
            agendamentoService.confirmarPresenca(id);
            attr.addFlashAttribute("sucesso", "Presença confirmada! O médico já pode registrar a consulta.");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agendamentos";
    }

    @GetMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario, RedirectAttributes attr) {
        try {
            agendamentoService.cancelar(id, usuario);
            attr.addFlashAttribute("sucesso", "Agendamento cancelado e horário liberado.");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agendamentos";
    }
}
