package br.edu.ifto.clinicaMedicaFinal.controller;

import br.edu.ifto.clinicaMedicaFinal.model.HorarioAgenda;
import br.edu.ifto.clinicaMedicaFinal.service.HorarioAgendaService;
import br.edu.ifto.clinicaMedicaFinal.service.MedicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/agenda")
public class HorarioAgendaController {

    private final HorarioAgendaService agendaService;
    private final MedicoService medicoService;

    public HorarioAgendaController(HorarioAgendaService agendaService, MedicoService medicoService) {
        this.agendaService = agendaService;
        this.medicoService = medicoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("horarios", agendaService.listarTodos());
        return "agenda/lista";
    }

    @GetMapping("/disponiveis")
    public String disponiveis(@RequestParam(required = false) Long medicoId,
                              @RequestParam(required = false) String especialidade,
                              Model model) {
        model.addAttribute("horarios", agendaService.listarDisponiveis(medicoId, especialidade));
        model.addAttribute("medicos", medicoService.listarTodos());
        model.addAttribute("medicoId", medicoId);
        model.addAttribute("especialidade", especialidade);
        return "agenda/disponiveis";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("horarioAgenda", new HorarioAgenda());
        model.addAttribute("medicos", medicoService.listarTodos());
        return "agenda/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute HorarioAgenda horarioAgenda, BindingResult result,
                         Model model, RedirectAttributes attr) {
        if (result.hasErrors()) {
            model.addAttribute("medicos", medicoService.listarTodos());
            return "agenda/form";
        }
        try {
            agendaService.salvar(horarioAgenda);
            attr.addFlashAttribute("sucesso", "Horário cadastrado na agenda!");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agenda";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes attr) {
        try {
            agendaService.excluir(id);
            attr.addFlashAttribute("sucesso", "Horário removido.");
        } catch (RuntimeException e) {
            attr.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agenda";
    }
}