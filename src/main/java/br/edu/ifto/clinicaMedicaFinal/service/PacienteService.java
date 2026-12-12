package br.edu.ifto.clinicaMedicaFinal.service;

import br.edu.ifto.clinicaMedicaFinal.model.Paciente;
import br.edu.ifto.clinicaMedicaFinal.model.Perfil;
import br.edu.ifto.clinicaMedicaFinal.repository.PacienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final PasswordEncoder passwordEncoder;

    public PacienteService(PacienteRepository pacienteRepository, PasswordEncoder passwordEncoder) {
        this.pacienteRepository = pacienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Paciente> listar(String filtro) {
        if (filtro != null && !filtro.isBlank()) {
            return pacienteRepository.findByNomeContainingIgnoreCaseOrCpfContaining(filtro, filtro);
        }
        return pacienteRepository.findAll();
    }

    public Paciente buscarPorId(Long id) {
        return pacienteRepository.findById(id).orElseThrow(() -> new RuntimeException("Paciente não encontrado"));
    }

    public Paciente buscarPorLogin(String login) {
        return pacienteRepository.findByUsuarioLogin(login)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado para o login: " + login));
    }

    @Transactional
    public void salvar(Paciente paciente) {
        if (paciente.getId() == null) {
            if (pacienteRepository.existsByCpf(paciente.getCpf())) {
                throw new RuntimeException("Já existe um paciente cadastrado com este CPF.");
            }
            paciente.getUsuario().setPerfil(Perfil.PACIENTE);
            paciente.getUsuario().setSenha(passwordEncoder.encode(paciente.getUsuario().getSenha()));
            pacienteRepository.save(paciente);
        } else {
            Paciente existente = buscarPorId(paciente.getId());
            existente.setNome(paciente.getNome());
            existente.setCpf(paciente.getCpf());
            existente.setTelefone(paciente.getTelefone());
            existente.setDataNascimento(paciente.getDataNascimento());
            pacienteRepository.save(existente);
        }
    }
}