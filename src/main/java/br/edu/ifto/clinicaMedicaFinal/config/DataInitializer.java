package br.edu.ifto.clinicaMedicaFinal.config;
import java.time.LocalDate;
import br.edu.ifto.clinicaMedicaFinal.model.*;
import br.edu.ifto.clinicaMedicaFinal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final HistoricoValorRepository historicoValorRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, MedicoRepository medicoRepository,
                           PacienteRepository pacienteRepository, HistoricoValorRepository historicoValorRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.historicoValorRepository = historicoValorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setLogin("admin@clinica.com");
            admin.setSenha(passwordEncoder.encode("123456"));
            admin.setPerfil(Perfil.ADMIN);
            usuarioRepository.save(admin);

            Usuario sec = new Usuario();
            sec.setLogin("secretaria@clinica.com");
            sec.setSenha(passwordEncoder.encode("123456"));
            sec.setPerfil(Perfil.SECRETARIA);
            usuarioRepository.save(sec);

            Medico medico = new Medico();
            medico.setNome("Dr. Carlos Silva");
            medico.setCrm("CRM-TO 1234");
            medico.setEspecialidade("Cardiologia");
            medico.setValorConsulta(new BigDecimal("250.00"));
            medico.getUsuario().setLogin("medico@clinica.com");
            medico.getUsuario().setSenha(passwordEncoder.encode("123456"));
            medico.getUsuario().setPerfil(Perfil.MEDICO);
            medicoRepository.save(medico);

            HistoricoValor hist = new HistoricoValor();
            hist.setMedico(medico);
            hist.setValor(medico.getValorConsulta());
            hist.setDataInicioVigencia(LocalDateTime.now());
            historicoValorRepository.save(hist);

            Paciente paciente = new Paciente();
            paciente.setNome("Ana Souza");
            paciente.setDataNascimento(LocalDate.of(1995, 5, 15));
            paciente.setCpf("111.222.333-44");
            paciente.setTelefone("(63) 99999-0000");
            paciente.getUsuario().setLogin("paciente@clinica.com");
            paciente.getUsuario().setSenha(passwordEncoder.encode("123456"));
            paciente.getUsuario().setPerfil(Perfil.PACIENTE);
            pacienteRepository.save(paciente);
        }
    }
}