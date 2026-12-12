package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByAgendamentoPacienteIdOrderByDataAtendimentoDesc(Long pacienteId);
    List<Consulta> findByAgendamentoHorarioAgendaMedicoIdOrderByDataAtendimentoDesc(Long medicoId);
    List<Consulta> findAllByOrderByDataAtendimentoDesc();
}
