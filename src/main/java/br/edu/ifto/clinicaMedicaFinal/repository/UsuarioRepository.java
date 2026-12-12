package br.edu.ifto.clinicaMedicaFinal.repository;

import br.edu.ifto.clinicaMedicaFinal.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
}