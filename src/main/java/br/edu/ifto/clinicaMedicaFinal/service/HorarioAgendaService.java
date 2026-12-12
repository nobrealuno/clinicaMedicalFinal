package br.edu.ifto.clinicaMedicaFinal.service;

import br.edu.ifto.clinicaMedicaFinal.model.HorarioAgenda;
import br.edu.ifto.clinicaMedicaFinal.repository.HorarioAgendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HorarioAgendaService {

    private final HorarioAgendaRepository repository;

    public HorarioAgendaService(HorarioAgendaRepository repository) {
        this.repository = repository;
    }

    public List<HorarioAgenda> listarTodos() {
        return repository.findAll();
    }

    public List<HorarioAgenda> listarDisponiveis(Long medicoId, String especialidade) {
        LocalDateTime agora = LocalDateTime.now();
        if (medicoId != null) {
            return repository.findByDisponivelTrueAndMedicoIdAndDataHoraAfterOrderByDataHoraAsc(medicoId, agora);
        }
        if (especialidade != null && !especialidade.isBlank()) {
            return repository.findByDisponivelTrueAndMedicoEspecialidadeContainingIgnoreCaseAndDataHoraAfterOrderByDataHoraAsc(
                    especialidade, agora);
        }
        return repository.findByDisponivelTrueAndDataHoraAfterOrderByDataHoraAsc(agora);
    }

    public HorarioAgenda buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Horário não encontrado."));
    }

    @Transactional
    public HorarioAgenda salvar(HorarioAgenda horario) {
        if (horario.getMedico() == null || horario.getMedico().getId() == null) {
            throw new RuntimeException("Selecione um médico válido.");
        }
        if (repository.existsByMedicoIdAndDataHora(horario.getMedico().getId(), horario.getDataHora())) {
            throw new RuntimeException("Este médico já possui esse horário cadastrado na agenda.");
        }
        horario.setDisponivel(true);
        return repository.save(horario);
    }

    @Transactional
    public void excluir(Long id) {
        HorarioAgenda horario = buscarPorId(id);
        if (!horario.isDisponivel()) {
            throw new RuntimeException("Não é possível excluir um horário que já está agendado.");
        }
        repository.delete(horario);
    }
}