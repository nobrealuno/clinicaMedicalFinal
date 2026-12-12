package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {
    List<Medico> findByNomeContainingIgnoreCaseOrEspecialidadeContainingIgnoreCase(String nome, String especialidade);
    Optional<Medico> findByUsuarioLogin(String login);
    boolean existsByCrm(String crm);
}