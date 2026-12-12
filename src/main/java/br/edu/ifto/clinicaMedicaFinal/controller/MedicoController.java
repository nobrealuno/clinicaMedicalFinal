package br.edu.ifto.clinicaMedicaFinal.controller;

import br.edu.ifto.clinicaMedicaFinal.repository.HistoricoValorRepository;
import br.edu.ifto.clinicaMedicaFinal.model.Medico;
import br.edu.ifto.clinicaMedicaFinal.service.MedicoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/medicos")
public class MedicoController {

    @Autowired
    private MedicoService medicoService;
    @Autowired
    private HistoricoValorRepository historicoValorRepository;

    @GetMapping({"/historico/{id}", "/{id}/historico", "/{id}/historico-valores"})
    public String historicoValores(@PathVariable Long id, Model model) {
        model.addAttribute("medico", medicoService.buscarPorId(id));
        model.addAttribute("historico",
                historicoValorRepository.findByMedicoIdOrderByDataInicioVigenciaDesc(id));
        return "medico/historico";
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String busca, Model model) {
        model.addAttribute("medicos", medicoService.buscar(busca));
        model.addAttribute("busca", busca);
        return "medico/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("medico", new Medico());
        return "medico/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("medico", medicoService.buscarPorId(id));
        return "medico/form";
    }

    @PostMapping({"/salvar", ""})
    public String salvar(@Valid @ModelAttribute("medico") Medico medico,
                         BindingResult result,
                         RedirectAttributes attributes) {
        // Ignora erros de validação do Usuario quando for edição (medico.getId() != null)
        boolean temErroValido = result.getFieldErrors().stream()
                .anyMatch(err -> medico.getId() == null || !err.getField().startsWith("usuario"));

        if (temErroValido) {
            return "medico/form";
        }
        try {
            medicoService.salvar(medico);
            attributes.addFlashAttribute("mensagem", "Médico salvo com sucesso!");
            return "redirect:/medicos";
        } catch (Exception e) {
            attributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/medicos";
        }
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes attributes) {
        try {
            medicoService.excluir(id);
            attributes.addFlashAttribute("mensagem", "Médico excluído com sucesso!");
        } catch (Exception e) {
            attributes.addFlashAttribute("erro", "Não é possível excluir médico com vínculos ativos.");
        }
        return "redirect:/medicos";
    }
}