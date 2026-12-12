package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    List<Paciente> findByNomeContainingIgnoreCaseOrCpfContaining(String nome, String cpf);
    Optional<Paciente> findByUsuarioLogin(String login);
    boolean existsByCpf(String cpf);
}