package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.Agendamento;
import br.edu.ifto.clinicaMedicaFinal.model.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    List<Agendamento> findByPacienteIdOrderByHorarioAgendaDataHoraDesc(Long pacienteId);
    List<Agendamento> findByHorarioAgendaMedicoIdOrderByHorarioAgendaDataHoraDesc(Long medicoId);
    List<Agendamento> findByStatusOrderByHorarioAgendaDataHoraDesc(StatusAgendamento status);
    List<Agendamento> findAllByOrderByHorarioAgendaDataHoraDesc();
}
