package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.HorarioAgenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface HorarioAgendaRepository extends JpaRepository<HorarioAgenda, Long> {

    boolean existsByMedicoIdAndDataHora(Long medicoId, LocalDateTime dataHora);

    List<HorarioAgenda> findByDisponivelTrueAndDataHoraAfterOrderByDataHoraAsc(LocalDateTime agora);

    List<HorarioAgenda> findByDisponivelTrueAndMedicoIdAndDataHoraAfterOrderByDataHoraAsc(Long medicoId, LocalDateTime agora);

    List<HorarioAgenda> findByDisponivelTrueAndMedicoEspecialidadeContainingIgnoreCaseAndDataHoraAfterOrderByDataHoraAsc(
            String especialidade, LocalDateTime agora);
}