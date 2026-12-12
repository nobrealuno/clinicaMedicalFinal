package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.HistoricoValor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HistoricoValorRepository extends JpaRepository<HistoricoValor, Long> {

    Optional<HistoricoValor> findFirstByMedicoIdAndDataFimVigenciaIsNullOrderByDataInicioVigenciaDesc(Long medicoId);

    List<HistoricoValor> findByMedicoIdOrderByDataInicioVigenciaDesc(Long medicoId);
}